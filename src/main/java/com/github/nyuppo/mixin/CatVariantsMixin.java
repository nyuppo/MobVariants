package com.github.nyuppo.mixin;

import com.github.nyuppo.config.Variants;
import com.github.nyuppo.util.VariantData;
import com.github.nyuppo.variant.MobVariant;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Cat.class)
public abstract class CatVariantsMixin extends MobEntityVariantsMixin {
    @Override
    public void moremobvariants$writeVariantData(ValueOutput output) {
        VariantData.write(EntityTypes.CAT, (Cat) (Object) this, output);
    }

    @Override
    public void moremobvariants$readVariantData(ValueInput input) {
        VariantData.read(EntityTypes.CAT, (Cat) (Object) this, input);

        // Update all players in the event that this is from modifying entity data with a command
        VariantData.broadcast((Cat) (Object) this);
    }

    @Override
    public void moremobvariants$initVariant(ServerLevelAccessor level) {
        this.moremobvariants$variantId = VariantData.randomVariant(EntityTypes.CAT, (Cat) (Object) this, level);

        // Check if we should spawn black cats (witch huts)
        StructureStart structure = level.getLevel().structureManager().getStructureWithPieceAt(((Cat) (Object) this).blockPosition(), StructureTags.CATS_SPAWN_AS_BLACK);
        if (structure != null) {
            MobVariant allBlack = Variants.getVariantNullable(EntityTypes.CAT, Identifier.withDefaultNamespace("all_black"));
            if (allBlack != null) {
                this.moremobvariants$variantId = allBlack.getIdentifier().toString();
                ((Cat) (Object) this).setPersistenceRequired();
            }
        }
    }

    @Inject(method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/feline/Cat;", at = @At("RETURN"))
    private void onCreateChild(ServerLevel level, AgeableMob partner, CallbackInfoReturnable<Cat> cir) {
        Cat child = cir.getReturnValue();
        if (child != null) {
            VariantData.breed(EntityTypes.CAT, level, (Cat) (Object) this, partner, child);
        }
    }
}
