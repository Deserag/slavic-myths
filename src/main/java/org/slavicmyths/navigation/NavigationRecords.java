package org.slavicmyths.navigation;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

/** SERVER ONLY: never serialize this SavedData to a packet. Only player state is public. */
public final class NavigationRecords extends SavedData {
    public record Encounter(UUID entity,ResourceLocation dimension,BlockPos anchor,String type,UUID owner){}
    public record Assignment(UUID player,UUID marker,UUID target,BlockPos anchor,ResourceLocation dimension,
                             String type,String quest,int revision){}
    public record PendingQuest(String quest,String type,UUID id,int revision,int trackingChoiceRevision,boolean preserveTracked){
        public PendingQuest(String quest,String type,UUID id,int revision,int trackingChoiceRevision){this(quest,type,id,revision,trackingChoiceRevision,false);}
    }
    public final Map<UUID,NavigationState> players=new HashMap<>();
    public final Map<UUID,Encounter> encounters=new HashMap<>();
    public final Map<UUID,Assignment> assignments=new HashMap<>();
    public final Map<UUID,PendingQuest> pendingQuests=new HashMap<>();
    private CompoundTag futureSnapshot;
    public NavigationState player(UUID id){return players.computeIfAbsent(id,k->new NavigationState());}
    /** Bounded by this player's marker limit; polling never scans other players' quests. */
    public List<Assignment> assignmentsFor(UUID id){
        NavigationState state=players.get(id);if(state==null)return List.of();
        List<Assignment> own=new ArrayList<>();for(UUID marker:state.markers.keySet()){
            Assignment a=assignments.get(marker);if(a!=null&&a.player().equals(id))own.add(a);
        }return own;
    }
    public static NavigationRecords get(ServerLevel level){ServerLevel world=level.getServer().getLevel(Level.OVERWORLD);
        return world.getDataStorage().computeIfAbsent(new SavedData.Factory<>(NavigationRecords::new,NavigationRecords::load),"slavicmyths_navigation");}
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider registries){
        if(futureSnapshot!=null)return futureSnapshot.copy();
        return NavigationRecordPersistence.save(tag, this);
    }
    public static NavigationRecords load(CompoundTag n,HolderLookup.Provider registries){
        NavigationRecords data=new NavigationRecords();if(n.getInt("NavigationDataVersion")>NavigationState.VERSION){data.futureSnapshot=n.copy();return data;}
        NavigationRecordPersistence.load(n, data);
        return data;
    }
}
