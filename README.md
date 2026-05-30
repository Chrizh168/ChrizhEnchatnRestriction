# ChrizhEnchatnRestriction

Paper plugin for Minecraft 1.21+ that automatically clamps enchantment levels above the vanilla maximum.

Example: if a player has Protection VI on armor, the plugin changes it back to Protection IV. The same logic is applied to every enchantment on player inventory items, armor, offhand items, and stored enchantments such as enchanted books.

For performance, this plugin does not scan chest or container contents. Illegal items are corrected when they enter a player's carried inventory.

## Build

```bash
gradlew.bat build
```

The plugin jar will be created in:

```text
build/libs/ChrizhEnchatnRestriction-1.0.1.jar
```

## Install

1. Put the jar into your Paper server `plugins` folder.
2. Restart the server.
3. Edit `plugins/ChrizhEnchatnRestriction/config.yml` if needed.

## Permission

Players with this permission are ignored:

```text
chrizhenchantrestriction.bypass
```

By default, server operators have the bypass permission.
