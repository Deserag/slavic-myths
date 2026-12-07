package org.slavicmyths.ships;

/** Client-only pose state, using common-safe entity types. Native previous-pose snapshot stays on the entity. */
final class ShipClientPose {
    private int clientMotionSteps;
    private double clientMotionX, clientMotionY, clientMotionZ;
    private float clientMotionYaw;
    private double clientMotionSpeed, clientMotionTurn;
    private int clientThrottleDirection;
    private long clientPoseFrame;
    private double clientPreviousX, clientPreviousZ;
    private float clientPreviousYaw;

    long clientPoseFrame() { return clientPoseFrame; }
    double clientPreviousX() { return clientPreviousX; }
    double clientPreviousZ() { return clientPreviousZ; }
    float clientPreviousYaw() { return clientPreviousYaw; }

    /** Nearby clients receive an explicit pose even around a rider dismount. */
    void acceptCaptainMotionPose(FirstShipEntity ship, double x, double y, double z, float yaw,
                                        double speed, double turn) {
        if (!ship.level().isClientSide || !ship.isMoving() || !Double.isFinite(x)
                || !Double.isFinite(y) || !Double.isFinite(z) || !Float.isFinite(yaw)
                || !Double.isFinite(speed) || !Double.isFinite(turn)) return;
        clientMotionX = x;
        clientMotionY = y;
        clientMotionZ = z;
        clientMotionYaw = yaw;
        clientMotionSpeed = Math.max(-ShipRigidMotion.MAX_REVERSE,
                Math.min(ShipRigidMotion.MAX_AIR_FORWARD, speed));
        clientMotionTurn = Math.max(-ShipRigidMotion.MAX_ANGULAR,
                Math.min(ShipRigidMotion.MAX_ANGULAR, turn));
        // A tracking packet updates the target, never the displayed pose.
        // Snapping at three blocks bypassed the tick's motion bounds and
        // produced visible multi-block jumps while sailing or turning.
        clientMotionSteps = 3;
    }

    void setThrottleDirection(int direction) { clientThrottleDirection = Integer.compare(direction, 0); }
    double speed() { return clientMotionSpeed; }

    void tick(FirstShipEntity ship, double previousY) {
        if (!ship.level().isClientSide || clientMotionSteps <= 0) return;
        clientMotionSteps--;
        clientPreviousX = ship.getX();
        clientPreviousZ = ship.getZ();
        clientPreviousYaw = ship.getYRot();
        // Integrate the server's velocity every client tick. Repeated
        // three-step chasing of delayed positions made the camera
        // alternately accelerate and brake under steady W input.
        double yawStep = clientMotionTurn;
        double heading = Math.toRadians(ship.getYRot() + yawStep * .5D);
        double forwardX = -Math.sin(heading), forwardZ = Math.cos(heading);
        double errorX = clientMotionX - ship.getX();
        double errorZ = clientMotionZ - ship.getZ();
        double longitudinal = errorX * forwardX + errorZ * forwardZ;
        double lateralX = errorX - longitudinal * forwardX;
        double lateralZ = errorZ - longitudinal * forwardZ;
        // Server pose packets describe a past tick. Chasing each one
        // while the ship turns alternately speeds up and slows down
        // the camera at the stern. Integrate the authoritative speed
        // and turn; reconcile only a genuinely large drift.
        double correction = Math.abs(longitudinal) > .45D
                ? Math.max(-.01D, Math.min(.01D, longitudinal * .02D)) : 0D;
        if (clientThrottleDirection > 0) correction = Math.max(0D, correction);
        // A slow server may deliver several client ticks without a new
        // pose. Never invent travel beyond one authoritative step:
        // otherwise dismount teleports land outside the displayed deck.
        double travel = clientMotionSpeed + correction;
        if (travel > 0D) travel = Math.min(travel, Math.max(0D, longitudinal + Math.abs(clientMotionSpeed)));
        else if (travel < 0D) travel = Math.max(travel, Math.min(0D, longitudinal - Math.abs(clientMotionSpeed)));
        double dx = forwardX * travel
                + (Math.abs(lateralX) > .45D
                    ? Math.max(-.01D, Math.min(.01D, lateralX * .02D)) : 0D);
        double dz = forwardZ * travel
                + (Math.abs(lateralZ) > .45D
                    ? Math.max(-.01D, Math.min(.01D, lateralZ * .02D)) : 0D);
        double yawError = ShipRigidMotion.wrapDegrees(clientMotionYaw - ship.getYRot());
        ShipBuildConfiguration clientConfig = ship.modularConfiguration();
        boolean revisionFour = clientConfig != null
                && clientConfig.shipClass() == ShipSectionPlan.ShipClass.LARGEST
                && clientConfig.hullRevision() == 4;
        double angularLimit = revisionFour ? .85D : ShipRigidMotion.MAX_ANGULAR;
        if (Math.abs(yawError) > .25D)
            yawStep = Math.max(-angularLimit, Math.min(angularLimit,
                    yawStep + Math.max(-angularLimit, Math.min(angularLimit, yawError * .25D))));
        if (yawStep > 0D) yawStep = Math.min(yawStep, Math.max(0D, yawError + Math.abs(clientMotionTurn)));
        else if (yawStep < 0D) yawStep = Math.max(yawStep, Math.min(0D, yawError - Math.abs(clientMotionTurn)));
        double waterLimit = revisionFour
                ? ShipRigidMotion.MAX_IV_FORWARD : ShipRigidMotion.MAX_FORWARD;
        double stepLimit = Math.max(waterLimit, Math.abs(clientMotionSpeed));
        double stepLength = Math.hypot(dx, dz);
        if (stepLength > stepLimit) {
            dx *= stepLimit / stepLength;
            dz *= stepLimit / stepLength;
        }
        // Once the server has actually stopped, do not keep a stale
        // horizontal offset: all virtual cargo/helm hit tests use this pose.
        boolean settled = clientThrottleDirection == 0
                && Math.abs(clientMotionSpeed) <= .006D && Math.abs(clientMotionTurn) <= .12D;
        if (settled) {
            // Finish reconciliation at rest without a second teleport
            // at dismount. Cargo hit tests eventually use the exact
            // authoritative pose, including when velocity is zero.
            double distance = Math.hypot(errorX, errorZ);
            double fraction = distance <= ShipRigidMotion.MAX_FORWARD
                    ? 1D : ShipRigidMotion.MAX_FORWARD / distance;
            dx = errorX * fraction;
            dz = errorZ * fraction;
            yawStep = Math.max(-angularLimit, Math.min(angularLimit, yawError));
        }
        ship.setPos(ship.getX() + dx, clientMotionY, ship.getZ() + dz);
        ship.setYRot(ship.getYRot() + (float)yawStep);
        ship.setYHeadRot(ship.getYRot());
        if (Math.abs(ship.getY() - previousY) > 1E-6D
                || Math.abs(ship.getX() - clientPreviousX) > 1E-6D
                || Math.abs(ship.getZ() - clientPreviousZ) > 1E-6D
                || Math.abs(ShipRigidMotion.wrapDegrees(ship.getYRot() - clientPreviousYaw)) > 1E-5D)
            clientPoseFrame++;
    }
}
