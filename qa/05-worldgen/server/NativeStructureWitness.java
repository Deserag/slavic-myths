package org.slavicmyths.perfqa;

import com.google.gson.GsonBuilder;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Bounded native witness. Optional planning preflight is diagnostic; PASS still requires real FULL chunks. */
@EventBusSubscriber(modid="slavicmyths")
public final class NativeStructureWitness {
    private static final TicketType<Long> TICKET=TicketType.create("qa_native_witness",Long::compare);
    private static final int MAX_CANDIDATES=Math.clamp(Integer.getInteger("slavicmyths.perfqa.witnessBudget",32),1,128),MAX_FOOTPRINT=384;
    private static final int MAX_RING=Math.clamp(Integer.getInteger("slavicmyths.perfqa.witnessRing",10),1,16);
    private static final boolean PREFLIGHT=Boolean.getBoolean("slavicmyths.perfqa.witnessPlan");
    private static Session active;
    @SubscribeEvent public static void start(ServerStartedEvent e)throws Exception{
        String name=System.getProperty("slavicmyths.perfqa.witness");
        if(name==null)return;
        String dim=System.getProperty("slavicmyths.perfqa.dimension");
        var level=e.getServer().getLevel(switch(dim){case "minecraft:the_nether"->Level.NETHER;case "minecraft:the_end"->Level.END;default->throw new IllegalArgumentException(dim);});
        if(level==null)throw new IllegalStateException("Missing dimension "+dim);
        active=new Session(level,name);active.write(false,null);
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        if(active==null||active.done)return;
        try{active.step();}catch(Exception ex){ex.printStackTrace();try{active.finish(ex.toString());}catch(Exception io){io.printStackTrace();e.getServer().halt(false);}}
    }
    private static final class Session{
        final ServerLevel w;final Path output;
        final ResourceLocation id;final Structure structure;
        final List<ChunkPos> candidates=new ArrayList<>(),footprint=new ArrayList<>();
        final List<Map<String,Object>> attempts=new ArrayList<>(),checked=new ArrayList<>(),containers=new ArrayList<>();
        final long started=System.nanoTime();
        ChunkPos pending,owner;StructureStart found;BoundingBox box;
        int cursor,index,cooldown,refCount,scanned;long requested,pressure;
        boolean done;
        int planRejected,planAccepted;final List<Map<String,Object>> plans=new ArrayList<>();
        Session(ServerLevel w,String name)throws Exception{
            this.w=w;output=Path.of(System.getProperty("slavicmyths.perfqa.output"));Files.createDirectories(output);
            id=ResourceLocation.fromNamespaceAndPath("slavicmyths",name);
            structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(id);
            var set=w.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).get(id);
            if(structure==null||set==null||!(set.placement() instanceof RandomSpreadStructurePlacement placement)||set.structures().stream().noneMatch(s->s.structure().value()==structure))throw new IllegalStateException("Missing native set "+id);
            var cache=w.getChunkSource();var state=cache.getGeneratorState();var source=cache.getGenerator().getBiomeSource();var climate=cache.randomState().sampler();
            var unique=new HashSet<ChunkPos>();
            for(int ring=0;ring<=MAX_RING&&candidates.size()<MAX_CANDIDATES;ring++)for(int x=-ring;x<=ring&&candidates.size()<MAX_CANDIDATES;x++)for(int z=-ring;z<=ring&&candidates.size()<MAX_CANDIDATES;z++){
                if(Math.max(Math.abs(x),Math.abs(z))!=ring)continue;
                var c=placement.getPotentialStructureChunk(w.getSeed(),x*placement.spacing(),z*placement.spacing());scanned++;
                if(!unique.add(c)||!placement.isStructureChunk(state,c.x,c.z))continue;
                if(w.dimension()==Level.END&&Math.hypot((double)c.getMiddleBlockX(),(double)c.getMiddleBlockZ())<1200)continue;
                boolean biome=false;
                for(int y:new int[]{8,16,24,32,40})if(structure.biomes().contains(source.getNoiseBiome(c.x*4+2,y,c.z*4+2,climate))){biome=true;break;}
                if(biome)candidates.add(c);
            }
            System.out.println("QA_NATIVE_WITNESS_BEGIN structure="+id+" candidates="+candidates.size()+" scanned="+scanned);
        }
        void release(){if(pending!=null){w.getChunkSource().removeRegionTicket(TICKET,pending,0,1L);pending=null;}}
        void step()throws Exception{
            if(System.nanoTime()-started>3_300_000_000_000L)throw new IllegalStateException("55min witness budget "+id);
            if(pending!=null){
                var chunk=w.getChunkSource().getChunkNow(pending.x,pending.z);
                if(chunk==null){if(System.nanoTime()-requested>180_000_000_000L)throw new IllegalStateException("FULL chunk timeout "+pending);return;}
                double wait=(System.nanoTime()-requested)/1e6;
                if(found==null){
                    var start=chunk.getStartForStructure(structure);boolean valid=start!=null&&start.isValid();
                    attempts.add(Map.of("x",pending.x,"z",pending.z,"valid_start",valid,"wait_ms",wait));
                    System.out.println("QA_NATIVE_WITNESS_CANDIDATE "+id+" "+pending+" valid="+valid);
                    if(valid){
                        found=start;owner=pending;box=start.getBoundingBox();
                        if(found.getPieces().isEmpty())throw new IllegalStateException("Empty native start");
                        long area=(long)((box.maxX()>>4)-(box.minX()>>4)+1)*((box.maxZ()>>4)-(box.minZ()>>4)+1);
                        if(area<=0||area>MAX_FOOTPRINT)throw new IllegalStateException("Footprint outside QA budget: "+area);
                        for(int x=box.minX()>>4;x<=box.maxX()>>4;x++)for(int z=box.minZ()>>4;z<=box.maxZ()>>4;z++)footprint.add(new ChunkPos(x,z));
                        System.out.println("QA_NATIVE_WITNESS_FOUND "+id+" owner="+owner+" footprint="+area);
                    }
                    release();cursor++;write(false,null);
                }else{
                    boolean referenced=chunk.getAllReferences().containsKey(structure)&&chunk.getAllReferences().get(structure).contains(owner.toLong());
                    if(referenced)refCount++;
                    checked.add(Map.of("x",pending.x,"z",pending.z,"wait_ms",wait,"references_owner",referenced));
                    for(var block:chunk.getBlockEntities().values())if(box.isInside(block.getBlockPos())&&block instanceof RandomizableContainerBlockEntity loot){
                        var row=new LinkedHashMap<String,Object>();row.put("position",block.getBlockPos().toShortString());row.put("table",loot.getLootTable()==null?null:loot.getLootTable().location().toString());containers.add(row);
                    }
                    release();index++;
                    if(index==footprint.size()){if(refCount==0)throw new IllegalStateException("No chunk references native owner");finish(null);return;}
                    if(index%8==0)write(false,null);
                }
                cooldown=w.getServer().getAverageTickTimeNanos()>35_000_000L?5:1;return;
            }
            if(Files.exists(output.resolve("pressure.flag"))||java.lang.management.ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed()>Runtime.getRuntime().maxMemory()*.90){pressure++;return;}
            if(cooldown>0){cooldown--;return;}
            if(found==null&&cursor>=candidates.size()){finish("NO_VALID_NATIVE_START within "+candidates.size()+" bounded candidates");return;}
            if(found==null&&PREFLIGHT){
                var c=candidates.get(cursor);var cache=w.getChunkSource();var generator=cache.getGenerator();long begin=System.nanoTime();
                var plan=structure.generate(w.registryAccess(),generator,generator.getBiomeSource(),cache.randomState(),w.getStructureManager(),w.getSeed(),c,0,w,structure.biomes()::contains);
                boolean valid=plan.isValid();plans.add(Map.of("x",c.x,"z",c.z,"valid_plan",valid,"plan_ms",(System.nanoTime()-begin)/1e6));
                if(!valid){planRejected++;cursor++;if(cursor%8==0)write(false,null);return;}
                planAccepted++;
            }
            pending=found==null?candidates.get(cursor):footprint.get(index);
            requested=System.nanoTime();w.getChunkSource().addRegionTicket(TICKET,pending,0,1L);
        }
        void write(boolean complete,String error)throws Exception{
            var d=new LinkedHashMap<String,Object>();d.put("complete",complete);d.put("error",error);d.put("structure",id.toString());d.put("dimension",w.dimension().location().toString());d.put("seed",w.getSeed());d.put("placement_cells_scanned",scanned);d.put("candidates",candidates.size());d.put("attempts",attempts);d.put("preflight",PREFLIGHT);d.put("plan_rejected",planRejected);d.put("plan_accepted",planAccepted);d.put("plans",plans);
            d.put("owner",owner==null?null:List.of(owner.x,owner.z));d.put("bounds",box==null?null:List.of(box.minX(),box.minY(),box.minZ(),box.maxX(),box.maxY(),box.maxZ()));d.put("pieces",found==null?0:found.getPieces().size());d.put("footprint",checked);d.put("referencing_chunks",refCount);d.put("containers_unopened",containers);d.put("pressure_wait_ticks",pressure);
            d.put("scope","Selection-biased native generation, one FULL target ticket; actual native start and complete bounding-box footprint generated, unopened containers observed; not encounter frequency, walkthrough or boss spawn proof. Optional planning filter is not a native witness; bounded no-start is inconclusive.");
            Path tmp=output.resolve("native-witness.json.tmp");Files.writeString(tmp,new GsonBuilder().setPrettyPrinting().create().toJson(d));Files.move(tmp,output.resolve("native-witness.json"),StandardCopyOption.REPLACE_EXISTING);
        }
        void finish(String error)throws Exception{
            done=true;release();write(error==null,error);
            if(error==null)System.out.println("QA_NATIVE_WITNESS_COMPLETE structure="+id+" footprint="+checked.size());
            else System.out.println("QA_NATIVE_WITNESS_INCOMPLETE "+id+" "+error);
            w.getServer().halt(false);
        }
    }
    private NativeStructureWitness(){}
}
