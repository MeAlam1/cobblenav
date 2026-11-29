# Changelog

## 2.4.3

### Additions

* Added a PokéFinder option to ignore owned and pastured Pokémon
* Added the `obscure_uncaught_pokemon` client config option

### Changes

* PokéFinder filters are combined with OR again: a Pokémon is shown when it matches any filter
  * Empty filters are ignored instead of matching everything
* Pokémon that haven't been caught yet are shown as silhouettes again

### Fixes

* Fixed Pokémon models from the spawn list rendering through the spawn info screen
* Fixed a possible StackOverflowError crash on the Location screen when standing in a biome without a translation
* Fixed config changes made through the config screen (e.g. `hide_unknown_pokemon`) only applying after a restart
* Fixed disabled condition collectors still being collected
* Fixed Label filters with an empty value never matching
* Fixed event listeners and spawn detail ids being registered again every time a singleplayer world is opened

### Developer

### Localization