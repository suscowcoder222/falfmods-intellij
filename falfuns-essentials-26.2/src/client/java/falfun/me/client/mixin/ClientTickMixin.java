package falfun.me.client.mixin;

import falfun.me.client.FalfunsEssentialsClient;
import falfun.me.client.HudConfig;
import falfun.me.client.autoclicker.AutoClicker;
import falfun.me.client.kbdisplace.KbDisplaceTracker;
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
        if (FalfunsEssentialsClient.noRedstoneDropsKey != null
            && FalfunsEssentialsClient.noRedstoneDropsKey.consumeClick()) {
            HudConfig cfg = HudConfig.INSTANCE;
            if (cfg != null) {
                cfg.noRedstoneDrops = !cfg.noRedstoneDrops;
            }
        }
    }
}