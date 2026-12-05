package vn.truyendangian.quynhaptrang.client;

import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.resources.Identifier;

/** Always render the supernatural cat with vanilla all-black fur. */
public final class LinhMieuRenderer extends CatRenderer {
    private static final Identifier BLACK_CAT = Identifier.fromNamespaceAndPath(
            "minecraft", "textures/entity/cat/all_black.png");

    public LinhMieuRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public Identifier getTextureLocation(CatRenderState state) {
        return BLACK_CAT;
    }
}
