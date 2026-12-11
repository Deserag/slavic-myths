package org.slavicmyths.worldgen;

import java.util.*;
import java.util.function.IntFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.world.structures.SiteFootprint;
import org.slavicmyths.world.structures.forbiddencity.*;

/** Operator generation: prepare chunks, survey actual seabed, preflight, then build with a tick budget. */
@EventBusSubscriber(modid="slavicmyths")
public final class ForbiddenCityGenerationJobs {
    private static final Map<ServerLevel,Job> ACTIVE=new HashMap<>();
    private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("slavicmyths","forbidden_city");
    public static boolean busy(ServerLevel world){return ACTIVE.containsKey(world);}
    public static int start(CommandSourceStack source,BlockPos requested){
        var w=source.getLevel();
        if(!w.dimension().equals(Level.OVERWORLD)){source.sendFailure(Component.literal("Запретный город создаётся только в обычном мире, в океане."));return 0;}
        if(busy(w)||ManualStructureJobs.active(w)||KoscheiCastleJobs.busy(w)||ObservatoryGenerationJobs.busy(w)||LighthouseGenerationJobs.busy(w)||BoundedStructureSearch.active(w)){
            source.sendFailure(Component.literal("Уже выполняется генерация сооружения."));return 0;
        }
        try{
            var job=new Job(source,requested);ACTIVE.put(w,job);
            source.sendSuccess(()->Component.literal("Запретный город: обследование океана, центр X/Z "+job.x+"/"+job.z+". Высота будет рассчитана по морскому дну."),false);return 1;
        }catch(RuntimeException ex){source.sendFailure(Component.literal("Запретный город: "+ex.getMessage()));return 0;}
    }
    public static int control(CommandSourceStack source,boolean cancel){
        var job=ACTIVE.get(source.getLevel());if(job==null)return 0;
        if(cancel)job.finish(false,"Генерация отменена.");else source.sendSuccess(()->Component.literal(job.progress()),false);
        return 1;
    }
    private static final class Job {
        static final int R=ForbiddenCityPlan.RADIUS,SIZE=R*2+1;
        final CommandSourceStack source;final ServerLevel w;final SiteChunks chunks;final int x,z,minY;
        int sea=Integer.MAX_VALUE,highestWater=Integer.MIN_VALUE;
        final UUID token=UUID.randomUUID();final List<ChunkPos> footprint=new ArrayList<>();
        final int[] floors=new int[SIZE*SIZE];
        final Structure structure;final BoundingBox survey;
        BlockPos origin,arrival;ForbiddenCityPiece piece;BoundingBox box;
        int phase,chunk,column,y,scan;int high=Integer.MIN_VALUE,low=Integer.MAX_VALUE;
        long changed,nextNotice;boolean reserved;IntFunction<BlockState> states;
        Job(CommandSourceStack source,BlockPos requested){
            this.source=source;w=source.getLevel();
            var center=new ChunkPos(requested);x=center.getMiddleBlockX();z=center.getMiddleBlockZ();
            minY=w.getMinBuildHeight()+1;
            survey=new BoundingBox(x-R,minY,z-R,x+R,w.getMaxBuildHeight()-1,z+R);
            if(!w.getWorldBorder().isWithinBounds(new BlockPos(x-R,minY,z-R))||!w.getWorldBorder().isWithinBounds(new BlockPos(x+R,minY,z+R)))throw new IllegalArgumentException("Город выходит за границу мира.");
            if(!ManualStructureRecords.get(w).overlapping(survey).isEmpty())throw new IllegalArgumentException("Площадка пересекается с зарезервированной структурой.");
            structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ID);
            if(!(structure instanceof ForbiddenCityStructure))throw new IllegalStateException("Не найдена регистрация города.");
            chunks=new SiteChunks(w);SiteFootprint.appendChunks(survey,footprint);
            footprint.remove(center);footprint.add(center);
        }
        int index(int px,int pz){return (pz-z+R)*SIZE+px-x+R;}
        String progress(){
            return "Запретный город: "+switch(phase){
                case 0->"загрузка чанков "+chunk+"/"+footprint.size();
                case 1->"обследование дна "+scan+"/"+floors.length;
                case 2->"проверка блоков "+chunk+"/"+footprint.size();
                default->"строительство "+chunk+"/"+footprint.size()+", изменено блоков "+changed;
            };
        }
        void check(BlockPos pos,BlockState old,BlockState desired){
            if(old.equals(desired))return;
            if(w.getBlockEntity(pos)!=null||old.is(Blocks.BEDROCK)||old.is(Blocks.BARRIER)||old.is(Blocks.END_PORTAL)||old.is(Blocks.END_GATEWAY)||old.is(Blocks.NETHER_PORTAL)
                ||(!ManualStructureJobs.natural(old)&&!old.is(Blocks.WATER)&&!old.is(Blocks.KELP)&&!old.is(Blocks.KELP_PLANT)&&!old.is(Blocks.SEAGRASS)&&!old.is(Blocks.TALL_SEAGRASS)))
                throw new IllegalStateException("Защищённое препятствие: "+old.getBlock().getName().getString()+" в "+pos.toShortString()+". Выберите другой участок океана.");
        }
        void step(){
            try{
                if(w.getGameTime()>=nextNotice){nextNotice=w.getGameTime()+100;source.sendSuccess(()->Component.literal(progress()),false);}
                if(phase==0){
                    chunks.prefetch(footprint,chunk);
                    if(chunks.ready(footprint.get(chunk))&&++chunk==footprint.size()){phase=1;chunk=0;}
                    return;
                }
                long deadline=System.nanoTime()+Math.min(3_000_000L,chunks.budgetNanos());
                if(phase==1){
                    int operations=0;
                    while(scan<floors.length&&operations++<4096&&System.nanoTime()<deadline){
                        int px=x-R+scan%SIZE,pz=z-R+scan/SIZE;
                        int floor=w.getHeight(Heightmap.Types.OCEAN_FLOOR,px,pz);
                        floors[scan++]=floor;
                        low=Math.min(low,floor);high=Math.max(high,floor);
                        // Flat generators may report sea level -63 even when the real water is at Y=63.
                        // Read the actual highest water column, including waterlogged vegetation.
                        if((px-x+R)%8==0&&(pz-z+R)%8==0){
                            int top=w.getHeight(Heightmap.Types.WORLD_SURFACE,px,pz);
                            var pos=new BlockPos(px,top-1,pz);
                            var surface=w.getBlockState(pos);
                            if(surface.is(Blocks.ICE)||surface.is(Blocks.FROSTED_ICE)){
                                pos=pos.below();top--;surface=w.getBlockState(pos);
                            }
                            if(!surface.getFluidState().is(net.minecraft.tags.FluidTags.WATER))
                                throw new IllegalStateException("Вода не найдена в "+px+", "+pz+" (поверхность Y="+(top-1)+"). Выберите водный участок.");
                            sea=Math.min(sea,top);highestWater=Math.max(highestWater,top);
                        }
                    }
                    if(scan<floors.length)return;
                    // Keep the city on the seabed, regardless of whether its towers reach the surface.
                    // Shallow water may require cutting the upper terrain; no fixed minimum ocean depth.
                    int street=ForbiddenCityElevation.street(minY,w.getMaxBuildHeight(),sea,high);
                    if(highestWater-sea>2)throw new IllegalStateException("Неоднородная поверхность воды: Y="+sea+".."+highestWater+".");
                    origin=new BlockPos(x,street,z);arrival=origin.offset(0,1,100);
                    piece=new ForbiddenCityPiece(origin,w.getSeed()^origin.asLong(),sea-street,minY);
                    box=piece.getBoundingBox();
                    if(!StructureCoverageService.referencesFit(new ChunkPos(origin),List.of(piece)))throw new IllegalStateException("Габариты города превышают радиус ссылок структуры.");
                    var owner=w.getChunkSource().getChunkNow(x>>4,z>>4);
                    if(owner==null)throw new IllegalStateException("Центральный чанк недоступен.");
                    var existing=owner.getAllStarts().get(structure);
                    if(existing!=null&&existing.isValid())throw new IllegalStateException("На этом месте уже есть Запретный город.");
                    phase=2;chunk=0;column=0;y=minY;states=null;
                    source.sendSuccess(()->Component.literal("Запретный город: улицы Y="+origin.getY()+", дно Y="+low+".."+high+", поверхность воды Y="+sea+". Проверка площадки."),false);
                    return;
                }
                int operations=0;
                while(chunk<footprint.size()&&operations++<8192&&System.nanoTime()<deadline){
                    ChunkPos cp=footprint.get(chunk);
                    if(w.getChunkSource().getChunkNow(cp.x,cp.z)==null)throw new IllegalStateException("Подготовленный чанк недоступен.");
                    int px=cp.getMinBlockX()+(column&15),pz=cp.getMinBlockZ()+(column>>4);
                    if(px<box.minX()||px>box.maxX()||pz<box.minZ()||pz>box.maxZ()){nextColumn();continue;}
                    if(states==null){
                        int floor=floors[index(px,pz)];
                        states=piece.manualColumn(px,pz,floor);
                        y=Math.max(minY,Math.min(origin.getY()-8,floor));
                    }
                    if(y>box.maxY()){nextColumn();continue;}
                    var desired=states.apply(y);
                    if(desired!=null){
                        var pos=new BlockPos(px,y,pz);var old=w.getBlockState(pos);
                        check(pos,old,desired);
                        if(phase==3&&!old.equals(desired)){
                            if(!w.setBlock(pos,desired,2))throw new IllegalStateException("Не удалось поставить блок: "+pos.toShortString());
                            changed++;
                        }
                    }
                    y++;
                }
                if(chunk<footprint.size())return;
                if(phase==2){
                    if(!ManualStructureRecords.get(w).overlapping(box).isEmpty())throw new IllegalStateException("Площадка занята во время проверки.");
                    ManualStructureRecords.get(w).add(token,"construction",0,arrival,box);reserved=true;
                    phase=3;chunk=0;column=0;states=null;y=minY;return;
                }
                var owner=new ChunkPos(origin);var center=w.getChunkSource().getChunkNow(owner.x,owner.z);
                if(center==null)throw new IllegalStateException("Центральный чанк недоступен.");
                center.setStartForStructure(structure,new StructureStart(structure,owner,0,new PiecesContainer(List.of(piece))));center.setUnsaved(true);
                for(var cp:footprint){var c=w.getChunkSource().getChunkNow(cp.x,cp.z);if(c!=null){c.addReferenceForStructure(structure,owner.toLong());c.setUnsaved(true);}}
                ManualStructureRecords.get(w).replace(token,"site/forbidden_city",0,arrival,box);
                int guards=org.slavicmyths.marine.forbiddencity.MorCityGuards.populate(w,origin,box);
                finish(true,"Стражей размещено: "+guards+". Город создан. Вход: "+arrival.toShortString()+". Цитадель: "+origin.offset(0,1,-96).toShortString()+". Изменено блоков: "+changed+".");
            }catch(RuntimeException ex){finish(false,ex.getMessage());}
        }
        void nextColumn(){states=null;y=minY;if(++column==256){column=0;chunk++;}}
        void finish(boolean success,String message){
            chunks.close();ACTIVE.remove(w,this);
            if(success)source.sendSuccess(()->Component.literal("Запретный город: "+message),true);
            else source.sendFailure(Component.literal("Запретный город: "+message+(reserved?" Частично построенная территория остаётся зарезервированной.":"")));
        }
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){for(var j:List.copyOf(ACTIVE.values()))if(j.w.getServer()==e.getServer())j.step();}
    @SubscribeEvent public static void unload(LevelEvent.Unload e){if(e.getLevel() instanceof ServerLevel w){var j=ACTIVE.get(w);if(j!=null)j.finish(false,"Мир выгружен.");}}
    @SubscribeEvent public static void stop(ServerStoppingEvent e){for(var j:List.copyOf(ACTIVE.values()))if(j.w.getServer()==e.getServer())j.finish(false,"Сервер остановлен.");}
    private ForbiddenCityGenerationJobs(){}
}
