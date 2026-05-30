package com.chrizh.enchantrestriction.listener;

import com.chrizh.enchantrestriction.service.PlayerRestrictionService;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public final class InventoryRestrictionListener implements Listener {
    private static final long NEXT_TICK = 1L;

    private final PlayerRestrictionService restrictionService;

    public InventoryRestrictionListener(PlayerRestrictionService restrictionService) {
        this.restrictionService = restrictionService;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onJoin(PlayerJoinEvent event) {
        restrictionService.schedulePlayerInventoryScan(event.getPlayer(), NEXT_TICK);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChangedWorld(PlayerChangedWorldEvent event) {
        restrictionService.schedulePlayerInventoryScan(event.getPlayer(), NEXT_TICK);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onRespawn(PlayerRespawnEvent event) {
        restrictionService.schedulePlayerInventoryScan(event.getPlayer(), NEXT_TICK);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onItemHeld(PlayerItemHeldEvent event) {
        restrictionService.schedulePlayerInventoryScan(event.getPlayer(), NEXT_TICK);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        scheduleIfPlayer(event.getWhoClicked());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        scheduleIfPlayer(event.getWhoClicked());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player) {
            restrictionService.schedulePlayerInventoryScan(player, NEXT_TICK);
        }
    }

    private void scheduleIfPlayer(HumanEntity entity) {
        if (entity instanceof Player player) {
            restrictionService.schedulePlayerInventoryScan(player, NEXT_TICK);
        }
    }
}
