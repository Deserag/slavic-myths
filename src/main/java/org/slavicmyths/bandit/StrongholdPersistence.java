package org.slavicmyths.bandit;

import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.slavicmyths.bandit.StrongholdRecords.Record;

/** Legacy stronghold roster and bell-zone schema. Native record lookup preserves dirty marking. */
final class StrongholdPersistence {
    private StrongholdPersistence() {}

 static void load(CompoundTag n, Map<UUID, Record> camps, Function<UUID, Record> record){camps.clear();for(Tag raw:n.getList("Camps",10)){CompoundTag t=(CompoundTag)raw;if(!t.hasUUID("Id"))continue;Record r=record.apply(t.getUUID("Id"));r.spawned=t.getLong("Spawned");r.dead=t.getLong("Dead");r.cleared=t.getBoolean("Cleared");r.nightingaleSpawned=t.getBoolean("NightingaleSpawned");r.nightingaleDead=t.getBoolean("NightingaleDead");r.spreadAt=t.getLong("Spread");r.calmAt=t.getLong("Calm");for(int i=0;i<5;i++){if(t.contains("Bell"+i))r.bells[i]=BlockPos.of(t.getLong("Bell"+i));r.states[i]=Math.max(0,Math.min(2,t.getInt("Zone"+i)));}}}

 static CompoundTag save(CompoundTag n, Map<UUID, Record> camps){ListTag list=new ListTag();camps.forEach((id,r)->{CompoundTag t=new CompoundTag();t.putUUID("Id",id);t.putLong("Spawned",r.spawned);t.putLong("Dead",r.dead);t.putBoolean("Cleared",r.cleared);t.putBoolean("NightingaleSpawned",r.nightingaleSpawned);t.putBoolean("NightingaleDead",r.nightingaleDead);t.putLong("Spread",r.spreadAt);t.putLong("Calm",r.calmAt);for(int i=0;i<5;i++){if(r.bells[i]!=null)t.putLong("Bell"+i,r.bells[i].asLong());t.putInt("Zone"+i,r.states[i]);}list.add(t);});n.put("Camps",list);return n;}
}
