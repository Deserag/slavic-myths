package org.slavicmyths.chud;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.navigation.*;

/** Survival compass variant; actual starts only, no locate or chunk requests. */
@EventBusSubscriber(modid="slavicmyths")
public final class ChudCompass {
    private static final String FLAG="SlavicChudCompass";
    private static final String ENTRANCE="navigation.slavicmyths.chud_entrance";
    private static final String ABANDONED="structure.slavicmyths.chud_abandoned";
    private static final int SCAN_INTERVAL=600;
    private static boolean compass(ItemStack stack){
        return stack.is(Items.COMPASS)&&stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getBoolean(FLAG);
    }
    private static double distance(ServerPlayer player,int x,int z){
        double dx=player.getX()-x,dz=player.getZ()-z;return dx*dx+dz*dz;
    }
    public static boolean discover(ServerPlayer player,StructureStart start,boolean explicit){
        if(!start.isValid()||player.level().dimension()!=Level.OVERWORLD)return false;
        boolean changed=false;
        for(var piece:start.getPieces()){
            BlockPos entrance;String type,label;
            if(piece instanceof ChudPiece city){
                entrance=city.access==null?city.plan.world(city.plan.points.get(ChudPlan.Role.ENTRANCE)):city.access.mouth;
                type="chud_city";label=ENTRANCE;
                if(city.abandoned!=null){
                    var attached=city.abandoned.world(city.abandoned.targets.get("entrance"));
                    if(player.blockPosition().distSqr(attached)<=192*192)
                        changed|=NavigationManager.reveal(player,source("chud_abandoned",start.getChunkPos().toLong()),
                            MarkerCategory.SPECIAL_LOCATION,SlavicMarker.Kind.PERMANENT_DISCOVERY,ABANDONED,Level.OVERWORLD.location(),attached,!explicit,false);
                }
            }else if(piece instanceof AbandonedPiece abandoned){
                entrance=abandoned.access==null?abandoned.plan.world(abandoned.plan.targets.get("entrance")):abandoned.access.mouth;
                type="chud_abandoned";label=ABANDONED;
            }else continue;
            if(!player.serverLevel().getWorldBorder().isWithinBounds(entrance))continue;
            var bounds=piece.getBoundingBox();
            double x=Math.max(bounds.minX(),Math.min(player.getX(),bounds.maxX()));
            double z=Math.max(bounds.minZ(),Math.min(player.getZ(),bounds.maxZ()));
            if(Math.pow(player.getX()-x,2)+Math.pow(player.getZ()-z,2)>(explicit?192*192:96*96))continue;
            changed|=NavigationManager.reveal(player,source(type,start.getChunkPos().toLong()),
                MarkerCategory.SPECIAL_LOCATION,SlavicMarker.Kind.PERMANENT_DISCOVERY,label,Level.OVERWORLD.location(),entrance,!explicit,false);
        }
        return changed;
    }
    private static String source(String type,long owner){return "structure:"+Level.OVERWORLD.location()+":slavicmyths:"+type+":"+owner;}
    private static boolean site(SlavicMarker m){return (m.name().equals(ENTRANCE)||m.name().equals(ABANDONED))&&m.dimension().equals(Level.OVERWORLD.location());}
    private static void scan(ServerPlayer player){
        var level=player.serverLevel();var registry=level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var center=player.chunkPosition();
        for(String name:List.of("chud_city","chud_abandoned")){
            var type=registry.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",name));
            if(type==null)continue;Set<Long> owners=new HashSet<>();
            for(int dx=-8;dx<=8;dx++)for(int dz=-8;dz<=8;dz++){
                var chunk=level.getChunkSource().getChunkNow(center.x+dx,center.z+dz);
                if(chunk==null)continue;
                var start=chunk.getStartForStructure(type);
                if(start!=null&&owners.add(start.getChunkPos().toLong()))discover(player,start,true);
                var refs=chunk.getAllReferences().get(type);
                if(refs==null)continue;
                for(long ref:refs){
                    if(owners.size()>=256||!owners.add(ref))continue;
                    var pos=new ChunkPos(ref);var owner=level.getChunkSource().getChunkNow(pos.x,pos.z);
                    if(owner!=null){var known=owner.getStartForStructure(type);if(known!=null)discover(player,known,true);}
                }
            }
        }
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer player)||!player.isAlive()||player.isSpectator()||player.tickCount%20!=0||player.level().dimension()!=Level.OVERWORLD)return;
        ItemStack main=player.getMainHandItem(),off=player.getOffhandItem();

        var state=NavigationRecords.get(player.serverLevel()).player(player.getUUID());
        boolean arrived=false;
        for(var m:state.markers.values())if(site(m)&&!ChudResearch.compassVisited(player,m.source())&&player.blockPosition().distSqr(new BlockPos(m.x(),m.y(),m.z()))<=8*8){ChudResearch.markCompassVisited(player,m.source());arrived=true;}
        if(!compass(main)&&!compass(off))return;
        boolean periodic=player.tickCount%SCAN_INTERVAL==0;
        boolean refresh=periodic||arrived||compass(main)&&main.get(DataComponents.LODESTONE_TRACKER)==null||compass(off)&&off.get(DataComponents.LODESTONE_TRACKER)==null;
        if(refresh){
            scan(player);
            ChudKnownSites.nearestCompass(player.serverLevel(),player.blockPosition(),site->!ChudResearch.compassVisited(player,source(site.type(),site.owner())))
                .ifPresent(site->NavigationManager.reveal(player,source(site.type(),site.owner()),MarkerCategory.SPECIAL_LOCATION,
                    SlavicMarker.Kind.PERMANENT_DISCOVERY,site.type().equals("chud_city")?ENTRANCE:ABANDONED,Level.OVERWORLD.location(),site.entrance(),false,false));
        }
        var nearest=state.markers.values().stream().filter(m->site(m)&&!ChudResearch.compassVisited(player,m.source())&&player.serverLevel().getWorldBorder().isWithinBounds(new BlockPos(m.x(),m.y(),m.z())))
            .min(Comparator.comparingDouble(m->distance(player,m.x(),m.z()))).orElse(null);
        var target=nearest==null?Optional.<GlobalPos>empty():Optional.of(GlobalPos.of(Level.OVERWORLD,new BlockPos(nearest.x(),nearest.y(),nearest.z())));
        var tracker=new LodestoneTracker(target,false);
        boolean changed=false;
        for(ItemStack stack:List.of(main,off))if(compass(stack)&&!tracker.equals(stack.get(DataComponents.LODESTONE_TRACKER))){stack.set(DataComponents.LODESTONE_TRACKER,tracker);changed=true;}
        if(changed)player.getInventory().setChanged();
        if(changed||periodic&&nearest==null){
            player.displayClientMessage(nearest==null?Component.translatable("navigation.slavicmyths.chud_not_found"):Component.translatable("navigation.slavicmyths.chud_found",Math.round(Math.sqrt(distance(player,nearest.x(),nearest.z())))),true);
        }
    }
    private ChudCompass(){}
}
