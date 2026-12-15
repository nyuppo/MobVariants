package com.github.nyuppo.mixin;

import com.github.nyuppo.util.VariantHolder;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Stores the variant on every mob and forwards the save, load, spawn and tick hooks to plain methods that the
 * per-mob mixins override.
 */
@Mixin(Mob.class)
public abstract class MobEntityVariantsMixin implements VariantHolder {
    protected String moremobvariants$variantId = "";

    @Override
    public String moremobvariants$getVariantId() {
        return this.moremobvariants$variantId;
    }

    @Override
    public void moremobvariants$setVariantId(String variantId) {
        this.moremobvariants$variantId = variantId;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
    private void moremobvariants$onSave(ValueOutput output, CallbackInfo ci) {
        this.moremobvariants$writeVariantData(output);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void moremobvariants$onLoad(ValueInput input, CallbackInfo ci) {
        this.moremobvariants$readVariantData(input);
    }

    @Inject(method = "finalizeSpawn", at = @At("RETURN"))
    private void moremobvariants$onFinalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData groupData, CallbackInfoReturnable<SpawnGroupData> cir) {
        this.moremobvariants$initVariant(level);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void moremobvariants$onTick(CallbackInfo ci) {
        this.moremobvariants$tickVariant();
    }

    public void moremobvariants$writeVariantData(ValueOutput output) {
    }

    public void moremobvariants$readVariantData(ValueInput input) {
    }

    public void moremobvariants$initVariant(ServerLevelAccessor level) {
    }

    public void moremobvariants$tickVariant() {
    }
}
