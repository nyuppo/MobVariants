package com.github.nyuppo;

import com.github.nyuppo.client.render.MMVRenderData;
import com.github.nyuppo.client.render.entity.feature.PigMudFeatureRenderer;
import com.github.nyuppo.client.render.entity.feature.ShearedWoolColorFeatureRenderer;
import com.github.nyuppo.client.render.entity.feature.SheepHornsFeatureRenderer;
import com.github.nyuppo.networking.ClientRequestVariantPayload;
import com.github.nyuppo.networking.ServerRespondBasicVariantPayload;
import com.github.nyuppo.networking.ServerRespondVariantPayload;
import com.github.nyuppo.util.VariantHolder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;

public class MoreMobVariantsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Add render layers
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PigRenderer pigRenderer) {
                registrationHelper.register(layer(new PigMudFeatureRenderer(pigRenderer)));
            } else if (entityRenderer instanceof SheepRenderer sheepRenderer) {
                registrationHelper.register(layer(new ShearedWoolColorFeatureRenderer(sheepRenderer)));
                registrationHelper.register(layer(new SheepHornsFeatureRenderer(sheepRenderer)));
            }
        });

        // Client event to request variant when a mob is loaded
        ClientEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            // Check if entity can have variants so we don't make useless requests
            if (MMVRenderData.SUPPORTED.contains(entity.getType())) {
                ClientPlayNetworking.send(new ClientRequestVariantPayload(entity.getUUID()));
            }
        });

        // Client event to handle response from server about basic mob variants
        ClientPlayNetworking.registerGlobalReceiver(ServerRespondBasicVariantPayload.ID, ((payload, context) -> {
            Entity entity = context.client().level == null ? null : context.client().level.getEntity(payload.entityId());
            if (entity instanceof VariantHolder holder) {
                holder.moremobvariants$setVariantId(payload.variantId());
            }
        }));

        // Client event to handle response from server about complex mob variants
        ClientPlayNetworking.registerGlobalReceiver(ServerRespondVariantPayload.ID, ((payload, context) -> {
            Entity entity = context.client().level == null ? null : context.client().level.getEntity(payload.entityId());
            if (entity instanceof VariantHolder holder) {
                holder.moremobvariants$setVariantId(payload.variant());

                // Muddy pigs
                if (entity instanceof Pig) {
                    holder.moremobvariants$setMuddy(payload.sittingOrMuddy(), payload.muddyTimeout());
                }

                // Sheep horns
                if (entity instanceof Sheep) {
                    holder.moremobvariants$setHornColour(payload.sheepHornColour());
                }
            }
        }));
    }

    // Fabric's helper wants a layer whose model takes the same state type, but pig and sheep models take a wider one
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <S extends EntityRenderState> RenderLayer<S, EntityModel<S>> layer(RenderLayer layer) {
        return (RenderLayer<S, EntityModel<S>>) layer;
    }
}
