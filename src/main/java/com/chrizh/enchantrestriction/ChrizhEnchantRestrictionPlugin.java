package com.chrizh.enchantrestriction;

import com.chrizh.enchantrestriction.config.PluginSettings;
import com.chrizh.enchantrestriction.listener.InventoryRestrictionListener;
import com.chrizh.enchantrestriction.restriction.EnchantmentRestrictor;
import com.chrizh.enchantrestriction.restriction.InventoryRestrictor;
import com.chrizh.enchantrestriction.service.PlayerRestrictionService;
import com.chrizh.enchantrestriction.task.RestrictionScanTask;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class ChrizhEnchantRestrictionPlugin extends JavaPlugin {
    private PlayerRestrictionService restrictionService;
    private BukkitTask scanTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        PluginSettings settings = PluginSettings.fromConfig(getConfig());
        EnchantmentRestrictor enchantmentRestrictor = new EnchantmentRestrictor(settings.checkStoredEnchants());
        InventoryRestrictor inventoryRestrictor = new InventoryRestrictor(enchantmentRestrictor);

        restrictionService = new PlayerRestrictionService(this, settings, inventoryRestrictor);

        Bukkit.getPluginManager().registerEvents(new InventoryRestrictionListener(restrictionService), this);
        if (settings.hasRepeatingScanEnabled()) {
            scanTask = new RestrictionScanTask(restrictionService).start(this, settings.scanIntervalTicks());
        }

        getLogger().info("Running in player-inventory-only mode. Chest and container inventories are not scanned.");

        for (Player player : Bukkit.getOnlinePlayers()) {
            restrictionService.schedulePlayerInventoryScan(player, 1L);
        }
    }

    @Override
    public void onDisable() {
        if (scanTask != null) {
            scanTask.cancel();
            scanTask = null;
        }

        if (restrictionService != null) {
            restrictionService.clear();
            restrictionService = null;
        }
    }
}
