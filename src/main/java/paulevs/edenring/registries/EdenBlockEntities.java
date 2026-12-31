package paulevs.edenring.registries;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import paulevs.edenring.EdenRing;
import paulevs.edenring.blocks.entities.EdenPortalBlockEntity;

public class EdenBlockEntities {
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EdenRing.MOD_ID);

	public final static DeferredHolder<BlockEntityType<?>, BlockEntityType<EdenPortalBlockEntity>> EDEN_PORTAL = BLOCK_ENTITIES.register(
			"eden_portal",
			() -> BlockEntityType.Builder.of(EdenPortalBlockEntity::new, EdenBlocks.PORTAL_CENTER).build(null)
	);

	public static void init(IEventBus modBus) {
		BLOCK_ENTITIES.register(modBus);
	}
}