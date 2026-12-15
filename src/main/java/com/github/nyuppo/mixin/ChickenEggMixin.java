package com.github.nyuppo.mixin;

import com.github.nyuppo.util.VariantData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ThrownEgg.class)
public class ChickenEggMixin {
    // Chicks from eggs skip finalizeSpawn, so give them a variant once they have been moved to the egg's position
    @ModifyArg(
            method = "onHit(Lnet/minecraft/world/phys/HitResult;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z")
    )
    private Entity moremobvariants$giveChickVariant(Entity entity) {
        if (entity instanceof Chicken chicken) {
            VariantData.holder(chicken).moremobvariants$setVariantId(VariantData.randomVariant(EntityTypes.CHICKEN, chicken, chicken.level()));
        }
        return entity;
    }
}
