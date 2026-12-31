package paulevs.datagen;

import net.minecraft.core.RegistrySetBuilder;
import org.betterx.wover.core.api.ModCore;
import org.betterx.wover.datagen.api.PackBuilder;
import org.betterx.wover.datagen.api.WoverDataGenEntryPoint;
import org.betterx.wover.datagen.api.provider.AutoBlockLootProvider;
import paulevs.datagen.recipes.EdenRingRecipeDataProvider;
import paulevs.datagen.worldgen.EdenRingBiomesDataProvider;
import paulevs.datagen.worldgen.EdenRingFeaturesDataProvider;
import paulevs.edenring.EdenRing;

public class EdenRingDatagen extends WoverDataGenEntryPoint {
    @Override
    protected ModCore modCore() {
        return EdenRing.C;
    }

    @Override
    protected void onInitializeProviders(PackBuilder globalPack) {
        EdenRingBiomesDataProvider.ensureStaticallyLoaded();

        globalPack.addMultiProvider(EdenRingBiomesDataProvider::new);
        globalPack.addMultiProvider(EdenRingFeaturesDataProvider::new);
        globalPack.addProvider(EdenRingBlockTagDataProvider::new);
        globalPack.addProvider(EdenRingItemTagDataProvider::new);
        globalPack.addProvider(EdenRingModelProvider::new);
        globalPack.addProvider(modCore -> (output, registries, existingFileHelper) ->
                new EdenRingRecipeDataProvider(output, registries));
        globalPack.addProvider(AutoBlockLootProvider::new);
    }

    @Override
    protected void onBuildRegistry(RegistrySetBuilder registryBuilder) {
        super.onBuildRegistry(registryBuilder);
    }
}