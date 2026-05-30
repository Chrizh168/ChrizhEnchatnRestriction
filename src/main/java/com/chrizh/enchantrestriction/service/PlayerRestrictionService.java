package com.chrizh.enchantrestriction.service;

import com.chrizh.enchantrestriction.config.PluginSettings;
import com.chrizh.enchantrestriction.restriction.InventoryRestrictor;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class PlayerRestrictionService {
    private static final long NOTIFICATION_COOLDOWN_MILLIS = 3000L;

    private final Plugin plugin;
    private final PluginSettings settings;
    private final InventoryRestrictor inventoryRestrictor;
    private final Map<UUID, Long> lastNotificationMillis = new ConcurrentHashMap<>();
    private final Map<UUID, BukkitTask> pendingInventoryScans = new ConcurrentHashMap<>();

    public PlayerRestrictionService(Plugin plugin, PluginSettings settings, InventoryRestrictor inventoryRestrictor) {
        this.plugin = plugin;
        this.settings = settings;
        this.inventoryRestrictor = inventoryRestrictor;
    }

    public void schedulePlayerInventoryScan(Player player, long delayTicks) {
        UUID playerId = player.getUniqueId();
        if (pendingInventoryScans.containsKey(playerId)) {
            return;
        }

        BukkitTask task = plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            pendingInventoryScans.remove(playerId);
            restrictPlayerInventory(player);
        }, delayTicks);
        pendingInventoryScans.put(playerId, task);
    }

    public void restrictPlayerInventory(Player player) {
        if (!player.isOnline() || hasBypass(player)) {
            return;
        }

        if (inventoryRestrictor.restrictPlayerInventory(player)) {
            player.updateInventory();
            notifyIfNeeded(player);
        }
    }

    public void clear() {
        for (BukkitTask task : pendingInventoryScans.values()) {
            task.cancel();
        }
        pendingInventoryScans.clear();
        lastNotificationMillis.clear();
    }

    private boolean hasBypass(Player player) {
        return settings.hasBypassPermissionEnabled() && player.hasPermission(settings.bypassPermission());
    }

    private void notifyIfNeeded(Player player) {
        if (!settings.notifyPlayer()) {
            return;
        }

        long now = System.currentTimeMillis();
        long previous = lastNotificationMillis.getOrDefault(player.getUniqueId(), 0L);
        if (now - previous < NOTIFICATION_COOLDOWN_MILLIS) {
            return;
        }

        lastNotificationMillis.put(player.getUniqueId(), now);
        player.showTitle(Title.title(
                settings.notificationTitle(),
                settings.notificationSubtitle(),
                settings.notificationTimes()
        ));
        player.playSound(settings.notificationSound());
    }
}
