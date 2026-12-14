package com.dashdrive.client;

import com.dashdrive.GearboxBlock;
import com.dashdrive.GearboxBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Draws the moving gear stick. */
public class GearboxRenderer implements BlockEntityRenderer<GearboxBlockEntity> {
    private final BlockEntityRendererProvider.Context context;

    public GearboxRenderer(BlockEntityRendererProvider.Context context) {
        this.context = context;
    }

    @Override
    public AABB getRenderBoundingBox(GearboxBlockEntity box) {
        return new AABB(box.getBlockPos()).inflate(48);
    }

    @Override
    public void render(GearboxBlockEntity box, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        if (box.getLevel() == net.minecraft.client.Minecraft.getInstance().level)
            LinkOverlay.render(box, pose, buffers, context.getFont());
        BlockState state = box.getBlockState();
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-GearboxBlock.yRotation(state)));
        pose.mulPose(Axis.XP.rotationDegrees(-GearboxBlock.xRotation(state)));
        pose.translate(-0.5, -0.5, -0.5);

        // Tilt about the ball joint. The driver's left is +x in the model, forward is +z.
        pose.translate(0.5, 7.0 / 16, 0.5);
        pose.mulPose(Axis.ZP.rotationDegrees(box.getColumn(partialTick) * 16));
        pose.mulPose(Axis.XP.rotationDegrees(box.getRow(partialTick) * 22));
        pose.translate(-0.5, -7.0 / 16, -0.5);

        BakedModel model = Minecraft.getInstance().getModelManager().getModel(DashDriveClient.GEAR_STICK_MODEL);
        context.getBlockRenderDispatcher().getModelRenderer().renderModel(pose.last(),
                buffers.getBuffer(RenderType.cutout()), state, model, 1, 1, 1, light, overlay,
                ModelData.EMPTY, RenderType.cutout());
        pose.popPose();
    }
}
