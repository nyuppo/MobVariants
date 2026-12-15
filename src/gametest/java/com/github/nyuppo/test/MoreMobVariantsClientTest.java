package com.github.nyuppo.test;

import com.github.nyuppo.MoreMobVariants;
import com.github.nyuppo.client.render.MMVRenderData;
import com.github.nyuppo.config.Variants;
import com.github.nyuppo.util.VariantHolder;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.imageio.ImageIO;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.level.storage.TagValueOutput;
import org.spongepowered.asm.mixin.MixinEnvironment;

/**
 * Spawns one mob of each supported type with a known variant and checks the variant on the server, on the client,
 * in saved data and in the texture the renderer picks.
 */
public class MoreMobVariantsClientTest implements FabricClientGameTest {
	private static final int Y = 100;
	private int failures = 0;

	/** Tag, summon data and expected texture of each test mob. */
	private record TestMob(String tag, String type, String data, String texture) {
	}

	private static final List<TestMob> MOBS = List.of(
		new TestMob("mmv_pig", "pig", "VariantID:\"moremobvariants:spotted\",variant:\"minecraft:temperate\"", "moremobvariants:textures/entity/pig/spotted.png"),
		new TestMob("mmv_cow", "cow", "VariantID:\"moremobvariants:pinto\",variant:\"minecraft:temperate\"", "moremobvariants:textures/entity/cow/pinto.png"),
		new TestMob("mmv_chicken", "chicken", "VariantID:\"moremobvariants:amber\",variant:\"minecraft:temperate\"", "moremobvariants:textures/entity/chicken/amber.png"),
		new TestMob("mmv_sheep", "sheep", "VariantID:\"moremobvariants:fuzzy\",HornColour:\"brown\",Color:3b", "moremobvariants:textures/entity/sheep/fuzzy.png"),
		new TestMob("mmv_cat", "cat", "VariantID:\"moremobvariants:doug\"", "moremobvariants:textures/entity/cat/doug.png"),
		new TestMob("mmv_wolf", "wolf", "VariantID:\"moremobvariants:ashen\"", "moremobvariants:textures/entity/wolf/ashen_wild.png"),
		new TestMob("mmv_skeleton", "skeleton", "VariantID:\"moremobvariants:mossy\"", "moremobvariants:textures/entity/skeleton/mossy.png"),
		new TestMob("mmv_spider", "spider", "VariantID:\"moremobvariants:brown\"", "moremobvariants:textures/entity/spider/brown.png"),
		new TestMob("mmv_zombie", "zombie", "VariantID:\"moremobvariants:alex\"", "moremobvariants:textures/entity/zombie/alex.png")
	);

	@Override
	public void runTest(ClientGameTestContext context) {
		checkMixinsApply(context);

		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			sp.getServer().runCommand("gamemode spectator @a");
			sp.getServer().runCommand("difficulty easy");
			sp.getServer().runCommand("time set noon");
			sp.getServer().runCommand("gamerule advance_time false");
			sp.getServer().runCommand("gamerule advance_weather false");
			// A lit stone room, so undead mobs do not burn
			sp.getServer().runCommand("fill -9 " + (Y - 1) + " -4 9 " + (Y + 4) + " 10 minecraft:stone");
			sp.getServer().runCommand("fill -8 " + Y + " -3 8 " + (Y + 3) + " 9 minecraft:light[level=15]");
			sp.getServer().runCommand("tp @a 0.5 " + (Y + 1) + " -2.5 0 25");
			context.waitTicks(20);

			for (int i = 0; i < MOBS.size(); i++) {
				TestMob mob = MOBS.get(i);
				double x = new double[] {-4, -2, 0, 2, 4, -5, -1, 1, 3}[i];
				double z = i < 5 ? 3.5 : 6.5;
				sp.getServer().runCommand("summon " + mob.type + " " + (x + 0.5) + " " + Y + " " + z + " {Tags:[\"" + mob.tag + "\"],NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Rotation:[180f,0f]," + mob.data + "}");
			}
			context.waitTicks(40);
			sp.getConnection().waitForChunksRender();

			checkServerVariants(context, sp);
			checkClientVariants(context, sp);
			checkTextures(context);
			checkSavedData(sp);
			checkSpawnAndBreeding(context, sp);
			checkLayers(context, sp);
			checkCommandSync(context, sp);
			checkNametagOverride(context, sp);
		}

