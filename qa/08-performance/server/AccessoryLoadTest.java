package org.slavicmyths.perfqa;

import com.google.gson.GsonBuilder;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.server.network.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.*;
import top.theillusivec4.curios.api.CuriosApi;

/** Paired real server-player tick workload, no structure generation in the test body. */
@GameTestHolder("slavicmyths_loadqa")
@PrefixGameTestTemplate(false)
@EventBusSubscriber(modid="slavicmyths")
public final class AccessoryLoadTest {
    private static final String[] SLOTS={"ring","necklace","charm","belt","head"};
    private static final String[] ITEMS={"spark_ring","longevity_necklace","bath_ward","vitality_belt","copper_headband"};
    private static final int WARMUP=100,SAMPLES=600;
    private static final int[] POPULATIONS={1,4,8};
    private static final java.lang.management.ThreadMXBean CPU=ManagementFactory.getThreadMXBean();
    private static Session active;
    private static long start,cpuStart;
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void pre(ServerTickEvent.Pre e){
        start=System.nanoTime();cpuStart=CPU.isCurrentThreadCpuTimeSupported()?CPU.getCurrentThreadCpuTime():-1;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void post(ServerTickEvent.Post e){
        if(active!=null&&active.measuring){
            active.times.add((System.nanoTime()-start)/1e6);
            active.cpu.add(cpuStart<0?-1:(CPU.getCurrentThreadCpuTime()-cpuStart)/1e6);
        }
    }
    private static final class FixtureConnection extends Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        FixtureConnection(){super(PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class Listener extends ServerGamePacketListenerImpl {
        Listener(ServerPlayer player){super(player.getServer(),new FixtureConnection(),player,CommonListenerCookie.createInitial(player.getGameProfile(),false));}
        @Override public void send(Packet<?> packet){}
        @Override public void send(Packet<?> packet,PacketSendListener listener){}
    }
    private static long heap(){return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();}
    private static long gc(){return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(b->Math.max(0,b.getCollectionTime())).sum();}
    private static double percentile(double[] a,double p){return a[(int)Math.ceil(a.length*p)-1];}
    private static final class Session{
        final GameTestHelper h;
        final ServerLevel w;
        final BlockPos origin;
        final List<ServerPlayer> players=new ArrayList<>();
        final List<Vec3> positions=new ArrayList<>();
        final List<Double> times=new ArrayList<>(),cpu=new ArrayList<>();
        final List<Map<String,Object>> rows=new ArrayList<>();
        int phase=-1,phaseTick;
        int[] playerTicks;
        long heapStart,gcStart;
        boolean measuring,done;
        Session(GameTestHelper h){
            this.h=h;w=h.getLevel();origin=h.absolutePos(new BlockPos(0,2,0));
            w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,w.getServer());
            w.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,w.getServer());
            for(int x=0;x<16;x++)for(int z=0;z<16;z++)w.setBlock(origin.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
        }
        void cleanup(){
            for(var p:players)p.discard();
            players.clear();positions.clear();
        }
        void spawn(int count){
            cleanup();
            for(int i=0;i<count;i++){
                var p=new ServerPlayer(w.getServer(),w,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"PerfCharm"+i),ClientInformation.createDefault());
                p.connection=new Listener(p);p.setGameMode(GameType.SURVIVAL);
                var pos=Vec3.atBottomCenterOf(origin.offset(3+(i%4)*3,0,3+(i/4)*4));
                p.moveTo(pos);w.addNewPlayer(p);players.add(p);positions.add(pos);
            }
        }
        void equip(boolean enabled){
            for(var p:players){
                p.removeAllEffects();p.setHealth(p.getMaxHealth());
                var inv=CuriosApi.getCuriosInventory(p).orElseThrow();
                for(int i=0;i<SLOTS.length;i++){
                    var item=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",ITEMS[i]));
                    if(item==Items.AIR)throw new IllegalStateException("Missing accessory "+ITEMS[i]);
                    inv.setEquippedCurio(SLOTS[i],0,enabled?new ItemStack(item):ItemStack.EMPTY);
                    var installed=inv.getStacksHandler(SLOTS[i]).orElseThrow().getStacks().getStackInSlot(0);
                    if(enabled?!installed.is(item):!installed.isEmpty())throw new IllegalStateException("Slot installation failed "+SLOTS[i]);
                }
            }
        }
        void next()throws Exception{
            measuring=false;
            if(++phase==POPULATIONS.length*2+1){
                cleanup();done=true;save(true,null);active=null;
                System.out.println("ACCESSORY_LOAD_COMPLETE cases="+rows.size()+" samples_per_case="+SAMPLES);h.succeed();return;
            }
            if(phase==POPULATIONS.length*2){cleanup();}
            else if(phase%2==0)spawn(POPULATIONS[phase/2]);
            equip(phase%2==1);
            phaseTick=0;times.clear();cpu.clear();
            System.out.println("ACCESSORY_LOAD_BEGIN "+label()+" players="+players.size());
        }
        String label(){return phase==POPULATIONS.length*2?"cleanup_recovery":(phase%2==0?"empty_":"equipped_")+POPULATIONS[phase/2];}
        void step(){
            if(done)return;
            try{
                if(phase<0){next();return;}
                phaseTick++;
                for(int i=0;i<players.size();i++){
                    var p=players.get(i);
                    if(!p.isAlive())throw new IllegalStateException("Fixture player died");
                    // GameTest players are real ServerPlayer entities but have no network loop.
                    // Run the normal server-side player update which the connection supplies.
                    p.doTick();
                    p.setHealth(p.getMaxHealth());
                    p.setDeltaMovement(Vec3.ZERO);
                    if(phaseTick%40==0)p.addEffect(new MobEffectInstance(MobEffects.POISON,100));
                }
                if(phaseTick==WARMUP){
                    playerTicks=players.stream().mapToInt(p->p.tickCount).toArray();
                    for(var p:players){
                        double max=p.getAttributeValue(Attributes.MAX_HEALTH);
                        if((phase%2==1&&max<=20)||(phase%2==0&&Math.abs(max-20)>.002))
                            throw new IllegalStateException("Unexpected max health after warmup: "+max+" "+label());
                    }
                    heapStart=heap();gcStart=gc();measuring=true;
                }
                if(times.size()>=SAMPLES){
                    measuring=false;
                    for(int i=0;i<players.size();i++)if(players.get(i).tickCount-playerTicks[i]<SAMPLES-5)
                        throw new IllegalStateException("Player did not receive normal world ticks: "+label());
                    var a=times.stream().mapToDouble(Double::doubleValue).sorted().toArray();
                    var row=new LinkedHashMap<String,Object>();
                    row.put("scenario",label());row.put("players",players.size());row.put("equipped_per_player",phase%2==1?ITEMS.length:0);
                    row.put("samples",a.length);row.put("mean_mspt",Arrays.stream(a).average().orElseThrow());
                    row.put("p95_mspt",percentile(a,.95));row.put("p99_mspt",percentile(a,.99));row.put("max_mspt",a[a.length-1]);
                    row.put("ticks_over_50ms",Arrays.stream(a).filter(x->x>50).count());row.put("mean_cpu_ms",cpu.stream().mapToDouble(Double::doubleValue).average().orElseThrow());
                    row.put("heap_start_bytes",heapStart);row.put("heap_end_bytes",heap());row.put("gc_ms_delta",gc()-gcStart);
                    rows.add(row);save(false,null);System.out.println("ACCESSORY_LOAD_RESULT "+new com.google.gson.Gson().toJson(row));
                    next();
                }
            }catch(Exception ex){
                measuring=false;done=true;cleanup();active=null;
                try{save(false,ex.toString());}catch(Exception io){io.printStackTrace();}
                h.fail(ex.toString());
            }
        }
        void save(boolean complete,String error)throws Exception{
            var output=Path.of(System.getProperty("slavicmyths.perfqa.output"));Files.createDirectories(output);
            var report=new LinkedHashMap<String,Object>();
            report.put("complete",complete);report.put("error",error);report.put("warmup_ticks",WARMUP);report.put("samples_per_case",SAMPLES);report.put("items",List.of(ITEMS));report.put("results",rows);
            report.put("scope","Paired server-side stationary simulated players, identical periodic poison input, no client/network or travel; heap endpoints not proof of no leaks.");
            Files.writeString(output.resolve("accessory-load.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));
        }
    }
    @GameTest(template="empty",timeoutTicks=6000) public static void pairedAccessoryLoad(GameTestHelper h){
        active=new Session(h);h.onEachTick(active::step);
    }
}
