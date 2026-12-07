package org.slavicmyths.entity.creatures.spirits;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Per-spirit bounded disturbance history. Species retain distinct warning and hostility thresholds. */
final class SpiritDisturbances {
    private final Map<UUID,Integer> counts=new LinkedHashMap<>();
    int record(UUID player){
        if(!counts.containsKey(player)&&counts.size()>=16)counts.remove(counts.keySet().iterator().next());
        return counts.merge(player,1,Integer::sum);
    }
}
