package org.slavicmyths.marine.cursedship.boss;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import org.slavicmyths.ships.FirstShipEntity;

/** The transient ship owns exactly one pair. Defeat is recorded by death, never entity disappearance. */
public final class HelmsmenEncounter {
    private static final Map<FirstShipEntity,State> ACTIVE=new WeakHashMap<>();
    private static final class State {
        final UUID captain,navigator;
        boolean captainDead,navigatorDead,engaged,pairRewardClaimed;
        int lootTicks, lastCombatTick, summons;
        State(Helmsman a,Helmsman b){captain=a.getUUID();navigator=b.getUUID();}
    }
    public static boolean populate(ServerLevel w,FirstShipEntity ship){
        if(ACTIVE.containsKey(ship))return false;
        BlockPos a=HelmsmanDeck.find(ship,2,0,15,false),b=HelmsmanDeck.find(ship,3,0,-24,true);
        if(a==null||b==null||a.equals(b))return false;
        var captain=HelmsmenContent.CAPTAIN.get().create(w);var navigator=HelmsmenContent.NAVIGATOR.get().create(w);
        if(captain==null||navigator==null)return false;
        captain.bind(ship,navigator,a.getY(),a.getX(),a.getZ());navigator.bind(ship,captain,b.getY(),b.getX(),b.getZ());
        if(!w.addFreshEntity(captain))return false;
        if(!w.addFreshEntity(navigator)){captain.discard();return false;}
        ACTIVE.put(ship,new State(captain,navigator));return true;
    }
    public static void abort(ServerLevel w,FirstShipEntity ship){
        var state=ACTIVE.remove(ship);if(state!=null)for(var id:List.of(state.captain,state.navigator))if(w.getEntity(id) instanceof Helmsman h)h.discard();
        for(var mob:w.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,ship.getBoundingBox().inflate(ship.modularConfiguration().physicalRadius()+3D,24,ship.modularConfiguration().physicalRadius()+3D),m->m instanceof org.slavicmyths.marine.cursedship.crew.CrewMember c&&c.crew().belongs(ship)))mob.discard();
    }
    public static boolean victorious(FirstShipEntity s){var state=ACTIVE.get(s);return state!=null&&state.captainDead&&state.navigatorDead;}
    public static boolean claimPairReward(FirstShipEntity s){var state=ACTIVE.get(s);if(state==null||!victorious(s)||state.pairRewardClaimed)return false;state.pairRewardClaimed=true;return true;}
    public static boolean engaged(FirstShipEntity s){var state=ACTIVE.get(s);return state!=null&&state.engaged&&!victorious(s);}
    public static void engage(FirstShipEntity s){var state=ACTIVE.get(s);if(state!=null){state.engaged=true;state.lastCombatTick=s.tickCount;}}
    public static void defeated(Helmsman mob){
        var s=mob.ship();var state=ACTIVE.get(s);if(state==null)return;
        if(mob.getUUID().equals(state.captain))state.captainDead=true;
        if(mob.getUUID().equals(state.navigator))state.navigatorDead=true;
        if(victorious(s)){state.lootTicks=12000;s.setCursedStopped(true);}
    }
    public static void tick(ServerLevel w,FirstShipEntity s){
        var state=ACTIVE.get(s);if(state==null)return;
        if(victorious(s)&&state.lootTicks>0)state.lootTicks--;
        if(state.engaged&&!victorious(s)&&s.tickCount-state.lastCombatTick>600)state.engaged=false;
    }
    public static boolean protectFromVanish(FirstShipEntity s){var state=ACTIVE.get(s);return state!=null&&(engaged(s)||state.lootTicks>0);}
    public static boolean reinforce(ServerLevel w,FirstShipEntity s){var state=ACTIVE.get(s);if(state==null||state.summons>=2)return false;state.summons++;org.slavicmyths.marine.cursedship.crew.CursedCrewSpawner.reinforce(w,s);return true;}
    public static void carry(ServerLevel w,FirstShipEntity s){
        var state=ACTIVE.get(s);if(state==null)return;
        for(var id:List.of(state.captain,state.navigator))if(w.getEntity(id) instanceof Helmsman h)h.carry(s);
    }
    private HelmsmenEncounter(){}
}
