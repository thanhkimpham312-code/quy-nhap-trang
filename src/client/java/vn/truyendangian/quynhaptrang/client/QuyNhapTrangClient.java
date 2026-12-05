package vn.truyendangian.quynhaptrang.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import vn.truyendangian.quynhaptrang.ModEntities;

public final class QuyNhapTrangClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRenderers.register(ModEntities.QUY_NHAP_TRANG, QuyNhapTrangRenderer::new);
        EntityRenderers.register(ModEntities.LINH_MIEU, LinhMieuRenderer::new);
        EntityRenderers.register(ModEntities.VILLAGER_CORPSE, VillagerCorpseRenderer::new);
    }
}
