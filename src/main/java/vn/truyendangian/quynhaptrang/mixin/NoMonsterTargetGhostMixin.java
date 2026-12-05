package vn.truyendangian.quynhaptrang.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.truyendangian.quynhaptrang.QuyNhapTrangEntity;

/** Monster AI must not acquire a possessed villager as an attack target. */
@Mixin(Mob.class)
public abstract class NoMonsterTargetGhostMixin {
    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void quynhaptrang$ignorePossessedVillager(LivingEntity target, CallbackInfo info) {
        Mob mob = (Mob) (Object) this;
        if (target instanceof QuyNhapTrangEntity
                && mob.getType().getCategory() == MobCategory.MONSTER) {
            info.cancel();
        }
    }
}
