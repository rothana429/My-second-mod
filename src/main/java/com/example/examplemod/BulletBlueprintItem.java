package com.example.examplemod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BulletBlueprintItem extends Item {
    public enum Tip {
        STANDARD, ARMOR_PIERCING, SHOTGUN
    }

    public BulletBlueprintItem(Properties properties) {
        super(properties);
    }

    public static int getLength(ItemStack stack) {
        return Math.max(1, Math.min(20, stack.getOrCreateTag().getInt("Length")));
    }

    public static void setLength(ItemStack stack, int length) {
        stack.getOrCreateTag().putInt("Length", Math.max(1, Math.min(20, length)));
    }

    public static Tip getTip(ItemStack stack) {
        return Tip.values()[Math.max(0, Math.min(Tip.values().length - 1,
                stack.getOrCreateTag().getInt("Tip")))]; 
    }

    public static void setTip(ItemStack stack, Tip tip) {
        stack.getOrCreateTag().putInt("Tip", tip.ordinal());
    }

    public static int getCapacity(ItemStack stack) {
        int length = getLength(stack);
        if (length <= 5) {
            return 100;
        }
        if (length <= 10) {
            return 60;
        }
        return 35;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.literal("Length: " + getLength(stack) + " px"));
        tooltip.add(Component.literal("Tip: " + getTip(stack).name().toLowerCase()));
        tooltip.add(Component.literal("Magazine capacity: " + getCapacity(stack)));
    }
}
