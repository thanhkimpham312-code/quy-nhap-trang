package vn.truyendangian.quynhaptrang.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.villager.Villager;
import vn.truyendangian.quynhaptrang.QuyNhapTrangEntity;
import vn.truyendangian.quynhaptrang.QuyNhapTrangMod;

/** Use the actual villager body, arms, head and prominent nose; not a zombie model. */
public final class QuyNhapTrangRenderer extends VillagerRenderer {
    private static final Identifier[] ROT_TEXTURES = new Identifier[] {
            Identifier.fromNamespaceAndPath(QuyNhapTrangMod.MOD_ID, "textures/entity/quy_nhap_trang.png"),
            Identifier.fromNamespaceAndPath(QuyNhapTrangMod.MOD_ID, "textures/entity/quy_nhap_trang_rot1.png"),
            Identifier.fromNamespaceAndPath(QuyNhapTrangMod.MOD_ID, "textures/entity/quy_nhap_trang_rot2.png"),
            Identifier.fromNamespaceAndPath(QuyNhapTrangMod.MOD_ID, "textures/entity/quy_nhap_trang_rot3.png")
    };

    public QuyNhapTrangRenderer(EntityRendererProvider.Context context) {
        super(context);
        // Vanilla VillagerRenderer adds biome and profession headwear layers.
        // These were responsible for the extra hat and obscured eyes.
        this.layers.clear();
    }

    @Override
    public VillagerRenderState createRenderState() { return new RottingRenderState(); }

    @Override
    public void extractRenderState(Villager entity, VillagerRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        if (state instanceof RottingRenderState rotting && entity instanceof QuyNhapTrangEntity ghost) {
            rotting.rotStage = ghost.getRotStage();
            rotting.banishProgress = ghost.getBanishProgress();
        }
    }

    @Override
    public Identifier getTextureLocation(VillagerRenderState state) {
        int stage = state instanceof RottingRenderState rot ? rot.rotStage : 0;
        return ROT_TEXTURES[Math.max(0, Math.min(ROT_TEXTURES.length - 1, stage))];
    }


    public static final class RottingRenderState extends VillagerRenderState {
        public int banishProgress;
        public int rotStage;
    }
}
