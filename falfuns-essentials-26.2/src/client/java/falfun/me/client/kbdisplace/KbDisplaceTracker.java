package falfun.me.client.kbdisplace;

import falfun.me.client.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Advanced KB Displace Detector with state machine.
 * Tracks mouse flicks, attack timing, and entity targeting to
 * detect successful/failed KB displacement attempts.
 *
 * States: IDLE -> ATTEMPT_ARMED -> HIT_EVALUATED -> DISPLAYING -> IDLE
 */
public class KbDisplaceTracker {
    public static final KbDisplaceTracker INSTANCE = new KbDisplaceTracker();

    // Configurable thresholds
    public static final float MIN_FLICK_DEGREES = 15.0f; // minimum yaw change to count as flick
    public static final int ATTEMPT_WINDOW_TICKS = 8;    // ticks after flick to accept a hit
    public static final int IDEAL_TICKS = 2;              // target flick-to-hit ticks
    public static final int DISPLAY_DURATION_TICKS = 40;  // how long to show result (2 seconds)
    public static final float MIN_ANGULAR_SPEED = 60.0f;  // degrees/sec minimum for flick

    // State machine
    public enum State { IDLE, ATTEMPT_ARMED, HIT_EVALUATED, DISPLAYING }
    private State state = State.IDLE;

    // Flick detection state
    private float prevYaw = 0f;
    private float prevPitch = 0f;
    private boolean hasPrevAngles = false;

    // Attempt tracking
    private int attemptStartTick = 0;
    private float peakYawDelta = 0f;
    private float peakAngularSpeed = 0f;
    private boolean flickDetected = false;

    // Hit tracking
    private int hitTick = 0;
    private boolean hitConnected = false;
    private boolean targetWasValid = false;

    // Result state
    private boolean lastAttemptSuccess = false;
    private int lastTicksSlow = 0;
    private int lastFlickToHitTicks = 0;
    private float lastPeakYaw = 0f;
    private int displayTimer = 0;
    private long lastResultTime = 0;

    // General tick tracking (for legacy compatibility)
    private int ticksSinceLastAttack = 0;
    private int lastHitTickOffset = 0;
    private boolean hasHit = false;
    private long lastHitTime = 0;
    private boolean wasKeyDown = false;

    private static final long RECENT_HIT_DURATION_MS = 2500;

    private KbDisplaceTracker() {}

