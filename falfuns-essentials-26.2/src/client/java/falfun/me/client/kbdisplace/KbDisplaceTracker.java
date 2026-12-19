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

    private int ticksSinceLastAttack = 0;
    private int lastHitTickOffset = 0;
    private boolean hasHit = false;
    private long lastHitTime = 0;

    private static final long RECENT_HIT_DURATION_MS = 2500;

    private KbDisplaceTracker() {}

    /** Called when the player attacks an entity */
    public void onAttack() {
        hasHit = true;
        lastHitTickOffset = ticksSinceLastAttack;
        lastHitTime = System.currentTimeMillis();
        ticksSinceLastAttack = 0;
    }

    /** Called every client tick (20x/sec) */
    public void tick() {
        ticksSinceLastAttack++;
    }

    /** Current tick since last attack */
    public int getTicksSinceLastAttack() {
        return ticksSinceLastAttack;
    }

    /** Tick offset of the last hit (compared to optimal) */
    public int getLastHitOffset() {
        return lastHitTickOffset - OPTIMAL_TICK;
    }

    /** Whether the last hit was in the optimal window */
    public boolean wasLastHitGood() {
        return hasHit && Math.abs(lastHitTickOffset - OPTIMAL_TICK) <= GOOD_WINDOW;
    }

    /** Whether the player has attacked at least once */
    public boolean hasEverHit() {
        return hasHit;
    }

    /** Timestamp of the last hit in millis */
    public long getLastHitTime() {
        return lastHitTime;
    }

    /** Whether the player hit recently (within RECENT_HIT_DURATION_MS) */
    public boolean isRecentlyHit() {
        return hasHit && (System.currentTimeMillis() - lastHitTime) < RECENT_HIT_DURATION_MS;
    }

    /** Reset for a new target */
    public void reset() {
        ticksSinceLastAttack = 0;
        lastHitTickOffset = 0;
        hasHit = false;
        lastHitTime = 0;
    }
}
