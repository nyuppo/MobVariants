package com.github.nyuppo.util;

import com.github.nyuppo.MoreMobVariants;
import com.github.nyuppo.config.Variants;
import com.github.nyuppo.networking.ServerRespondBasicVariantPayload;
import com.github.nyuppo.networking.ServerRespondVariantPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Shared save, load and sync logic for the mob variant mixins.
 */
public final class VariantData {
    private VariantData() {
    }

    public static VariantHolder holder(Mob mob) {
        return (VariantHolder) mob;
    }

    public static float moonSize(LevelReader level, BlockPos pos) {
        return DimensionType.MOON_BRIGHTNESS_PER_PHASE[level.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, pos).index()];
    }

    public static String randomVariant(EntityType<?> type, Mob mob, LevelReader level) {
        BlockPos pos = mob.blockPosition();
        return Variants.getRandomVariant(type, mob.getRandom().nextLong(), level.getBiome(pos), null, moonSize(level, pos)).getIdentifier().toString();
    }

    public static void write(EntityType<?> type, Mob mob, ValueOutput output) {
        String variantId = holder(mob).moremobvariants$getVariantId();
        output.putString(MoreMobVariants.NBT_KEY, variantId.isEmpty() ? Variants.getDefaultVariant(type).getIdentifier().toString() : variantId);
    }

    /**
     * Reads the saved variant, resolving it against the loaded variant data. A mob saved without a variant
     * gets a random one.
     */
    public static void read(EntityType<?> type, Mob mob, ValueInput input) {
        String saved = input.getStringOr(MoreMobVariants.NBT_KEY, "");
        String variantId;
        if (!saved.isEmpty()) {
            Identifier id = saved.contains(":") ? Identifier.parse(saved) : MoreMobVariants.id(saved);
            variantId = Variants.getVariant(type, id).getIdentifier().toString();
        } else {
            variantId = randomVariant(type, mob, mob.level());
        }
        holder(mob).moremobvariants$setVariantId(variantId);
    }

    /**
     * Gives a newborn mob a variant based on its parents' variants.
     */
    public static void breed(EntityType<?> type, ServerLevel level, Mob parent, AgeableMob partner, Mob child) {
        holder(child).moremobvariants$setVariantId(Variants.getChildVariant(type, level, parent, partner).getIdentifier().toString());
    }

    /**
     * Sends the mob's variant to every player, so a change made with a command shows up right away.
     */
    public static void broadcast(Mob mob) {
        if (mob.level() instanceof ServerLevel level) {
            level.getServer().getPlayerList().getPlayers().forEach(player -> ServerPlayNetworking.send(player, payload(mob)));
        }
    }

    public static net.minecraft.network.protocol.common.custom.CustomPacketPayload payload(Mob mob) {
        VariantHolder holder = holder(mob);
        // Pigs and sheep carry extra state (mud and horns), so they always get the full payload
        if (mob instanceof Pig || mob instanceof Sheep) {
            return new ServerRespondVariantPayload(mob.getId(), holder.moremobvariants$getVariantId(), holder.moremobvariants$isMuddy(), holder.moremobvariants$getMuddyTimeLeft(), holder.moremobvariants$getHornColour());
        }
        return new ServerRespondBasicVariantPayload(mob.getId(), holder.moremobvariants$getVariantId());
    }
}
