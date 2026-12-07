package org.slavicmyths.ships;

/** Transient native helm clocks and commands. Separate invalidation paths are intentional. */
final class ShipHelmState {
    private double nextHelmAllowedTick = -100D;
    private ShipRigidMotion.Control helmControl = ShipRigidMotion.Control.IDLE;
    private int flightLift;
    private long flightLiftTick = -100L;
    private long helmControlTick = -100L;
    void resetSteering() {
        nextHelmAllowedTick = -100D;
        helmControl = ShipRigidMotion.Control.IDLE;
        helmControlTick = -100L;
    }

    void stop() { helmControl = ShipRigidMotion.Control.IDLE; }
    void invalidateControlClock() { helmControlTick = -100L; }
    void setControl(ShipRigidMotion.Control control) { helmControl = control; }
    void stampControl(long now) { helmControlTick = now; }
    void setLift(int lift) { flightLift = lift; }
    void stampLift(long now) { flightLiftTick = now; }
    ShipRigidMotion.Control controlAt(long now) {
        return now - helmControlTick <= 10L ? helmControl : ShipRigidMotion.Control.IDLE;
    }
    int liftAt(long now) { return now - flightLiftTick <= 10L ? flightLift : 0; }
    double nextAllowedTick() { return nextHelmAllowedTick; }
    void setNextAllowedTick(double tick) { nextHelmAllowedTick = tick; }
}
