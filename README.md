# Wizardry Spell Wheel

A Minecraft 1.12.2 addon for [Electroblob's Wizardry](https://www.curseforge.com/minecraft/mc-mods/electroblobs-wizardry) and [Radiality](https://www.curseforge.com/minecraft/mc-mods/radiality). Hold C to browse the spells bound to a wand and release to prepare one. Right-click separately to cast. A main-hand wand takes priority, and an ordinary main-hand item permits an offhand wand. The server checks the original wand and hand before accepting the selection.

Gold corners mark the prepared spell. A discovered spell uses its school's color when aimed and can display its remaining cooldown. An undiscovered spell keeps its name, school, and timer hidden. Empty slots are omitted.

For multiplayer, install the addon, Radiality, and Electroblob's Wizardry 4.3.19 or later on both sides. Clients on servers without selector support can still use Wizardry's normal controls.

## Ancient Spellcraft

The wheel uses its own binding in Controls. Existing profiles keep their saved bindings. On servers with wheel support, it suppresses [Ancient Spellcraft](https://www.curseforge.com/minecraft/mc-mods/ancient-spellcraft)'s wheel by default. Ancient's key and config stay saved. To use its wheel, change the existing line to `B:replaceAncientSpellWheel=false` in `config/wizardryspellwheel-client.cfg` and restart Minecraft. With replacement off, Ancient's enabled wheel receives a shared key. Assign different keys to use both.

## Building from source

Use the matching Radiality developer JAR specified by [the dependency script](gradle/scripts/dependencies.gradle). The workspace build locates it automatically. A standalone checkout can supply `-PradialityDevJar=/absolute/path/to/the-matching-dev.jar`. Gradle checks the SHA-256. Build with `./gradlew clean build` or `.\gradlew.bat clean build`. The plain JAR in `build/libs/` is the distributable.

[Player description](MOD-PAGE.md) | [Changelog](CHANGELOG.md) | [MIT license](LICENSE) | [Third-party notices](THIRD-PARTY-NOTICES.md)
