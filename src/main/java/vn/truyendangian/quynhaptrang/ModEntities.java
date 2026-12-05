package vn.truyendangian.quynhaptrang;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;

public final class ModEntities {
    private static final ResourceKey<EntityType<?>> QUY_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(QuyNhapTrangMod.MOD_ID, "quy_nhap_trang"));

    public static final EntityType<QuyNhapTrangEntity> QUY_NHAP_TRANG = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            QUY_KEY,
            EntityType.Builder.of(QuyNhapTrangEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(QUY_KEY));

    public static void register() {
        FabricDefaultAttributeRegistry.register(QUY_NHAP_TRANG,
                Zombie.createAttributes()
                        .add(Attributes.MAX_HEALTH, 4.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.31)
                        .add(Attributes.ATTACK_DAMAGE, 0.0));
    }

    private ModEntities() {}
}
