package paulevs.edenring.registries;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import paulevs.edenring.EdenRing;

public class EdenParticles {
	private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, EdenRing.MOD_ID);

	public static final SimpleParticleType AURITIS_LEAF_PARTICLE = register("auritis_leaf_particle");
	public static final SimpleParticleType WIND_PARTICLE = register("wind_particle");
	public static final SimpleParticleType YOUNG_VOLVOX = register("young_volvox");

	private static SimpleParticleType register(String name) {
		SimpleParticleType particle = new SimpleParticleType(false);
		PARTICLES.register(name, () -> particle);
		return particle;
	}

	public static void init(IEventBus modBus) {
		PARTICLES.register(modBus);
	}

	public static void ensureStaticallyLoadedServerside() {
	}
}