# Wizardry Spell Wheel

Aiming at an identified spell colors the slice and its name using Wizardry's school color. Unidentified spells keep the ordinary aim color and the Undiscovered label.

For Minecraft 1.12.2, install Wizardry Spell Wheel, Radiality and Electroblob's Wizardry on the client and the server. This build uses Radiality 0.1.0-dev.11 and Wizardry 4.3.19. Server support checks that the wand you started with is still in the original hand before accepting a spell choice. On a Wizardry server without a compatible selector, use Wizardry's normal shortcuts and casting.

Hold C, aim at a bound spell and release to prepare it. Return to the center before release to cancel. A separate right-click uses the prepared spell when Wizardry allows it.

## Ancient Spellcraft

On a compatible server, Wizardry Spell Wheel takes over spell-wheel input by default. Ancient Spellcraft keeps its saved key and configuration. To use its wheel, set `replaceAncientSpellWheel=false` in `config/wizardryspellwheel-client.cfg` and restart Minecraft. If both wheels share a shortcut, Ancient receives it. Assign different keys in Controls to use both. Ancient also keeps its shortcut when the server cannot run Wizardry Spell Wheel.

Existing profiles keep their saved bindings. Choose C in Controls or reset the Wizardry Spell Wheel binding to use the new default.

## Building from source

The build uses the frozen Radiality 0.1.0-dev.11 developer JAR. In the workflow checkout, Gradle finds it under `../../dependencies/radiality/0.1.0-dev.11/`. For a standalone checkout, pass `-PradialityDevJar=/absolute/path/radiality-0.1.0-dev.11-dev.jar` to the wrapper. Gradle verifies the developer JAR checksum.

Build with `./gradlew clean build` (Windows: `.\gradlew.bat clean build`). Find the reobfuscated mod JAR in `build/libs/`.
