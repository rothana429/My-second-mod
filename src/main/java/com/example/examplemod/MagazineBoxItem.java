package com.example.examplemod;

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

public class MagazineBoxItem extends Item {
    private final int capacity;

    public MagazineBoxItem(Properties properties, int capacity) {
        super(properties);
        this.capacity = capacity;
    }

    public int getMagazineCount(ItemStack stack) {
        return stack.getOrCreateTag().getInt("Magazines");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack box = player.getItemInHand(hand);
        ItemStack offhand = player.getOffhandItem();
        if (getMagazineCount(box) >= capacity
                || !(offhand.getItem() instanceof MagazineItem)) {
            return InteractionResultHolder.pass(box);
        }
        offhand.shrink(1);
        box.getOrCreateTag().putInt("Magazines", getMagazineCount(box) + 1);
        return InteractionResultHolder.consume(box);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.literal(getMagazineCount(stack) + " / " + capacity + " magazines"));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0f * getMagazineCount(stack) / capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x00AAFF;
    }
}
