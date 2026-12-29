package org.slavicmyths.bogatyr;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import org.slavicmyths.navigation.*;
import org.slavicmyths.rewards.RewardLedger;
import org.slavicmyths.tales.TaleData;
import org.slavicmyths.yaga.YagaServices;

/** Both NPCs use the same permission and payment ledger. The field shortcut
 * only continues a request previously made through a guide. */
public final class HeroGuides {
    static final String[] BOSSES={"idolishche_poganoe","marinka","skim_beast","kartaus","kalin_tsar"};
    private static final String[] KEYS={"","","beast_challenge_horn","kartaus_black_seal","kalin_battle_seal"};
    private static String source(int i){return "hero_route:"+BOSSES[i];}
    private static CompoundTag recordFor(ServerPlayer p,int i){
        return TaleData.compound(TaleData.get(p.serverLevel()).player(p.getUUID()),source(i));
    }
    static void message(ServerPlayer p,String key,Object... values){
        p.sendSystemMessage(Component.translatable("hero_route."+key,values));
    }
    private static boolean blessed(ServerPlayer p,int i){
        if(i<4)return HeroIntroductions.unlocked(p,HeroIntroductions.IDS.get(i));
        return HeroIntroductions.IDS.stream().filter(h->HeroIntroductions.unlocked(p,h)).count()>=2;
    }
    static void offer(ServerPlayer p,int i){
        if(!blessed(p,i))return;
        recordFor(p,i).putBoolean("Asked",true);
        if(blessed(p,4)){
            var k=recordFor(p,4);
            k.putBoolean("Asked",true);
            if(!k.getBoolean("Seal")){
                giveKey(p,4);
                k.putBoolean("Seal",true);
                message(p,"kalin");
            }
        }
        TaleData.get(p.serverLevel()).setDirty();
        retry(p,i);
    }
    private static void giveKey(ServerPlayer p,int i){
        if(KEYS[i].isEmpty())return;
        var item=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",KEYS[i]));
        if(item!=Items.AIR&&org.slavicmyths.content.runes.Runes.inventoryCount(p,item)==0)
            YagaServices.give(p,new ItemStack(item));
    }
    private static ItemStack honey(ServerPlayer p){
        for(var s:p.getInventory().items)if(s.is(Items.HONEY_BOTTLE))return s;
        return ItemStack.EMPTY;
    }
    private static boolean due(ServerPlayer p,int i){
        return !p.isCreative()&&RewardLedger.count(p,i)>recordFor(p,i).getInt("PaidFor");
    }
    public static void retry(ServerPlayer p,int i){
        if(!p.isAlive()||p.isSpectator()||p.level().dimension()!=Level.OVERWORLD)return;
        if(!blessed(p,i)){p.sendSystemMessage(Component.translatable("hero_intro.locked"));return;}
        if(!recordFor(p,i).getBoolean("Asked")){message(p,"blessing");return;}
        long now=p.level().getGameTime();
        if(p.getPersistentData().getLong("HeroRouteNext")>now)return;
        p.getPersistentData().putLong("HeroRouteNext",now+20);
        if(due(p,i)&&honey(p).isEmpty()){message(p,"honey");return;}
        HeroSites.get(p.serverLevel()).request(p,i);
    }
    static void point(ServerPlayer p,int i,BlockPos pos,boolean ready){
        if(ready){
            if(due(p,i)){
                var bottle=honey(p);
                if(bottle.isEmpty()){clear(p,i,false);message(p,"honey");return;}
                bottle.shrink(1);
                YagaServices.give(p,new ItemStack(Items.GLASS_BOTTLE));
                recordFor(p,i).putInt("PaidFor",RewardLedger.count(p,i));
                TaleData.get(p.serverLevel()).setDirty();
            }
            if(i==2||i==3){
                var data=recordFor(p,i);
                if(!data.getBoolean("Key")){
                    giveKey(p,i);
                    data.putBoolean("Key",true);
                    TaleData.get(p.serverLevel()).setDirty();
                }
            }
        }
        recordFor(p,i).putBoolean("Ready",ready);
        TaleData.get(p.serverLevel()).setDirty();
        var name="entity.slavicmyths."+BOSSES[i];
        NavigationManager.reveal(p,source(i),MarkerCategory.QUEST,SlavicMarker.Kind.TEMPORARY_QUEST,
            name,Level.OVERWORLD.location(),pos,false,true);
        message(p,ready?"found":"building",Component.translatable(name),pos.getX(),pos.getY(),pos.getZ());
        syncRoutes(p);
        if(ready)message(p,"start"+i);
    }
    /** Only expose coordinates already disclosed to this player by navigation. */
    public static CompoundTag snapshot(ServerPlayer p){
        var result=new CompoundTag();
        var nav=NavigationRecords.get(p.serverLevel()).player(p.getUUID());
        var data=TaleData.get(p.serverLevel()).player(p.getUUID());
        for(int i=0;i<BOSSES.length;i++){
            var marker=nav.markers.get(SlavicMarker.identity(source(i)));
            if(marker==null)continue;
            var route=new CompoundTag();
            String boss="slavicmyths:"+BOSSES[i];
            route.putString("Boss",boss);
            route.putInt("X",marker.x());route.putInt("Y",marker.y());route.putInt("Z",marker.z());
            var state=data.getCompound(source(i));
            route.putBoolean("Ready",!state.contains("Ready")||state.getBoolean("Ready"));
            result.put(boss,route);
            if(i<4)result.put(HeroIntroductions.entry(HeroIntroductions.IDS.get(i)),route.copy());
        }
        return result;
    }
    private static void syncRoutes(ServerPlayer p){
        var delta=new CompoundTag();
        delta.put("HeroRoutes",snapshot(p));
        org.slavicmyths.tales.TaleNetwork.send(p,delta,false,false);
    }
    public static void complete(ServerPlayer p,int i){clear(p,i,true);}
    static void clear(ServerPlayer p,int i,boolean won){
        if(NavigationRecords.get(p.serverLevel()).player(p.getUUID()).end(SlavicMarker.identity(source(i)),won)){
            NavigationManager.changed(p);
            syncRoutes(p);
        }
    }
    private HeroGuides(){}
}
