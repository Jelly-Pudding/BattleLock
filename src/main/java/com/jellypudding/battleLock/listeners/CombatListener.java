package com.jellypudding.battleLock.listeners;

import com.jellypudding.battleLock.BattleLock;
import com.jellypudding.battleLock.managers.CombatManager;
import com.jellypudding.battleLock.managers.CombatLogManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.world.EntitiesLoadEvent;

public class CombatListener implements Listener {

    private final BattleLock plugin;
    private final CombatManager combatManager;

    public CombatListener(BattleLock plugin, CombatManager combatManager) {
        this.plugin = plugin;
        this.combatManager = combatManager;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        // Also the player behind an arrow or a crystal or lit TNT.
        Player attacker = event.getDamageSource().getCausingEntity() instanceof Player player ? player : null;

        if (!(event.getEntity() instanceof Player victim)) {
            // Check if the damaged entity is a combat log NPC.
            CombatLogManager combatLogManager = plugin.getCombatLogManager();
            if (combatLogManager.isCombatLogNPC(event.getEntity().getEntityId())) {
                // If it's a killing blow handle NPC death.
                if (event.getFinalDamage() >= ((org.bukkit.entity.LivingEntity) event.getEntity()).getHealth()) {
                    String killerName = attacker != null ? attacker.getName() : null;
                    combatLogManager.handleNPCDeath(event.getEntity().getEntityId(), killerName);
                }
            }
            return;
        }

        // If it's PvP combat tag both players
        if (attacker != null && !attacker.equals(victim)
                && !combatManager.isExempt(attacker) && !combatManager.isExempt(victim)) {
            combatManager.tagPlayer(victim);
            combatManager.tagPlayer(attacker);
        }
    }

    @EventHandler
    public void onEntitiesLoad(EntitiesLoadEvent event) {
        CombatLogManager combatLogManager = plugin.getCombatLogManager();
        for (Entity entity : event.getEntities()) {
            if (combatLogManager.isLeftover(entity)) {
                entity.remove();
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDeath(EntityDeathEvent event) {
        // If a player dies remove their combat tag
        if (event.getEntity() instanceof Player player) {
            combatManager.untagPlayer(player);
        }

        // Check if a combat log NPC was killed.
        CombatLogManager combatLogManager = plugin.getCombatLogManager();
        if (combatLogManager.isCombatLogNPC(event.getEntity().getEntityId())) {
            // Try to get the killer from the last damage cause
            String killerName = null;
            Player killer = event.getEntity().getKiller();
            if (killer != null) {
                killerName = killer.getName();
            }
            combatLogManager.handleNPCDeath(event.getEntity().getEntityId(), killerName);
        }
    }
}
