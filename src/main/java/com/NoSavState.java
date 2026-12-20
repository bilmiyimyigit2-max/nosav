package com.nosavmodu;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.collection.DefaultedList;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class NoSavState {
    // Players who switched the effect on. Lives on the server side (the integrated
    // server in singleplayer/LAN, the dedicated server otherwise). Everyone starts OFF.
    private static final Set<UUID> ENABLED = ConcurrentHashMap.newKeySet();

    private NoSavState() {}

    public static boolean toggle(UUID uuid) {
        if (ENABLED.remove(uuid)) {
            return false;
        }
        ENABLED.add(uuid);
        return true;
    }

    public static void clear(UUID uuid) {
        ENABLED.remove(uuid);
    }

    // Highest Knockback level found on any item in the player's inventory (main
    // inventory, hotbar, offhand). 0 when the player has the effect off, is not a
    // server player, or carries no item with Knockback.
    public static int inventoryKnockbackLevel(LivingEntity entity) {
        if (!(entity instanceof ServerPlayerEntity)) {
            return 0;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) entity;
        if (!ENABLED.contains(player.getUuid())) {
            return 0;
        }
        return Math.max(maxLevel(player.getInventory().main), maxLevel(player.getInventory().offHand));
    }

    private static int maxLevel(DefaultedList<ItemStack> stacks) {
        int best = 0;
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                continue;
            }
            best = Math.max(best, EnchantmentHelper.getLevel(Enchantments.KNOCKBACK, stack));
        }
        return best;
    }
}
