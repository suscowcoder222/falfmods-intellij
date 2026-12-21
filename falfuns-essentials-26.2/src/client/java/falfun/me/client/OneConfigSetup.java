package falfun.me.client;

import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.ConfigEntrypoint;

/**
 * Registers the Falfun's Essentials config screen in OneConfig.
 */
public class OneConfigSetup implements ConfigEntrypoint {

    @Override
    public void registerConfigs(ConfigEntrypoint.Context context) {
        context.register(new FalfunsEssentialsConfig());
    }

    public static class FalfunsEssentialsConfig extends Config {
        public FalfunsEssentialsConfig() {
            super("falfuns-essentials", "/assets/falfuns-essentials/icon.png",
                "Falfun's Essentials", null);
        }
    }
}