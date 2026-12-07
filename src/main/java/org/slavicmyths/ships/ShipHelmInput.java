package org.slavicmyths.ships;

/** Decodes the original continuous helm commands; admission and clocks remain on the entity. */
final class ShipHelmInput {
    private ShipHelmInput() {}

    static ShipRigidMotion.Control decode(int action) {
        int throttle = 0, rudder = 0;
        switch (action) {
            case FirstShipNetwork.FORWARD -> throttle = 1;
            case FirstShipNetwork.BACKWARD -> throttle = -1;
            case FirstShipNetwork.LEFT -> rudder = -1;
            case FirstShipNetwork.RIGHT -> rudder = 1;
            case FirstShipNetwork.FORWARD_LEFT -> { throttle = 1; rudder = -1; }
            case FirstShipNetwork.FORWARD_RIGHT -> { throttle = 1; rudder = 1; }
            case FirstShipNetwork.BACKWARD_LEFT -> { throttle = -1; rudder = -1; }
            case FirstShipNetwork.BACKWARD_RIGHT -> { throttle = -1; rudder = 1; }
            case FirstShipNetwork.HELM_IDLE -> {}
            default -> { return null; }
        }
        return new ShipRigidMotion.Control(throttle, rudder);
    }
}
