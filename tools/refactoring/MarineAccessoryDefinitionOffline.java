package org.slavicmyths.refactoring;

import java.util.Map;
import org.slavicmyths.content.accessories.marine.MarineAccessoryDefinition;

public final class MarineAccessoryDefinitionOffline {
    public static void main(String[] args) {
        String[] ids = {"tide_ring", "abyss_necklace", "storm_bracelet", "tailwind_feather", "tsar_pike_belt", "zhelva_amulet", "sea_lord_crown"};
        String[] slots = {"ring", "necklace", "charm", "charm", "belt", "charm", "head"};
        var definitions = MarineAccessoryDefinition.values();
        if (definitions.length != 7) throw new AssertionError("Registration count");
        for (int i = 0; i < ids.length; i++) {
            if (!definitions[i].itemId().equals(ids[i]) || !definitions[i].slot().equals(slots[i])
                || !MarineAccessoryDefinition.SLOTS.get(ids[i]).equals(slots[i])) {
                throw new AssertionError("Identity/order/Curios slot at " + i);
            }
        }
        try {
            MarineAccessoryDefinition.SLOTS.put("tide_ring", "belt");
            throw new AssertionError("Mutable slots");
        } catch (UnsupportedOperationException expected) { }
        definitions[0] = null;
        if (MarineAccessoryDefinition.values()[0] != MarineAccessoryDefinition.TIDE_RING) throw new AssertionError("Mutable order");
        System.out.println("Marine accessory bootstrap PASS: seven identities, order, slots, immutable views");
    }
}
