package org.slavicmyths.refactoring;

import java.util.List;
import java.util.Map;
import org.slavicmyths.content.accessories.BaseAccessoryCatalog;

/** Independent pre-extraction bootstrap contract; no Minecraft dependencies. */
public final class BaseAccessoryCatalogOffline {
    public static void main(String[] args) {
        List<String> expectedOrder = List.of("pool_ring", "bath_ward", "harvest_ring",
            "podvey_belt", "leshy_necklace", "spark_ring", "gneteya_amulet");
        Map<String, String> expectedSlots = Map.of("pool_ring", "ring", "bath_ward", "charm",
            "harvest_ring", "ring", "podvey_belt", "belt", "leshy_necklace", "necklace",
            "spark_ring", "ring", "gneteya_amulet", "necklace");
        if (!BaseAccessoryCatalog.IDS.equals(expectedOrder)) throw new AssertionError("Registration order changed");
        if (!BaseAccessoryCatalog.SLOTS.equals(expectedSlots)) throw new AssertionError("Curios slots changed");
        if (BaseAccessoryCatalog.DEFINITIONS.size() != 7) throw new AssertionError("Definition count");
        for (int i = 0; i < expectedOrder.size(); i++) {
            var definition = BaseAccessoryCatalog.DEFINITIONS.get(i);
            if (!definition.id().equals(expectedOrder.get(i))
                || !definition.slot().equals(expectedSlots.get(definition.id()))) {
                throw new AssertionError("Definition differs at index " + i);
            }
        }
        try {
            BaseAccessoryCatalog.SLOTS.put("pool_ring", "belt");
            throw new AssertionError("Mutable slots");
        } catch (UnsupportedOperationException expected) { }
        try {
            BaseAccessoryCatalog.IDS.add("other");
            throw new AssertionError("Mutable registration order");
        } catch (UnsupportedOperationException expected) { }
        try {
            BaseAccessoryCatalog.DEFINITIONS.clear();
            throw new AssertionError("Mutable definitions");
        } catch (UnsupportedOperationException expected) { }
        System.out.println("Base accessory bootstrap contract PASS: 7 IDs, slots, order, immutable views");
    }
}
