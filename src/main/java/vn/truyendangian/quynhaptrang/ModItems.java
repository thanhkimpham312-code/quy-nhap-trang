package vn.truyendangian.quynhaptrang;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class ModItems {
    private static Item register(String name, java.util.function.Function<Item.Properties, Item> factory,
                                 Item.Properties props) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(QuyNhapTrangMod.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
    }

    public static final Item BUA_TRAN_THI = register("bua_tran_thi", Item::new,
            new Item.Properties().stacksTo(1));

    public static final Item BUA_TACH_HON = register("bua_tach_hon", Item::new,
            new Item.Properties().stacksTo(16));

    public static final Item QUY_SPAWN_EGG = register("quy_nhap_trang_spawn_egg",
            SpawnEggItem::new, new Item.Properties().spawnEgg(ModEntities.QUY_NHAP_TRANG));

    public static final Item LINH_MIEU_SPAWN_EGG = register("linh_mieu_spawn_egg",
            SpawnEggItem::new, new Item.Properties().spawnEgg(ModEntities.LINH_MIEU));

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register(entries -> {
                    entries.accept(BUA_TRAN_THI);
                    entries.accept(BUA_TACH_HON);
                });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS)
                .register(entries -> {
                    entries.accept(QUY_SPAWN_EGG);
                    entries.accept(LINH_MIEU_SPAWN_EGG);
                });
    }

    private ModItems() {}
}
