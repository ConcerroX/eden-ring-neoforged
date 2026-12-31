package paulevs.edenring;

import com.mojang.serialization.MapCodec;
import de.ambertation.wunderlib.utils.Version;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.data.loading.DatagenModLoader;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.betterx.bclib.api.v2.datafixer.DataFixerAPI;
import org.betterx.bclib.api.v2.datafixer.ForcedLevelPatch;
import org.betterx.bclib.api.v2.datafixer.MigrationProfile;
import org.betterx.wover.block.api.BlockRegistry;
import org.betterx.wover.core.api.Logger;
import org.betterx.wover.core.api.ModCore;
import org.betterx.wover.item.api.ItemRegistry;
import org.betterx.wover.state.api.WorldConfig;
import paulevs.datagen.EdenRingDatagen;
import paulevs.edenring.config.Configs;
import paulevs.edenring.paintings.EdenPaintings;
import paulevs.edenring.registries.*;
import paulevs.edenring.tab.EdenCreativeTabs;
import paulevs.edenring.world.EdenPortal;
import paulevs.edenring.world.generator.EdenBiomeSource;
import paulevs.edenring.world.generator.GeneratorOptions;

@Mod(EdenRing.MOD_ID)
public class EdenRing {
  public static final String MOD_ID = "edenring";
  public static final ModCore C = ModCore.create(MOD_ID);
  public static final Logger LOGGER = C.LOG;

  private static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES = DeferredRegister.create(Registries.BIOME_SOURCE, MOD_ID);
  public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);

  private static boolean contentInitialized = false;

  public static ResourceLocation id(String path) {
    return ResourceLocation.tryBuild(MOD_ID, path);
  }

  public static ResourceLocation of(String name) {
    return ResourceLocation.fromNamespaceAndPath(MOD_ID, name);
  }

public static final ResourceKey<DimensionType> EDEN_RING_TYPE_KEY = ResourceKey.create(Registries.DIMENSION_TYPE, C.mk(MOD_ID));
public static final ResourceKey<Level> EDEN_RING_KEY = ResourceKey.create(Registries.DIMENSION, C.mk(MOD_ID));

  public EdenRing(IEventBus modBus) {
    BlockRegistry.forMod(C).setInitializer(EdenRing::initializeContent);
    ItemRegistry.forMod(C).setInitializer(EdenRing::initializeContent);
    BlockRegistry.hook(modBus);
    ItemRegistry.hook(modBus);
    modBus.addListener(RegisterEvent.class, EdenRing::onRegister);
    modBus.addListener(EdenEntities::registerAttributes);
    WorldConfig.registerMod(C);

    EdenSounds.init(modBus);
    EdenBlockEntities.init(modBus);
    EdenParticles.init(modBus);
    ENTITY_TYPES.register(modBus);
    BIOME_SOURCES.register("biome_source", () -> EdenBiomeSource.CODEC);
    BIOME_SOURCES.register(modBus);

    NeoForge.EVENT_BUS.addListener(EdenRing::onLootTableLoad);

    if (DatagenModLoader.isRunningDataGen()) {
      EdenRingDatagen datagen = new EdenRingDatagen();
      modBus.addListener(datagen::onGatherData);
    }
  }

  private static void onRegister(RegisterEvent event) {
    if (event.getRegistryKey().equals(Registries.BLOCK)) {
      initializeContent();
    }
    else if (event.getRegistryKey().equals(Registries.PARTICLE_TYPE)) {
      EdenBlocks.finishInitialization();
    }
  }

  private static void initializeContent() {
    if (contentInitialized) {
      return;
    }
    contentInitialized = true;

    GeneratorOptions.init();
    EdenBlocks.init();
    EdenBiomes.register();
    EdenPaintings.init();
    EdenEntities.init();
    EdenItems.init();
    EdenFeatures.register();
    EdenCreativeTabs.register();
    // EdenRecipes.register(); Use data generation
    EdenParticles.ensureStaticallyLoadedServerside();
    Configs.saveConfigs();
    EdenPortal.init();

    DataFixerAPI.registerPatch(() -> new ForcedLevelPatch(C, new Version("0.2.0")) {
      @Override
      protected Boolean runLevelDatPatch(CompoundTag root, MigrationProfile profile) {
        CompoundTag worldGenSettings = root.getCompound("Data").getCompound("WorldGenSettings");
        CompoundTag dimensions = worldGenSettings.getCompound("dimensions");
        String dimensionKey = EDEN_RING_KEY.location().toString();

        if (!dimensions.contains(dimensionKey)) {
          long seed = worldGenSettings.getLong("seed");
          CompoundTag dimRoot = new CompoundTag();
          dimensions.put(dimensionKey, dimRoot);
          dimRoot.putString("type", dimensionKey);

          CompoundTag generator = new CompoundTag();
          dimRoot.put("generator", generator);

          generator.putString("settings", "minecraft:floating_islands");
          generator.putString("type", "minecraft:noise");
          generator.putLong("seed", seed);

          CompoundTag biomeSource = new CompoundTag();
          generator.put("biome_source", biomeSource);
          biomeSource.putString("type", "edenring:biome_source");

          return true;
        }
        else {
          CompoundTag dimRoot = dimensions.getCompound(dimensionKey);
          CompoundTag generator = dimRoot.getCompound("generator");
          String settings = generator.getString("settings");
          if (!settings.equals("minecraft:floating_islands")) {
            generator.putString("settings", "minecraft:floating_islands");
            return true;
          }
        }

        return false;
      }
    });
  }

  private static final ResourceLocation[] POSSIBLE_LOOT_LOCATIONS = new ResourceLocation[] {
    ResourceLocation.parse("chests/end_city_treasure"),
    ResourceLocation.parse("chests/buried_treasure"),
    ResourceLocation.parse("chests/desert_pyramid"),
    ResourceLocation.parse("chests/jungle_temple"),
    ResourceLocation.parse("chests/pillager_outpost"),
    ResourceLocation.parse("chests/shipwreck_treasure"),
    ResourceLocation.parse("chests/simple_dungeon")
  };

  private static void onLootTableLoad(LootTableLoadEvent event) {
    for (ResourceLocation resourceLocation: POSSIBLE_LOOT_LOCATIONS) {
      if (event.getName().equals(resourceLocation)) {
        LootPool.Builder builder = LootPool.lootPool();
        builder.setRolls(ConstantValue.exactly(1));
        builder.when(LootItemRandomChanceCondition.randomChance(0.4f));
        builder.add(LootItem.lootTableItem(EdenItems.GUIDE_BOOK));
        event.getTable().addPool(builder.build());
        break;
      }
    }
  }

public static ResourceLocation makeID(String path) {
  return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
}
}