package org.slavicmyths.entity.boss.sisters.combat;

import java.util.*;
import java.util.function.BooleanSupplier;
import static org.slavicmyths.entity.boss.sisters.ViyBoss.*;

/** Transient gaze contact accounting, separated from world queries and curse application. */
public final class ViyGazeHistory {
    private final Map<UUID,GazeMeter> meters=new HashMap<>();
    private static final class GazeMeter {
        int on,off;
        long lastContact;
        final ArrayDeque<Long> glances=new ArrayDeque<>();
    }
    public void observe(UUID id,long now,BooleanSupplier held,BooleanSupplier looks,Runnable curse){
            GazeMeter meter=meters.computeIfAbsent(id,key->new GazeMeter());
            while(!meter.glances.isEmpty()&&now-meter.glances.peekFirst()>GAZE_MEMORY)meter.glances.removeFirst();
            if(held.getAsBoolean())return;
            boolean looking=looks.getAsBoolean();
            if(looking){
                meter.lastContact=now;meter.off=0;meter.on++;
                if(meter.on>=LOOK_TICKS){curse.run();meter.on=0;meter.glances.clear();}
            }else{
                meter.off++;
                if(meter.off==3){
                    if(meter.on>=GLANCE_MIN_TICKS&&meter.on<LOOK_TICKS)meter.glances.addLast(now);
                    meter.on=0;
                    if(meter.glances.size()>=GLANCE_COUNT){curse.run();meter.glances.clear();}
                }
            }
    }
    public void prune(long now){if(now%100==0)meters.entrySet().removeIf(e->now-e.getValue().lastContact>GAZE_MEMORY);}
}
