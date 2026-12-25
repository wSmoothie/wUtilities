# wUtilities server policy protocols

## Common transport and framing

Both policies are server-to-client play-phase payloads sent after join. Bukkit also sends them when either policy channel is registered. The configuration is loaded once at server startup: edit it, restart the server, and reconnect clients to apply changes. There is no policy hot-reload command. Each payload has exactly two fields and a maximum encoded size of 6 bytes:

| Offset | Type | Meaning |
| --- | --- | --- |
| 0 | unsigned byte | Protocol version |
| 1 | Minecraft unsigned VarInt | Bitmask of disabled features |

Senders must not append fields. Receivers ignore unknown feature bits so newer servers remain compatible with older clients. Malformed payloads and unsupported versions must not replace the last valid policy. Negative masks are invalid.

Policies are connection-scoped. Each client resets to unrestricted local behavior on disconnect. A server that never sends a channel does not restrict that mod.

## wWorldMap policy

- Channel: `wworldmap:policy`
- Protocol version: `1`

| Bit | Mask | Configuration ID | Effect |
| ---: | ---: | --- | --- |
| 0 | `0x01` | `entire-mod` | Disable all wWorldMap behavior for this connection. |
| 1 | `0x02` | `player-radar` | Hide other-player markers; retain the local player marker. |
| 2 | `0x04` | `entity-radar` | Hide non-player entity and mob markers. |
| 3 | `0x08` | `orbit` | Disable orbit views and force active map/minimap views to top-down. |
| 4 | `0x10` | `cave-mode` | Force cave mode and level cut off without changing local settings. |

A policy disabling player and entity radar has mask `0x06` and bytes `01 06`.

## wWaypoints and wTrapping policy

wTrapping is an add-on that requires wWaypoints and reads the policy wWaypoints receives. It has no channel of its own.

- Channel: `wwaypoints:policy`
- Protocol version: `1`

| Bit | Mask | Configuration ID | Effect |
| ---: | ---: | --- | --- |
| 0 | `0x01` | `entire-mod` | Disable all wWaypoints behavior and integration for this connection, including wTrapping. |
| 1 | `0x02` | `sneak-modifications` | Disable non-vanilla sneak input/interaction changes and container persistence; basic Toggle Sneak and its indicator remain available. |
| 2 | `0x04` | `sign-modifications` | Disable sign editor popup suppression, restoring the vanilla sign editor. |
| 3 | `0x08` | `disable-wtrapping` | Disable all wTrapping behavior for this connection. |

Bit 0 overrides every feature-specific bit. `sneak_modifications` and other underscore forms are accepted as configuration aliases, but the canonical IDs use hyphens.

Bits 1 and 2 cover features that moved from wWaypoints to wTrapping. They can be configured in either section. Bit 3 was added later: older wWaypoints clients ignore it, so wUtilities sends `0x0E` for `disable-wtrapping` to restrict the sneak and sign features they still include.

These are the four supported restrictions in protocol version `1`. Death waypoints, chat-coordinate capture, and Hoplite helpers can only be restricted through `entire-mod`. Bits 4 and above are unassigned and ignored.

A policy disabling sneak and sign modifications has mask `0x06` and bytes `01 06`. The two restrictions are independent. Neither feature-specific restriction disables basic Toggle Sneak; only `entire-mod` disables a mod completely.

## Compatibility and trust

- These policies are advisory enforcement implemented by the official clients. They are not an anti-cheat boundary and cannot control modified clients.
- Vanilla clients and clients without the corresponding mod ignore its channel.
- Plugin messages use a player's connection; there is no delivery path when no player is connected.
- Proxies must permit and forward both policy channels from the trusted backend to the client.
- Clients must only accept policy from their current server connection and clear it on disconnect.
