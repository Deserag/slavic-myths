package org.slavicmyths.navigation;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.navigation.NavigationRecords.Assignment;
import org.slavicmyths.navigation.NavigationRecords.Encounter;
import org.slavicmyths.navigation.NavigationRecords.PendingQuest;

/** Server-only record codec. Never used to produce client snapshots. */
final class NavigationRecordPersistence {
    private NavigationRecordPersistence() {}

    static CompoundTag save(CompoundTag tag, NavigationRecords data) {
        tag.putInt("NavigationDataVersion",NavigationState.VERSION);ListTag ps=new ListTag();
        data.players.forEach((id,state)->{CompoundTag n=state.save();n.putUUID("Player",id);ps.add(n);});tag.put("Players",ps);
        ListTag es=new ListTag();for(Encounter e:data.encounters.values()){CompoundTag n=new CompoundTag();n.putUUID("Entity",e.entity());
            n.putString("Dimension",e.dimension().toString());n.putLong("Anchor",e.anchor().asLong());n.putString("Type",e.type());if(e.owner()!=null)n.putUUID("Owner",e.owner());es.add(n);}tag.put("Encounters",es);
        ListTag as=new ListTag();for(Assignment a:data.assignments.values()){CompoundTag n=new CompoundTag();n.putUUID("Player",a.player());n.putUUID("Marker",a.marker());n.putUUID("Target",a.target());
            n.putLong("Anchor",a.anchor().asLong());n.putString("Dimension",a.dimension().toString());n.putString("Type",a.type());n.putString("Quest",a.quest());n.putInt("Revision",a.revision());as.add(n);}tag.put("Assignments",as);
        ListTag pending=new ListTag();data.pendingQuests.forEach((player,p)->{CompoundTag t=new CompoundTag();t.putUUID("Player",player);t.putString("Quest",p.quest());t.putString("Type",p.type());t.putUUID("Id",p.id());t.putInt("Revision",p.revision());t.putInt("TrackingChoiceRevision",p.trackingChoiceRevision());t.putBoolean("PreserveTracked",p.preserveTracked());pending.add(t);});tag.put("PendingQuests",pending);return tag;
    }

    static void load(CompoundTag n, NavigationRecords data) {
        for(Tag raw:n.getList("Players",10))try{CompoundTag t=(CompoundTag)raw;data.players.put(t.getUUID("Player"),NavigationState.read(t));}catch(RuntimeException ignored){}
        for(Tag raw:n.getList("Encounters",10))try{CompoundTag t=(CompoundTag)raw;UUID id=t.getUUID("Entity");data.encounters.put(id,new Encounter(id,ResourceLocation.parse(t.getString("Dimension")),BlockPos.of(t.getLong("Anchor")),t.getString("Type"),t.hasUUID("Owner")?t.getUUID("Owner"):null));}catch(RuntimeException ignored){}
        for(Tag raw:n.getList("Assignments",10))try{CompoundTag t=(CompoundTag)raw;UUID marker=t.getUUID("Marker"),player=t.getUUID("Player");
            if(data.player(player).markers.containsKey(marker))data.assignments.put(marker,new Assignment(player,marker,t.getUUID("Target"),BlockPos.of(t.getLong("Anchor")),ResourceLocation.parse(t.getString("Dimension")),t.getString("Type"),t.getString("Quest"),Math.max(0,t.getInt("Revision"))));}catch(RuntimeException ignored){}
        for(Tag raw:n.getList("PendingQuests",10))try{CompoundTag t=(CompoundTag)raw;data.pendingQuests.put(t.getUUID("Player"),new PendingQuest(t.getString("Quest"),t.getString("Type"),t.getUUID("Id"),Math.max(0,t.getInt("Revision")),Math.max(0,t.getInt("TrackingChoiceRevision")),t.getBoolean("PreserveTracked")));}catch(RuntimeException ignored){}
    }
}
