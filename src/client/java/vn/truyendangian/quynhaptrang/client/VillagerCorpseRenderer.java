package vn.truyendangian.quynhaptrang.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;

/** Rotates the real villager model onto the ground: a visible body, not a particle. */
public final class VillagerCorpseRenderer extends VillagerRenderer {
    public VillagerCorpseRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void setupRotations(VillagerRenderState state, PoseStack poses,
                                  float bodyRotation, float baseHeight) {
        super.setupRotations(state, poses, bodyRotation, baseHeight);
        poses.mulPose(Axis.XP.rotationDegrees(90.0F));
    }
}
