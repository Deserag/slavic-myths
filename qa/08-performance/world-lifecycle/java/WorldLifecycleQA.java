package org.slavicmyths.worldloadqa;

import com.google.gson.GsonBuilder;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.textile.TextileStation;
import org.slavicmyths.textile.Textiles;

/** Real normally paced dedicated server, natural terrain, native entities/stations and
 * rotating FULL chunk tickets. Test-only fixtures; close under load WITHOUT manual save. */
@EventBusSubscriber(modid="slavicmyths")
public final class WorldLifecycleQA {
    private static final TicketType<Long> EXPLORE = TicketType.create("qa_world_lifecycle", Long::compare);
    private static final int MOBS = 8, WINDOW = 600;
    private static Session active;
    private static long tickStart;
    private static void require(boolean ok, String message) { if (!ok) throw new IllegalStateException(message); }
    private static long heap() { return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed(); }
    private static long gc() { return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(b -> Math.max(0,b.getCollectionTime())).sum(); }
    private static Item item(String id) {
        var key = ResourceLocation.fromNamespaceAndPath("slavicmyths",id);
        require(BuiltInRegistries.ITEM.containsKey(key),"Missing item "+key);
        return BuiltInRegistries.ITEM.get(key);
    }
    private static void atomic(Path path, Object value) throws Exception {
        Path tmp = path.resolveSibling(path.getFileName()+".tmp");
        Files.writeString(tmp,new GsonBuilder().setPrettyPrinting().create().toJson(value));
        Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
    }
    @SubscribeEvent public static void start(ServerStartedEvent e) throws Exception {
        String dir = System.getProperty("slavicmyths.worldloadqa");
        if (dir != null) active = new Session(e.getServer(),Path.of(dir));
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void pre(ServerTickEvent.Pre e) {
        if (active != null && !active.done) tickStart=System.nanoTime();
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void post(ServerTickEvent.Post e) {
        if (active==null || active.done) return;
        try { active.step(); }
        catch (Throwable ex) {
            ex.printStackTrace(); active.done=true;
            try { Files.writeString(active.root.resolve("failure.txt"),ex.toString()); } catch(Exception ignored) {}
            e.getServer().halt(false);
        }
    }

    private record Site(ServerLevel world, int dimension, int index, ChunkPos chunk) {
        BlockPos base() { return new BlockPos(chunk.x*16,100,chunk.z*16); }
        BlockPos chest() { return base().offset(2,0,2); }
        BlockPos wheel() { return base().offset(3,0,2); }
        UUID id(int number) {
            return UUID.nameUUIDFromBytes(("WorldLifecycle/"+dimension+"/"+index+"/"+number).getBytes(StandardCharsets.UTF_8));
        }
        boolean loaded() { return world.getChunkSource().getChunkNow(chunk.x,chunk.z)!=null; }
        ChestBlockEntity container() {
            require(world.getBlockEntity(chest()) instanceof ChestBlockEntity,"Missing chest "+this);
            return (ChestBlockEntity)world.getBlockEntity(chest());
        }
        TextileStation station() {
            require(world.getBlockEntity(wheel()) instanceof TextileStation,"Missing wheel "+this);
            return (TextileStation)world.getBlockEntity(wheel());
        }
        Mob mob(int index) {
            var entity=world.getEntity(id(index));
            require(entity instanceof Mob && entity.isAlive(),"Missing living mob "+id(index)+" "+this);
            return (Mob)entity;
        }
        boolean entitiesReady() {
            for(int i=0;i<MOBS;i++) if(world.getEntity(id(i))==null) return false;
            return true;
        }
        boolean anyEntityPresent() {
            for(int i=0;i<MOBS;i++) if(world.getEntity(id(i))!=null)return true;
            return false;
        }
        void setup() {
            // Small enclosed fixture in a naturally generated owner chunk. All other terrain is untouched.
            BlockPos b=base();
            for(int x=1;x<15;x++) for(int z=1;z<15;z++) {
                world.setBlock(b.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
                for(int y=0;y<4;y++) world.setBlock(b.offset(x,y,z),
                    x==1||x==14||z==1||z==14 ? Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState(),2);
                world.setBlock(b.offset(x,4,z),Blocks.STONE.defaultBlockState(),2);
            }
            world.setBlockAndUpdate(b.offset(2,3,2),Blocks.GLOWSTONE.defaultBlockState());
            world.setBlockAndUpdate(chest(),Blocks.CHEST.defaultBlockState());
            world.setBlockAndUpdate(wheel(),Textiles.BLOCKS.get("spinning_wheel").get().defaultBlockState());
            for(int i=0;i<MOBS;i++) {
                Mob mob=(dimension==0 && i<4) ? ModEntities.STAG.get().create(world) : EntityType.SHEEP.create(world);
                require(mob!=null,"Entity factory");
                mob.setUUID(id(i));mob.setPersistenceRequired();mob.setInvulnerable(true);
                mob.moveTo(b.getX()+5.5+(i%4)*2,b.getY(),b.getZ()+6.5+(i/4)*3,0,0);
                require(world.addFreshEntity(mob),"Entity spawn "+id(i));
            }
            marker(0);
        }
        void marker(int value) {
            var stack=new ItemStack(item("ovinnaya_zola"),7);
            var tag=new CompoundTag();tag.putInt("world_load_nonce",value);tag.putInt("site",dimension*100+index);
            stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
            container().setItem(0,stack);container().setChanged();
        }
        void checkMarker(int value) {
            var stack=container().getItem(0);var custom=stack.get(DataComponents.CUSTOM_DATA);
            require(stack.is(item("ovinnaya_zola"))&&stack.getCount()==7&&custom!=null&&
                custom.copyTag().getInt("world_load_nonce")==value&&custom.copyTag().getInt("site")==dimension*100+index,
                "Invalid saved mod item/components "+this);
        }
        void insertBatch() {
            require(station().insert(new ItemStack(item("flax_fiber"),8),8)==8,"Wheel batch rejected");
        }
        void takeBatch() {
            var stack=station().npcTakeOutput();
            require(stack.is(item("linen_thread"))&&stack.getCount()==4,"Production not exactly 4 threads "+this);
        }
        void checkPending() {
            var tag=station().saveWithoutMetadata(world.registryAccess());
            require(tag.getInt("Input")+2*tag.getInt("Output")==8 &&
                tag.getInt("Progress")>=0&&tag.getInt("Progress")<100,"Paid work not conserved "+this);
        }
    }
    private static final class Session {
        final net.minecraft.server.MinecraftServer server;
        final Path root;
        final boolean resume;
        final int groups=Integer.getInteger("slavicmyths.worldload.groups",1);
        final int target=Integer.getInteger("slavicmyths.worldload.ticks",1200);
        final List<ServerLevel> worlds;
        final List<Site> sites=new ArrayList<>();
        final List<Map<String,Object>> windows=new ArrayList<>(), generated=new ArrayList<>();
        final List<Double> samples=new ArrayList<>();
        final List<Integer> tickCounts=new ArrayList<>();
        final long started=System.nanoTime();
        long waitStarted=started,loadStarted,heapStart,heapPeak,gcStart,exploreStarted;
        int stage,stageTicks,siteCursor,sampled,pressure,completedBatches,exploreAttempt;
        int maxLoaded; boolean done;
        ServerLevel exploringWorld; ChunkPos exploring;
        Session(net.minecraft.server.MinecraftServer server, Path root) throws Exception {
            this.server=server;this.root=root;Files.createDirectories(root);
            resume=Files.exists(root.resolve("resume.flag"));
            require(!resume||Files.exists(root.resolve("initial.json")),"Missing initial receipt");
            require(groups>=1&&groups<=3&&target>=1200&&target<=72000&&target%WINDOW==0,"Invalid QA profile");
            worlds=List.of(server.overworld(),Objects.requireNonNull(server.getLevel(Level.NETHER)),Objects.requireNonNull(server.getLevel(Level.END)));
            require(server.getWorldData().worldGenOptions().generateStructures(),"Natural structures disabled");
            for(int dim=0;dim<worlds.size();dim++)for(int i=0;i<groups;i++)
                sites.add(new Site(worlds.get(dim),dim,i,new ChunkPos(128+32*i,128+32*dim)));
            // On resume do not add tickets: forced-chunk persistence itself is under test.
        }
        void next(int value) {stage=value;stageTicks=0;waitStarted=System.nanoTime();}
        void timeout(long seconds,String msg) {require(System.nanoTime()-waitStarted<seconds*1_000_000_000L,msg);}
        int loaded() {return worlds.stream().mapToInt(w->w.getChunkSource().getLoadedChunksCount()).sum();}
        void beginWindow() {
            samples.clear();tickCounts.clear();heapStart=heap();heapPeak=heapStart;gcStart=gc();maxLoaded=loaded();
            for(var s:sites)for(int i=0;i<MOBS;i++)tickCounts.add(s.mob(i).tickCount);
        }
        void window() throws Exception {
            var a=samples.stream().mapToDouble(Double::doubleValue).sorted().toArray();
            int delta=Integer.MAX_VALUE,index=0;
            for(var s:sites)for(int i=0;i<MOBS;i++)delta=Math.min(delta,s.mob(i).tickCount-tickCounts.get(index++));
            require(delta>=a.length-2,"Entities were not actually ticking, min delta "+delta);
            var row=new LinkedHashMap<String,Object>();
            row.put("end_tick",sampled);row.put("ticks",a.length);row.put("min_mob_tick_delta",delta);
            row.put("mean_mspt",Arrays.stream(a).average().orElseThrow());
            row.put("p95_mspt",a[(int)Math.ceil(a.length*.95)-1]);row.put("p99_mspt",a[(int)Math.ceil(a.length*.99)-1]);
            row.put("max_mspt",a[a.length-1]);row.put("over_50ms",Arrays.stream(a).filter(x->x>50).count());
            row.put("heap_start_bytes",heapStart);row.put("heap_end_bytes",heap());row.put("heap_peak_bytes",heapPeak);
            row.put("gc_ms",gc()-gcStart);row.put("max_loaded_chunks",maxLoaded);
            windows.add(row);System.out.println("WORLD_LOAD_WINDOW "+new com.google.gson.Gson().toJson(row));
            atomic(root.resolve("progress.json"),Map.of("windows",windows,"generated",generated));
        }
        void explore() {
            if(exploring!=null) {
                var chunk=exploringWorld.getChunkSource().getChunkNow(exploring.x,exploring.z);
                if(chunk==null){require(System.nanoTime()-exploreStarted<180_000_000_000L,"Exploration FULL timeout "+exploring);return;}
                generated.add(Map.of("dimension",exploringWorld.dimension().location().toString(),"x",exploring.x,"z",exploring.z,
                    "wait_ms",(System.nanoTime()-exploreStarted)/1e6));
                exploringWorld.getChunkSource().removeRegionTicket(EXPLORE,exploring,0,1L);
                exploring=null;
            }
            if(sampled%200!=0 || sampled>=target-200) return;
            if(heap()>Runtime.getRuntime().maxMemory()*.9){pressure++;return;}
            int n=exploreAttempt++;
            exploringWorld=worlds.get(n%3);
            // Isolated, unique, far from all fixed sites; each request enters native FULL pipeline.
            exploring=new ChunkPos(-160-16*(n/3),-128-32*(n%3));exploreStarted=System.nanoTime();
            exploringWorld.getChunkSource().addRegionTicket(EXPLORE,exploring,0,1L);
        }
        void step() throws Exception {
            stageTicks++;
            if(stage==0) {
                if(stageTicks<200)return;
                next(resume?4:1);return;
            }
            if(stage==1) {
                if(siteCursor==sites.size()){next(2);return;}
                var s=sites.get(siteCursor);
                if(stageTicks==1)s.world().setChunkForced(s.chunk().x,s.chunk().z,true);
                timeout(180,"Site FULL timeout "+s);
                if(!s.loaded())return;
                s.setup();siteCursor++;next(1);return;
            }
            if(stage==2) {
                if(stageTicks<200)return;
                for(var s:sites){require(s.loaded()&&s.entitiesReady(),"Fixture not ready "+s);s.insertBatch();}
                loadStarted=System.nanoTime();beginWindow();next(3);return;
            }
            if(stage==3) {
                sampled++;
                explore();
                if(sampled%WINDOW==0){
                    for(var s:sites){s.takeBatch();s.insertBatch();}
                    completedBatches+=sites.size();
                }
                samples.add((System.nanoTime()-tickStart)/1e6);
                heapPeak=Math.max(heapPeak,heap());maxLoaded=Math.max(maxLoaded,loaded());
                if(sampled%WINDOW==0){window();if(sampled<target)beginWindow();}
                if(sampled==target){
                    require(exploring==null,"Unfinished exploration ticket at close");
                    require(generated.size()>=3 && generated.stream().map(r->r.get("dimension")).distinct().count()==3,
                        "Insufficient cross-dimension FULL exploration");
                    for(var s:sites){s.checkPending();s.marker(target);s.checkMarker(target);}
                    var receipt=new LinkedHashMap<String,Object>();
                    receipt.put("status","READY_TO_CLOSE");receipt.put("seed",server.overworld().getSeed());
                    receipt.put("groups",groups);receipt.put("target_ticks",target);receipt.put("sampled_ticks",sampled);
                    receipt.put("elapsed_seconds",(System.nanoTime()-loadStarted)/1e9);receipt.put("sites",sites.size());
                    receipt.put("mobs",sites.size()*MOBS);receipt.put("completed_batches",completedBatches);
                    receipt.put("windows",windows);receipt.put("generated",generated);receipt.put("pressure_skips",pressure);
                    atomic(root.resolve("initial.json"),receipt);
                    // Deliberately do not saveEverything, clear force-loads or discard entities here.
                    // Ordinary server shutdown must flush the newly written chest and pending batches.
                    done=true;server.halt(false);
                }
                return;
            }
            if(stage==4) {
                timeout(180,"Persisted forced chunks or entities failed to reload");
                if(sites.stream().anyMatch(s->!s.loaded()||!s.entitiesReady()))return;
                for(var s:sites){s.checkMarker(target);s.checkPending();}
                beginWindow();next(5);return;
            }
            if(stage==5) {
                if(stageTicks<600)return;
                for(var s:sites){s.checkMarker(target);s.takeBatch();
                    require(s.station().npcOutput().isEmpty(),"Duplicated wheel output");
                    s.world().setChunkForced(s.chunk().x,s.chunk().z,false);}
                int index=0,delta=Integer.MAX_VALUE;
                for(var s:sites)for(int i=0;i<MOBS;i++)delta=Math.min(delta,s.mob(i).tickCount-tickCounts.get(index++));
                require(delta>=598,"Reloaded entities did not tick");
                next(6);return;
            }
            if(stage==6) {
                timeout(180,"Fixture chunks/entities failed to unload after ticket removal");
                if(sites.stream().anyMatch(s->s.loaded()||s.anyEntityPresent()))return;
                atomic(root.resolve("restart.json"),Map.of("status","VERIFIED","seed",server.overworld().getSeed(),
                    "sites",sites.size(),"mobs_restored",sites.size()*MOBS,"recovered_batches",sites.size(),
                    "unloaded_sites",sites.size(),"unload_ticks",stageTicks,"elapsed_seconds",(System.nanoTime()-started)/1e9));
                done=true;server.halt(false);
            }
        }
    }
    private WorldLifecycleQA(){}
}
