package paulevs.edenring.client.environment;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import paulevs.edenring.client.environment.renderers.EdenCloudRenderer;
import paulevs.edenring.client.environment.renderers.EdenSkyRenderer;
import paulevs.edenring.client.environment.renderers.EdenWeatherRenderer;

public class EdenDimensionEffects extends DimensionSpecialEffects {
	private final EdenSkyRenderer skyRenderer = new EdenSkyRenderer();
	private final EdenCloudRenderer cloudRenderer = new EdenCloudRenderer();
	private final EdenWeatherRenderer weatherRenderer = new EdenWeatherRenderer();

	public EdenDimensionEffects() {
		super(192.0F, true, SkyType.NORMAL, false, false);
	}

	@Override
	public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float partialTick) {
		float f = partialTick * 0.94F + 0.06F;
		float f1 = partialTick * 0.91F + 0.09F;
		return fogColor.multiply(f, f, f1);
	}

	@Override
	public boolean isFoggyAt(int x, int y) {
		return false;
	}

	@Override
	public boolean renderSky(ClientLevel level, int ticks, float partialTick, Matrix4f modelViewMatrix, Camera camera, Matrix4f projectionMatrix, boolean isFoggy, Runnable setupFog) {
		skyRenderer.render(level, ticks, partialTick, modelViewMatrix, camera, projectionMatrix, isFoggy, setupFog);
		return true;
	}

	@Override
	public boolean renderClouds(ClientLevel level, int ticks, float partialTick, PoseStack poseStack, double camX, double camY, double camZ, Matrix4f modelViewMatrix, Matrix4f projectionMatrix) {
		cloudRenderer.render(level, partialTick, poseStack);
		return true;
	}

	@Override
	public boolean renderSnowAndRain(ClientLevel level, int ticks, float partialTick, LightTexture lightTexture, double camX, double camY, double camZ) {
		weatherRenderer.render(level, partialTick, lightTexture);
		return true;
	}
}