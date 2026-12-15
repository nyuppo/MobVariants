package com.github.nyuppo.util;

/**
 * Implemented on every {@link net.minecraft.world.entity.Mob} by {@code MobEntityVariantsMixin}.
 * The variant id is stored as a string so clients can render a variant even when they have not loaded
 * the server's variant data.
 */
public interface VariantHolder {
    /**
     * @return the namespaced variant id, or an empty string if this mob has no variant yet
     */
    String moremobvariants$getVariantId();

    void moremobvariants$setVariantId(String variantId);

    default boolean moremobvariants$isMuddy() {
        return false;
    }

    default int moremobvariants$getMuddyTimeLeft() {
        return -1;
    }

    default void moremobvariants$setMuddy(boolean muddy, int muddyTimeLeft) {
    }

    default String moremobvariants$getHornColour() {
        return "";
    }

    default void moremobvariants$setHornColour(String hornColour) {
    }
}
