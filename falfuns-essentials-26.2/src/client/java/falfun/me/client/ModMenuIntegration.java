package falfun.me.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/**
 * ModMenu integration — opens the OneConfig screen when clicked,
 * or a placeholder if OneConfig isn't available.
 */
public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            try {
                // Try to open OneConfig screen for our mod
                Class<?> oneConfigClass = Class.forName("org.polyfrost.oneconfig.api.ui.v1.OneConfig");
                var method = oneConfigClass.getMethod("getModConfigScreen", String.class, Screen.class);
                Object result = method.invoke(null, "falfuns-essentials", parent);
                if (result instanceof Screen) return (Screen) result;
            } catch (Exception e) {
                // OneConfig not available
            }
            // Fallback: return parent screen (no config)
            return parent;
        };
    }
}