		log(failures == 0 ? "all checks passed" : failures + " checks failed");
		if (failures > 0) {
			throw new AssertionError(failures + " More Mob Variants checks failed");
		}
	}

	private void checkNametagOverride(ClientGameTestContext context, TestSingleplayerContext sp) {
		Mob sheep = serverMob(sp, "mmv_sheep");
		UUID uuid = sheep.getUUID();
		sp.getServer().runOnServer(server -> sheep.setCustomName(Component.literal("rainbow")));
		context.waitTicks(5);
		String result = context.computeOnClient(mc -> {
			Entity entity = clientEntity(mc, uuid);
			if (!(entity instanceof Mob mob)) {
				return "missing";
			}
			MMVRenderData data = MMVRenderData.of(mob);
			return data.variantId() + "|" + data.customWool();
		});
		check("moremobvariants:rainbow|true".equals(result), "a sheep named rainbow uses the rainbow variant with custom wool (" + result + ")");
	}

	private void checkMixinsApply(ClientGameTestContext context) {
		String error = context.computeOnClient(mc -> {
			try {
				MixinEnvironment.getCurrentEnvironment().audit();
				return null;
			} catch (Throwable t) {
				return t.toString();
			}
		});
		check(error == null, "every mixin applies (" + error + ")");
	}

	private static Mob serverMob(TestSingleplayerContext sp, String tag) {
		return sp.getServer().computeOnServer(server -> {
			for (Entity entity : server.overworld().getAllEntities()) {
				if (entity instanceof Mob mob && entity.entityTags().contains(tag)) {
					return mob;
				}
			}
			return null;
		});
	}

	private void checkServerVariants(ClientGameTestContext context, TestSingleplayerContext sp) {
		for (TestMob mob : MOBS) {
			Mob entity = serverMob(sp, mob.tag);
			String expected = expectedVariant(mob);
			String actual = entity == null ? "missing" : ((VariantHolder) entity).moremobvariants$getVariantId();
			check(expected.equals(actual), mob.type + " loads its variant from summon data (" + actual + ")");
		}
	}

	private static String expectedVariant(TestMob mob) {
		int start = mob.data.indexOf("VariantID:\"") + "VariantID:\"".length();
		return mob.data.substring(start, mob.data.indexOf('"', start));
	}

	private void checkClientVariants(ClientGameTestContext context, TestSingleplayerContext sp) {
		for (TestMob mob : MOBS) {
			UUID uuid = serverMob(sp, mob.tag).getUUID();
			String actual = context.computeOnClient(mc -> {
				Entity entity = clientEntity(mc, uuid);
				return entity instanceof VariantHolder holder ? holder.moremobvariants$getVariantId() : "missing";
			});
			check(expectedVariant(mob).equals(actual), mob.type + " variant reaches the client (" + actual + ")");
		}
	}

	private static Entity clientEntity(Minecraft mc, UUID uuid) {
		for (Entity entity : mc.level.entitiesForRendering()) {
			if (entity.getUUID().equals(uuid)) {
				return entity;
			}
		}
		return null;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static String texture(Minecraft mc, Entity entity) {
		EntityRenderer renderer = mc.getEntityRenderDispatcher().getRenderer(entity);
		EntityRenderState state = renderer.createRenderState(entity, 1.0F);
		return ((LivingEntityRenderer) renderer).getTextureLocation((LivingEntityRenderState) state).toString();
	}

	private void checkTextures(ClientGameTestContext context) {
		Map<String, String> textures = context.computeOnClient(mc -> {
			Map<String, String> result = new LinkedHashMap<>();
			for (Entity entity : mc.level.entitiesForRendering()) {
				for (TestMob mob : MOBS) {
					if (entity.getType() == EntityTypes.PLAYER) {
						continue;
					}
					if (entity.getType().builtInRegistryHolder().key().identifier().getPath().equals(mob.type) && !result.containsKey(mob.type)) {
						result.put(mob.type, texture(mc, entity));
					}
				}
			}
			return result;
		});
		for (TestMob mob : MOBS) {
			check(mob.texture.equals(textures.get(mob.type)), mob.type + " renders its variant texture (" + textures.get(mob.type) + ")");
		}
	}

	private void checkSavedData(TestSingleplayerContext sp) {
		String saved = sp.getServer().computeOnServer(server -> {
			Mob pig = null;
			for (Entity entity : server.overworld().getAllEntities()) {
				if (entity.entityTags().contains("mmv_pig")) {
					pig = (Mob) entity;
				}
			}
			TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, server.registryAccess());
			pig.saveWithoutId(output);
			CompoundTag tag = output.buildResult();
			return tag.getStringOr(MoreMobVariants.NBT_KEY, "") + "|" + tag.getBooleanOr(MoreMobVariants.MUDDY_NBT_KEY, true) + "|" + tag.getIntOr(MoreMobVariants.MUDDY_TIMEOUT_NBT_KEY, 0);
		});
		check("moremobvariants:spotted|false|-1".equals(saved), "a pig saves its variant and mud state (" + saved + ")");
	}

	private void checkSpawnAndBreeding(ClientGameTestContext context, TestSingleplayerContext sp) {
		for (String type : List.of("pig", "cow", "chicken", "sheep", "cat", "wolf", "skeleton", "spider", "zombie")) {
			sp.getServer().runCommand("summon " + type + " 0.5 " + Y + " 8.5 {Tags:[\"mmv_spawned\"],NoAI:1b,Silent:1b,Invulnerable:1b}");
		}
		List<String> spawned = sp.getServer().computeOnServer(server -> {
			List<String> result = new ArrayList<>();
			for (Entity entity : server.overworld().getAllEntities()) {
				if (entity.entityTags().contains("mmv_spawned")) {
					String id = ((VariantHolder) entity).moremobvariants$getVariantId();
					boolean known = !id.isEmpty() && Variants.getVariantNullable(entity.getType(), Identifier.parse(id)) != null;
					result.add(entity.getType().builtInRegistryHolder().key().identifier().getPath() + "=" + (known ? id : "BAD:" + id));
				}
			}
			return result;
		});
		check(spawned.size() == 9 && spawned.stream().noneMatch(s -> s.contains("BAD:")), "freshly spawned mobs roll a known variant " + spawned);
		sp.getServer().runCommand("kill @e[tag=mmv_spawned]");

		String child = sp.getServer().computeOnServer(server -> {
			ServerLevel level = server.overworld();
			Pig parent1 = (Pig) serverMobOn(level, "mmv_pig");
			Pig parent2 = EntityTypes.PIG.create(level, net.minecraft.world.entity.EntitySpawnReason.BREEDING);
			((VariantHolder) parent2).moremobvariants$setVariantId("moremobvariants:spotted");
			parent2.snapTo(parent1.position());
			Pig baby = parent1.getBreedOffspring(level, parent2);
			return baby == null ? "none" : ((VariantHolder) baby).moremobvariants$getVariantId();
		});
		check(!child.isEmpty() && !child.equals("none") && Variants.getVariantNullable(EntityTypes.PIG, Identifier.parse(child)) != null, "a piglet from two spotted pigs gets a variant (" + child + ")");

		String lambHorns = sp.getServer().computeOnServer(server -> {
			ServerLevel level = server.overworld();
			Sheep parent1 = (Sheep) serverMobOn(level, "mmv_sheep");
			Sheep parent2 = EntityTypes.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.BREEDING);
			((VariantHolder) parent2).moremobvariants$setHornColour("brown");
			parent2.snapTo(parent1.position());
			Sheep lamb = parent1.getBreedOffspring(level, parent2);
			return lamb == null ? "none" : ((VariantHolder) lamb).moremobvariants$getVariantId() + "/" + ((VariantHolder) lamb).moremobvariants$getHornColour();
		});
		check(!lambHorns.equals("none") && !lambHorns.startsWith("/"), "a lamb gets a variant when bred (" + lambHorns + ")");
	}

	private static Mob serverMobOn(ServerLevel level, String tag) {
		for (Entity entity : level.getAllEntities()) {
			if (entity instanceof Mob mob && entity.entityTags().contains(tag)) {
				return mob;
			}
		}
		return null;
	}

	private void checkLayers(ClientGameTestContext context, TestSingleplayerContext sp) {
		BufferedImage lineup = read(context.takeScreenshot("mmv-lineup"));
		// Make the pig muddy and look at it again
		sp.getServer().runCommand("data merge entity @e[tag=mmv_pig,limit=1] {IsMuddy:1b}");
		context.waitTicks(10);
		BufferedImage muddy = read(context.takeScreenshot("mmv-lineup-muddy-pig"));
		int mudPixels = changedPixels(lineup, muddy);
		check(mudPixels > 200, "the mud overlay shows on a muddy pig (" + mudPixels + " pixels)");

		// Turn every mob back to its default look
		for (TestMob mob : MOBS) {
			sp.getServer().runCommand("data merge entity @e[tag=" + mob.tag + ",limit=1] {VariantID:\"moremobvariants:default\",HornColour:\"\",IsMuddy:0b}");
		}
		context.waitTicks(10);
		BufferedImage defaults = read(context.takeScreenshot("mmv-lineup-default"));
		int changed = changedPixels(lineup, defaults);
		log("pixels changed by variants: " + changed);
		check(changed > 3000, "variant textures change what the mobs look like (" + changed + " pixels)");
	}

	private void checkCommandSync(ClientGameTestContext context, TestSingleplayerContext sp) {
		sp.getServer().runCommand("data merge entity @e[tag=mmv_pig,limit=1] {VariantID:\"moremobvariants:sooty\"}");
		context.waitTicks(5);
		UUID uuid = serverMob(sp, "mmv_pig").getUUID();
		String actual = context.computeOnClient(mc -> {
			Entity entity = clientEntity(mc, uuid);
			return entity == null ? "missing" : ((VariantHolder) entity).moremobvariants$getVariantId() + " " + texture(mc, entity);
		});
		check("moremobvariants:sooty moremobvariants:textures/entity/pig/sooty.png".equals(actual), "a variant changed with /data reaches the client (" + actual + ")");

		sp.getServer().runCommand("data merge entity @e[tag=mmv_pig,limit=1] {variant:\"minecraft:cold\"}");
		context.waitTicks(5);
		String cold = context.computeOnClient(mc -> texture(mc, clientEntity(mc, uuid)));
		check(cold.startsWith("minecraft:"), "a cold pig keeps its vanilla texture, since the variant art fits the temperate model (" + cold + ")");
	}

	private static int changedPixels(BufferedImage a, BufferedImage b) {
		int changed = 0;
		for (int y = 0; y < Math.min(a.getHeight(), b.getHeight()); y++) {
			for (int x = 0; x < Math.min(a.getWidth(), b.getWidth()); x++) {
				int pa = a.getRGB(x, y), pb = b.getRGB(x, y);
				int d = Math.abs((pa >> 16 & 255) - (pb >> 16 & 255)) + Math.abs((pa >> 8 & 255) - (pb >> 8 & 255)) + Math.abs((pa & 255) - (pb & 255));
				if (d > 60) changed++;
			}
		}
		return changed;
	}

	private static BufferedImage read(Path path) {
		try {
			return ImageIO.read(path.toFile());
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	private void check(boolean ok, String what) {
		if (!ok) failures++;
		log((ok ? "ok: " : "FAIL: ") + what);
	}

	private static void log(String message) {
		System.out.println("[MoreMobVariantsTest] " + message);
	}
}
