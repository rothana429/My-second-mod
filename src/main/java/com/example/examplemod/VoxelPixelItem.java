package com.example.examplemod;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class VoxelPixelItem extends Item {
    private final VoxelPixelType pixelType;

    public VoxelPixelItem(Properties properties, VoxelPixelType pixelType) {
        super(properties);
        this.pixelType = pixelType;
    }

    public VoxelPixelType getPixelType() {
        return pixelType;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.literal("Voxel pixel")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Use on a Gun Crafter to place it")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
