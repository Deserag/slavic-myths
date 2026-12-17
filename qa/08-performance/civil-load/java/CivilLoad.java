package org.slavicmyths.perfqa;
import com.google.gson.GsonBuilder;
import com.mojang.authlib.GameProfile;
import java.lang.management.ManagementFactory;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.server.network.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.registry.*;
import org.slavicmyths.posad.*;
import org.slavicmyths.posad.PosadPopulationPlan.Role;
import org.slavicmyths.kitchen.*;
import org.slavicmyths.textile.*;

@EventBusSubscriber(modid="slavicmyths")
public final class CivilLoad {
    private static Session active;
    private static long start;
    private static final class Conn extends Connection{
        private final io.netty.channel.embedded.EmbeddedChannel ch=new io.netty.channel.embedded.EmbeddedChannel();
        Conn(){super(PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return ch;}
    }
    private static final class Listener extends ServerGamePacketListenerImpl{
        Listener(ServerPlayer p){super(p.getServer(),new Conn(),p,CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(Packet<?> p){}
        @Override public void send(Packet<?> p,PacketSendListener l){}
    }
    private static long heap(){return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();}
    private static long gc(){return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(x->Math.max(0,x.getCollectionTime())).sum();}
    private static long gcCount(){return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(x->Math.max(0,x.getCollectionCount())).sum();}
    private static void require(boolean value,String reason){if(!value)throw new IllegalStateException(reason);}
    private static Item item(String id){
        var i=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id));
        require(i!=Items.AIR,"Missing item "+id);return i;
    }
    @SubscribeEvent public static void start(ServerStartedEvent e)throws Exception{
        if(System.getProperty("slavicmyths.civilload.output")==null)return;
        active=new Session(e.getServer().overworld());active.write(false,null);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void pre(ServerTickEvent.Pre e){
        if(active==null||active.done)return;start=System.nanoTime();
        try{active.before();}catch(Throwable ex){active.fail(ex);}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void post(ServerTickEvent.Post e){
        if(active==null||active.done)return;
        try{active.after((System.nanoTime()-start)/1e6);}catch(Throwable ex){active.fail(ex);}
    }
    private static final class Session{
        final ServerLevel w;final Path output;
        final int groups=Integer.getInteger("slavicmyths.civilload.groups",1),target=Integer.getInteger("slavicmyths.civilload.ticks",1200);
        final List<ServerPlayer> players=new ArrayList<>();
        final List<Mob> mobs=new ArrayList<>();final List<UUID> mobIds=new ArrayList<>();
        final List<BlockPos> kitchens=new ArrayList<>(),wheels=new ArrayList<>(),looms=new ArrayList<>(),bases=new ArrayList<>();
        final Set<ChunkPos> forced=new HashSet<>();
        final List<Map<String,Object>> windows=new ArrayList<>();final List<Double> times=new ArrayList<>();
        String phase="setup";int tick,loadedTicks,cycles,bread,buckets,thread,cloth,remaining=-1,remainingStations=-1;
        int[] mobStart,playerStart;long loadStarted,loadElapsed,heapStart,heapPeak,gcStart,gcCountStart;boolean done;
        Session(ServerLevel w)throws Exception{
            this.w=w;output=Path.of(System.getProperty("slavicmyths.civilload.output"));Files.createDirectories(output);
            require(groups>=1&&groups<=4&&target>=1200&&target%600==0,"Invalid load parameters");
        }
        void setup(){
            w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,w.getServer());
            w.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,w.getServer());w.setDayTime(6000);
            var spawn=w.getSharedSpawnPos();int x0=((spawn.getX()>>4)<<4)+32,z0=((spawn.getZ()>>4)<<4)+32;
            for(int g=0;g<groups;g++){
                var base=new BlockPos(x0+(g%2)*32,80,z0+(g/2)*32);bases.add(base);
                for(int dx=0;dx<2;dx++)for(int dz=0;dz<2;dz++){
                    int cx=(base.getX()>>4)+dx,cz=(base.getZ()>>4)+dz;
                    w.getChunk(cx,cz);w.setChunkForced(cx,cz,true);forced.add(new ChunkPos(cx,cz));
                }
                for(int x=0;x<32;x++)for(int z=0;z<32;z++){
                    w.setBlock(base.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
                    if(x==0||x==31||z==0||z==31)for(int y=0;y<3;y++)w.setBlock(base.offset(x,y,z),Blocks.STONE.defaultBlockState(),2);
                }
                var p=new ServerPlayer(w.getServer(),w,new GameProfile(UUID.randomUUID(),"CivilLoad"+g),ClientInformation.createDefault());
                p.connection=new Listener(p);p.setGameMode(GameType.SURVIVAL);p.setNoGravity(true);p.moveTo(Vec3.atCenterOf(base.offset(16,0,16)));
                w.addNewPlayer(p);players.add(p);
            }
            phase="baseline";tick=0;beginWindow();
        }
        void spawnMob(Mob mob,BlockPos at){
            require(mob!=null,"Missing mob factory");mob.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,0,0);mob.setPersistenceRequired();
            require(w.addFreshEntity(mob),"Cannot spawn "+mob.getType());mobs.add(mob);mobIds.add(mob.getUUID());
        }
        void populate(){
            var roster=PosadPopulationPlan.roster().stream().filter(m->List.of(Role.CIVILIAN,Role.FARMER,Role.MUSHROOM_GROWER,Role.HERBALIST,Role.COOK,Role.STOREKEEPER).contains(m.role())).toList();
            require(!roster.isEmpty(),"Empty civilian roster");
            for(var base:bases){
                UUID city=UUID.randomUUID();
                for(int i=0;i<8;i++){
                    var at=base.offset(3+(i%4)*3,0,4+(i/4)*4);
                    var n=ModEntities.POSAD_RESIDENT.get().create(w);require(n!=null,"Resident factory");
                    n.configure(new PosadPopulationPlan.WorldMember(UUID.randomUUID(),roster.get(i%roster.size()),at.getX(),at.getZ()),city,at);
                    spawnMob(n,at);
                }
                for(int i=0;i<8;i++)spawnMob(i%2==0?ModEntities.DOE.get().create(w):ModEntities.BOAR.get().create(w),base.offset(18+(i%4)*3,0,4+(i/4)*4));
                for(int i=0;i<4;i++){
                    var k=base.offset(4+i*6,0,23);var s=base.offset(4+i*6,0,26);var l=base.offset(4+i*6,0,29);
                    w.setBlockAndUpdate(k,ModBlocks.KITCHEN_TABLE.get().defaultBlockState());kitchens.add(k);
                    w.setBlockAndUpdate(s,Textiles.BLOCKS.get("spinning_wheel").get().defaultBlockState());wheels.add(s);
                    w.setBlockAndUpdate(l,Textiles.BLOCKS.get("loom_table").get().defaultBlockState());looms.add(l);
                    kitchen(k).inventory.setItem(0,new ItemStack(item("rolling_pin")));
                }
            }
        }
        KitchenTile kitchen(BlockPos p){require(w.getBlockEntity(p) instanceof KitchenTile,"Missing kitchen "+p);return (KitchenTile)w.getBlockEntity(p);}
        TextileStation textile(BlockPos p){require(w.getBlockEntity(p) instanceof TextileStation,"Missing textile "+p);return (TextileStation)w.getBlockEntity(p);}
        void feed(){
            for(var at:kitchens){
                var k=kitchen(at);require(!k.busy()&&k.inventory.getItem(2).isEmpty()&&k.inventory.getItem(3).isEmpty()&&k.inventory.getItem(6).isEmpty()&&k.inventory.getItem(7).isEmpty()&&k.inventory.getItem(8).isEmpty(),"Kitchen stale batch");
                k.inventory.setItem(2,new ItemStack(item("rye_flour"),3));k.inventory.setItem(3,new ItemStack(Items.WATER_BUCKET));
            }
            for(var at:wheels){var s=textile(at);require(s.npcOutput().isEmpty()&&s.insert(new ItemStack(item("flax_fiber"),8),8)==8,"Wheel feed");}
            for(var at:looms){var s=textile(at);require(s.npcOutput().isEmpty()&&s.insert(new ItemStack(item("linen_thread"),12),12)==12,"Loom feed");}
        }
        void collect(boolean measured){
            for(var at:kitchens){
                var k=kitchen(at);var b=k.inventory.removeItem(6,64);var bucket=k.inventory.removeItem(7,64);
                require(!k.busy()&&b.is(item("rye_bread"))&&b.getCount()==1&&bucket.is(Items.BUCKET)&&bucket.getCount()==1&&k.inventory.getItem(8).isEmpty(),"Kitchen batch not conserved");
                if(measured){bread+=b.getCount();buckets+=bucket.getCount();}
            }
            for(var at:wheels){var s=textile(at).npcTakeOutput();require(s.is(item("linen_thread"))&&s.getCount()==4,"Wheel batch not conserved");if(measured)thread+=s.getCount();}
            for(var at:looms){var s=textile(at).npcTakeOutput();require(s.is(item("linen_cloth"))&&s.getCount()==3,"Loom batch not conserved");if(measured)cloth+=s.getCount();}
            if(measured)cycles++;
        }
        void beginWindow(){
            times.clear();heapStart=heap();heapPeak=heapStart;gcStart=gc();gcCountStart=gcCount();
            mobStart=mobs.stream().mapToInt(m->m.tickCount).toArray();playerStart=players.stream().mapToInt(p->p.tickCount).toArray();
        }
        void before(){
            if(phase.equals("setup"))return;
            for(var p:players){require(p.isAlive(),"Fixture player died");p.doTick();p.setHealth(p.getMaxHealth());p.setDeltaMovement(Vec3.ZERO);}
            if((phase.equals("warmup")||phase.equals("load"))&&tick%600==0)feed();
        }
        void window()throws Exception{
            var a=times.stream().mapToDouble(Double::doubleValue).sorted().toArray();
            int minMob=mobs.isEmpty()?0:Integer.MAX_VALUE,minPlayer=Integer.MAX_VALUE;
            for(int i=0;i<mobs.size();i++){var m=mobs.get(i);require(m.isAlive()&&w.getEntity(m.getUUID())==m,"Fixture mob missing");minMob=Math.min(minMob,m.tickCount-mobStart[i]);}
            for(int i=0;i<players.size();i++)minPlayer=Math.min(minPlayer,players.get(i).tickCount-playerStart[i]);
            require(minPlayer>=a.length-1&&(mobs.isEmpty()||minMob>=a.length-1),"Incomplete native ticking mobs="+minMob+" players="+minPlayer);
            var row=new LinkedHashMap<String,Object>();row.put("phase",phase);row.put("ticks",a.length);row.put("phase_end_tick",tick);
            row.put("mean_mspt",Arrays.stream(a).average().orElseThrow());row.put("p95_mspt",a[(int)Math.ceil(a.length*.95)-1]);row.put("p99_mspt",a[(int)Math.ceil(a.length*.99)-1]);row.put("max_mspt",a[a.length-1]);row.put("over_50ms",Arrays.stream(a).filter(n->n>50).count());
            row.put("heap_start_bytes",heapStart);row.put("heap_end_bytes",heap());row.put("heap_peak_bytes",heapPeak);row.put("gc_ms",gc()-gcStart);row.put("gc_count",gcCount()-gcCountStart);
            row.put("min_mob_tick_delta",minMob);row.put("min_player_tick_delta",minPlayer);row.put("mobs",mobs.size());row.put("stations",phase.equals("load")?kitchens.size()+wheels.size()+looms.size():0);
            windows.add(row);System.out.println("CIVIL_LOAD_WINDOW "+new com.google.gson.Gson().toJson(row));write(false,null);
        }
        void after(double ms)throws Exception{
            if(phase.equals("setup")){setup();return;}
            tick++;
            if(!phase.equals("warmup")){times.add(ms);heapPeak=Math.max(heapPeak,heap());}
            if(phase.equals("load"))loadedTicks++;
            if((phase.equals("warmup")||phase.equals("load"))&&tick%600==0)collect(phase.equals("load"));
            if(phase.equals("baseline")&&tick==600){window();populate();phase="warmup";tick=0;return;}
            if(phase.equals("warmup")&&tick==600){phase="load";tick=0;loadStarted=System.nanoTime();beginWindow();return;}
            if(phase.equals("load")&&tick%600==0){
                window();
                if(tick==target){loadElapsed=System.nanoTime()-loadStarted;removeLoad();phase="recovery";tick=0;}
                beginWindow();return;
            }
            if(phase.equals("recovery")&&tick==600){
                window();remaining=(int)mobIds.stream().filter(id->w.getEntity(id)!=null).count();
                remainingStations=(int)java.util.stream.Stream.of(kitchens,wheels,looms).flatMap(Collection::stream).filter(p->w.getBlockEntity(p)!=null).count();
                require(remaining==0&&remainingStations==0,"Remaining load fixtures "+remaining+"/"+remainingStations);
                require(cycles==target/600&&bread==groups*4*cycles&&buckets==bread&&thread==groups*16*cycles&&cloth==groups*12*cycles,"Aggregate production mismatch");finish(null);
            }
        }
        void removeLoad(){
            for(var m:mobs)m.discard();mobs.clear();
            for(var list:List.of(kitchens,wheels,looms))for(var at:list){
                if(w.getBlockEntity(at) instanceof KitchenTile k)k.inventory.clearContent();
                w.setBlockAndUpdate(at,Blocks.AIR.defaultBlockState());
            }
        }
        void cleanup(){
            removeLoad();for(var p:players)w.removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);players.clear();
            for(var c:forced)w.setChunkForced(c.x,c.z,false);forced.clear();
        }
        void write(boolean complete,String error)throws Exception{
            var d=new LinkedHashMap<String,Object>();d.put("complete",complete);d.put("error",error);d.put("groups",groups);d.put("target_ticks",target);d.put("sampled_load_ticks",loadedTicks);d.put("load_seconds",loadElapsed/1e9);d.put("phase",phase);
            d.put("cycles",cycles);d.put("bread",bread);d.put("buckets",buckets);d.put("thread",thread);d.put("cloth",cloth);d.put("remaining_mobs",remaining);d.put("remaining_stations",remainingStations);d.put("windows",windows);
            d.put("scope","Dedicated normal-paced server, real resident and wildlife AI, actual block entity ticking; stationary embedded-connection players. No weapons, no real network clients, no world generation load after warmup. Pre/Post includes player doTick and periodic input refill, excludes receipt/collection observer overhead. Heap observations are not proof of no leaks.");
            Path tmp=output.resolve("civil-load.json.tmp");Files.writeString(tmp,new GsonBuilder().setPrettyPrinting().create().toJson(d));Files.move(tmp,output.resolve("civil-load.json"),StandardCopyOption.REPLACE_EXISTING);
        }
        void fail(Throwable ex){ex.printStackTrace();try{finish(ex.toString());}catch(Throwable error){error.printStackTrace();w.getServer().halt(false);}}
        void finish(String error)throws Exception{done=true;cleanup();write(error==null,error);if(error==null)System.out.println("CIVIL_LOAD_COMPLETE groups="+groups+" ticks="+loadedTicks);w.getServer().halt(false);}
    }
    private CivilLoad(){}
}
