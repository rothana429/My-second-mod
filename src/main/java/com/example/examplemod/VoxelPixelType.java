package com.example.examplemod;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public enum VoxelPixelType {
    TRIGGER("trigger", Blocks.OAK_PLANKS),
    PULL_LEVER("pull_lever", Blocks.LEVER),
    IGNITER("igniter", Blocks.FURNACE),
    LEVER("lever", Blocks.LEVER),
    BUTTON("button", Blocks.OAK_BUTTON),
    INVERTED_LEVER("inverted_lever", Blocks.LEVER),
    INVERTED_BUTTON("inverted_button", Blocks.STONE_BUTTON),
    MOVER("mover", Blocks.PISTON),
    PULLER("puller", Blocks.STICKY_PISTON),
    AMMO_ACCEPTOR("ammo_acceptor", Blocks.HOPPER),
    INTERACTION_LINE("interaction_line", Blocks.REDSTONE_WIRE),
    DIRECTION_CHANGER("direction_changer", Blocks.REPEATER),
    WOOD("wood", Blocks.OAK_PLANKS),
    IRON("iron", Blocks.IRON_BLOCK),
    COPPER("copper", Blocks.COPPER_BLOCK),
    GOLD("gold", Blocks.GOLD_BLOCK),
    DIAMOND("diamond", Blocks.DIAMOND_BLOCK),
    NETHERITE("netherite", Blocks.NETHERITE_BLOCK);

    private final String name;
    private final Block renderBlock;

    VoxelPixelType(String name, Block renderBlock) {
        this.name = name;
        this.renderBlock = renderBlock;
    }

    public String getName() {
        return name;
    }

    public Block getRenderBlock() {
        return renderBlock;
    }

    public boolean isTool() {
        return this != WOOD && this != IRON && this != COPPER && this != GOLD
                && this != DIAMOND && this != NETHERITE;
    }

    public static VoxelPixelType fromName(String name) {
        for (VoxelPixelType type : values()) {
            if (type.name.equals(name)) {
                return type;
            }
        }
        return null;
    }

    public static VoxelPixelType fromItem(Item item) {
        String key = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item).getPath();
        return fromName(key.replace("pixel_", "").replace("_pixel", ""));
    }

    public String getTranslationKey() {
        return "item.guncraft." + name + "_pixel";
    }
}
