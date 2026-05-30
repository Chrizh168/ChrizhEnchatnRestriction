package com.chrizh.enchantrestriction.restriction;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class InventoryRestrictor {
    private final EnchantmentRestrictor enchantmentRestrictor;

    public InventoryRestrictor(EnchantmentRestrictor enchantmentRestrictor) {
        this.enchantmentRestrictor = enchantmentRestrictor;
    }

    public boolean restrictPlayerInventory(Player player) {
        return restrictInventoryContents(player.getInventory());
    }

    private boolean restrictInventoryContents(PlayerInventory inventory) {
        boolean changed = false;
        changed |= restrictItems(inventory.getContents());
        changed |= restrictItems(inventory.getArmorContents());
        changed |= restrictItems(inventory.getExtraContents());
        return changed;
    }

    private boolean restrictItems(ItemStack[] contents) {
        boolean changed = false;
        for (ItemStack item : contents) {
            changed |= enchantmentRestrictor.restrict(item);
        }
        return changed;
    }
}
