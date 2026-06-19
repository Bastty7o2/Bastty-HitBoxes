# Bastty Hitboxes

A Fabric 1.21.11 client mod by Bastty.

## Features

- Relation-coloured player hitboxes.
- Reads relation colour from the player's scoreboard team.
- Custom colours for town, nation, ally, enemy, and neutral.
- Configurable hitbox thickness.
- Optional always-on hitboxes, even when F3+B is off.
- Mod Menu icon and config screen.
- Cache fallback when the scoreboard/team data temporarily disappears.

## Build

```bash
gradle clean build
```

The usable jar will be in:

```text
build/libs/bastty-hitboxes-1.1.0.jar
```

Do not use the `-sources.jar` in your mods folder.

## Dependencies

Required:

- Fabric Loader
- Fabric API

Optional for the in-game config screen:

- Mod Menu
- Cloth Config
