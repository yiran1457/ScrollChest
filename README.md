Building ScrollChest
=======

Use JDK 21 for Minecraft 1.21.1 and NeoForge 21.1.267. Run `./gradlew build`
on Linux or macOS, or `.\gradlew.bat build` on Windows. The JAR is in `build/libs/`.

Gradle resolves Tetra 7.0.0 and mutil 7.0.1 from CurseMaven by default.
To use local copies, pass `-PlocalModsDir=path/to/mods` with both
`tetra-1.21.1-7.0.0.jar` and `mutil-1.21.1-7.0.1.jar` in that directory.

Mapping Names:
============
The MDK is configured to use the official mapping names from Mojang for methods and fields 
in the Minecraft codebase. These names are covered by a specific license. All modders should be aware of this
license. For the latest license text, refer to the mapping file itself, or the reference copy here:
https://github.com/NeoForged/NeoForm/blob/main/Mojang.md

ModDevGradle
==========
See the [ModDevGradle documentation](https://github.com/neoforged/ModDevGradle) for development runs and IDE setup.

Additional Resources: 
==========
Community Documentation: https://docs.neoforged.net/  
NeoForged Discord: https://discord.neoforged.net/
