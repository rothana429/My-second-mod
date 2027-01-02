package com.example.examplemod;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class GunCrafterRenderer implements BlockEntityRenderer<GunCrafterBlockEntity> {
    public GunCrafterRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(GunCrafterBlockEntity crafter, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (crafter.getPixels().isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        double tick = crafter.getLevel() == null ? 0.0 :
                crafter.getLevel().getGameTime() + partialTick;
        double pulse = (Math.sin(tick * 0.12) + 1.0) * 0.025;
        float spin = (float) ((tick * 0.012) % (Math.PI * 2));

        pose.pushPose();
        pose.translate(0.5, 1.02 + pulse, 0.5);
        pose.mulPose(com.mojang.math.Axis.YP.rotation(spin * 0.08f));
        float scale = 0.018f;
        pose.scale(scale, scale, scale);
        for (var entry : crafter.getPixels().entrySet()) {
            BlockPos pos = entry.getKey();
            pose.pushPose();
            pose.translate(pos.getX() - GunCrafterBlockEntity.GRID_SIZE / 2.0,
                    pos.getY(), pos.getZ() - GunCrafterBlockEntity.GRID_SIZE / 2.0);
            BlockState state = entry.getValue().getRenderBlock().defaultBlockState();
            minecraft.getBlockRenderer().renderSingleBlock(
                    state, pose, buffer, packedLight, packedOverlay);
            pose.popPose();
        }
        pose.popPose();
    }
}
