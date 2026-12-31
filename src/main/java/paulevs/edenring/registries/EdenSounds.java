package paulevs.edenring.registries;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import paulevs.edenring.EdenRing;

public class EdenSounds {
	private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, EdenRing.MOD_ID);

	public static final SoundEvent BLOCK_ELECTRIC = register("block", "electric");
	public static final Holder<SoundEvent> MUSIC_COMMON = registerForHolder("music", "common");

	public static final Holder<SoundEvent> AMBIENCE_BRAINSTORM = registerForHolder("ambience", "brainstorm");
	public static final Holder<SoundEvent> AMBIENCE_GOLDEN_FOREST = registerForHolder("ambience", "golden_forest");
	public static final Holder<SoundEvent> AMBIENCE_LAKESIDE_DESSERT = registerForHolder("ambience", "lakeside_dessert");
	public static final Holder<SoundEvent> AMBIENCE_MYCOTIC_FOREST = registerForHolder("ambience", "mycotic_forest");
	public static final Holder<SoundEvent> AMBIENCE_PULSE_FOREST = registerForHolder("ambience", "pulse_forest");
	public static final Holder<SoundEvent> AMBIENCE_WIND_VALLEY = registerForHolder("ambience", "wind_valley");

	public static final SoundEvent DISKWING_AMBIENT = register("entity", "diskwing", "ambient");
	public static final SoundEvent DISKWING_DAMAGE = register("entity", "diskwing", "damage");
	public static final SoundEvent METAL_SPONGE_SOAK = register("block", "metal_sponge", "soak");

	private static SoundEvent register(String... path) {
		StringBuilder builder = new StringBuilder(EdenRing.MOD_ID);
		for (String part: path) {
			builder.append('.');
			builder.append(part);
		}
		String id = builder.toString();
		var key = EdenRing.makeID(id);
		SoundEvent sound = SoundEvent.createVariableRangeEvent(key);
		SOUNDS.register(id, () -> sound);
		return sound;
	}

	private static Holder<SoundEvent> registerForHolder(String... path) {
		StringBuilder builder = new StringBuilder(EdenRing.MOD_ID);
		for (String part: path) {
			builder.append('.');
			builder.append(part);
		}
		String id = builder.toString();
		var key = EdenRing.makeID(id);
		return SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(key));
	}

	public static void init(IEventBus modBus) {
		SOUNDS.register(modBus);
	}
}