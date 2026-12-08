package org.slavicmyths.bandit;

import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/** Legacy roster masks; the camp owner holds the lock and server lifecycle. */
final class CampRecordPersistence {
    private CampRecordPersistence() {}

    static void load(CompoundTag tag, Map<UUID, int[]> camps){camps.clear();for(Tag entry:tag.getList("Camps",10)){CompoundTag c=(CompoundTag)entry;int total=c.getInt("Total");if(c.hasUUID("Id")&&total>=3&&total<=12)camps.put(c.getUUID("Id"),new int[]{c.getInt("Spawned"),c.getInt("Dead"),total});}}

    static CompoundTag save(CompoundTag tag, Map<UUID, int[]> camps){ListTag list=new ListTag();camps.forEach((id,r)->{CompoundTag c=new CompoundTag();c.putUUID("Id",id);c.putInt("Spawned",r[0]);c.putInt("Dead",r[1]);c.putInt("Total",r[2]);list.add(c);});tag.put("Camps",list);return tag;}
}
