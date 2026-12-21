package falfun.me.client;

import org.polyfrost.oneconfig.api.config.v1.Category;
import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.ConfigEntrypoint;

/**
 * Registers the Falfun's Essentials config screen in OneConfig.
 * Uses OneConfig V1's ConfigEntrypoint system (registered via oneconfig:config entrypoint).
 */
public class OneConfigSetup implements ConfigEntrypoint {

    @Override
    public void init() {
        // Configs are created via annotations on fields extending Config
        new FalfunsEssentialsConfig();
    }

    public static class FalfunsEssentialsConfig extends Config {
        public FalfunsEssentialsConfig() {
            super("falfuns-essentials", "/assets/falfuns-essentials/icon.png",
                "Falfun's Essentials", Category.HUD);
            initialize();
        }
    }
}