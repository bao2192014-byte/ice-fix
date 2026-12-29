package com.example.icefruit.client.renderer;

import com.example.icefruit.entity.IceSpikeProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.level.block.Blocks;

public class SpikeWaveRenderer extends BlockModelRenderer<IceSpikeProjectile> {
    public SpikeWaveRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override
    public void render(IceSpikeProjectile e, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) {
        // The leading crest; the trail itself is made of spike blocks.
        var ice = Blocks.PACKED_ICE.defaultBlockState();
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(e.getYRot()));
        for (int i = -1; i <= 1; i++) { // three crests side by side
            float x = i * 1.2F;
            float h = i == 0 ? 1.4F : 1.0F;
            box(pose, buf, ice, x, 0.5F * h, 0, 1.0F * h, 1.0F * h, 1.0F);
            box(pose, buf, ice, x, 1.4F * h, 0, 0.6F * h, 0.9F * h, 0.6F);
            box(pose, buf, ice, x, 2.2F * h, 0, 0.25F * h, 0.8F * h, 0.25F);
        }
        pose.popPose();
        super.render(e, yaw, partial, pose, buf, light);
    }
}
