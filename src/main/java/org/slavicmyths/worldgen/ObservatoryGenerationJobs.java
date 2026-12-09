package org.slavicmyths.worldgen;

import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.world.dimensions.end.*;
import org.slavicmyths.world.structures.SiteFootprint;

/** Explicit operator generation in the End or Overworld; native worldgen remains End-only. */
@EventBusSubscriber(modid="slavicmyths")
public final class ObservatoryGenerationJobs {
    private static final Map<ServerLevel,Job> ACTIVE=new HashMap<>();
    private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("slavicmyths","star_observatory");
    public static BlockPos defaultOrigin(CommandSourceStack source){
        int y=source.getLevel().dimension().equals(Level.OVERWORLD)?160:StarObservatoryPlan.FLOOR_Y;
        return BlockPos.containing(source.getPosition()).atY(y);
    }
    public static int start(CommandSourceStack source,BlockPos origin){return start(source,origin,false);}
    public static int start(CommandSourceStack source,BlockPos origin,boolean force){
        ServerLevel w=source.getLevel();
        if(!w.dimension().equals(Level.END)&&!w.dimension().equals(Level.OVERWORLD)){source.sendFailure(Component.literal("Обитель звёзд: генерация доступна в Крае и обычном мире."));return 0;}
        if(ACTIVE.containsKey(w)||LighthouseGenerationJobs.busy(w)){source.sendFailure(Component.literal("Генерация Обители звёзд уже выполняется. Используйте generation status или cancel."));return 0;}
        try{
            var job=new Job(source,origin,force);
            ACTIVE.put(w,job);
            source.sendSuccess(()->Component.literal("Обитель звёзд: подготовка площадки "+origin.toShortString()+" (251 × 251 блоков)."),false);
            return 1;
        }catch(RuntimeException e){source.sendFailure(Component.literal("Обитель звёзд: "+e.getMessage()));return 0;}
    }
    public static int control(CommandSourceStack source,boolean cancel){
        Job job=ACTIVE.get(source.getLevel());if(job==null)return 0;
        if(cancel){
            job.finish(false,job.reserved?"Генерация отменена.":"Генерация отменена; блоки не изменены.");
        }else source.sendSuccess(()->Component.literal(job.progress()),false);
        return 1;
    }
    private static final class Job {
        final CommandSourceStack source;final ServerLevel w;final BlockPos origin,arrival;
        final UUID token=UUID.randomUUID();final SiteChunks chunks;final StarObservatoryPiece piece;
        final boolean force;final Structure structure;final BoundingBox box;final List<ChunkPos> footprint=new ArrayList<>();
        final List<BoundingBox> clips=new ArrayList<>();
        int phase,chunk,scanColumn,scanY,clip;long changed;boolean reserved;long nextNotice;
        Job(CommandSourceStack source,BlockPos origin,boolean force){
            this.force=force;
            this.source=source;this.w=source.getLevel();this.origin=origin.immutable();
            arrival=origin.offset(0,11,101);chunks=new SiteChunks(w);
            piece=new StarObservatoryPiece(origin,w.getSeed()^origin.asLong());box=piece.getBoundingBox();
            if(box.minY()<w.getMinBuildHeight()||box.maxY()>=w.getMaxBuildHeight())throw new IllegalArgumentException("Недопустимая высота основания: остров и обсерватория должны помещаться в границах мира.");
            if(!w.getWorldBorder().isWithinBounds(new BlockPos(box.minX(),origin.getY(),box.minZ()))||
                !w.getWorldBorder().isWithinBounds(new BlockPos(box.maxX(),origin.getY(),box.maxZ())))throw new IllegalArgumentException("Площадка выходит за границу мира.");
            if(!ManualStructureRecords.get(w).overlapping(box).isEmpty())throw new IllegalArgumentException("Площадка уже зарезервирована другой постройкой.");
            structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ID);
            if(!(structure instanceof StarObservatoryStructure))throw new IllegalStateException("Не найдена регистрация Обители звёзд.");
            SiteFootprint.appendChunks(box,footprint);
            // Put the heart/arena chunk last, preventing the resident from spawning during most of construction.
            ChunkPos owner=new ChunkPos(org.slavicmyths.entity.boss.end.stargazer.StarEncounter.residentProjector(origin));footprint.remove(owner);footprint.add(owner);
            for(ChunkPos cp:footprint)for(int y=box.minY();y<=box.maxY();y+=8)
                clips.add(SiteFootprint.clip(cp,y,Math.min(y+7,box.maxY())));
            scanY=box.minY();
        }
        String progress(){return "Обитель звёзд: "+(phase==0?"загрузка чанков ":phase==1?"проверка площадки ": "строительство ")+(phase==2?clip+"/"+clips.size():chunk+"/"+footprint.size())+", изменено блоков: "+changed;}
        void check(BlockPos pos,BlockState old,BlockState desired){
            if(old.equals(desired))return;
            if(w.getBlockEntity(pos)!=null||!LighthouseGenerationJobs.replaceable(old,force))
                throw new IllegalStateException("Препятствие "+old.getBlock().getName().getString()+" в "+pos.toShortString()+". "+(force?"Защищённый блок нельзя заменить.":"Выберите другое место или используйте режим force."));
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
                    int checks=0;
                    while(chunk<footprint.size()&&checks++<8192&&System.nanoTime()<deadline){
                        ChunkPos cp=footprint.get(chunk);
                        if(w.getChunkSource().getChunkNow(cp.x,cp.z)==null)throw new IllegalStateException("Подготовленный чанк недоступен.");
                        // References to neighboring structures are not physical collisions.
                        if(cp.equals(new ChunkPos(origin))&&scanColumn==0&&scanY==box.minY()){
                            var existing=w.getChunkSource().getChunkNow(cp.x,cp.z).getAllStarts().get(structure);
                            if(existing!=null&&existing.isValid())throw new IllegalStateException("В центральном чанке уже есть Обитель звёзд.");
                        }
                        int x=cp.getMinBlockX()+(scanColumn&15),z=cp.getMinBlockZ()+(scanColumn>>4);
                        if(x>=box.minX()&&x<=box.maxX()&&z>=box.minZ()&&z<=box.maxZ()){
                            int top=Math.min(box.maxY(),w.getHeight(Heightmap.Types.WORLD_SURFACE,x,z)-1);
                            if(scanY<=top){
                                var pos=new BlockPos(x,scanY,z);
                                var column=piece.manualColumn(x,z);
                                if(piece.manualAffects(column,scanY))check(pos,w.getBlockState(pos),piece.manualState(column,scanY));
                                scanY++;continue;
                            }
                        }
                        scanY=box.minY();if(++scanColumn==256){scanColumn=0;chunk++;}
                    }
                    if(chunk==footprint.size()){
                        if(!ManualStructureRecords.get(w).overlapping(box).isEmpty())throw new IllegalStateException("Площадка была занята во время подготовки.");
                        ManualStructureRecords.get(w).add(token,"construction",0,arrival,box);reserved=true;phase=2;
                    }
                    return;
                }
                while(clip<clips.size()&&System.nanoTime()<deadline){
                    BoundingBox c=clips.get(clip++);
                    ChunkPos cp=new ChunkPos(new BlockPos(c.minX(),origin.getY(),c.minZ()));
                    for(int x=Math.max(c.minX(),box.minX());x<=Math.min(c.maxX(),box.maxX());x++)
                        for(int z=Math.max(c.minZ(),box.minZ());z<=Math.min(c.maxZ(),box.maxZ());z++){
                            var column=piece.manualColumn(x,z);
                            for(int y=c.minY();y<=c.maxY();y++){
                                if(!piece.manualAffects(column,y))continue;
                                var pos=new BlockPos(x,y,z);var old=w.getBlockState(pos);var desired=piece.manualState(column,y);
                                if(old.equals(desired))continue;
                                check(pos,old,desired);
                                if(!w.setBlock(pos,desired,2))throw new IllegalStateException("Не удалось разместить блок: "+pos.toShortString());
                                piece.manualInitialize(w,pos);
                                changed++;
                            }
                        }
                }
                if(clip<clips.size())return;
                ChunkPos owner=new ChunkPos(origin);
                var center=w.getChunkSource().getChunkNow(owner.x,owner.z);
                if(center==null)throw new IllegalStateException("Центральный чанк недоступен.");
                center.setStartForStructure(structure,new StructureStart(structure,owner,0,new PiecesContainer(List.of(piece))));
                center.setUnsaved(true);
                for(ChunkPos cp:footprint){var c=w.getChunkSource().getChunkNow(cp.x,cp.z);if(c!=null){c.addReferenceForStructure(structure,owner.toLong());c.setUnsaved(true);}}
                ManualStructureRecords.get(w).replace(token,"site/star_observatory",0,arrival,box);
                var heart=org.slavicmyths.entity.boss.end.stargazer.StarEncounter.residentProjector(origin);
                boolean resident=false;
                if(w.getBlockEntity(heart) instanceof ObservatoryProjectorBlock.Tile tile){tile.bind(origin,StarObservatoryPlan.RESIDENT_DEVICE);resident=tile.spawnStargazerForCommand(w);}
                finish(true,"Постройка создана. Вход: "+arrival.toShortString()+"; центр: "+origin.toShortString()+
                    (resident?". Звездочёт создан.":". Звездочёт не появился: проверьте свободное место в главном зале обсерватории."));
            }catch(RuntimeException ex){finish(false,ex.getMessage());}
        }
        void finish(boolean success,String message){
            chunks.close();ACTIVE.remove(w,this);
            if(success)source.sendSuccess(()->Component.literal("Обитель звёзд: "+message),true);
            else source.sendFailure(Component.literal("Обитель звёзд: "+message+(reserved?" Частично построенная площадка остаётся зарезервированной.":"")));
        }
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){for(Job j:List.copyOf(ACTIVE.values()))if(j.w.getServer()==e.getServer())j.step();}
    @SubscribeEvent public static void unload(LevelEvent.Unload e){if(e.getLevel() instanceof ServerLevel w){Job j=ACTIVE.get(w);if(j!=null)j.finish(false,"Мир выгружен.");}}
    @SubscribeEvent public static void stop(ServerStoppingEvent e){for(Job j:List.copyOf(ACTIVE.values()))if(j.w.getServer()==e.getServer())j.finish(false,"Сервер остановлен.");}
    public static boolean busy(ServerLevel world){return ACTIVE.containsKey(world);}
    private ObservatoryGenerationJobs(){}
}
