package falfun.me.client.kbdisplace;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Tracks attack timing for KB displacement feedback.
 * Detects attacks by checking the attack key state each tick — no mixin needed.
 * Optimal KB displacement = hitting at tick 10 (exactly when i-frames end).
 */
public class KbDisplaceTracker {
    public static final KbDisplaceTracker INSTANCE = new KbDisplaceTracker();

    // Optimal tick window: hitting at tick 10 is perfect
    public static final int OPTIMAL_TICK = 10;
    public static final int GOOD_WINDOW = 2; // ticks ± optimal for "good"
    public static final int MIN_TICK_THRESHOLD = 5; // minimum ticks for valid displacement

    private int ticksSinceLastAttack = 0;
    private int lastHitTickOffset = 0;
    private int hitStreak = 0;
    private boolean hasHit = false;
    private long lastHitTime = 0;
    private int lastNTicks = 0;
    private boolean validDisplacement = false;
    private boolean wasKeyDown = false;

    private static final long RECENT_HIT_DURATION_MS = 2500;

    private KbDisplaceTracker() {}

    public void onAttack() {
        hasHit = true;
        lastHitTickOffset = ticksSinceLastAttack;
        lastNTicks = ticksSinceLastAttack;
        lastHitTime = System.currentTimeMillis();

        // Only count hits within the meaningful displacement range (5-20 ticks)
        validDisplacement = ticksSinceLastAttack >= MIN_TICK_THRESHOLD && ticksSinceLastAttack <= 20;

        if (validDisplacement && wasLastHitGood()) {
            hitStreak++;
        } else {
            hitStreak = 0;
        }

        ticksSinceLastAttack = 0;
    }

    public void tick() {
        ticksSinceLastAttack++;

        // Detect entity attack only (not block breaking)
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.options != null) {
            boolean isDown = mc.options.keyAttack.isDown();
            if (isDown && !wasKeyDown) {
                // Only count as attack if targeting an entity, not a block
                HitResult hit = mc.hitResult;
                if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
                    onAttack();
                }
            }
            wasKeyDown = isDown;
        }
    }

    public int getTicksSinceLastAttack() {
        return ticksSinceLastAttack;
    }

    public int getLastHitOffset() {
        return lastHitTickOffset - OPTIMAL_TICK;
    }

    public boolean wasLastHitGood() {
        return hasHit && Math.abs(lastHitTickOffset - OPTIMAL_TICK) <= GOOD_WINDOW;
    }

    public boolean hasEverHit() {
        return hasHit;
    }

    public long getLastHitTime() {
        return lastHitTime;
    }

    public boolean isRecentlyHit() {
        return hasHit && validDisplacement && (System.currentTimeMillis() - lastHitTime) < RECENT_HIT_DURATION_MS;
    }

    /** Whether the last hit was a valid displacement attempt (5-20 ticks) */
    public boolean isValidDisplacement() {
        return validDisplacement;
    }

    /** Streak of consecutive good hits */
    public int getHitStreak() {
        return hitStreak;
    }

    /** The tick count at the moment of the last hit */
    public int getLastNTicks() {
        return lastNTicks;
    }

    public void reset() {
        ticksSinceLastAttack = 0;
        lastHitTickOffset = 0;
        hitStreak = 0;
        hasHit = false;
        lastHitTime = 0;
        lastNTicks = 0;
        validDisplacement = false;
        wasKeyDown = false;
    }
}