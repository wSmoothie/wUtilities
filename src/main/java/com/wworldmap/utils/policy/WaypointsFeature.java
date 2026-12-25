package com.wworldmap.utils.policy;

import java.util.Arrays;
import java.util.Optional;

/**
 * Stable feature bits used by the {@code wwaypoints:policy} protocol.
 *
 * <p>wTrapping is an add-on for wWaypoints and reads the same policy. Its sneak and sign features used to be part of
 * wWaypoints, so they keep their original bits and IDs.
 */
public enum WaypointsFeature {
	ENTIRE_MOD(0, "entire-mod"),
	SNEAK_MODIFICATIONS(1, "sneak-modifications"),
	SIGN_MODIFICATIONS(2, "sign-modifications"),
	/** Configured through {@code disable-wtrapping} rather than a wWaypoints feature ID. */
	WTRAPPING(3, "wtrapping");

	private final int mask;
	private final String id;

	WaypointsFeature(int bit, String id) {
		this.mask = 1 << bit;
		this.id = id;
	}

	public int mask() {
		return mask;
	}

	public String id() {
		return id;
	}

	public static Optional<WaypointsFeature> fromId(String id) {
		if (id == null) return Optional.empty();
		String normalized = id.replace('_', '-');
		return Arrays.stream(values()).filter(feature -> feature.id.equals(normalized)).findFirst();
	}
}
