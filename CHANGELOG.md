# Changelog

## 2.5.0

### Additions
- Added Old PokéNav loot to Ancient City chests (12.5% chance).

### Changes
- Changed the Pokéfinder to only signal "Pokémon appeared" when at least one filter is active and you carry a Pokéfinder.
- Changed Pokéfinder signals so they no longer pile up (at most one waits per item).
- Changed the track button on the Location screen to use the server's search area size instead of a fixed 128 blocks.
- Changed the track button to ignore Pokémon owned by players.
- Changed the radial menu to enable Location, Map and Contacts based on what the server allows.
- Changed the Pokéfinder overlay to show the real installed mod version.

### Fixes
- Fixed a modified client being able to make the server load or generate chunks anywhere in the world.
- Fixed spam of spawn map and fishing map requests being able to lag the server.
- Fixed PokéNav and Fishingnav data being sent to players who don't carry the item.
- Fixed a server config with a syntax error being overwritten with defaults. The file is now left untouched and the error is logged.
- Fixed the Fishingnav auto-close on fish travel breaking with Cobblemon updates.
- Fixed revoked catalogue entries not updating on the client until relog.
- Fixed the PokéNav shaking when a catalogue entry is revoked.
- Fixed datapack changes to biome platforms needing a restart instead of applying on `/reload`.
- Fixed possible rendering glitches when reloading resource packs (F3+T).
- Fixed the Pokéfinder compass showing a blank or wrong frame after turning around or facing north-north-west.
- Fixed a client crash when opening the PokéNav on a server without spawn buckets.
- Fixed one broken species corrupting label and EV yield data for every species after it.
- Fixed settings files not being closed after loading and saving.
- Fixed spawn catalogue data holding on to the old player after a respawn.
- Fixed Pokéfinder overlay and spawn map performance.

### Developer
- Added `RequestLimiter` to throttle expensive client requests.
- Added `ClientBridge` so common code can trigger client-only actions.
- Changed `OpenableItem.isOpened` to `CobblenavClient.isOpened(item)`.
- Changed `CobbleNav.VERSION` to `CobbleNav.version`, read from loader metadata.
- Changed catalogue sync to send only added and removed ids (`ClientSpawnDataCatalogue.removedIds`).
- Changed `PokenavOS` to also sync `canUseFishingAid`.
- Changed `LocationScreenInitDataPacket` to include the search area size.
- Changed `SpawnDataHelper.collect` and `BiomePlatforms.firstFitting` to take a lazy `Sequence`.
- Changed `PokefinderOverlay` and `TrackArrowOverlay` to no longer extend vanilla `Gui`.
- Changed `EditBoxMixin` to use `@ModifyArg` instead of `@Redirect`.

### Localization
