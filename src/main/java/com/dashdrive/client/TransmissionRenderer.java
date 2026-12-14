package com.dashdrive.client;

import com.dashdrive.Gear;
import com.dashdrive.TransmissionBlock;
import com.dashdrive.TransmissionBlockEntity;
import net.createmod.catnip.animation.AnimationTickHolder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Spinning gears and shafts, the sliding selector and the gear lamps. */
public class TransmissionRenderer implements BlockEntityRenderer<TransmissionBlockEntity> {
    /** Lamp order along the box. */
    private static final Gear[] LAMPS = {Gear.REVERSE, Gear.NEUTRAL, Gear.FIRST, Gear.SECOND,
            Gear.THIRD, Gear.FOURTH, Gear.FIFTH, Gear.SIXTH};

    private final BlockEntityRendererProvider.Context context;

    public TransmissionRenderer(BlockEntityRendererProvider.Context context) {
        this.context = context;
    }

    @Override
    public void render(TransmissionBlockEntity box, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        BlockState state = box.getBlockState();
        Direction.Axis axis = state.getValue(TransmissionBlock.AXIS);
        // The model runs along z. "Low" is its z = 0 end after turning it to the block's axis.
        Direction low = axis == Direction.Axis.X ? Direction.EAST
                : axis == Direction.Axis.Y ? Direction.DOWN : Direction.NORTH;
        // Create's clock also runs inside guide scenes.
        float time = AnimationTickHolder.getRenderTime(box.getLevel());
        float speed = box.getSpeed();
        boolean lowIsInput = box.hasSource() && box.getSourceFacing() == low;
        float sign = axis == Direction.Axis.X ? -1 : 1;
        float input = sign * speed, output = sign * speed * box.ratio();

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        if (axis == Direction.Axis.X)
            pose.mulPose(Axis.YP.rotationDegrees(-90));
        else if (axis == Direction.Axis.Y)
            pose.mulPose(Axis.XP.rotationDegrees(-90));
        pose.translate(-0.5, -0.5, -0.5);

        spin(DashDriveClient.GEAR_LOW, state, pose, buffers, light, overlay, time, lowIsInput ? input : output);
        spin(DashDriveClient.GEAR_HIGH, state, pose, buffers, light, overlay, time, lowIsInput ? output : input);

        pose.pushPose();
        pose.translate(0, 0, (box.getGear() == Gear.NEUTRAL ? 0 : box.getGear().column) * 1.2 / 16);
        draw(DashDriveClient.SELECTOR, state, pose, buffers, light, overlay);
        pose.popPose();

        for (int i = 0; i < LAMPS.length; i++) {
            if (!box.isLinked() || LAMPS[i] != box.getGear())
                continue;
            pose.pushPose();
            pose.translate(0, 0, i * 1.6 / 16);
            draw(DashDriveClient.GEAR_LAMP, state, pose, buffers, LightTexture.FULL_BRIGHT, overlay);
            pose.popPose();
        }
        pose.popPose();
    }

    private void spin(ModelResourceLocation model, BlockState state, PoseStack pose, MultiBufferSource buffers,
                      int light, int overlay, float time, float speed) {
        pose.pushPose();
        pose.translate(0.5, 0.5, 0);
        pose.mulPose(Axis.ZP.rotationDegrees((time * speed * 0.3f) % 360));
        pose.translate(-0.5, -0.5, 0);
        draw(model, state, pose, buffers, light, overlay);
        pose.popPose();
    }

    private void draw(ModelResourceLocation location, BlockState state, PoseStack pose, MultiBufferSource buffers,
                      int light, int overlay) {
        BakedModel model = Minecraft.getInstance().getModelManager().getModel(location);
        context.getBlockRenderDispatcher().getModelRenderer().renderModel(pose.last(),
                buffers.getBuffer(RenderType.cutout()), state, model, 1, 1, 1, light, overlay,
                ModelData.EMPTY, RenderType.cutout());
    }
}