    /**
     * Main tick method — called every client tick.
     * Handles flick detection, attack detection, and state transitions.
     */
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options == null) return;

        HudConfig cfg = HudConfig.INSTANCE;
        if (cfg == null || !cfg.kbDisplaceEnabled) {
            // Reset state when disabled
            if (state != State.IDLE) reset();
            return;
        }
        float minFlick = cfg != null ? cfg.minFlickDegrees : MIN_FLICK_DEGREES;
        int attemptWindow = cfg != null ? cfg.attemptWindowTicks : ATTEMPT_WINDOW_TICKS;
        int idealTicks = cfg != null ? cfg.idealTicks : IDEAL_TICKS;

        ticksSinceLastAttack++;

        // --- Flick Detection ---
        float currentYaw = mc.player.getYRot();
        float currentPitch = mc.player.getXRot();

        if (hasPrevAngles) {
            float deltaYaw = Math.abs(currentYaw - prevYaw);
            // Handle wrapping at 360
            if (deltaYaw > 180f) deltaYaw = 360f - deltaYaw;
            float deltaPitch = Math.abs(currentPitch - prevPitch);
            float angularSpeed = (float) Math.sqrt(deltaYaw * deltaYaw + deltaPitch * deltaPitch);

            // Detect flick: rapid yaw change above threshold
            if (deltaYaw >= minFlick && state == State.IDLE) {
                flickDetected = true;
                attemptStartTick = ticksSinceLastAttack;
                peakYawDelta = deltaYaw;
                peakAngularSpeed = angularSpeed;
                state = State.ATTEMPT_ARMED;
            }

            // Track peak values during attempt window
            if (state == State.ATTEMPT_ARMED) {
                if (deltaYaw > peakYawDelta) peakYawDelta = deltaYaw;
                if (angularSpeed > peakAngularSpeed) peakAngularSpeed = angularSpeed;

                // Timeout: flick window expired without hit
                int ticksSinceFlick = ticksSinceLastAttack - attemptStartTick;
                if (ticksSinceFlick > attemptWindow) {
                    // Failed attempt — flick but no hit
                    recordResult(false, ticksSinceFlick, 0, peakYawDelta);
                    state = State.DISPLAYING;
                }
            }
        }

        prevYaw = currentYaw;
        prevPitch = currentPitch;
        hasPrevAngles = true;

        // --- Attack Detection (entity only, within range) ---
        boolean isDown = mc.options.keyAttack.isDown();
        if (isDown && !wasKeyDown) {
            HitResult hit = mc.hitResult;
            if (hit instanceof EntityHitResult entityHit) {
                var target = entityHit.getEntity();
                // Only count if entity is alive, attackable, and within reach
                if (target != null && target.isAlive() && !target.isInvulnerable()) {
                    double dist = mc.player.distanceToSqr(target);
                    double reach = mc.player.isCreative() || mc.player.isSpectator() ? 5.0 : 3.0;
                    if (dist <= reach * reach) {
                        onAttack();
                    }
                }
            }
        }
        wasKeyDown = isDown;

        // --- Display timer ---
        if (state == State.DISPLAYING) {
            displayTimer++;
            if (displayTimer > DISPLAY_DURATION_TICKS) {
                reset();
            }
        }
    }

    /**
     * Called when an entity attack is detected.
     */
    public void onAttack() {
        hasHit = true;
        lastHitTickOffset = ticksSinceLastAttack;
        lastHitTime = System.currentTimeMillis();
        hitTick = ticksSinceLastAttack;
        hitConnected = true;

        // Check if target is valid
        Minecraft mc = Minecraft.getInstance();
        targetWasValid = false;
        if (mc.hitResult instanceof EntityHitResult entityHit) {
            var target = entityHit.getEntity();
            // Must be a living, attackable entity that can be displaced
            targetWasValid = target != null && target.isAlive() && !target.isInvulnerable();
        }

        // Evaluate if we were in an attempt window
        HudConfig cfg = HudConfig.INSTANCE;
        int idealTicks = cfg != null ? cfg.idealTicks : IDEAL_TICKS;
        int attemptWindow = cfg != null ? cfg.attemptWindowTicks : ATTEMPT_WINDOW_TICKS;

        if (state == State.ATTEMPT_ARMED && flickDetected) {
            int flickToHitTicks = (ticksSinceLastAttack - attemptStartTick);
            int ticksSlow = Math.max(0, flickToHitTicks - idealTicks);

            // Success if we hit a valid target within the window
            boolean success = targetWasValid && flickToHitTicks <= attemptWindow;
            recordResult(success, ticksSlow, flickToHitTicks, peakYawDelta);
            state = State.DISPLAYING;
        } else {
            // Hit without flick — legacy behavior
            ticksSinceLastAttack = 0;
        }

        ticksSinceLastAttack = 0;
    }

    private void recordResult(boolean success, int ticksSlow, int flickToHitTicks, float peakYaw) {
        lastAttemptSuccess = success;
        lastTicksSlow = ticksSlow;
        lastFlickToHitTicks = flickToHitTicks;
        lastPeakYaw = peakYaw;
        displayTimer = 0;
        lastResultTime = System.currentTimeMillis();
    }

    public void reset() {
        state = State.IDLE;
        flickDetected = false;
        hitConnected = false;
        targetWasValid = false;
        attemptStartTick = 0;
        peakYawDelta = 0f;
        peakAngularSpeed = 0f;
        displayTimer = 0;
        hasPrevAngles = false;
        prevYaw = 0f;
        prevPitch = 0f;
    }

    // --- Getters ---

    public State getState() { return state; }
    public boolean wasLastAttemptSuccess() { return lastAttemptSuccess; }
    public int getLastTicksSlow() { return lastTicksSlow; }
    public int getLastFlickToHitTicks() { return lastFlickToHitTicks; }
    public float getLastPeakYaw() { return lastPeakYaw; }
    public boolean hasEverHit() { return hasHit; }
    public long getLastHitTime() { return lastHitTime; }
    public int getLastHitOffset() { return lastHitTickOffset - 10; } // offset from optimal 10 ticks

    public boolean wasLastHitGood() {
        return hasHit && Math.abs(lastHitTickOffset - 10) <= 2;
    }

    public boolean isRecentlyHit() {
        return hasHit && (System.currentTimeMillis() - lastHitTime) < RECENT_HIT_DURATION_MS;
    }
}