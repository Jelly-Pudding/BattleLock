# BattleLock Plugin
**BattleLock** is a Minecraft Paper 26.4.1 plugin that prevents command use and deters combat logging during PvP. Although it was custom built for [minecraftoffline.net](https://www.minecraftoffline.net), any server can use it.

The plugin works by "tagging" players engaged in pvp combat. Tagged players cannot use a configurable list of commands. And if a tagged player logs out during combat, an NPC is created in their place that can be killed by other players. If the NPC is killed, it drops all of the combat logger's items as a means of punishment.

## Features
- Deters combat logging by creating killable NPCs when players log out during PvP.
- Automatically tags players when they engage in PvP combat.
- Blocks command usage during combat (except for configurable whitelist).
- Combat tags automatically expire after a configurable duration.
- NPCs hold the player's inventory and drop items if killed.
- Clear player messaging with combat timers.
- Works with melee and projectiles as well as end crystals and TNT lit by a player.
- Combat loggers will lose their items no matter when they return (including after server restarts).

## Installation
1. Download the latest release [here](https://github.com/Jelly-Pudding/battlelock/releases/latest).
2. Place the `.jar` file in your Minecraft server's `plugins` folder.
3. Restart your server.

## Configuration
In `config.yml`, you can configure:
```yaml
# Combat tag duration in seconds
# How long players remain in combat after receiving/dealing damage
combat-tag-duration: 15

# Combat log NPC despawn time in seconds
# How long a combat log NPC remains before disappearing
combat-log-despawn-time: 30

# List of commands allowed during combat
# Players can use these commands even while in combat
allowed-commands:
  - "tell"
  - "msg"
  - "r"
  - "w"
  - "me"
  - "chat"
  - "c"

# Whether fights involving a player in creative mode are ignored
exempt-creative: true
```

## Permissions
- `battlelock.bypass`: Fights involving this player are ignored. Neither side is tagged (default: false).

## How It Works
1. When a player engages in PvP combat (attacking or being attacked by another player), both players are "tagged".
2. Tagged players cannot use most commands (except those in the allowed list).
3. If a tagged player logs out, a villager NPC is spawned in their place with:
   - The player's name
   - The player's health (capped at 20)
   - The player's inventory (stored internally)
4. Other players can kill this NPC, causing it to drop the combat logger's items.
5. If the NPC survives until the player returns, they get their inventory back.
6. If the NPC is killed, the player will lose all their items when they return.

## Some Notes
- Only player-vs-player combat triggers tagging (mobs attacking players doesn't count).
- Beds and respawn anchors do not tag. The game does not record who set them off.
- A fight is ignored when either player has `battlelock.bypass` or is in creative mode with `exempt-creative` on.
- If a player dies during combat, they are automatically untagged.
- The NPC will automatically despawn after the configured time if no one kills it.
- Combat loggers are notified what happened to their NPC when they return.
- Punishment records never expire and that includes if a player waits months to return or the server restarts multiple times.

## For Plugin Developers
BattleLock marks combat log NPCs using `PersistentDataContainer` for easy detection by other plugins:

- **Namespace:** `battlelock`
- **Key:** `combat_log_player_id`
- **Type:** `PersistentDataType.STRING` (contains the player's UUID as a string)

### Example Usage
```java
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.persistence.PersistentDataType;

// Check if an entity is a BattleLock combat log NPC
NamespacedKey battleLockKey = new NamespacedKey("battlelock", "combat_log_player_id");
if (entity.getPersistentDataContainer().has(battleLockKey, PersistentDataType.STRING)) {
    // This is a BattleLock combat log NPC
    String playerUUID = entity.getPersistentDataContainer().get(battleLockKey, PersistentDataType.STRING);
    // Use the UUID as needed
}
```

## Support Me
[![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/K3K715TC1R)