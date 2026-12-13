package falfun.me.client;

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
    private long lastAttackTime = -1;

    private KbDisplaceTracker() {}

    /** Called when the player attacks an entity */
    public void onAttack() {
        hasHit = true;
        lastHitTickOffset = ticksSinceLastAttack;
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

    /** Reset for a new target */
    public void reset() {
        ticksSinceLastAttack = 0;
        lastHitTickOffset = 0;
        hasHit = false;
    }
}