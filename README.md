# Instant TP (Fabric, Minecraft 26.3)

Instant teleport. No request, no accept, anyone can use it (no op needed).

| Command | What it does |
|---|---|
| `/tpa <player>` | Teleports you to that player right away |
| `/tpahere <player>` | Teleports that player to you right away |
| `/tpall` | Teleports everyone to you |

Works across dimensions (Nether/End too).

## Download

GitHub builds the mod automatically on every push:
- **Actions** tab → latest **Build** run → download the `instant-tp` artifact (it's a zip with the jar inside).
- Or check **Releases** if a version tag (like `v1.0.0`) has been pushed.

## Build it yourself

You need **Java 25** (JDK) installed — e.g. from https://adoptium.net.

```
cd instant-tp
./gradlew build        # Windows: gradlew.bat build
```

The mod ends up at `build/libs/instant-tp-1.0.0.jar`.

## Install

1. Install Fabric Loader for 26.3 (https://fabricmc.net/use).
2. Put `instant-tp-1.0.0.jar` **and** Fabric API (26.3 version, from Modrinth) in your `mods` folder.
3. For multiplayer, it only needs to be on the **server**. In singleplayer, just put it in your own mods folder.

## If the build fails

The versions in `gradle.properties` are for 26.3. If Gradle complains it can't find one,
grab the current numbers from https://fabricmc.net/develop and update that file.
