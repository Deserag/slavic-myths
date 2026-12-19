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
    private static final int SCAN_INTERVAL=600;
    private static boolean compass(ItemStack stack){
        return stack.is(Items.COMPASS)&&stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getBoolean(FLAG);
    }
    private static double distance(ServerPlayer player,int x,int z){
        double dx=player.getX()-x,dz=player.getZ()-z;return dx*dx+dz*dz;
    }
    public static boolean discover(ServerPlayer player,StructureStart start,boolean explicit){
        if(!start.isValid()||player.level().dimension()!=Level.OVERWORLD)return false;
        for(var piece:start.getPieces())if(piece instanceof ChudPiece city){
            BlockPos entrance=city.access==null?city.plan.world(city.plan.points.get(ChudPlan.Role.ENTRANCE)):city.access.mouth;
            if(!player.serverLevel().getWorldBorder().isWithinBounds(entrance))return false;
            var bounds=start.getBoundingBox();
            double x=Math.max(bounds.minX(),Math.min(player.getX(),bounds.maxX()));
            double z=Math.max(bounds.minZ(),Math.min(player.getZ(),bounds.maxZ()));
            // Detect a nearby city footprint even when its entrance is well below the surface.
            if(Math.pow(player.getX()-x,2)+Math.pow(player.getZ()-z,2)>(explicit?192*192:96*96))return false;
            return NavigationManager.reveal(player,"structure:"+Level.OVERWORLD.location()+":slavicmyths:chud_city:"+start.getChunkPos().toLong(),
                MarkerCategory.SPECIAL_LOCATION,SlavicMarker.Kind.PERMANENT_DISCOVERY,ENTRANCE,Level.OVERWORLD.location(),entrance,!explicit,false);
        }
        return false;
    }
    private static void scan(ServerPlayer player){
        var level=player.serverLevel();
        var type=level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ResourceLocation.fromNamespaceAndPath("slavicmyths","chud_city"));
        if(type==null)return;
        var center=player.chunkPosition();Set<Long> owners=new HashSet<>();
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
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer player)||!player.isAlive()||player.isSpectator()||player.tickCount%SCAN_INTERVAL!=0||player.level().dimension()!=Level.OVERWORLD)return;
        ItemStack main=player.getMainHandItem(),off=player.getOffhandItem();
        if(!compass(main)&&!compass(off))return;
        scan(player);
        var state=NavigationRecords.get(player.serverLevel()).player(player.getUUID());
        var nearest=state.markers.values().stream().filter(m->m.name().equals(ENTRANCE)&&m.dimension().equals(Level.OVERWORLD.location())&&player.serverLevel().getWorldBorder().isWithinBounds(new BlockPos(m.x(),m.y(),m.z())))
            .min(Comparator.comparingDouble(m->distance(player,m.x(),m.z()))).orElse(null);
        var target=nearest==null?Optional.<GlobalPos>empty():Optional.of(GlobalPos.of(Level.OVERWORLD,new BlockPos(nearest.x(),nearest.y(),nearest.z())));
        var tracker=new LodestoneTracker(target,false);
        boolean changed=false;
        for(ItemStack stack:List.of(main,off))if(compass(stack)&&!tracker.equals(stack.get(DataComponents.LODESTONE_TRACKER))){stack.set(DataComponents.LODESTONE_TRACKER,tracker);changed=true;}
        if(changed){
            player.getInventory().setChanged();
            player.displayClientMessage(nearest==null?Component.translatable("navigation.slavicmyths.chud_not_found"):Component.translatable("navigation.slavicmyths.chud_found",Math.round(Math.sqrt(distance(player,nearest.x(),nearest.z())))),true);
        }
    }
    private ChudCompass(){}
}
