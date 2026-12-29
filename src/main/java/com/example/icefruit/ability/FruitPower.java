package com.example.icefruit.ability;

import com.example.icefruit.capability.IceData;
import com.example.icefruit.registry.ModRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** The only place that gives or takes the fruit power and its bound trident. */
public class FruitPower {
    public static void grant(ServerPlayer player, IceData d) {
        d.hasIceFruit = true;
        d.energy = d.maxEnergy();
        giveTrident(player);
        IceData.sync(player);
    }

    public static void remove(ServerPlayer player, IceData d) {
        d.clearPower();
        removeTridents(player, 0);
        IceData.sync(player);
    }

    /** Makes sure the player carries exactly one Ice Trident. */
    public static void giveTrident(ServerPlayer player) {
        if (removeTridents(player, 1) > 0) return;
        if (!player.getInventory().add(new ItemStack(ModRegistry.ICE_TRIDENT.get()))) {
            player.sendSystemMessage(Component.translatable("message.icefruit.inventory_full"));
        }
    }

    /** Deletes all tridents except the first {@code keep}. Returns how many were kept. */
    private static int removeTridents(ServerPlayer player, int keep) {
        int kept = 0;
        ItemStack carried = player.containerMenu.getCarried();
        if (carried.is(ModRegistry.ICE_TRIDENT.get())) {
            if (kept < keep) kept++;
            else player.containerMenu.setCarried(ItemStack.EMPTY);
        }
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (!inv.getItem(i).is(ModRegistry.ICE_TRIDENT.get())) continue;
            if (kept < keep) kept++;
            else inv.setItem(i, ItemStack.EMPTY);
        }
        return kept;
    }
}
