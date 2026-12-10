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
public final class LighthouseGenerationJobs {
    private static final Map<ServerLevel,Job> ACTIVE=new HashMap<>();
    private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("slavicmyths","great_lighthouse");
    private static final ResourceLocation PALACE_ID=ResourceLocation.fromNamespaceAndPath("slavicmyths","sirin_palace");
    private static final ResourceLocation DRAGON_ID=ResourceLocation.fromNamespaceAndPath("slavicmyths","dragon_mother_island");
    private static final ResourceLocation TEMPLE_ID=ResourceLocation.fromNamespaceAndPath("slavicmyths","chernorizets_temple");
    private static final Set<String> END_NATURE=Set.of(
        "silent_stone","silver_scree","silent_moss","silvergrass","moon_flower","silent_stone_rubble","silent_stone_growth",
        "ridge_crystal_stone","ridge_crystal_growth","ridge_moss","shadowgrass","ridge_flower",
        "forgotten_stone","forgotten_runic_stone","forgotten_weathered_stone","forgotten_overgrown_stone","forgotten_moss","forgotten_mushroom","memory_grass","forgotten_flower","glowing_tendril","forgotten_growth",
        "star_sand","compacted_star_sand","star_stone","crystal_slate","star_ore","star_grass","shining_flower","star_crystal_growth",
        "grove_stone","porous_grove_stone","overgrown_grove_stone","luminous_grove_moss","grove_roots","grove_log","celestial_giant_leaves","azure_willow_leaves","star_conifer_leaves","grove_fern","celestial_grass","grove_flower","grove_wood",
        "lake_stone","lake_sediment","lake_moss","lake_reed","lake_flower","lake_watergrass",
        "crimson_island_stone","crimson_island_soil","crimson_island_moss","crimson_bloom_stem","crimson_bloom_petal","crimson_bloom_heart","crimson_coral_branch","crimson_island_flower","crimson_island_grass",
        "deep_island_stone","deep_island_slate","deep_island_moss","deep_island_mineral","deep_island_crystal","deep_island_bloom","deep_island_tendril","end_crystal_block");
    public static BlockPos defaultOrigin(CommandSourceStack source){
        int y=source.getLevel().dimension().equals(Level.OVERWORLD)?180:LighthousePlan.FLOOR_Y;
        return BlockPos.containing(source.getPosition()).atY(y);
    }
    public static boolean replaceable(BlockState state,boolean force){
        if(state.hasBlockEntity()||state.is(Blocks.BEDROCK)||state.is(Blocks.END_PORTAL)||state.is(Blocks.END_GATEWAY)||state.is(Blocks.NETHER_PORTAL)||state.is(Blocks.BARRIER))return false;
        if(force||state.isAir()||state.is(Blocks.END_STONE)||state.is(Blocks.OBSIDIAN)||state.is(Blocks.CHORUS_PLANT)||state.is(Blocks.CHORUS_FLOWER)||!state.getFluidState().isEmpty()||ManualStructureJobs.natural(state))return true;
        var id=BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return id.getNamespace().equals("slavicmyths")&&END_NATURE.contains(id.getPath());
    }
    public static int start(CommandSourceStack source,BlockPos origin){return start(source,origin,false);}
    public static int start(CommandSourceStack source,BlockPos origin,boolean force){return startMonument(source,origin,force,false,false,false);}
    public static BlockPos palaceOrigin(CommandSourceStack source){return BlockPos.containing(source.getPosition()).atY(source.getLevel().dimension().equals(Level.OVERWORLD)?180:SirinPalacePlan.FLOOR_Y);}
    public static int startPalace(CommandSourceStack source,BlockPos origin,boolean force){return startMonument(source,origin,force,true,false,false);}
    public static BlockPos dragonOrigin(CommandSourceStack source){return BlockPos.containing(source.getPosition()).atY(source.getLevel().dimension().equals(Level.OVERWORLD)?180:DragonMotherIslandPlan.FLOOR_Y);}
    public static int startDragon(CommandSourceStack source,BlockPos origin,boolean force){return startMonument(source,origin,force,false,true,false);}
    public static BlockPos templeOrigin(CommandSourceStack source){
        var at=BlockPos.containing(source.getPosition());var world=source.getLevel();
        int surface=world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,at.getX(),at.getZ())-1;
        return at.atY(surface>=world.getMinBuildHeight()?surface:at.getY()-1);
    }
    public static int startTemple(CommandSourceStack source,BlockPos origin,boolean force){return startMonument(source,origin,force,false,false,true);}
    private static int startMonument(CommandSourceStack source,BlockPos origin,boolean force,boolean palace,boolean dragon,boolean temple){
        String title=temple?"Храм Черноризца":dragon?"Остров прародительницы":palace?"Дворец Сирина":"Великий маяк";
        ServerLevel w=source.getLevel();
        if(!w.dimension().equals(Level.END)&&!w.dimension().equals(Level.OVERWORLD)){source.sendFailure(Component.literal(title+": генерация доступна в Крае и обычном мире."));return 0;}
        if(ACTIVE.containsKey(w)||ObservatoryGenerationJobs.busy(w)){source.sendFailure(Component.literal("Генерация сооружения Энда уже выполняется. Используйте generation status или cancel."));return 0;}
        try{
            var job=new Job(source,origin,force,palace,dragon,temple);
            ACTIVE.put(w,job);
            source.sendSuccess(()->Component.literal(title+": подготовка площадки "+origin.toShortString()+" ("+(temple?"101 × 101":palace||dragon?"251 × 251":"201 × 201")+" блоков)."),false);
            return 1;
        }catch(RuntimeException e){source.sendFailure(Component.literal(title+": "+e.getMessage()));return 0;}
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
        final UUID token=UUID.randomUUID();final SiteChunks chunks;final StructurePiece piece;
        final boolean palace,dragon,temple;final String title;final java.util.function.BiFunction<Integer,Integer,java.util.function.IntFunction<BlockState>> columnStates;
        final boolean force;final Structure structure;final BoundingBox box;final List<ChunkPos> footprint=new ArrayList<>();
        final List<BoundingBox> clips=new ArrayList<>();
        List<DragonMotherIslandPiece.CrystalPlacement> dragonCrystals=List.of();int crystalIndex;
        int phase,chunk,scanColumn,scanY,clip;java.util.function.IntFunction<BlockState> scanStates;long changed;boolean reserved;long nextNotice;
        Job(CommandSourceStack source,BlockPos origin,boolean force,boolean palace,boolean dragon,boolean temple){
            this.palace=palace;this.dragon=dragon;this.temple=temple;this.title=temple?"Храм Черноризца":dragon?"Остров прародительницы":palace?"Дворец Сирина":"Великий маяк";
            this.force=force;
            this.source=source;this.w=source.getLevel();this.origin=origin.immutable();
            arrival=temple?origin.offset(0,1,35):dragon?origin.offset(-70,1,-24):origin.offset(palace?103:30,1,0);chunks=new SiteChunks(w);
            if(temple){
                if(origin.getY()<=w.getMinBuildHeight())throw new IllegalArgumentException("Пол храма должен находиться выше коренной породы.");
                var p=new ChernorizetsTemplePiece(origin,w.getSeed()^origin.asLong(),w.getMinBuildHeight()+1);piece=p;
                columnStates=p::manualColumn;
            }else if(dragon){
                var p=new DragonMotherIslandPiece(origin,w.getSeed()^origin.asLong());piece=p;dragonCrystals=p.crystalPlacements();
                columnStates=(x,z)->{var col=p.manualColumn(x,z);return y->p.manualState(col,y);};
            }else if(palace){
                var p=new SirinPalacePiece(origin,w.getSeed()^origin.asLong());piece=p;
                columnStates=(x,z)->{var col=p.manualColumn(x,z);return y->p.manualState(col,y);};
            }else{
                var p=new GreatLighthousePiece(origin,w.getSeed()^origin.asLong());piece=p;
                columnStates=(x,z)->{var col=p.manualColumn(x,z);return y->p.manualAffects(col,y)?p.manualState(col,y):null;};
            }
            box=piece.getBoundingBox();
            if(box.minY()<w.getMinBuildHeight()||box.maxY()>=w.getMaxBuildHeight())throw new IllegalArgumentException("Недопустимая высота основания: остров и башня должны помещаться в границах мира.");
            if(!w.getWorldBorder().isWithinBounds(new BlockPos(box.minX(),origin.getY(),box.minZ()))||
                !w.getWorldBorder().isWithinBounds(new BlockPos(box.maxX(),origin.getY(),box.maxZ())))throw new IllegalArgumentException("Площадка выходит за границу мира.");
            if(!ManualStructureRecords.get(w).overlapping(box).isEmpty())throw new IllegalArgumentException("Площадка уже зарезервирована другой постройкой.");
            structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(temple?TEMPLE_ID:dragon?DRAGON_ID:palace?PALACE_ID:ID);
            if(temple?!(structure instanceof ChernorizetsTempleStructure):dragon?!(structure instanceof DragonMotherIslandStructure):palace?!(structure instanceof SirinPalaceStructure):!(structure instanceof GreatLighthouseStructure))throw new IllegalStateException("Не найдена регистрация: "+title);
            SiteFootprint.appendChunks(box,footprint);
            // Put the heart/arena chunk last, preventing the resident from spawning during most of construction.
            ChunkPos owner=new ChunkPos(origin);footprint.remove(owner);footprint.add(owner);
            for(ChunkPos cp:footprint)for(int y=box.minY();y<=box.maxY();y+=8)
                clips.add(SiteFootprint.clip(cp,y,Math.min(y+7,box.maxY())));
            scanY=box.minY();
        }
        String progress(){if(phase==3)return title+": кристаллы "+crystalIndex+"/"+dragonCrystals.size()+", изменено блоков: "+changed;return title+": "+(phase==0?"загрузка чанков ":phase==1?"проверка площадки ": "строительство ")+(phase==2?clip+"/"+clips.size():chunk+"/"+footprint.size())+", изменено блоков: "+changed;}
        void check(BlockPos pos,BlockState old,BlockState desired){
            if(old.equals(desired))return;
            if(w.getBlockEntity(pos)!=null||!replaceable(old,force))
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
                        if((dragon||temple)&&scanColumn==0&&scanY==box.minY()&&w.getChunkSource().getChunkNow(cp.x,cp.z).getAllReferences().values().stream().anyMatch(ref->!ref.isEmpty()))
                            throw new IllegalStateException("Обнаружена существующая структура в пределах площадки.");
                        if(cp.equals(new ChunkPos(origin))&&scanColumn==0&&scanY==box.minY()){
                            var existing=w.getChunkSource().getChunkNow(cp.x,cp.z).getAllStarts().get(structure);
                            if(existing!=null&&existing.isValid())throw new IllegalStateException("В центральном чанке уже есть это сооружение.");
                        }
                        int x=cp.getMinBlockX()+(scanColumn&15),z=cp.getMinBlockZ()+(scanColumn>>4);
                        if(x>=box.minX()&&x<=box.maxX()&&z>=box.minZ()&&z<=box.maxZ()){
                            int top=Math.min(box.maxY(),w.getHeight(Heightmap.Types.WORLD_SURFACE,x,z)-1);
                            if(scanY<=top){
                                var pos=new BlockPos(x,scanY,z);
                                if(scanStates==null)scanStates=columnStates.apply(x,z);
                                var desired=scanStates.apply(scanY);
                                if(desired!=null)check(pos,w.getBlockState(pos),desired);
                                scanY++;continue;
                            }
                        }
                        scanY=box.minY();scanStates=null;if(++scanColumn==256){scanColumn=0;chunk++;}
                    }
                    if(chunk==footprint.size()){
                        if(!ManualStructureRecords.get(w).overlapping(box).isEmpty())throw new IllegalStateException("Площадка была занята во время подготовки.");
                        ManualStructureRecords.get(w).add(token,"construction",0,arrival,box);reserved=true;phase=2;
                    }
                    return;
                }
                if(phase==2)while(clip<clips.size()&&System.nanoTime()<deadline){
                    BoundingBox c=clips.get(clip++);
                    ChunkPos cp=new ChunkPos(new BlockPos(c.minX(),origin.getY(),c.minZ()));
                    for(int x=Math.max(c.minX(),box.minX());x<=Math.min(c.maxX(),box.maxX());x++)
                        for(int z=Math.max(c.minZ(),box.minZ());z<=Math.min(c.maxZ(),box.maxZ());z++){
                            var column=columnStates.apply(x,z);
                            for(int y=c.minY();y<=c.maxY();y++){
                                var desired=column.apply(y);if(desired==null)continue;
                                // Clear planned formation cells now, place the complete crystals only after all supports exist.
                                if(dragon&&desired.is(LighthouseBlocks.CRYSTALS.get()))desired=Blocks.AIR.defaultBlockState();
                                var pos=new BlockPos(x,y,z);var old=w.getBlockState(pos);
                                if(old.equals(desired))continue;
                                check(pos,old,desired);
                                if(!w.setBlock(pos,desired,dragon||temple?net.minecraft.world.level.block.Block.UPDATE_CLIENTS|net.minecraft.world.level.block.Block.UPDATE_KNOWN_SHAPE:2))throw new IllegalStateException("Не удалось разместить блок: "+pos.toShortString());
                                changed++;
                            }
                        }
                }
                if(clip<clips.size())return;
                if(dragon){
                    phase=3;
                    while(crystalIndex<dragonCrystals.size()&&System.nanoTime()<deadline){
                        var formation=dragonCrystals.get(crystalIndex);
                        if(!DragonMotherIslandPiece.placeCrystal(w,formation))throw new IllegalStateException("Не удалось установить кристалл в "+formation.root().toShortString());
                        changed+=EndCrystalGeometry.count(formation.stage());crystalIndex++;
                    }
                    if(crystalIndex<dragonCrystals.size())return;
                }
                ChunkPos owner=new ChunkPos(origin);
                var center=w.getChunkSource().getChunkNow(owner.x,owner.z);
                if(center==null)throw new IllegalStateException("Центральный чанк недоступен.");
                center.setStartForStructure(structure,new StructureStart(structure,owner,0,new PiecesContainer(List.of(piece))));
                center.setUnsaved(true);
                for(ChunkPos cp:footprint){var c=w.getChunkSource().getChunkNow(cp.x,cp.z);if(c!=null){c.addReferenceForStructure(structure,owner.toLong());c.setUnsaved(true);}}
                ManualStructureRecords.get(w).replace(token,temple?"site/chernorizets_temple":dragon?"site/dragon_mother_island":palace?"site/sirin_palace":"site/great_lighthouse",0,arrival,box);
                if(temple){finish(true,"Постройка создана. Вход: "+arrival.toShortString()+"; зал: "+origin.above().toShortString()+".");return;}
                if(dragon){finish(true,"Постройка создана. Вход: "+arrival.toShortString()+"; гнездо: "+origin.offset(DragonMotherIslandPlan.ARENA_X,DragonMotherIslandPlan.ARENA_Y+1,DragonMotherIslandPlan.ARENA_Z).toShortString()+".");return;}
                if(palace){finish(true,"Постройка создана. Вход: "+arrival.toShortString()+"; покои: "+origin.above(SirinPalacePlan.ARENA_Y+1).toShortString()+".");return;}
                var heart=origin.above(112);
                boolean resident=w.getBlockEntity(heart) instanceof LighthouseCoreBlock.Tile tile&&tile.spawnGuardianForCommand(w);
                finish(true,"Постройка создана. Вход: "+arrival.toShortString()+"; центр: "+origin.toShortString()+
                    (resident?". Хранитель создан.":". Хранитель не появился: проверьте свободное место в нижнем зале."));
            }catch(RuntimeException ex){finish(false,ex.getMessage());}
        }
        void finish(boolean success,String message){
            chunks.close();ACTIVE.remove(w,this);
            if(success)source.sendSuccess(()->Component.literal(title+": "+message),true);
            else source.sendFailure(Component.literal(title+": "+message+(reserved?" Частично построенная площадка остаётся зарезервированной.":"")));
        }
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){for(Job j:List.copyOf(ACTIVE.values()))if(j.w.getServer()==e.getServer())j.step();}
    @SubscribeEvent public static void unload(LevelEvent.Unload e){if(e.getLevel() instanceof ServerLevel w){Job j=ACTIVE.get(w);if(j!=null)j.finish(false,"Мир выгружен.");}}
    @SubscribeEvent public static void stop(ServerStoppingEvent e){for(Job j:List.copyOf(ACTIVE.values()))if(j.w.getServer()==e.getServer())j.finish(false,"Сервер остановлен.");}
    private LighthouseGenerationJobs(){}
    public static boolean busy(ServerLevel world){return ACTIVE.containsKey(world);}
}
