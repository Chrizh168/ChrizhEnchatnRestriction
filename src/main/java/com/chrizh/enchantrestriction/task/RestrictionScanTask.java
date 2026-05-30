package com.chrizh.enchantrestriction.task;

import com.chrizh.enchantrestriction.service.PlayerRestrictionService;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class RestrictionScanTask implements Runnable {
    private final PlayerRestrictionService restrictionService;

    public RestrictionScanTask(PlayerRestrictionService restrictionService) {
        this.restrictionService = restrictionService;
    }

    public BukkitTask start(Plugin plugin, long intervalTicks) {
        return Bukkit.getScheduler().runTaskTimer(plugin, this, intervalTicks, intervalTicks);
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            restrictionService.restrictPlayerInventory(player);
        }
    }
}
