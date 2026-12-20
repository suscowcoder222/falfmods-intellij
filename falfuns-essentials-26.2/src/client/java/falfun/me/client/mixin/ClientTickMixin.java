package falfun.me.client.mixin;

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
    }
}