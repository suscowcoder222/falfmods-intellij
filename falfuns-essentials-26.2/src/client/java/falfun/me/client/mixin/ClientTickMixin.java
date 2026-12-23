package falfun.me.client.mixin;

import falfun.me.client.FalfunsEssentialsClient;
import falfun.me.client.HudConfig;
import falfun.me.client.autoclicker.AutoClicker;
import falfun.me.client.kbdisplace.KbDisplaceHudWrapper;
import falfun.me.client.kbdisplace.KbDisplacePopupOverlay;
import falfun.me.client.kbdisplace.KbDisplaceTracker;
import falfun.me.client.armor.ArmorHudOverlay;
import falfun.me.client.mending.MendIqOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class ClientTickMixin {

    @Inject(
        method = "tick",
        at = @At("HEAD")
    )
    private void onClientTick(CallbackInfo ci) {
        KbDisplaceTracker.INSTANCE.tick();
        AutoClicker.INSTANCE.onTick();

        // Handle keybinds
        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null) return;

        if (FalfunsEssentialsClient.noRedstoneDropsKey != null
            && FalfunsEssentialsClient.noRedstoneDropsKey.consumeClick()) {
            cfg.noRedstoneDrops = !cfg.noRedstoneDrops;
        }

        if (FalfunsEssentialsClient.toggleHudsKey != null
            && FalfunsEssentialsClient.toggleHudsKey.consumeClick()) {
            // Toggle all HUDs on/off
            boolean anyVisible = !ArmorHudOverlay.POSITION.isHidden()
                || !MendIqOverlay.POSITION.isHidden()
                || !KbDisplacePopupOverlay.POSITION.isHidden();
            boolean newHidden = anyVisible; // hide if any visible, show if all hidden
            ArmorHudOverlay.POSITION.setHidden(newHidden);
            MendIqOverlay.POSITION.setHidden(newHidden);
            KbDisplacePopupOverlay.POSITION.setHidden(newHidden);
        }

        if (FalfunsEssentialsClient.openConfigKey != null
            && FalfunsEssentialsClient.openConfigKey.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                try {
                    Class<?> oneConfig = Class.forName("org.polyfrost.oneconfig.api.ui.v1.OneConfig");
                    var method = oneConfig.getMethod("openModConfigScreen", String.class);
                    Screen screen = (Screen) method.invoke(null, "falfuns-essentials");
                    if (screen != null) mc.setScreen(screen);
                } catch (Exception e) {
                    // OneConfig not available
                }
            }
        }
    }
}