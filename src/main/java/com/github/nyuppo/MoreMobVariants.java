package com.github.nyuppo;

import net.minecraft.world.entity.EntityTypes;
import com.github.nyuppo.config.ConfigDataLoader;
import com.github.nyuppo.networking.ClientRequestVariantPayload;
import com.github.nyuppo.networking.MMVNetworkingConstants;
import com.github.nyuppo.networking.ServerRespondBasicVariantPayload;
import com.github.nyuppo.networking.ServerRespondVariantPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.PackType;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import com.github.nyuppo.util.VariantData;
import com.github.nyuppo.util.VariantHolder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class MoreMobVariants implements ModInitializer {
    public static final String MOD_ID = "moremobvariants";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // NBT keys
    public static final String NBT_KEY = "VariantID";
    public static final String MUDDY_NBT_KEY = "IsMuddy"; // Muddy pigs
    public static final String MUDDY_TIMEOUT_NBT_KEY = "MuddyTimeLeft"; // Muddy pigs
    public static final String SHEEP_HORN_COLOUR_NBT_KEY = "HornColour";

    // Pig mud tag
    public static final TagKey<Block> PIG_MUD_BLOCKS = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(MOD_ID, "pig_mud_blocks"));

    // Biome tags
    public static final TagKey<Biome> SPAWN_MOSSY_SKELETONS = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MOD_ID, "spawn_mossy_skeletons"));
    public static final TagKey<Biome> INCREASED_SANDY_SKELETONS = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MOD_ID, "increased_sandy_skeletons"));
    public static final TagKey<Biome> SHEEP_SPAWN_WITH_HORNS = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MOD_ID, "sheep_spawn_with_horns"));
    public static final TagKey<Biome> SPAWN_PALE_WOLF = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MOD_ID, "wolf_pale_spawns"));
    public static final TagKey<Biome> SPAWN_RUSTY_WOLF = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MOD_ID, "wolf_rusty_spawns"));
    public static final TagKey<Biome> SPAWN_SPOTTED_WOLF = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MOD_ID, "wolf_spotted_spawns"));
    public static final TagKey<Biome> SPAWN_BLACK_WOLF = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MOD_ID, "wolf_black_spawns"));
    public static final TagKey<Biome> SPAWN_STRIPED_WOLF = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MOD_ID, "wolf_striped_spawns"));
    public static final TagKey<Biome> SPAWN_SNOWY_WOLF = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MOD_ID, "wolf_snowy_spawns"));
    public static final TagKey<Biome> SPAWN_ASHEN_WOLF = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MOD_ID, "wolf_ashen_spawns"));
    public static final TagKey<Biome> SPAWN_WOODS_WOLF = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MOD_ID, "wolf_woods_spawns"));
    public static final TagKey<Biome> SPAWN_CHESTNUT_WOLF = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MOD_ID, "wolf_chestnut_spawns"));
    public static final TagKey<Biome> ADDITIONAL_WOLF_SPAWNS = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MOD_ID, "additional_wolf_spawns"));

    @Override
    public void onInitialize() {
        LOGGER.info("Giving mobs a fresh coat of paint...");

        // Config
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(id(MOD_ID), new ConfigDataLoader());

        // Make wolves spawn in more biomes
        BiomeModifications.addSpawn(BiomeSelectors.tag(ADDITIONAL_WOLF_SPAWNS), MobCategory.CREATURE, EntityTypes.WOLF, 5, 4, 4);

        // Register payloads
        PayloadTypeRegistry.serverboundPlay().register(ClientRequestVariantPayload.ID, ClientRequestVariantPayload.PACKET_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ServerRespondBasicVariantPayload.ID, ServerRespondBasicVariantPayload.PACKET_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ServerRespondVariantPayload.ID, ServerRespondVariantPayload.PACKET_CODEC);

        // Server event to respond to client request for a variant
        ServerPlayNetworking.registerGlobalReceiver(ClientRequestVariantPayload.ID, ((payload, context) -> {
            var server = context.server();
            var uuid = payload.uuid();
            server.execute( () -> {
                Entity entity = context.player().level().getEntity(uuid);

                // If we couldn't find the mob in the player's world, start checking all other worlds
                if (entity == null) {
                    for (ServerLevel serverWorld : server.getAllLevels()) {
                        Entity entity2 = serverWorld.getEntity(uuid);
                        if (entity2 != null) {
                            entity = entity2;
                        }
                    }
                }

                if (entity instanceof Mob mob && !((VariantHolder) mob).moremobvariants$getVariantId().isEmpty()) {
                    ServerPlayNetworking.send(context.player(), VariantData.payload(mob));
                }
            });
        }));
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}