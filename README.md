# Homesickness

[Русский](README_RU.md)

Homesickness adds magical chalk, waystone statues, and portals to **Better than Adventure! 8.0.1**. Portals can take you to named statues beyond your view distance and across dimensions in the same save. Mounts can travel with you.

## Installation

Install Babric for BTA **0.18.4-bta.11** or later and place the Homesickness JAR in the `mods` folder. In multiplayer, install the same version on the server and all clients.

## How to use portals

1. Craft a statue with eight cobblestone blocks around a gold block. Place it and right-click to name the destination. Sneak-right-click with an empty hand to rotate it.
2. Craft magical chalk from a pebble and leather. The chalk can draw six circles. Right-click a named statue with the chalk to rename it without spending a use. Right-click the top of a block on a clear 2×2 surface to draw a circle.
3. Throw a gold item into the circle. When the portal opens, enter it and select a destination.
4. An arrival portal opens near the destination statue, in front of it when there is room. The source portal stays open for ten seconds after its first use.

Both recipes are in the BTA guidebook, and both items are in the creative inventory.

## Build from source

Use JDK 21 or later for Gradle and JDK 17 for the mod toolchain.

```powershell
.\gradlew.bat build
```

On Linux and macOS, use `./gradlew build`. The playable JAR is in `build/libs`. Use `runClient` or `runServer` to launch BTA from the project.

## Credits

This mod was made by the Ariamis team specifically for BTA.

- **zxterProxy** · [X.com](https://x.com/zxterProxy) · [Boosty](https://boosty.to/zxterproxy)
- **Givler** · [X.com](https://x.com/Givlersp) · [Boosty](https://boosty.to/givler)
- [Ariamis website](https://ariamis.cc/)
- [Ariamis Discord](https://discord.com/invite/D4xfqrb3FJ)

## License

Homesickness is released under the [MIT License](LICENSE). The portal audio is an edited excerpt of *Ambience_BlackHole_00.wav* by LittleRobotSoundFactory. [Original recording](https://freesound.org/people/LittleRobotSoundFactory/sounds/270526/) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).
