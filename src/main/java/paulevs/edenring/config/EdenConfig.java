package paulevs.edenring.config;

import org.betterx.bclib.config.Config;
import org.betterx.bclib.config.ConfigKey;
import paulevs.edenring.EdenRing;

public class EdenConfig extends Config {
	private static final ConfigKey PORTAL_CREATION = new ConfigKey("portalCreation", "world");

	public EdenConfig() {
		super(EdenRing.MOD_ID, "main");
	}

	@Override
	protected void registerEntries() {
		getBoolean(PORTAL_CREATION, true);
	}

	public boolean portalCreation() {
		return getBoolean(PORTAL_CREATION, true);
	}
}