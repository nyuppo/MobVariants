package com.github.nyuppo.mixin;

import com.github.nyuppo.MoreMobVariants;
import com.github.nyuppo.config.VariantSettings;
import com.github.nyuppo.util.VariantData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Pig.class)
public abstract class PigVariantsMixin extends MobEntityVariantsMixin {
    @Unique
    private boolean isMuddy = false;
    @Unique
    private int muddyTimeLeft = -1;

    @Override
    public boolean moremobvariants$isMuddy() {
        return this.isMuddy;
    }

    @Override
    public int moremobvariants$getMuddyTimeLeft() {
        return this.muddyTimeLeft;
    }

    @Override
    public void moremobvariants$setMuddy(boolean muddy, int timeLeft) {
        this.isMuddy = muddy;
        this.muddyTimeLeft = timeLeft;
    }

    @Override
    public void moremobvariants$writeVariantData(ValueOutput output) {
        VariantData.write(EntityTypes.PIG, (Pig) (Object) this, output);
        output.putBoolean(MoreMobVariants.MUDDY_NBT_KEY, this.isMuddy);
        output.putInt(MoreMobVariants.MUDDY_TIMEOUT_NBT_KEY, this.muddyTimeLeft);
    }

    @Override
    public void moremobvariants$readVariantData(ValueInput input) {
        VariantData.read(EntityTypes.PIG, (Pig) (Object) this, input);
        this.isMuddy = input.getBooleanOr(MoreMobVariants.MUDDY_NBT_KEY, false);
        this.muddyTimeLeft = input.getIntOr(MoreMobVariants.MUDDY_TIMEOUT_NBT_KEY, -1);

        // Update all players in the event that this is from modifying entity data with a command
        VariantData.broadcast((Pig) (Object) this);
    }

    @Override
    public void moremobvariants$initVariant(ServerLevelAccessor level) {
        Pig pig = (Pig) (Object) this;
        this.moremobvariants$variantId = VariantData.randomVariant(EntityTypes.PIG, pig, level);

        // 2% chance of pig starting muddy if in swamp
        if (level.getBiome(pig.blockPosition()).is(BiomeTags.HAS_RUINED_PORTAL_SWAMP) && level.getRandom().nextDouble() < 0.02) {
            this.isMuddy = true;
        }
    }

    @Override
    public void moremobvariants$tickVariant() {
        // Handle muddy pigs
        if (VariantSettings.getEnableMuddyPigs()) {
            Pig pig = (Pig) (Object) this;
            int muddyPigTimeout = VariantSettings.getMuddyPigTimeout();

            if (this.muddyTimeLeft == -1) {
                if (pig.level().getBlockState(pig.blockPosition()).is(MoreMobVariants.PIG_MUD_BLOCKS) || pig.level().getBlockState(pig.blockPosition().below()).is(MoreMobVariants.PIG_MUD_BLOCKS)) {
                    this.isMuddy = true;
                    if (muddyPigTimeout > 0) {
                        this.muddyTimeLeft = 20 * muddyPigTimeout;
                    }
                } else if (pig.isInWaterOrRain()) {
                    this.isMuddy = false;
                    this.muddyTimeLeft = -1;
                }
            }

            if (muddyPigTimeout > 0 && this.muddyTimeLeft > 0) {
                this.muddyTimeLeft--;
                if (this.muddyTimeLeft == 0) {
                    this.isMuddy = false;
                    this.muddyTimeLeft = -1;
                }
            }
        }
    }

    @Inject(method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/pig/Pig;", at = @At("RETURN"))
    private void onCreateChild(ServerLevel level, AgeableMob partner, CallbackInfoReturnable<Pig> cir) {
        Pig child = cir.getReturnValue();
        if (child != null) {
            VariantData.breed(EntityTypes.PIG, level, (Pig) (Object) this, partner, child);
        }
    }
}
