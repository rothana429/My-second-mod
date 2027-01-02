package com.example.examplemod;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class GunCrafterMenu extends AbstractContainerMenu {
    private final GunCrafterBlockEntity blockEntity;

    protected GunCrafterMenu(MenuType<?> menuType, int windowId, Inventory inventory,
                             GunCrafterBlockEntity blockEntity) {
        super(menuType, windowId);
        this.blockEntity = blockEntity;
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 118 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 176));
        }
    }

    public GunCrafterMenu(int windowId, Inventory inventory, GunCrafterBlockEntity blockEntity) {
        this(ExampleMod.GUN_CRAFTER_MENU.get(), windowId, inventory, blockEntity);
    }

    public GunCrafterBlockEntity getBlockEntity() {
        return blockEntity;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return blockEntity != null && blockEntity.getLevel() != null
                && player.distanceToSqr(blockEntity.getBlockPos().getX() + 0.5,
                blockEntity.getBlockPos().getY() + 0.5,
                blockEntity.getBlockPos().getZ() + 0.5) <= 64.0;
    }
}
