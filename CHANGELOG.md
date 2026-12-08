# Changelog

## 2.5.0
- Renamed from Player Locator Plus to LumenLocator (mod id `lumenlocator`, package `dev.lumenmc.locator`, jar `lumenlocator-*`). Fork of timas130's mod, GPL-3.0-or-later.
- Network channel namespace changed (`lumenlocator:*`): client and server must update together; old versions become inert.
- Config: `config/player-locator-plus.toml` is copied once to `config/lumenlocator.toml` (old file kept).
- Datapack tag moved to `lumenlocator:hiding_equipment`. Lang keys and assets moved to the `lumenlocator` namespace. `/plp` command unchanged.
- Saved per-player marker colors still use the legacy `player-locator-plus` data id, so they carry over.
