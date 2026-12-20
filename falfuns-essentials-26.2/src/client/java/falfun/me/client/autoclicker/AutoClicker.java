package falfun.me.client.autoclicker;

import falfun.me.client.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Auto AFK clicker — attacks entities at a configurable interval.
 * Reads enabled/interval from {@link HudConfig}.
 * Called every client tick from the mixin.
 */
public class AutoClicker {
    public static final AutoClicker INSTANCE = new AutoClicker();

    private int tickCounter = 0;

    private AutoClicker() {}

    /** Called every client tick */
    public void onTick() {
        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null || !cfg.autoClickerEnabled) return;

        float intervalTicks = cfg.autoClickerInterval * 20f; // seconds → ticks
        if (intervalTicks < 1f) intervalTicks = 1f;

        tickCounter++;
        if (tickCounter < intervalTicks) return;
        tickCounter = 0;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.gameMode == null) return;

        // Attack whatever the player is looking at
        HitResult hit = client.hitResult;
        if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
            Entity target = ((EntityHitResult) hit).getEntity();
            if (target instanceof LivingEntity) {
                client.gameMode.attack(client.player, target);
                client.player.swing(client.player.getUsedItemHand());
            }
        } else {
            // Swing even if nothing is targeted — might still hit nearby mobs
            client.player.swing(client.player.getUsedItemHand());
        }
    }

    public void reset() {
        tickCounter = 0;
    }
}