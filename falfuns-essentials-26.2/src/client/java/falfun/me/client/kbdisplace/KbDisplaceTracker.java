package falfun.me.client.kbdisplace;

/**
 * Tracks attack timing for KB displacement feedback.
 * Minecraft gives 10 ticks of hurt resistance after a hit.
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
    }
}