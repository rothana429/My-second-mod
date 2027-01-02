package com.example.examplemod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MagazineItem extends Item {
    private final int capacity;

    public MagazineItem(Properties properties, int capacity) {
        super(properties);
        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getRounds(ItemStack stack) {
        return stack.getOrCreateTag().getInt("Rounds");
    }

    public boolean consumeRound(ItemStack stack) {
        int rounds = getRounds(stack);
        if (rounds <= 0) {
            return false;
        }
        stack.getOrCreateTag().putInt("Rounds", rounds - 1);
        return true;
    }

    public void refill(ItemStack stack) {
        stack.getOrCreateTag().putInt("Rounds", capacity);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack magazine = player.getItemInHand(hand);
        if (getRounds(magazine) >= capacity) {
            return InteractionResultHolder.pass(magazine);
        }
        ItemStack bulletStack = player.getOffhandItem();
        if (!bulletStack.is(ExampleMod.BULLET.get()) && !bulletStack.is(ExampleMod.ARMOR_PIERCING_ROUND.get())
                && !bulletStack.is(ExampleMod.SHOTGUN_ROUND.get())) {
            return InteractionResultHolder.pass(magazine);
        }
        int needed = capacity - getRounds(magazine);
        int loaded = Math.min(needed, bulletStack.getCount());
        bulletStack.shrink(loaded);
        magazine.getOrCreateTag().putInt("Rounds", getRounds(magazine) + loaded);
        return InteractionResultHolder.consume(magazine);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.literal(getRounds(stack) + " / " + capacity + " rounds"));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0f * getRounds(stack) / capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFFAA00;
    }
}
