package org.slavicmyths.hunt;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.slavicmyths.hunt.HuntRecords.Boss;
import org.slavicmyths.hunt.HuntRecords.Hunt;
import org.slavicmyths.hunt.HuntRecords.Status;

/** Native hunt/anchor persistence; record identity, lifecycle and dirty marking stay in HuntRecords. */
final class HuntRecordPersistence {
    private HuntRecordPersistence() {}

    static void saveBossData(CompoundTag n, Map<String,Boss> bosses, Set<String> bossRegions) {ListTag all=new ListTag();for(Boss b:bosses.values()){CompoundTag t=new CompoundTag();t.putString("Key",b.key);t.putString("Kind",b.kind.id);t.putLong("Anchor",b.anchor.asLong());if(b.target!=null)t.putUUID("Target",b.target);if(b.owner!=null)t.putUUID("Owner",b.owner);t.putBoolean("Natural",b.natural);t.putBoolean("Active",b.active);t.putBoolean("Safe",b.safe);t.putLong("Ready",b.ready);all.add(t);}n.put("BossAnchors",all);ListTag regions=new ListTag();for(String key:bossRegions)regions.add(StringTag.valueOf(key));n.put("BossRegions",regions);}

    static void loadBossData(CompoundTag n, Map<String,Boss> bosses, Set<String> bossRegions, Map<UUID,String> bossOwners) {bosses.clear();bossRegions.clear();bossOwners.clear();for(Tag raw:n.getList("BossAnchors",10)){CompoundTag t=(CompoundTag)raw;Boss b=new Boss(t.getString("Key"),BossKind.read(t.getString("Kind")),BlockPos.of(t.getLong("Anchor")),t.getBoolean("Natural"));b.target=t.hasUUID("Target")?t.getUUID("Target"):null;b.owner=t.hasUUID("Owner")?t.getUUID("Owner"):null;b.active=t.getBoolean("Active")&&b.target!=null;b.safe=t.getBoolean("Safe");b.ready=t.getLong("Ready");bosses.put(b.key,b);if(b.owner!=null)bossOwners.put(b.owner,b.key);}for(Tag raw:n.getList("BossRegions",8))bossRegions.add(raw.getAsString());}

    static void saveHunts(CompoundTag n, Map<UUID,Hunt> hunts) {ListTag list=new ListTag();for(Map.Entry<UUID,Hunt> e:hunts.entrySet()){Hunt h=e.getValue();CompoundTag t=new CompoundTag();t.putUUID("Player",e.getKey());t.putUUID("Target",h.target);t.putLong("Anchor",h.anchor.asLong());t.putBoolean("Ovinnik",h.oven);t.putString("Kind",h.kind.id);t.putInt("Status",h.status.ordinal());t.putLong("HornReady",h.ready);list.add(t);}n.put("Hunts",list);}

    static void loadHunts(CompoundTag n, Map<UUID,Hunt> hunts) {hunts.clear();for(Tag raw:n.getList("Hunts",10)){CompoundTag t=(CompoundTag)raw;hunts.put(t.getUUID("Player"),new Hunt(t.getUUID("Target"),BlockPos.of(t.getLong("Anchor")),HuntTarget.read(t,"Kind"),t.getLong("HornReady")));hunts.get(t.getUUID("Player")).status=Status.values()[Math.max(0,Math.min(2,t.getInt("Status")))];}}
}
