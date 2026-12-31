package paulevs.edenring.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.betterx.bclib.client.BCLibClient;
import org.betterx.bclib.interfaces.ItemModelProvider;
import org.betterx.bclib.interfaces.RuntimeBlockModelProvider;
import paulevs.edenring.EdenRing;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {
	@Unique
	private static final ResourceLocation RUNTIME_MODELS_MARKER = ResourceLocation.fromNamespaceAndPath(EdenRing.MOD_ID, "runtime_models_marker");

	@Shadow @Final private Map<ResourceLocation, UnbakedModel> unbakedCache;
	@Shadow @Final private Map<ModelResourceLocation, UnbakedModel> topLevelModels;
	@Shadow @Final private UnbakedModel missingModel;

	@Shadow
	abstract UnbakedModel getModel(ResourceLocation location);

	@Shadow
	private void registerModelAndLoadDependencies(ModelResourceLocation location, UnbakedModel model) {}

	@Inject(method = "getModel", at = @At("HEAD"), cancellable = true)
	private void edenring$runtimeModel(ResourceLocation location, CallbackInfoReturnable<UnbakedModel> cir) {
		if (!this.unbakedCache.containsKey(RUNTIME_MODELS_MARKER))
			this.edenring$prepareRuntimeModels();
		UnbakedModel cached = this.unbakedCache.get(location);
		if (cached != null) {
			cir.setReturnValue(cached);
			return;
		}
		UnbakedModel custom = BCLibClient.lazyModelbakery().getBlockModel(location);
		if (custom != null) {
			this.unbakedCache.put(location, custom);
			for (ResourceLocation dependency : custom.getDependencies()) {
				this.getModel(dependency);
			}
			cir.setReturnValue(custom);
			return;
		}
		if (!location.getPath().startsWith("item/")) {
			return;
		}
		ResourceLocation itemId = ResourceLocation.fromNamespaceAndPath(location.getNamespace(), location.getPath().substring(5));
		if (edenring$hasStaticItemModel(itemId)) {
			return;
		}
		Item item = BuiltInRegistries.ITEM.get(itemId);
		ItemModelProvider provider = null;
		if (item instanceof ItemModelProvider itemProvider) {
			provider = itemProvider;
		} else if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof ItemModelProvider blockProvider) {
			provider = blockProvider;
		}
		if (provider == null) {
			return;
		}
		BlockModel model = provider.getItemModel(itemId);
		if (model == null) {
			return;
		}
		this.unbakedCache.put(location, model);
		for (ResourceLocation dependency : model.getDependencies()) {
			this.getModel(dependency);
		}
		cir.setReturnValue(model);
	}

	@Unique
    private void edenring$prepareRuntimeModels() {
		this.unbakedCache.put(RUNTIME_MODELS_MARKER, this.missingModel);
		for (Block block : BuiltInRegistries.BLOCK) {
			if (!(block instanceof RuntimeBlockModelProvider provider)) {
				continue;
			}
			ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);
			if (!edenring$hasStaticBlockState(blockId)) {
				for (BlockState state : block.getStateDefinition().getPossibleStates()) {
					ModelResourceLocation stateId = BlockModelShaper.stateToModelLocation(blockId, state);
					provider.getModelVariant(stateId, state, this.unbakedCache);
				}
			}
			if (!edenring$hasStaticItemModel(blockId)) {
				ResourceLocation itemLocation = blockId.withPrefix("item/");
				if (!this.unbakedCache.containsKey(itemLocation)) {
					BlockModel itemModel = provider.getItemModel(blockId);
					if (itemModel != null) {
						this.unbakedCache.put(itemLocation, itemModel);
					}
				}
			}
		}
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void edenring$registerRuntimeModels(
			BlockColors blockColors,
			ProfilerFiller profiler,
			Map<ResourceLocation, BlockModel> modelResources,
			Map<ResourceLocation, List<BlockStateModelLoader.LoadedJson>> blockStateResources,
			CallbackInfo ci
	) {
		for (Block block : BuiltInRegistries.BLOCK) {
			if (!(block instanceof RuntimeBlockModelProvider provider)) {
				continue;
			}
			ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);
			for (BlockState state : block.getStateDefinition().getPossibleStates()) {
				ModelResourceLocation stateId = BlockModelShaper.stateToModelLocation(blockId, state);
				UnbakedModel existing = this.topLevelModels.get(stateId);
				if (existing != null && existing != this.missingModel) {
					continue;
				}
				UnbakedModel model = provider.getModelVariant(stateId, state, this.unbakedCache);
				if (model == null) {
					continue;
				}
				this.registerModelAndLoadDependencies(stateId, model);
				model.resolveParents(this::getModel);
			}
		}
	}

	@Unique
    private static boolean edenring$hasStaticBlockState(ResourceLocation blockId) {
		return edenring$hasStaticResource("blockstates/" + blockId.getPath() + ".json", blockId);
	}

	@Unique
    private static boolean edenring$hasStaticItemModel(ResourceLocation itemId) {
		return edenring$hasStaticResource("models/item/" + itemId.getPath() + ".json", itemId);
	}

	@Unique
    private static boolean edenring$hasStaticResource(String path, ResourceLocation id) {
		ResourceLocation resourceId = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), path);
		return Minecraft.getInstance().getResourceManager().getResource(resourceId).isPresent();
	}
}