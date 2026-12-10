package org.slavicmyths.worldgen;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.hunt.HuntRecords;
import org.slavicmyths.world.structures.SiteFootprint;
import org.slavicmyths.world.structures.WorldgenStructureGuard;
import org.slavicmyths.world.structures.koschei.KoscheiCastlePlan;
import org.slavicmyths.world.structures.koschei.KoscheiCastlePalette;

/** Explicit architectural test placement. No terrain cutting or automatic spawning yet. */
@EventBusSubscriber(modid="slavicmyths")
public final class KoscheiCastleJobs {
    private static final Map<ServerLevel,Job> ACTIVE=new HashMap<>();
    public static boolean busy(ServerLevel world){return ACTIVE.containsKey(world);}
    public static int start(CommandSourceStack source,BlockPos origin){
        ServerLevel w=source.getLevel();
        if(busy(w)||ManualStructureJobs.active(w)||BoundedStructureSearch.active(w)||
            LighthouseGenerationJobs.busy(w)||ObservatoryGenerationJobs.busy(w)){
            source.sendFailure(Component.literal("В мире уже выполняется генерация или поиск."));return 0;
        }
        try {
            Job j=new Job(source,origin);ACTIVE.put(w,j);
            source.sendSuccess(()->Component.literal("Замок Кощея: проверка тестовой площадки. Требуется свободный объём и грунт под четырьмя башнями."),false);
            return 1;
        }catch(RuntimeException e){source.sendFailure(Component.literal("Замок Кощея: "+e.getMessage()));return 0;}
    }
    public static int control(CommandSourceStack source,boolean cancel){
        Job j=ACTIVE.get(source.getLevel());if(j==null)return 0;
        if(cancel)j.finish(false,"Строительство отменено.");
        else source.sendSuccess(()->Component.literal("Замок Кощея: "+j.progress()),false);
        return 1;
    }
    private static final class Job {
        final CommandSourceStack source;
        final ServerLevel w;
        final BlockPos origin,arrival;
        final BoundingBox box;
        final SiteChunks chunks;
        final List<ChunkPos> footprint=new ArrayList<>();
        final UUID id=UUID.randomUUID();
        final EnumMap<KoscheiCastlePlan.Material,BlockState> palette=new EnumMap<>(KoscheiCastlePlan.Material.class);
        final BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos();
        int phase,chunk,column,y;
        long changed;
        boolean reserved;
        KoscheiCastlePlan.Column planColumn;
        Job(CommandSourceStack source,BlockPos origin){
            this.source=source;this.w=source.getLevel();this.origin=origin.immutable();
            int r=KoscheiCastlePlan.RADIUS;
            box=new BoundingBox(origin.getX()-r,origin.getY()-1,origin.getZ()-r,
                origin.getX()+r,origin.getY()+KoscheiCastlePlan.TOP,origin.getZ()+r);
            if(box.minY()<w.getMinBuildHeight()||box.maxY()>=w.getMaxBuildHeight())throw new IllegalArgumentException("Недостаточная высота мира.");
            if(!w.getWorldBorder().isWithinBounds(new BlockPos(box.minX(),origin.getY(),box.minZ()))||
                !w.getWorldBorder().isWithinBounds(new BlockPos(box.maxX(),origin.getY(),box.maxZ())))
                throw new IllegalArgumentException("Замок выходит за границу мира.");
            arrival=origin.offset(-KoscheiCastlePlan.TOWER_CENTER,1,-KoscheiCastlePlan.TOWER_CENTER-17);
            checkReservations();
            SiteFootprint.appendChunks(box,footprint);
            chunks=new SiteChunks(w);
            for(var m:KoscheiCastlePlan.Material.values())palette.put(m,KoscheiCastlePalette.state(m));
        }
        void checkReservations(){
            if(!ManualStructureRecords.get(w).overlapping(box).isEmpty())throw new IllegalStateException("Территория уже зарезервирована.");
            for(var boss:HuntRecords.get(w).bosses.values()){
                BlockPos a=boss.anchor;
                if(a!=null&&a.getX()>=box.minX()-256&&a.getX()<=box.maxX()+256&&
                    a.getZ()>=box.minZ()-256&&a.getZ()<=box.maxZ()+256)
                    throw new IllegalStateException("Рядом расположена зарегистрированная территория босса.");
            }
        }
        void checkGround(){
            for(int sx:new int[]{-1,1})for(int sz:new int[]{-1,1})
                for(int dx=-10;dx<=10;dx+=10)for(int dz=-10;dz<=10;dz+=10){
                    var p=origin.offset(sx*KoscheiCastlePlan.TOWER_CENTER+dx,-1,sz*KoscheiCastlePlan.TOWER_CENTER+dz);
                    var state=w.getBlockState(p);
                    if(!state.getFluidState().isEmpty()||!state.isFaceSturdy(w,p,Direction.UP))
                        throw new IllegalStateException("Нет устойчивого основания башни: "+p.toShortString());
                }
        }
        String progress(){return (phase==0?"чанки":phase==1?"предварительная проверка":"строительство")+" "+chunk+"/"+footprint.size()+"; блоков "+changed;}
        void reset(){chunk=0;column=0;y=0;planColumn=null;}
        void step(){
            try {
                if(phase==0){
                    chunks.prefetch(footprint,chunk);
                    if(!chunks.ready(footprint.get(chunk)))return;
                    var c=w.getChunkSource().getChunkNow(footprint.get(chunk).x,footprint.get(chunk).z);
                    if(c==null)return;
                    if(WorldgenStructureGuard.hasReferences(c)||c.getAllStarts().values().stream().anyMatch(s->s.isValid()))
                        throw new IllegalStateException("Существующая структура в чанке "+footprint.get(chunk));
                    if(++chunk==footprint.size()){checkGround();phase=1;reset();}
                    return;
                }
                long deadline=System.nanoTime()+Math.min(3_000_000L,chunks.budgetNanos());
                for(int operations=0;chunk<footprint.size()&&operations<8192&&System.nanoTime()<deadline;operations++){
                    ChunkPos cp=footprint.get(chunk);
                    if(w.getChunkSource().getChunkNow(cp.x,cp.z)==null)throw new IllegalStateException("Чанк недоступен.");
                    int x=cp.getMinBlockX()+(column&15),z=cp.getMinBlockZ()+(column>>4);
                    if(planColumn==null)planColumn=KoscheiCastlePlan.column(x-origin.getX(),z-origin.getZ());
                    if(!KoscheiCastlePlan.active(planColumn)){advance();continue;}
                    var m=KoscheiCastlePlan.material(planColumn,y);
                    if(m!=null){
                        pos.set(x,origin.getY()+y,z);
                        var old=w.getBlockState(pos);
                        var desired=palette.get(m);
                        if(!old.isAir()&&!(phase==2&&old.equals(desired)))
                            throw new IllegalStateException("Занятый блок: "+pos.toShortString());
                        if(phase==2&&!old.equals(desired)&&!desired.isAir()){
                            if(!w.setBlock(pos,desired,2))throw new IllegalStateException("Не удалось поставить блок: "+pos.toShortString());
                            changed++;
                        }
                    }
                    if(++y>KoscheiCastlePlan.TOP)advance();
                }
                if(chunk<footprint.size())return;
                if(phase==1){
                    checkReservations();checkGround();
                    ManualStructureRecords.get(w).add(id,"construction",0,arrival,box);reserved=true;
                    phase=2;reset();return;
                }
                ManualStructureRecords.get(w).replace(id,"site/koschei_castle",0,arrival,box);
                finish(true,"Замок построен. Вход: "+arrival.toShortString()+". Арена: "+origin.above(KoscheiCastlePlan.ARENA_Y+1).toShortString());
            }catch(RuntimeException e){finish(false,e.getMessage());}
        }
        void advance(){y=0;planColumn=null;if(++column==256){column=0;chunk++;}}
        void finish(boolean success,String message){
            ACTIVE.remove(w,this);chunks.close();
            if(success)source.sendSuccess(()->Component.literal(message),true);
            else source.sendFailure(Component.literal("Замок Кощея: "+message+(reserved?" Незавершённая площадка остаётся зарезервированной.":"")));
        }
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){for(Job j:List.copyOf(ACTIVE.values()))if(j.w.getServer()==e.getServer())j.step();}
    @SubscribeEvent public static void unload(LevelEvent.Unload e){if(e.getLevel() instanceof ServerLevel w){Job j=ACTIVE.get(w);if(j!=null)j.finish(false,"Мир выгружен.");}}
    @SubscribeEvent public static void stop(ServerStoppingEvent e){for(Job j:List.copyOf(ACTIVE.values()))if(j.w.getServer()==e.getServer())j.finish(false,"Сервер остановлен.");}
    private KoscheiCastleJobs(){}
}
