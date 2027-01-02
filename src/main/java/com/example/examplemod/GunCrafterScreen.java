package com.example.examplemod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class GunCrafterScreen extends AbstractContainerScreen<GunCrafterMenu> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("minecraft", "textures/gui/container/dispenser.png");
    private int selectedTool;

    public GunCrafterScreen(GunCrafterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 204;
    }

    @Override
    protected void init() {
        super.init();
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        addRenderableWidget(Button.builder(Component.literal("<"), button -> cycleTool(-1))
                .bounds(x + 8, y + 93, 18, 18).build());
        addRenderableWidget(Button.builder(Component.literal(">"), button -> cycleTool(1))
                .bounds(x + 150, y + 93, 18, 18).build());
    }

    private void cycleTool(int delta) {
        VoxelPixelType[] types = VoxelPixelType.values();
        selectedTool = (selectedTool + delta + types.length) % types.length;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        graphics.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

        int gridX = x + 42;
        int gridY = y + 18;
        double animation = (System.currentTimeMillis() % 2000) / 2000.0;
        for (int z = 0; z < 12; z++) {
            for (int xIndex = 0; xIndex < 12; xIndex++) {
                int px = gridX + xIndex * 7 + z * 3;
                int py = gridY + z * 4;
                int color = ((xIndex + z) % 3 == 0) ? 0xFF596873 : 0xFF29333A;
                graphics.fill(px, py, px + 7, py + 7, color);
                graphics.fill(px + 1, py, px + 7, py + 1, 0xFFBBC7CD);
                graphics.fill(px + 7, py + 1, px + 8, py + 7, 0xFF161D21);
            }
        }
        if (menu.getBlockEntity() != null) {
            for (BlockPos pos : menu.getBlockEntity().getPixels().keySet()) {
                int px = gridX + pos.getX() * 3 + pos.getZ() * 3;
                int py = gridY + pos.getZ() * 2 + pos.getY() * 2;
                int color = 0xFF9FB4C2;
                graphics.fill(px, py, px + 3, py + 3, color);
                graphics.fill(px + 1, py, px + 3, py + 1, 0xFFE1F5FF);
                graphics.fill(px + 3, py + 1, px + 4, py + 4, 0xFF3F5966);
            }
        }
        int glow = (int) ((Math.sin(animation * Math.PI * 2) + 1.0) * 31);
        graphics.fill(gridX - 2, gridY - 2, gridX + 82, gridY - 1, 0xFF00D7FF);
        graphics.drawString(font, "3D PIXEL WORKSPACE", x + 40, y + 7, 0xFFFFFF);
        graphics.drawString(font, "L: place | R: configure | Shift+L: remove",
                x + 22, y + 112, 0xBFCAD1);
        graphics.drawString(font, VoxelPixelType.values()[selectedTool].getName().replace('_', ' ').toUpperCase(),
                x + 31, y + 99, 0xFF + (glow << 8) + (glow << 16));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 6, 0x404040, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        int gridX = x + 42;
        int gridY = y + 18;
        if (button == 1 && mouseX >= gridX && mouseX < gridX + 82
                && mouseY >= gridY && mouseY < gridY + 50
                && menu.getBlockEntity() != null) {
            int localX = Math.min(23, Math.max(0, (int) ((mouseX - gridX) / 3)));
            int localZ = Math.min(23, Math.max(0, (int) ((mouseY - gridY) / 2)));
            GunCraftPacketHandler.configureVoxelPixel(menu.getBlockEntity().getBlockPos(),
                    new BlockPos(localX, 12, localZ));
            return true;
        }
        if (button == 0 && mouseX >= gridX && mouseX < gridX + 82
                && mouseY >= gridY && mouseY < gridY + 50
                && menu.getBlockEntity() != null) {
            int localX = Math.min(23, Math.max(0, (int) ((mouseX - gridX) / 3)));
            int localZ = Math.min(23, Math.max(0, (int) ((mouseY - gridY) / 2)));
            if (hasShiftDown()) {
                GunCraftPacketHandler.removeVoxelPixel(menu.getBlockEntity().getBlockPos(),
                        new BlockPos(localX, 12, localZ));
                return true;
            }
            GunCraftPacketHandler.placeVoxelPixel(new GunCraftPacketHandler.PlaceVoxelPixelPacket(
                    menu.getBlockEntity().getBlockPos(),
                    new BlockPos(localX, 12, localZ),
                    VoxelPixelType.values()[selectedTool]));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
