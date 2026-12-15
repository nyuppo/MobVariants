package com.github.nyuppo.mixin;

import com.github.nyuppo.MoreMobVariants;
import com.github.nyuppo.config.SheepHornSettings;
import com.github.nyuppo.util.VariantData;
import com.github.nyuppo.util.VariantHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Sheep.class)
public abstract class SheepVariantsMixin extends MobEntityVariantsMixin {
    @Unique
    private String hornColour = "";

    @Override
    public String moremobvariants$getHornColour() {
        return this.hornColour;
    }

    @Override
    public void moremobvariants$setHornColour(String colour) {
        this.hornColour = colour;
    }

    @Override
    public void moremobvariants$writeVariantData(ValueOutput output) {
        VariantData.write(EntityTypes.SHEEP, (Sheep) (Object) this, output);
        output.putString(MoreMobVariants.SHEEP_HORN_COLOUR_NBT_KEY, this.hornColour);
    }

    @Override
    public void moremobvariants$readVariantData(ValueInput input) {
        VariantData.read(EntityTypes.SHEEP, (Sheep) (Object) this, input);
        this.hornColour = input.getStringOr(MoreMobVariants.SHEEP_HORN_COLOUR_NBT_KEY, "");

        // Update all players in the event that this is from modifying entity data with a command
        VariantData.broadcast((Sheep) (Object) this);
    }

    @Override
    public void moremobvariants$initVariant(ServerLevelAccessor level) {
        Sheep sheep = (Sheep) (Object) this;
        this.moremobvariants$variantId = VariantData.randomVariant(EntityTypes.SHEEP, sheep, level);

        SheepHornSettings.SheepHornColour colour = SheepHornSettings.getRandomSheepHornColour(sheep.getRandom(), level.getBiome(sheep.blockPosition()));
        if (colour != null) {
            this.hornColour = colour.getId();
        }
    }

    @Inject(method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/sheep/Sheep;", at = @At("RETURN"))
    private void onCreateChild(ServerLevel level, AgeableMob partner, CallbackInfoReturnable<Sheep> cir) {
        Sheep child = cir.getReturnValue();
        if (child == null) {
            return;
        }

        VariantData.breed(EntityTypes.SHEEP, level, (Sheep) (Object) this, partner, child);

        // Determine horn colour
        String parent1Colour = this.hornColour;
        String parent2Colour = ((VariantHolder) partner).moremobvariants$getHornColour();

        String colour = "";
        if (!parent1Colour.isEmpty() && !parent2Colour.isEmpty() && partner.getRandom().nextDouble() <= SheepHornSettings.getInheritChance()) {
            colour = partner.getRandom().nextBoolean() ? parent1Colour : parent2Colour;
        } else {
            SheepHornSettings.SheepHornColour col = SheepHornSettings.getRandomSheepHornColour(partner.getRandom(), level.getBiome(((Sheep) (Object) this).blockPosition()));
            if (col != null) {
                colour = col.getId();
            }
        }
        ((VariantHolder) child).moremobvariants$setHornColour(colour);
    }
}
