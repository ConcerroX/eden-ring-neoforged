package paulevs.edenring.registries;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityType.EntityFactory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import org.betterx.bclib.api.v2.spawning.SpawnRuleBuilder;
import paulevs.edenring.EdenRing;
import paulevs.edenring.config.EdenPathConfig;
import paulevs.edenring.entities.DiskwingEntity;
import paulevs.edenring.entities.EdenPainting;
import paulevs.edenring.entities.LightningRayEntity;

import java.util.HashMap;
import java.util.Map;

public class EdenEntities {
	private static final EdenPathConfig ENTITY_CONFIG = new EdenPathConfig(EdenRing.MOD_ID, "entities");
	private static final Map<EntityType<? extends LivingEntity>, AttributeSupplier> ATTRIBUTES = new HashMap<>();

	// Living //
	public static final EntityType<DiskwingEntity> DISKWING = register("diskwing", MobCategory.AMBIENT, 0.9F, 0.25F, DiskwingEntity::new, DiskwingEntity.createMobAttributes(), 0x5b3e52, 0x978090);

	// Technical //
	public static final EntityType<LightningRayEntity> LIGHTNING_RAY = register("lightning_ray", MobCategory.MISC, 1.0F, 1.0F, LightningRayEntity::new);
	public static final EntityType<EdenPainting> LIMPHIUM_PAINTING = register("limphium_painting", EntityType.Builder
		.of((EntityFactory<EdenPainting>) EdenPainting::new, MobCategory.MISC)
		.sized(0.5F, 0.5F)
		.updateInterval(Integer.MAX_VALUE)
		.clientTrackingRange(10)
		.noSummon()
		.build("limphium_painting")
	);

	public static void init() {
		SpawnRuleBuilder.start(DISKWING).maxNearby(8).buildNoRestrictions(Types.MOTION_BLOCKING);
	}

	public static void registerAttributes(EntityAttributeCreationEvent event) {
		ATTRIBUTES.forEach(event::put);
	}

	protected static <T extends Entity> EntityType<T> register(String name, MobCategory group, float width, float height, EntityFactory<T> entity) {
		EntityType<T> type = EntityType.Builder.of(entity, group).noSummon().sized(width, height).build(name);
		return register(name, type);
	}

	protected static <T extends Entity> EntityType<T> register(String name, EntityType<T> type) {
		ResourceLocation id = EdenRing.makeID(name);
		if (ENTITY_CONFIG.getBooleanRoot(id.getPath(), true)) {
			EdenRing.ENTITY_TYPES.register(id.getPath(), () -> type);
		}
		return type;
	}

	protected static <T extends Mob> EntityType<T> register(String name, MobCategory group, float width, float height, EntityFactory<T> entity, AttributeSupplier.Builder attributes, int eggColor, int dotsColor) {
		ResourceLocation id = EdenRing.makeID(name);
		EntityType<T> type = EntityType.Builder.of(entity, group).sized(width, height).build(name);
		if (ENTITY_CONFIG.getBooleanRoot(id.getPath(), true)) {
			EdenRing.ENTITY_TYPES.register(id.getPath(), () -> type);
			ATTRIBUTES.put(type, attributes.build());
			EdenItems.REGISTRY.registerEgg("spawn_egg_" + name, new SpawnEggItem(type, eggColor, dotsColor, new Item.Properties()));
		}
		return type;
	}
}