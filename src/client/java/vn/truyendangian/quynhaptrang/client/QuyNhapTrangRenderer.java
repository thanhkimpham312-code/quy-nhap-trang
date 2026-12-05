package vn.truyendangian.quynhaptrang.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.zombie.Zombie;
import vn.truyendangian.quynhaptrang.QuyNhapTrangEntity;
import vn.truyendangian.quynhaptrang.QuyNhapTrangMod;

public final class QuyNhapTrangRenderer extends ZombieRenderer {
    private static final Identifier[] ROT_TEXTURES = new Identifier[] {
            Identifier.fromNamespaceAndPath(QuyNhapTrangMod.MOD_ID, "textures/entity/quy_nhap_trang.png"),
            Identifier.fromNamespaceAndPath(QuyNhapTrangMod.MOD_ID, "textures/entity/quy_nhap_trang_rot1.png"),
            Identifier.fromNamespaceAndPath(QuyNhapTrangMod.MOD_ID, "textures/entity/quy_nhap_trang_rot2.png"),
            Identifier.fromNamespaceAndPath(QuyNhapTrangMod.MOD_ID, "textures/entity/quy_nhap_trang_rot3.png")
    };

    public QuyNhapTrangRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    // RenderState mới để đồng bộ giai đoạn thối rữa của từng quỷ tới renderer.
    @Override
    public ZombieRenderState createRenderState() {
        return new RottingRenderState();
    }

    @Override
    public void extractRenderState(Zombie entity, ZombieRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        if (state instanceof RottingRenderState rottingState && entity instanceof QuyNhapTrangEntity ghost) {
            rottingState.rotStage = ghost.getRotStage();
        }
    }

    @Override
    public Identifier getTextureLocation(ZombieRenderState state) {
        int stage = state instanceof RottingRenderState rottingState ? rottingState.rotStage : 0;
        return ROT_TEXTURES[Math.max(0, Math.min(ROT_TEXTURES.length - 1, stage))];
    }

    public static final class RottingRenderState extends ZombieRenderState {
        public int rotStage;
    }
}
