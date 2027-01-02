package com.example.examplemod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class BulletCrafterScreen extends AbstractContainerScreen<BulletCrafterMenu> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("minecraft", "textures/gui/container/anvil.png");

    public BulletCrafterScreen(BulletCrafterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 204;
    }

    @Override
    protected void init() {
        super.init();
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        addRenderableWidget(Button.builder(Component.literal("- Length"), button ->
                        GunCraftPacketHandler.configureBullet(menu.getBlockEntity().getBlockPos(), -5))
                .bounds(x + 8, y + 28, 72, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+ Length"), button ->
                        GunCraftPacketHandler.configureBullet(menu.getBlockEntity().getBlockPos(), 5))
                .bounds(x + 96, y + 28, 72, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cycle tip"), button ->
                        GunCraftPacketHandler.cycleBulletTip(menu.getBlockEntity().getBlockPos()))
                .bounds(x + 48, y + 58, 80, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Craft"), button ->
                        GunCraftPacketHandler.craftBullet(menu.getBlockEntity().getBlockPos()))
                .bounds(x + 48, y + 82, 80, 20).build());
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        graphics.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);
        graphics.fill(x + 8, y + 106, x + 168, y + 112, 0xCC141A1E);
        graphics.fill(x + 12, y + 108, x + 164, y + 110, 0xFF00D7FF);
        graphics.drawString(font, "BULLET PIXEL WORKSPACE", x + 36, y + 96, 0xFFFFFF);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
