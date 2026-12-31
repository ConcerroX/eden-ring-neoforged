package paulevs.edenring.client;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import paulevs.edenring.EdenRing;
import paulevs.edenring.client.environment.EdenDimensionEffects;
import paulevs.edenring.config.Configs;
import paulevs.edenring.registries.EdenBlockEntitiesRenderers;
import paulevs.edenring.registries.EdenEntitiesRenderers;
import paulevs.edenring.registries.EdenParticleFactories;

@Mod(value = EdenRing.MOD_ID, dist = Dist.CLIENT)
public class EdenRingClient {
	public static final EdenClientConfig CLIENT_CONFIG = new EdenClientConfig();
	private static boolean hasIris;

	public EdenRingClient(IEventBus modBus) {
		modBus.addListener(this::registerDimensionEffects);
		modBus.addListener(EdenBlockEntitiesRenderers::register);
		modBus.addListener(EdenEntitiesRenderers::register);
		modBus.addListener(EdenEntitiesRenderers::registerLayerDefinitions);
		modBus.addListener(EdenParticleFactories::register);
		Configs.CLIENT_CONFIG.saveChanges();
		hasIris = ModList.get().isLoaded("iris");
	}

	private void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
		event.register(ResourceLocation.fromNamespaceAndPath(EdenRing.MOD_ID, "eden"), new EdenDimensionEffects());
	}

	public static boolean hasIris() {
		return hasIris;
	}
}