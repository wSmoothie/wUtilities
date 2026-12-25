# wUtilities

![wUtilities logo](src/main/resources/icon.png)

wUtilities lets a Minecraft server disable all or selected client features in wWorldMap, wWaypoints and wTrapping. It supports Minecraft 1.20 and newer through platform-specific artifacts:

- Bukkit: Spigot, Paper, and Folia (plus compatible derivatives such as Purpur and Leaf);
- Fabric and Quilt through the shared Fabric-compatible server artifact;
- native Forge artifacts for the versions supported by the clients;
- native NeoForge artifacts across the 1.20+ compatibility cohorts.

Clients without any supported mod can join normally. Architectury Loom and Stonecutter provide the cross-version build, while runtime adapters use native platform APIs; no Architectury API runtime JAR is required.

## Build

```powershell
.\gradlew.bat buildAll
```

Deployable JARs are collected under `build/artifacts`. Source JARs are not deployable. See [platform support and artifact selection](documentation/PLATFORMS.md) for the complete matrix.

## Install

- Spigot/Paper/Folia: put the Bukkit JAR in `plugins`.
- Fabric/Quilt: put the matching Fabric cohort JAR and Fabric API in `mods`.
- Forge/NeoForge: put the matching native loader JAR in `mods`.

Start once to generate `wutilities.properties`, edit it, and restart. Bukkit-family servers store it under `plugins/wUtilities`; mod loaders store it under `config`. Existing `wWorldMapUtils/wworldmap-utils.properties` and `config/wworldmap-utils.properties` files are copied forward automatically on first startup after upgrading.

```properties
disable-wworldmap=false
disabled-wworldmap-features=cave-mode,entity-radar
disable-wwaypoints=false
disabled-wwaypoints-features=
disable-wtrapping=false
disabled-wtrapping-features=sneak-modifications,sign-modifications
```

wWorldMap feature IDs are `entire-mod`, `player-radar`, `entity-radar`, `orbit`, and `cave-mode`.

The wWaypoints feature ID is `entire-mod`. wTrapping feature IDs are `entire-mod`, `sneak-modifications`, and `sign-modifications`. Underscores are accepted as aliases in configuration. Unknown feature IDs are ignored with a warning. Local client preferences are never overwritten; server policy is an additional connection-scoped restriction.

`sneak-modifications` restricts non-vanilla input/interaction changes and container persistence. Basic Toggle Sneak and its indicator remain available. `sign-modifications` restores the vanilla sign editor. Only `entire-mod` disables every feature of a mod.

wTrapping is an add-on for wWaypoints, and the sneak and sign features moved there. Existing `disable-wwaypoints` and `disabled-wwaypoints-features` settings still work and also apply to wTrapping, so you don't need to edit your configuration. The wTrapping settings also restrict older wWaypoints versions that still include those features, without disabling the rest of wWaypoints.

Both protocols use version 1, on independent channels: `wworldmap:policy` and `wwaypoints:policy`. See the [protocol specification](documentation/PROTOCOL.md), [platform guide](documentation/PLATFORMS.md), and [third-party integration guide](documentation/THIRD_PARTY_INTEGRATION.md).

## Development servers

`runServer.bat` prepares an isolated 1.21.11 Fabric or Bukkit-family development server under `servers/`, builds the correct artifact, installs it, and launches the selected server. Use loader-native run configurations or a normal test server for the other compatibility cohorts.

For client UI and server-restriction checks, use one existing development profile authenticated as `wSmoothie`, preserving its complete `options.txt`. Launch A+B only for sharing or other multiplayer checks that need two distinct accounts, or when explicitly requested. See the [server verification guide](documentation/PLATFORMS.md) for disposable packaged-artifact checks across the supported matrix.
