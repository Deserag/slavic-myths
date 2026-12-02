package org.slavicmyths.ships;

/** Vertical flight kernel. The owner supplies a full hull AND crew sweep;
 * unloaded terrain must reject the sweep. Fuel rates are cached on assembly. */
public final class ShipAirMotion {
    public static final double MAX_RISE = .12D, MAX_DESCENT = .08D;
    public static final double ACCELERATION = .008D, EMERGENCY_GAP = 2D;
    @FunctionalInterface public interface Sweep {
        boolean clear(double fromY, double toY);
    }
    public record Step(double y, double velocity, boolean blocked) {}

    /** safeFloorY is the highest contact anchor over the entire rotated hull,
     * including crew headroom. It must come from loaded terrain only. */
    public static Step advance(double y, double velocity, int lift,
            boolean powered, double safeFloorY, Sweep collision) {
        if (!Double.isFinite(y) || !Double.isFinite(velocity)
                || !Double.isFinite(safeFloorY) || collision == null)
            throw new IllegalArgumentException("Invalid flight state");
        double target = powered ? Math.max(-1, Math.min(1, lift)) * MAX_RISE
                : -MAX_DESCENT;
        double nextVelocity = velocity + Math.max(-ACCELERATION,
                Math.min(ACCELERATION, target - velocity));
        nextVelocity = Math.max(-MAX_DESCENT, Math.min(MAX_RISE, nextVelocity));
        double next = y + nextVelocity;
        if (!powered && next < y)
            next = Math.max(next, Math.min(y, safeFloorY + EMERGENCY_GAP));
        if (!collision.clear(y, next)) return new Step(y, 0D, true);
        return new Step(next, next == y ? 0D : next - y, false);
    }

    /** Baseline: one coal per 1600 ticks. Sails assist cruise only. */
    public static double fuelPerTick(double cachedSizeFactor,
            double cachedSailAssistance, boolean cruising, boolean rising) {
        if (!Double.isFinite(cachedSizeFactor) || cachedSizeFactor <= 0D
                || !Double.isFinite(cachedSailAssistance))
            throw new IllegalArgumentException("Invalid cached flight configuration");
        double assistance = cruising
                ? Math.max(0D, Math.min(.35D, cachedSailAssistance)) : 0D;
        return cachedSizeFactor * (rising ? 1.5D : 1D) * (1D - assistance) / 1600D;
    }
    private ShipAirMotion() {}
}
