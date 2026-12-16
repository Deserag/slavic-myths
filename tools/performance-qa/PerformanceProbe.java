package org.slavicmyths.perfqa;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedWriter;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.worldgen.ManualStructureRecords;

/** Development-only, real server ticks and a bounded natural chunk census. */
@EventBusSubscriber(modid="slavicmyths")
public final class PerformanceProbe {
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Gson LINE=new Gson();
    private static final TicketType<Long> TICKET=TicketType.create("qa_performance_region",Long::compare);
    private static final java.lang.management.ThreadMXBean CPU=ManagementFactory.getThreadMXBean();
    private static final List<Double> times=new ArrayList<>();
    private static BufferedWriter ticks;
    private static Path output;
    private static long began,cpuStart,tickStart,sequence,heapPeak;
    private static Region region;
    private static boolean closed;
    private static long heap(){return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();}
    private static long gc(){return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(b->Math.max(0,b.getCollectionTime())).sum();}
    private static double percentile(double[] a,double p){return a.length==0?0:a[(int)Math.ceil(a.length*p)-1];}
    @SubscribeEvent public static void start(ServerStartedEvent e)throws Exception{
        String dir=System.getProperty("slavicmyths.perfqa.output");
        if(dir==null)return;
        output=Path.of(dir);Files.createDirectories(output);began=System.nanoTime();
        ticks=Files.newBufferedWriter(output.resolve("ticks.jsonl"));
        if(Boolean.getBoolean("slavicmyths.perfqa.region")){
            String dimension=System.getProperty("slavicmyths.perfqa.dimension","minecraft:overworld");
            var key=switch(dimension){case "minecraft:overworld"->Level.OVERWORLD;case "minecraft:the_nether"->Level.NETHER;case "minecraft:the_end"->Level.END;default->throw new IllegalArgumentException("Invalid QA dimension "+dimension);};
            var level=e.getServer().getLevel(key);
            if(level==null)throw new IllegalStateException("QA dimension not loaded "+dimension);
            region=new Region(level);
            region.write(false,null);
        }
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void pre(ServerTickEvent.Pre e){
        if(ticks==null)return;
        tickStart=System.nanoTime();cpuStart=CPU.isCurrentThreadCpuTimeSupported()?CPU.getCurrentThreadCpuTime():-1;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void post(ServerTickEvent.Post e){
        if(ticks==null||closed||tickStart==0)return;
        double ms=(System.nanoTime()-tickStart)/1e6;
        double cpu=cpuStart<0?-1:(CPU.getCurrentThreadCpuTime()-cpuStart)/1e6;
        times.add(ms);sequence++;heapPeak=Math.max(heapPeak,heap());
        try{
            ticks.write(LINE.toJson(Map.of("tick",sequence,"elapsed_ms",(System.nanoTime()-began)/1e6,"mspt",ms,"cpu_ms",cpu,"heap_bytes",heap(),"gc_ms_total",gc(),"loaded_overworld_chunks",e.getServer().overworld().getChunkSource().getLoadedChunksCount(),"loaded_target_chunks",(region==null?e.getServer().overworld():region.world).getChunkSource().getLoadedChunksCount())));ticks.newLine();
            if(sequence%20==0||ms>50)ticks.flush();
            if(region!=null)region.step();
        }catch(Exception ex){
            ex.printStackTrace();
            if(region!=null){try{region.finish(ex);}catch(Exception nested){nested.printStackTrace();e.getServer().halt(false);}}
            else throw new RuntimeException(ex);
        }
    }
    @SubscribeEvent public static void stop(ServerStoppingEvent e)throws Exception{
        if(ticks==null||closed)return;
        closed=true;ticks.close();
        double[] a=times.stream().mapToDouble(Double::doubleValue).sorted().toArray();
        var report=new LinkedHashMap<String,Object>();
        report.put("ticks",a.length);report.put("mean_mspt",Arrays.stream(a).average().orElse(0));report.put("p95_mspt",percentile(a,.95));report.put("p99_mspt",percentile(a,.99));report.put("max_mspt",a.length==0?0:a[a.length-1]);
        report.put("ticks_over_50ms",Arrays.stream(a).filter(x->x>50).count());report.put("heap_peak_bytes",heapPeak);
        report.put("scope","Server tick Pre to Post, includes fixture activity and warmup; region scheduling after sampling is measured separately per chunk. No FPS or real user session assertion.");
        Files.writeString(output.resolve("tick-summary.json"),JSON.toJson(report));
    }
    private static final class Region{
        final ServerLevel world;
        final int minX=Integer.getInteger("slavicmyths.perfqa.x",0),minZ=Integer.getInteger("slavicmyths.perfqa.z",0);
        final int side=Math.clamp(Integer.getInteger("slavicmyths.perfqa.side",8),1,16);
        final Map<String,Map<String,Object>> starts=new TreeMap<>();
        final Set<String> references=new TreeSet<>();
        final List<Map<String,Object>> chunks=new ArrayList<>();
        int cursor,cooldown;long requestedAt,pressureTicks,workNanos;
        ChunkPos pending;boolean done;
        Region(ServerLevel w){world=w;}
        private List<Integer> bounds(net.minecraft.world.level.levelgen.structure.BoundingBox b){return List.of(b.minX(),b.minY(),b.minZ(),b.maxX(),b.maxY(),b.maxZ());}
        private void release(){if(pending!=null){world.getChunkSource().removeRegionTicket(TICKET,pending,0,1L);pending=null;}}
        void step()throws Exception{
            if(done)return;
            if(pending!=null){
                var chunk=world.getChunkSource().getChunkNow(pending.x,pending.z);
                if(chunk==null){if(System.nanoTime()-requestedAt>180_000_000_000L)throw new IllegalStateException("FULL chunk timeout "+pending);return;}
                long scanStart=System.nanoTime();
                var registry=world.registryAccess().registryOrThrow(Registries.STRUCTURE);
                for(var entry:chunk.getAllStarts().entrySet()){
                    StructureStart start=entry.getValue();
                    if(!start.isValid())continue;
                    var id=registry.getKey(entry.getKey());if(id==null||!id.getNamespace().equals("slavicmyths"))continue;
                    String key=id+"@"+pending.x+","+pending.z;
                    starts.put(key,Map.of("id",id.toString(),"owner_chunk",List.of(pending.x,pending.z),"bounds",bounds(start.getBoundingBox()),"pieces",start.getPieces().size()));
                }
                for(var entry:chunk.getAllReferences().entrySet()){
                    var id=registry.getKey(entry.getKey());if(id==null||!id.getNamespace().equals("slavicmyths"))continue;
                    for(long packed:entry.getValue()){
                        var pos=new ChunkPos(packed);
                        references.add(id+"@"+pos.x+","+pos.z);
                    }
                }
                workNanos+=System.nanoTime()-scanStart;
                chunks.add(Map.of("x",pending.x,"z",pending.z,"full_wait_ms",(System.nanoTime()-requestedAt)/1e6,"inspect_ms",(System.nanoTime()-scanStart)/1e6));
                release();cursor++;cooldown=world.getServer().getAverageTickTimeNanos()>35_000_000L?5:1;
                if(cursor%4==0||cursor==side*side)write(false,null);
                if(cursor==side*side)finish(null);
                return;
            }
            if(Files.exists(output.resolve("pressure.flag"))||heap()>Runtime.getRuntime().maxMemory()*.90){
                pressureTicks++;return;
            }
            if(cooldown>0){cooldown--;return;}
            pending=new ChunkPos(minX+cursor%side,minZ+cursor/side);requestedAt=System.nanoTime();
            world.getChunkSource().addRegionTicket(TICKET,pending,0,1L);
        }
        void write(boolean complete,String error)throws Exception{
            var manual=new ArrayList<Map<String,Object>>();
            int x0=minX*16,z0=minZ*16,x1=(minX+side)*16-1,z1=(minZ+side)*16-1;
            for(var item:ManualStructureRecords.get(world).entries()){
                var b=item.bounds();if(b.maxX()<x0||b.minX()>x1||b.maxZ()<z0||b.minZ()>z1)continue;
                manual.add(Map.of("id",item.id().toString(),"family",item.family(),"tier",item.tier(),"bounds",bounds(b)));
            }
            var report=new LinkedHashMap<String,Object>();
            report.put("complete",complete);report.put("error",error);report.put("seed",world.getSeed());report.put("dimension",world.dimension().location().toString());
            report.put("chunk_bounds",List.of(minX,minZ,minX+side-1,minZ+side-1));report.put("block_bounds",List.of(x0,z0,x1,z1));report.put("completed_chunks",cursor);report.put("expected_chunks",side*side);
            report.put("native_starts",starts.values());report.put("native_references",references);report.put("manual_records_overlapping",manual);report.put("chunks",chunks);
            report.put("pressure_wait_ticks",pressureTicks);report.put("inspect_ms",workNanos/1e6);
            report.put("scope","FULL chunks only; native starts inside square, references may point outside and are not extra confirmed starts; manual completed records overlapping square; unregistered features not enumerated; no locate or dev-create commands.");
            Path temp=output.resolve("region.json.tmp");Files.writeString(temp,JSON.toJson(report));Files.move(temp,output.resolve("region.json"),java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        void finish(Exception failure)throws Exception{
            if(done)return;done=true;release();write(failure==null,failure==null?null:failure.toString());
            if(failure==null)System.out.println("PERF_REGION_COMPLETE checked="+cursor+" total="+side*side+" starts="+starts.size());
            world.getServer().halt(false);
        }
    }
    private PerformanceProbe(){}
}
