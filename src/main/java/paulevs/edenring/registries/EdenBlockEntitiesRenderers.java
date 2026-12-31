package paulevs.edenring.registries;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import paulevs.edenring.blocks.entities.renderers.EdenPortalBlockEntityRenderer;

@OnlyIn(Dist.CLIENT)
public class EdenBlockEntitiesRenderers {
	public static void register(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(EdenBlockEntities.EDEN_PORTAL.get(), context -> new EdenPortalBlockEntityRenderer<>(context));
	}
}