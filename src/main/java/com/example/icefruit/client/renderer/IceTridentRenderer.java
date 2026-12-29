package com.example.icefruit.client.renderer;

import com.example.icefruit.entity.IceTridentProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class IceTridentRenderer extends BlockModelRenderer<IceTridentProjectile> {
    public IceTridentRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override
    public void render(IceTridentProjectile e, float yaw, float partial, PoseStack pose,
                       MultiBufferSource buf, int light) {
        BlockState core = Blocks.BLUE_ICE.defaultBlockState();
        BlockState shell = Blocks.PACKED_ICE.defaultBlockState();
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        pose.mulPose(Axis.YP.rotationDegrees(e.getYRot()));
        pose.mulPose(Axis.XP.rotationDegrees(-e.getXRot()));
        pose.scale(1.6F, 1.6F, 1.6F);
        box(pose, buf, shell, 0, 0, -0.5F, 0.14F, 0.14F, 2.0F);      // shaft
        box(pose, buf, core, 0, 0, 0.55F, 0.9F, 0.14F, 0.16F);       // crossbar
        box(pose, buf, core, 0, 0, 1.1F, 0.14F, 0.14F, 1.0F);        // centre prong
        box(pose, buf, core, -0.38F, 0, 0.95F, 0.13F, 0.13F, 0.7F);  // side prongs
        box(pose, buf, core, 0.38F, 0, 0.95F, 0.13F, 0.13F, 0.7F);
        pose.popPose();
        super.render(e, yaw, partial, pose, buf, light);
    }
}
