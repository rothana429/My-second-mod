package com.example.examplemod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class BatteryItem extends Item {
    public static final int CAPACITY = 10000;

    public BatteryItem(Properties properties) {
        super(properties);
    }

    public static int getCharge(ItemStack stack) {
        return stack.getOrCreateTag().getInt("Charge");
    }

    public static void setCharge(ItemStack stack, int charge) {
        stack.getOrCreateTag().putInt("Charge", Math.max(0, Math.min(CAPACITY, charge)));
    }

    public static boolean isCharged(ItemStack stack) {
        return getCharge(stack) > 0;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0f * getCharge(stack) / CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x55FFFF;
    }
}
