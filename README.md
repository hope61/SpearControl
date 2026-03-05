# SpearControl

A Minecraft plugin that controls spear functionality.

## Features

- Block spear crafting with permissions
- Block spear usage with permissions  
- Remove lunge from players without permission
- Block netherite spear upgrades

## Requirements

- Java 21
- PaperMC 1.21.x
- ProtocolLib

## Permissions

- `spearcontrol.use` - Use spears
- `spearcontrol.craft` - Craft spears  
- `spearcontrol.lunge` - Keep lunge enchantments
- `spearcontrol.upgrade` - Upgrade to netherite

## Configuration

Edit `plugins/SpearControl/config.yml` to enable/disable features and set permission requirements.

## Building

```bash
./gradlew build
```

JAR file will be in `build/libs/`.
