package com.github.nyuppo.client.render;

import com.github.nyuppo.MoreMobVariants;
import com.github.nyuppo.config.Variants;
import com.github.nyuppo.util.VariantHolder;
import com.github.nyuppo.variant.MobVariant;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * The variant data a renderer needs, copied from the mob when its render state is extracted.
 *
 * @param type the mob's exact entity type, so subclasses such as husks and cave spiders keep their own textures
 * @param variantId the namespaced variant id after any name tag override, or an empty string if unknown
 */
public record MMVRenderData(EntityType<?> type, String variantId, boolean customEyes, boolean customWool, boolean colorWhenSheared, boolean muddy, String hornColour) {
    public static final RenderStateDataKey<MMVRenderData> KEY = RenderStateDataKey.create(() -> "moremobvariants:variant");
    public static final Set<EntityType<?>> SUPPORTED = Set.of(EntityTypes.CAT, EntityTypes.CHICKEN, EntityTypes.COW, EntityTypes.PIG, EntityTypes.SHEEP, EntityTypes.SKELETON, EntityTypes.SPIDER, EntityTypes.WOLF, EntityTypes.ZOMBIE);
    private static final String DEFAULT_ID = MoreMobVariants.id("default").toString();

    public static MMVRenderData of(Mob mob) {
        VariantHolder holder = (VariantHolder) mob;
        EntityType<?> type = mob.getType();
        String variantId = holder.moremobvariants$getVariantId();
        MobVariant variant = null;

        if (mob.hasCustomName()) {
            // Name tag variants are only listed with the overrides, not with the regular variants
            variant = Variants.getVariantFromNametag(type, mob.getName().getString());
            if (variant != null) {
                variantId = variant.getIdentifier().toString();
            }
        }

        if (variant == null && !variantId.isEmpty()) {
            variant = Variants.getVariantNullable(type, Identifier.parse(variantId));
        }
        return new MMVRenderData(
                type,
                variantId,
                variant != null && variant.hasCustomEyes(),
                variant != null && variant.hasCustomWool(),
                variant != null && variant.hasColorWhenSheared(),
                holder.moremobvariants$isMuddy(),
                holder.moremobvariants$getHornColour()
        );
    }

    public static @Nullable MMVRenderData get(EntityRenderState state) {
        return state.getData(KEY);
    }

    /**
     * @return the data if the state belongs to a mob of the given type with a non-default variant
     */
    public static @Nullable MMVRenderData getVariant(EntityRenderState state, EntityType<?> type) {
        MMVRenderData data = get(state);
        if (data == null || data.type != type || data.variantId.isEmpty() || data.variantId.equals(DEFAULT_ID)) {
            return null;
        }
        return data;
    }

    public Identifier id() {
        return Identifier.parse(this.variantId);
    }

    public Identifier texture(String folder, String suffix) {
        Identifier id = this.id();
        return Identifier.fromNamespaceAndPath(id.getNamespace(), "textures/entity/" + folder + "/" + id.getPath() + suffix + ".png");
    }
}
