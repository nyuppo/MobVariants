package com.github.nyuppo.mixin;

import com.github.nyuppo.util.VariantData;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Zombie.class)
public abstract class ZombieVariantsMixin extends MobEntityVariantsMixin {
    @Override
    public void moremobvariants$writeVariantData(ValueOutput output) {
        VariantData.write(EntityTypes.ZOMBIE, (Zombie) (Object) this, output);
    }

    @Override
    public void moremobvariants$readVariantData(ValueInput input) {
        VariantData.read(EntityTypes.ZOMBIE, (Zombie) (Object) this, input);

        // Update all players in the event that this is from modifying entity data with a command
        VariantData.broadcast((Zombie) (Object) this);
    }

    @Override
    public void moremobvariants$initVariant(ServerLevelAccessor level) {
        this.moremobvariants$variantId = VariantData.randomVariant(EntityTypes.ZOMBIE, (Zombie) (Object) this, level);
    }
}
