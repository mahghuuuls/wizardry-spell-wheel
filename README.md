# Wizardry Spell Wheel

Minecraft 1.12.2 Forge development baseline.

The build uses the frozen Radiality 0.1.0-dev.10 developer JAR. In the workflow checkout, Gradle finds it under `../../dependencies/radiality/0.1.0-dev.10/`. For a standalone checkout, pass `-PradialityDevJar=/absolute/path/radiality-0.1.0-dev.10-dev.jar` to the wrapper. Gradle verifies the developer JAR checksum.

Build with `./gradlew clean build` (Windows: `.\gradlew.bat clean build`). Find the reobfuscated mod JAR in `build/libs/`.
