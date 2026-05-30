package com.chrizh.enchantrestriction.restriction;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

public final class EnchantmentRestrictor {
    private final boolean checkStoredEnchants;

    public EnchantmentRestrictor(boolean checkStoredEnchants) {
        this.checkStoredEnchants = checkStoredEnchants;
    }

    public boolean restrict(ItemStack item) {
        if (item == null || item.isEmpty() || !item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }

        boolean changed = clampDirectEnchantments(meta);
        if (checkStoredEnchants && meta instanceof EnchantmentStorageMeta storageMeta) {
            changed |= clampStoredEnchantments(storageMeta);
        }

        if (changed) {
            item.setItemMeta(meta);
        }
        return changed;
    }

    private boolean clampDirectEnchantments(ItemMeta meta) {
        boolean changed = false;
        for (Map.Entry<Enchantment, Integer> entry : copyEnchantments(meta.getEnchants())) {
            changed |= clampDirectEnchantment(meta, entry.getKey(), entry.getValue());
        }
        return changed;
    }

    private boolean clampStoredEnchantments(EnchantmentStorageMeta meta) {
        boolean changed = false;
        for (Map.Entry<Enchantment, Integer> entry : copyEnchantments(meta.getStoredEnchants())) {
            changed |= clampStoredEnchantment(meta, entry.getKey(), entry.getValue());
        }
        return changed;
    }

    private boolean clampDirectEnchantment(ItemMeta meta, Enchantment enchantment, int currentLevel) {
        int maxLevel = enchantment.getMaxLevel();
        if (currentLevel <= maxLevel) {
            return false;
        }

        meta.removeEnchant(enchantment);
        meta.addEnchant(enchantment, maxLevel, true);
        return true;
    }

    private boolean clampStoredEnchantment(EnchantmentStorageMeta meta, Enchantment enchantment, int currentLevel) {
        int maxLevel = enchantment.getMaxLevel();
        if (currentLevel <= maxLevel) {
            return false;
        }

        meta.removeStoredEnchant(enchantment);
        meta.addStoredEnchant(enchantment, maxLevel, true);
        return true;
    }

    private List<Map.Entry<Enchantment, Integer>> copyEnchantments(Map<Enchantment, Integer> enchantments) {
        return new ArrayList<>(enchantments.entrySet());
    }
}
