# Changelog

## 2.5.2
- Carpet bots (fake players) no longer show on the locator bar: not on this mod's bar and not on the vanilla bar of clients without the mod. Detected by class name, so Carpet is not needed to build or run. New option `hideBots` (default on).

## 2.5.1
- Privacy: joining (or reloading the config) no longer shows players who are sneaking, disguised, invisible or spectating.
- `/plp reload` now needs op (level 2). A file with errors keeps the settings in use.
- Cloth Config is optional: a dedicated server does not need it, a client only needs it for the settings screen. Java 25 is declared.
- Markers: players coming within the maximum distance in a straight line appear; a sneaking player no longer keeps stale markers; changing dimension clears the old ones.
- Saving the settings screen in singleplayer no longer touches the world from the render thread.
- Clients without the mod get no mod packets and see readable `/plp color` messages.
- Random (UUID) marker colors had the green channel shifted one bit; fixed, so those colors change.
- Added Spanish (es_ar).

## 2.5.0
- Renamed from Player Locator Plus to LumenLocator (mod id `lumenlocator`, package `dev.lumenmc.locator`, jar `lumenlocator-*`). Fork of timas130's mod, GPL-3.0-or-later.
- Network channel namespace changed (`lumenlocator:*`): client and server must update together; old versions become inert.
- Config: `config/player-locator-plus.toml` is copied once to `config/lumenlocator.toml` (old file kept).
- Datapack tag moved to `lumenlocator:hiding_equipment`. Lang keys and assets moved to the `lumenlocator` namespace. `/plp` command unchanged.
- Saved per-player marker colors still use the legacy `player-locator-plus` data id, so they carry over.
