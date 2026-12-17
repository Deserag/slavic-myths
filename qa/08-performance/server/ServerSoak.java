package org.slavicmyths.perfqa;
import com.google.gson.GsonBuilder;
import java.lang.management.ManagementFactory;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.server.network.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import top.theillusivec4.curios.api.CuriosApi;

/** Dedicated server at normal tick pacing, stationary simulated player entities; no external clients. */
@EventBusSubscriber(modid="slavicmyths")
public final class ServerSoak {
    private static final String[] SLOTS={"ring","necklace","charm","belt","head"};
    private static final String[] ITEMS={"spark_ring","longevity_necklace","bath_ward","vitality_belt","copper_headband"};
    private static Session active;
    private static long tickStart;
    private static final class FixtureConnection extends Connection {
        private final io.netty.channel.embedded.EmbeddedChannel ch=new io.netty.channel.embedded.EmbeddedChannel();
        FixtureConnection(){super(PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return ch;}
    }
    private static final class Listener extends ServerGamePacketListenerImpl {
        Listener(ServerPlayer p){super(p.getServer(),new FixtureConnection(),p,CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(Packet<?> p){}
        @Override public void send(Packet<?> p,PacketSendListener l){}
    }
    static long heap(){return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();}
    static long gc(){return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(b->Math.max(0,b.getCollectionTime())).sum();}
    @SubscribeEvent public static void start(ServerStartedEvent e)throws Exception{
        if(System.getProperty("slavicmyths.perfqa.soakTicks")==null)return;
        active=new Session(e.getServer().overworld());active.write(false,null);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void pre(ServerTickEvent.Pre e){if(active!=null)tickStart=System.nanoTime();}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void post(ServerTickEvent.Post e){
        if(active==null||active.done)return;
        try{active.step((System.nanoTime()-tickStart)/1e6);}catch(Exception ex){ex.printStackTrace();try{active.finish(ex.toString());}catch(Exception io){io.printStackTrace();e.getServer().halt(false);}}
    }
    private static final class Session{
        final ServerLevel w;final Path output;
        final int count=Math.clamp(Integer.getInteger("slavicmyths.perfqa.soakPlayers",4),1,16),target=Math.clamp(Integer.getInteger("slavicmyths.perfqa.soakTicks",600),600,144000);
        final List<ServerPlayer> players=new ArrayList<>();final List<UUID> fixtureIds=new ArrayList<>();
        final List<Map<String,Object>> windows=new ArrayList<>();final List<Double> times=new ArrayList<>();
        int warmup,sampled,recovery,pressure,remaining=-1;int[] windowStart;long started,heapStart,heapPeak,gcStart;boolean done;
        Session(ServerLevel w)throws Exception{this.w=w;output=Path.of(System.getProperty("slavicmyths.perfqa.output"));Files.createDirectories(output);}
        void spawn(){
            w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,w.getServer());
            w.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,w.getServer());
            BlockPos spawn=w.getSharedSpawnPos();
            int bx=(spawn.getX()>>4)<<4,bz=(spawn.getZ()>>4)<<4,y=80;
            for(int x=0;x<16;x++)for(int z=0;z<16;z++)w.setBlock(new BlockPos(bx+x,y-1,bz+z),Blocks.STONE.defaultBlockState(),2);
            for(int i=0;i<count;i++){
                var p=new ServerPlayer(w.getServer(),w,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"SoakProbe"+i),ClientInformation.createDefault());
                p.connection=new Listener(p);p.setGameMode(GameType.SURVIVAL);p.setNoGravity(true);
                p.moveTo(new Vec3(bx+2.5+(i%4)*3,y,bz+2.5+(i/4)*3));w.addNewPlayer(p);players.add(p);fixtureIds.add(p.getUUID());equip(p,true);
            }
        }
        void equip(ServerPlayer p,boolean enabled){
            var inv=CuriosApi.getCuriosInventory(p).orElseThrow();
            for(int i=0;i<SLOTS.length;i++){
                var item=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",ITEMS[i]));
                if(item==Items.AIR)throw new IllegalStateException("Missing accessory "+ITEMS[i]);
                inv.setEquippedCurio(SLOTS[i],0,enabled?new ItemStack(item):ItemStack.EMPTY);
                var actual=inv.getStacksHandler(SLOTS[i]).orElseThrow().getStacks().getStackInSlot(0);
                if(enabled?!actual.is(item):!actual.isEmpty())throw new IllegalStateException("Equip mismatch "+SLOTS[i]);
            }
        }
        void beginWindow(){times.clear();windowStart=players.stream().mapToInt(p->p.tickCount).toArray();heapStart=heap();heapPeak=heapStart;gcStart=gc();}
        void step(double ms)throws Exception{
            boolean high=Files.exists(output.resolve("pressure.flag"));
            if(high)pressure++;
            if(players.isEmpty()&&warmup==0&&sampled==0){if(high)return;spawn();warmup=1;return;}
            if(sampled>=target){
                if(++recovery==200){remaining=(int)fixtureIds.stream().filter(id->w.getEntity(id)!=null).count();if(remaining!=0)throw new IllegalStateException("Fixture entity not removed "+remaining);finish(null);}
                return;
            }
            for(var p:players){
                if(!p.isAlive())throw new IllegalStateException("Fixture player died");
                p.doTick();p.setHealth(p.getMaxHealth());p.setDeltaMovement(Vec3.ZERO);
                if((warmup+sampled)%40==0&&!high)p.addEffect(new MobEffectInstance(MobEffects.POISON,100));
            }
            if(warmup<200){if(++warmup==200){started=System.nanoTime();beginWindow();}return;}
            times.add(ms);sampled++;heapPeak=Math.max(heapPeak,heap());
            if(!high&&sampled%1200==600)for(var p:players)equip(p,false);
            if(!high&&sampled%1200==0)for(var p:players)equip(p,true);
            if(times.size()==1200||sampled==target){
                var a=times.stream().mapToDouble(Double::doubleValue).sorted().toArray();
                int delta=Integer.MAX_VALUE;for(int i=0;i<players.size();i++)delta=Math.min(delta,players.get(i).tickCount-windowStart[i]);
                if(delta<a.length-1)throw new IllegalStateException("Fixture did not receive normal world ticks: "+delta);
                var row=new LinkedHashMap<String,Object>();row.put("ticks",a.length);row.put("end_tick",sampled);row.put("min_player_tick_delta",delta);
                row.put("mean_mspt",Arrays.stream(a).average().orElseThrow());row.put("p95_mspt",a[(int)Math.ceil(a.length*.95)-1]);row.put("p99_mspt",a[(int)Math.ceil(a.length*.99)-1]);row.put("max_mspt",a[a.length-1]);row.put("over_50ms",Arrays.stream(a).filter(x->x>50).count());
                row.put("heap_start_bytes",heapStart);row.put("heap_end_bytes",heap());row.put("heap_peak_bytes",heapPeak);row.put("gc_ms",gc()-gcStart);windows.add(row);
                System.out.println("QA_SOAK_WINDOW "+new com.google.gson.Gson().toJson(row));write(false,null);
                if(sampled==target){cleanup();}else beginWindow();
            }
        }
        void cleanup(){for(var p:players){equip(p,false);p.removeAllEffects();p.discard();}players.clear();}
        void write(boolean complete,String error)throws Exception{
            var d=new LinkedHashMap<String,Object>();d.put("complete",complete);d.put("error",error);d.put("players",count);d.put("target_ticks",target);d.put("sampled_ticks",sampled);d.put("elapsed_seconds",started==0?0:(System.nanoTime()-started)/1e9);d.put("windows",windows);d.put("recovery_ticks",recovery);d.put("remaining_fixtures",remaining);d.put("pressure_ticks",pressure);
            d.put("scope","Dedicated normal-paced server, real ServerPlayer entities with simulated connections; stationary flat arena, accessory equip/unequip and poison; no actual network clients. Heap samples observational, not proof of no leaks.");
            Path tmp=output.resolve("soak.json.tmp");Files.writeString(tmp,new GsonBuilder().setPrettyPrinting().create().toJson(d));Files.move(tmp,output.resolve("soak.json"),StandardCopyOption.REPLACE_EXISTING);
        }
        void finish(String error)throws Exception{done=true;cleanup();write(error==null,error);if(error==null)System.out.println("QA_SOAK_COMPLETE players="+count+" ticks="+sampled);w.getServer().halt(false);}
    }
    private ServerSoak(){}
}
