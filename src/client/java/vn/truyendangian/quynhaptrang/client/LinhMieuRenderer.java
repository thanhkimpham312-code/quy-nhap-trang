package vn.truyendangian.quynhaptrang.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.resources.Identifier;
import vn.truyendangian.quynhaptrang.LinhMieuEntity;
import net.minecraft.world.entity.animal.feline.Cat;

/** Always render the supernatural cat with vanilla all-black fur. */
public final class LinhMieuRenderer extends CatRenderer {
    private static final Identifier BLACK_CAT = Identifier.fromNamespaceAndPath(
            "minecraft", "textures/entity/cat/all_black.png");

    public LinhMieuRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public CatRenderState createRenderState() { return new SpiritCatState(); }

    @Override
    public void extractRenderState(Cat cat, CatRenderState state, float partialTick) {
        super.extractRenderState(cat, state, partialTick);
        if (state instanceof SpiritCatState spirit && cat instanceof LinhMieuEntity linh) {
            spirit.releaseProgress = linh.getReleaseProgress();
        }
    }

    @Override
    protected void scale(CatRenderState state, PoseStack stack) {
        super.scale(state, stack);
        if (state instanceof SpiritCatState spirit && spirit.releaseProgress > 0) {
            float s = Math.max(.02f, 1.0f - spirit.releaseProgress / 55.0f);
            stack.scale(s, s, s);
        }
    }

    @Override
    public Identifier getTextureLocation(CatRenderState state) { return BLACK_CAT; }

    public static final class SpiritCatState extends CatRenderState {
        public int releaseProgress;
    }
}
