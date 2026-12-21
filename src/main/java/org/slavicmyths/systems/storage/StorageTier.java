package org.slavicmyths.systems.storage;

public enum StorageTier {
    IRON("iron_bound_chest", 54, 1),
    PERUNITE("perunite_chest", 81, 2),
    ALATYR("alatyr_chest", 108, 3),
    PEKLO("peklo_chest", 135, 4),
    CELESTIAL("celestial_chest", 162, 5),
    WAREHOUSE("warehouse_chest", 54, 0);

    public final String id;
    public final int slots;
    public final int modules;

    StorageTier(String id, int slots, int modules) {
        this.id = id;
        this.slots = slots;
        this.modules = modules;
    }

    public int pages() {
        return (slots + StorageMenu.PAGE_SIZE - 1) / StorageMenu.PAGE_SIZE;
    }

    public int routingRadius() {
        return switch (this) {
            case IRON, WAREHOUSE -> 48;
            case PEKLO -> 75;
            case CELESTIAL -> 100;
            default -> 0;
        };
    }
}
