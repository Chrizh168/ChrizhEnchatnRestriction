package com.chrizh.enchantrestriction.config;

import com.chrizh.enchantrestriction.util.MessageFormatter;
import java.time.Duration;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.configuration.file.FileConfiguration;

public record PluginSettings(
        String bypassPermission,
        long scanIntervalTicks,
        boolean notifyPlayer,
        boolean checkStoredEnchants,
        Component notificationTitle,
        Component notificationSubtitle,
        Title.Times notificationTimes,
        Sound notificationSound
) {
    private static final String DEFAULT_BYPASS_PERMISSION = "chrizhenchantrestriction.bypass";
    private static final long TICKS_PER_SECOND = 20L;

    public static PluginSettings fromConfig(FileConfiguration config) {
        String bypassPermission = config.getString("bypass-permission", DEFAULT_BYPASS_PERMISSION);
        long scanIntervalSeconds = Math.max(0L, config.getLong("scan-interval-seconds", 0L));
        boolean notifyPlayer = config.getBoolean("notify-player", true);
        boolean checkStoredEnchants = config.getBoolean("check-stored-enchants", true);
        Component notificationTitle = MessageFormatter.parse(config.getString(
                "notification.title",
                "<red><bold>Enchant Restricted"
        ));
        Component notificationSubtitle = MessageFormatter.parse(config.getString(
                "notification.subtitle",
                "<gray>Your item was restored to <white>vanilla limits<gray>."
        ));
        Title.Times notificationTimes = Title.Times.times(
                ticksToDuration(config.getLong("notification.fade-in-ticks", 10L)),
                ticksToDuration(config.getLong("notification.stay-ticks", 50L)),
                ticksToDuration(config.getLong("notification.fade-out-ticks", 15L))
        );
        Sound notificationSound = Sound.sound(
                Key.key(config.getString("notification.sound", "minecraft:block.anvil.use")),
                Sound.Source.PLAYER,
                (float) config.getDouble("notification.sound-volume", 0.7D),
                (float) config.getDouble("notification.sound-pitch", 1.25D)
        );

        return new PluginSettings(
                bypassPermission,
                scanIntervalSeconds * TICKS_PER_SECOND,
                notifyPlayer,
                checkStoredEnchants,
                notificationTitle,
                notificationSubtitle,
                notificationTimes,
                notificationSound
        );
    }

    public boolean hasBypassPermissionEnabled() {
        return bypassPermission != null && !bypassPermission.isBlank();
    }

    public boolean hasRepeatingScanEnabled() {
        return scanIntervalTicks > 0L;
    }

    private static Duration ticksToDuration(long ticks) {
        return Duration.ofMillis(Math.max(0L, ticks) * 50L);
    }
}
