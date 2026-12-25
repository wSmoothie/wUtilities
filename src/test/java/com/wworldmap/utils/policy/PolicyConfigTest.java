package com.wworldmap.utils.policy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class PolicyConfigTest {
	@TempDir
	Path temporaryDirectory;

	@Test
	void createsAnUnrestrictedDefaultConfiguration() throws Exception {
		Path path = temporaryDirectory.resolve(PolicyConfig.FILE_NAME);

		UtilityPolicy policy = PolicyConfig.load(path, null);

		assertTrue(Files.isRegularFile(path));
		String generatedConfig = Files.readString(path);
		assertTrue(generatedConfig.contains("disable-wworldmap=false"));
		assertTrue(generatedConfig.contains("disabled-wwaypoints-features="));
		assertTrue(generatedConfig.contains("disabled-wtrapping-features="));
		assertTrue(generatedConfig.indexOf("sign-modifications") > generatedConfig.indexOf("disable-wtrapping="));
		assertTrue(generatedConfig.contains("basic Toggle Sneak remains available"));
		assertFalse(generatedConfig.contains("death-waypoints"));
		assertFalse(generatedConfig.contains("chat-coordinate-capture"));
		assertFalse(generatedConfig.contains("hoplite-helpers"));
		for (WorldMapFeature feature : WorldMapFeature.values()) assertFalse(policy.worldMap().disables(feature));
		for (WaypointsFeature feature : WaypointsFeature.values()) assertFalse(policy.waypoints().disables(feature));
	}

	@Test
	void parsesBothPolicyMasksAndUnderscoreAliases() throws Exception {
		Path path = temporaryDirectory.resolve(PolicyConfig.FILE_NAME);
		Files.writeString(path, """
			disable-wworldmap=true
			disabled-wworldmap-features=player-radar, cave-mode
			disable-wwaypoints=false
			disabled-wwaypoints-features=sneak_modifications, sign_modifications
			""");

		UtilityPolicy policy = PolicyConfig.load(path, null);

		assertTrue(policy.worldMap().disables(WorldMapFeature.ENTIRE_MOD));
		assertTrue(policy.worldMap().disables(WorldMapFeature.PLAYER_RADAR));
		assertTrue(policy.worldMap().disables(WorldMapFeature.CAVE_MODE));
		assertTrue(policy.waypoints().disables(WaypointsFeature.SNEAK_MODIFICATIONS));
		assertTrue(policy.waypoints().disables(WaypointsFeature.SIGN_MODIFICATIONS));
		assertFalse(policy.waypoints().disables(WaypointsFeature.ENTIRE_MOD));
		assertEquals(0x06, policy.waypoints().disabledMask());
	}

	@Test
	void migratesLegacyFileAndKeysWithoutChangingWorldMapPolicy() throws Exception {
		Path current = temporaryDirectory.resolve(PolicyConfig.FILE_NAME);
		Path legacy = temporaryDirectory.resolve(PolicyConfig.LEGACY_FILE_NAME);
		Files.writeString(legacy, "disable-entire-mod=true\ndisabled-features=entity-radar\n");
		var warnings = new ArrayList<String>();

		UtilityPolicy policy = PolicyConfig.load(current, legacy, warnings::add);

		assertTrue(Files.isRegularFile(current));
		assertTrue(policy.worldMap().disables(WorldMapFeature.ENTIRE_MOD));
		assertTrue(policy.worldMap().disables(WorldMapFeature.ENTITY_RADAR));
		assertTrue(warnings.stream().anyMatch(message -> message.contains("Migrated legacy")));
	}

	@Test
	void warnsAndIgnoresUnknownFeaturesAndInvalidBooleans() throws Exception {
		Path path = temporaryDirectory.resolve(PolicyConfig.FILE_NAME);
		Files.writeString(path, "disable-wwaypoints=maybe\ndisabled-wwaypoints-features=sign-modifications,unknown\n");
		var warnings = new ArrayList<String>();

		UtilityPolicy policy = PolicyConfig.load(path, warnings::add);

		assertFalse(policy.waypoints().disables(WaypointsFeature.ENTIRE_MOD));
		assertTrue(policy.waypoints().disables(WaypointsFeature.SIGN_MODIFICATIONS));
		assertTrue(warnings.size() == 2);
	}

	@Test
	void unsupportedFeatureIdsCannotProduceRestrictions() throws Exception {
		Path path = temporaryDirectory.resolve(PolicyConfig.FILE_NAME);
		Files.writeString(path, "disabled-wwaypoints-features=death-waypoints,chat_coordinate_capture,hoplite-helpers\n");
		var warnings = new ArrayList<String>();

		UtilityPolicy policy = PolicyConfig.load(path, warnings::add);

		assertEquals(0, policy.waypoints().disabledMask());
		assertEquals(3, warnings.size());
		assertEquals(4, WaypointsFeature.values().length);
	}

	@Test
	void wholeModAndSignPolicyUseCompactWireAssignments() throws Exception {
		Path path = temporaryDirectory.resolve(PolicyConfig.FILE_NAME);
		Files.writeString(path, "disable-wwaypoints=true\ndisabled-wwaypoints-features=sign-modifications\n");
		assertEquals(0x05, PolicyConfig.load(path, null).waypoints().disabledMask());
		Files.writeString(path, "disabled-wwaypoints-features=entire-mod\n");
		assertEquals(0x01, PolicyConfig.load(path, null).waypoints().disabledMask());
	}

	@Test
	void existingWaypointsRestrictionsKeepTheirMeaning() throws Exception {
		assertMask("disabled-wwaypoints-features=sneak-modifications\n", 0x02);
		assertMask("disabled-wwaypoints-features=sign_modifications\n", 0x04);
		assertMask("disable-wwaypoints=true\n", 0x01);
	}

	@Test
	void trappingSectionRestrictsTheSameFeaturesWithoutDisablingWaypoints() throws Exception {
		assertMask("disabled-wtrapping-features=sneak-modifications\n", 0x02);
		assertMask("disabled-wtrapping-features=sign_modifications\n", 0x04);
		// Older wWaypoints clients ignore 0x08 but still honor the sneak and sign bits.
		assertMask("disable-wtrapping=true\n", 0x0E);
		assertMask("disabled-wtrapping-features=entire-mod\n", 0x0E);
	}

	@Test
	void oldAndNewSectionsCombine() throws Exception {
		assertMask("disabled-wwaypoints-features=sneak-modifications\ndisabled-wtrapping-features=sign-modifications\n", 0x06);
	}

	@Test
	void invalidTrappingSettingsWarnWithoutRestrictingAnything() throws Exception {
		Path path = temporaryDirectory.resolve(PolicyConfig.FILE_NAME);
		Files.writeString(path, "disable-wtrapping=maybe\ndisabled-wtrapping-features=nick-hider\n");
		var warnings = new ArrayList<String>();
		assertEquals(0, PolicyConfig.load(path, warnings::add).waypoints().disabledMask());
		assertEquals(2, warnings.size());
	}

	private void assertMask(String config, int expected) throws Exception {
		Path path = temporaryDirectory.resolve(PolicyConfig.FILE_NAME);
		Files.writeString(path, config);
		var warnings = new ArrayList<String>();
		assertEquals(expected, PolicyConfig.load(path, warnings::add).waypoints().disabledMask(), config);
		assertTrue(warnings.isEmpty(), config);
	}
}
