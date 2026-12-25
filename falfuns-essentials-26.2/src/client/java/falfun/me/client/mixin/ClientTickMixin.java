package falfun.me.client.mixin;

import falfun.me.client.FalfunsEssentialsClient;
import falfun.me.client.HudConfig;
import falfun.me.client.autoclicker.AutoClicker;
import falfun.me.client.kbdisplace.KbDisplacePopupOverlay;
import falfun.me.client.kbdisplace.KbDisplaceTracker;
import falfun.me.client.armor.ArmorHudOverlay;
import falfun.me.client.mending.MendIqOverlay;
import falfun.me.client.notes.FalfunDocsScreen;
import net.minecraft.client.Minecraft;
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

        // Sync OneConfig changes to HudConfig every ~2 seconds (40 ticks)
        if (Minecraft.getInstance().player != null
            && Minecraft.getInstance().player.tickCount % 40 == 0) {
            cfg.syncFromOneConfig();
        }

        if (FalfunsEssentialsClient.noRedstoneDropsKey != null
            && FalfunsEssentialsClient.noRedstoneDropsKey.consumeClick()) {
            cfg.noRedstoneDrops = !cfg.noRedstoneDrops;
        }

        if (FalfunsEssentialsClient.toggleHudsKey != null
            && FalfunsEssentialsClient.toggleHudsKey.consumeClick()) {
            boolean anyVisible = !ArmorHudOverlay.POSITION.isHidden()
                || !MendIqOverlay.POSITION.isHidden()
                || !KbDisplacePopupOverlay.POSITION.isHidden();
            boolean newHidden = anyVisible;
            ArmorHudOverlay.POSITION.setHidden(newHidden);
            MendIqOverlay.POSITION.setHidden(newHidden);
            KbDisplacePopupOverlay.POSITION.setHidden(newHidden);
        }

        if (FalfunsEssentialsClient.toggleSignBannerKey != null
            && FalfunsEssentialsClient.toggleSignBannerKey.consumeClick()) {
            cfg.signBannerEnabled = !cfg.signBannerEnabled;
            // Sync back to OneConfig so the toggle switch updates
            var oneCfg = falfun.me.client.OneConfigSetup.FalfunsEssentialsConfig.INSTANCE;
            if (oneCfg != null) oneCfg.signBannerEnabled = cfg.signBannerEnabled;
        }

        if (FalfunsEssentialsClient.openFalfunDocsKey != null
            && FalfunsEssentialsClient.openFalfunDocsKey.consumeClick()) {
            FalfunDocsScreen.open();
        }

    }
}