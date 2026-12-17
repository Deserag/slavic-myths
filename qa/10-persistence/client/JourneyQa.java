package org.slavicmyths.verify.safety;

import com.google.gson.GsonBuilder;
import java.lang.management.ManagementFactory;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.content.armor.marine.MarineArmor;

/** Real client inputs and integrated server, isolated flat world and prepared pool. */
@EventBusSubscriber(modid="ship_client_safety",value=Dist.CLIENT)
public final class JourneyQa {
    private static final String WORLD="JourneyQa";
    private static final int NONCE=821606;
    private static final int[] TARGET={600,600,600,6000};
    private static final String[] LABEL={"swim","run","flight","soak"};
    private static final EquipmentSlot[] SLOTS={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
    private static final String[] END_IDS={"end_lord_helmet","end_lord_chestplate","end_lord_leggings","end_lord_boots"};
    private static final Path OUTPUT=Path.of("journey.json"),CHECKPOINT=Path.of("journey-checkpoint.json"),PRESSURE=Path.of("diagnostics","pressure.flag");
    private static final boolean RESUME=Boolean.getBoolean("slavicmyths.journeyResume");
    private static BlockPos marker=new BlockPos(8,63,8);
    private static final List<Map<String,Object>> rows=new ArrayList<>();
    private static final List<Double> times=new ArrayList<>();
    private static final Set<Long> visited=new HashSet<>();
    private static final long started=System.nanoTime();
    private static volatile int stage=-1,age,samples;
    private static volatile boolean finished,paused,clientOpened,reopenReady,reopened;
    private static volatile Throwable failure;
    private static int prep,warmup,wet,swimming,breathing,sprinting,flying,minAir,revokeAge;
    private static long tickStart,heapStart,heapPeak,gcStart,pressureTicks;
    private static boolean measuring,revokeIssued,flightRevoked;
    private static Vec3 previous,savedPos;
    private static UUID savedId;
    private static double distance,turn=1;
    private static int inputAge,inputStage=-99;
    private static boolean enabled(){return Boolean.getBoolean("slavicmyths.journeyQa")&&!finished;}
    private static long heap(){return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();}
    private static long gc(){return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(b->Math.max(0,b.getCollectionTime())).sum();}
    private static void require(boolean valid,String message){if(!valid)throw new IllegalStateException(message);}
    private static void keys(Minecraft mc,boolean up,boolean sprint,boolean jump){
        mc.options.keyUp.setDown(up);mc.options.keySprint.setDown(sprint);mc.options.keyJump.setDown(jump);
        mc.options.keyShift.setDown(false);mc.options.keyDown.setDown(false);
        mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);
    }
    private static void clearArmor(ServerPlayer p){for(var slot:SLOTS)p.setItemSlot(slot,ItemStack.EMPTY);}
    private static void marine(ServerPlayer p){
        p.setItemSlot(SLOTS[0],new ItemStack(MarineArmor.HELMET.get()));p.setItemSlot(SLOTS[1],new ItemStack(MarineArmor.CHESTPLATE.get()));
        p.setItemSlot(SLOTS[2],new ItemStack(MarineArmor.LEGGINGS.get()));p.setItemSlot(SLOTS[3],new ItemStack(MarineArmor.BOOTS.get()));
    }
    private static void lord(ServerPlayer p){
        for(int i=0;i<4;i++){var item=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",END_IDS[i]));require(item!=Items.AIR,"Missing "+END_IDS[i]);p.setItemSlot(SLOTS[i],new ItemStack(item));}
    }
    private static boolean hasLord(ServerPlayer p){
        for(int i=0;i<4;i++)if(!BuiltInRegistries.ITEM.getKey(p.getItemBySlot(SLOTS[i]).getItem()).toString().equals("slavicmyths:"+END_IDS[i]))return false;
        return true;
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void pre(ServerTickEvent.Pre e){if(enabled())tickStart=System.nanoTime();}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void post(ServerTickEvent.Post e){
        if(!enabled()||!clientOpened||failure!=null)return;
        long duration=System.nanoTime()-tickStart;
        try{
            var server=e.getServer();var list=server.getPlayerList().getPlayers();if(list.isEmpty())return;
            var p=list.getFirst();var w=p.serverLevel();
            if(stage>=6||stage==4)return;
            if(stage==5){verifyReload(p);return;}
            paused=Files.exists(PRESSURE);
            if(paused){pressureTicks++;previous=null;return;}
            if(stage==-1){
                w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
                w.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,server);
                if(prep<6){
                    int z=prep;w.setChunkForced(0,z,true);
                    if(w.getChunkSource().getChunkNow(0,z)==null)return;
                    for(int zz=z*16;zz<z*16+16;zz++)for(int x=4;x<=12;x++){
                        w.setBlock(new BlockPos(x,64,zz),Blocks.STONE.defaultBlockState(),2);
                        for(int y=65;y<=70;y++){
                            boolean wall=x==4||x==12||zz==0||zz==95;
                            w.setBlock(new BlockPos(x,y,zz),wall?Blocks.GLASS.defaultBlockState():Blocks.WATER.defaultBlockState(),2);
                        }
                    }
                    prep++;return;
                }
                w.setBlock(marker,Blocks.GOLD_BLOCK.defaultBlockState(),2);
                p.setGameMode(GameType.SURVIVAL);marine(p);
                p.teleportTo(w,8.5,67.0,8.5,0,0);p.setDeltaMovement(Vec3.ZERO);
                begin(0);return;
            }
            require(p.isAlive()&&!p.isCreative()&&!p.isSpectator(),"Survival fixture no longer valid in "+LABEL[stage]);
            age++;
            if(age<=warmup)return;
            if(!measuring){measuring=true;heapStart=heap();heapPeak=heapStart;gcStart=gc();previous=p.position();}
            times.add(duration/1e6);samples++;
            var pos=p.position();if(previous!=null)distance+=pos.distanceTo(previous);previous=pos;
            visited.add(p.chunkPosition().toLong());
            heapPeak=Math.max(heapPeak,heap());minAir=Math.min(minAir,p.getAirSupply());
            if(p.isEyeInFluid(FluidTags.WATER))wet++;
            if(p.isSwimming())swimming++;
            if(p.hasEffect(MobEffects.WATER_BREATHING))breathing++;
            if(p.isSprinting())sprinting++;
            if(p.getAbilities().flying)flying++;
            if(samples%200==0)System.out.println("JOURNEY_QA_PROGRESS stage="+LABEL[stage]+" ticks="+samples+" distance="+distance);
            if(samples<TARGET[stage])return;
            if(stage==0){
                require(wet>=450&&swimming>=300&&breathing>=450&&minAir>=260&&distance>=40&&visited.size()>=2,"Swim evidence insufficient wet="+wet+" swim="+swimming+" breath="+breathing+" air="+minAir+" distance="+distance+" chunks="+visited.size());
            }else if(stage==1){
                require(sprinting>=350&&distance>=100&&visited.size()>=4,"Ground run evidence insufficient sprint="+sprinting+" distance="+distance+" chunks="+visited.size());
                require(!p.hasEffect(MobEffects.WATER_BREATHING),"Marine breathing remained after removing set");
            }else{
                require(flying>=TARGET[stage]*.9&&distance>=100&&visited.size()>=4,"Armour flight evidence insufficient ticks="+flying+" distance="+distance+" chunks="+visited.size());
            }
            record();
            if(stage==0){
                clearArmor(p);for(int z=0;z<6;z++)w.setChunkForced(0,z,false);
                int y=w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,24,8);
                p.teleportTo(w,24.5,y,8.5,0,0);p.setDeltaMovement(Vec3.ZERO);
                p.getFoodData().setFoodLevel(20);begin(1);
            }else if(stage==1){
                lord(p);p.setDeltaMovement(Vec3.ZERO);begin(2);
            }else if(stage==2){begin(3);}
            else{
                savedId=p.getUUID();savedPos=p.position();p.getPersistentData().putInt("SlavicQaJourneyNonce",NONCE);
                // Keep marker in the player's currently loaded chunk, so reopening never
                // requires a synchronous load of the original pool far from saved position.
                marker=new BlockPos(p.blockPosition().getX(),w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,p.blockPosition().getX(),p.blockPosition().getZ()),p.blockPosition().getZ());
                w.setBlock(marker,Blocks.GOLD_BLOCK.defaultBlockState(),2);
                stage=4;write(false);
                var checkpoint=new LinkedHashMap<String,Object>();
                checkpoint.put("uuid",savedId.toString());checkpoint.put("position",List.of(savedPos.x,savedPos.y,savedPos.z));
                checkpoint.put("marker",List.of(marker.getX(),marker.getY(),marker.getZ()));
                checkpoint.put("stages",rows);checkpoint.put("pressure_wait_ticks",pressureTicks);
                Files.writeString(CHECKPOINT,new GsonBuilder().setPrettyPrinting().create().toJson(checkpoint));
                System.out.println("JOURNEY_QA_CHECKPOINT_WRITTEN");
                reopenReady=true;
            }
        }catch(Throwable ex){failure=ex;}
    }
    private static void begin(int next){
        times.clear();visited.clear();age=0;samples=0;warmup=next==2?100:60;wet=swimming=breathing=sprinting=flying=0;minAir=300;
        distance=0;previous=null;measuring=false;paused=false;stage=next;
        System.out.println("JOURNEY_QA_BEGIN stage="+LABEL[next]+" warmup="+warmup+" ticks="+TARGET[next]);
    }
    private static void record()throws Exception{
        var a=times.stream().mapToDouble(Double::doubleValue).sorted().toArray();
        var r=new LinkedHashMap<String,Object>();
        r.put("stage",LABEL[stage]);r.put("ticks",samples);r.put("distance_blocks",distance);r.put("visited_chunks",visited.size());
        r.put("mean_mspt",Arrays.stream(a).average().orElseThrow());r.put("p95_mspt",a[(int)Math.ceil(a.length*.95)-1]);r.put("p99_mspt",a[(int)Math.ceil(a.length*.99)-1]);r.put("max_mspt",a[a.length-1]);
        r.put("ticks_over_50ms",Arrays.stream(a).filter(x->x>50).count());r.put("heap_start_bytes",heapStart);r.put("heap_end_bytes",heap());r.put("heap_peak_bytes",heapPeak);r.put("gc_ms_delta",gc()-gcStart);
        r.put("submerged_ticks",wet);r.put("swimming_ticks",swimming);r.put("water_breathing_ticks",breathing);r.put("min_air",minAir);r.put("sprint_ticks",sprinting);r.put("flight_ticks",flying);
        rows.add(r);write(false);System.out.println("JOURNEY_QA_RESULT "+new com.google.gson.Gson().toJson(r));
    }
    private static void verifyReload(ServerPlayer p)throws Exception{
        if(!revokeIssued){
            require(savedId.equals(p.getUUID()),"Player UUID changed");
            require(p.getPersistentData().getInt("SlavicQaJourneyNonce")==NONCE,"Persistent player data lost");
            if(revokeAge==0)require(p.position().distanceTo(savedPos)<12,"Saved position lost: "+p.position()+" vs "+savedPos);
            require(hasLord(p),"Saved Lord equipment lost");
            if(++revokeAge<30)return;
            require(p.serverLevel().getBlockState(marker).is(Blocks.GOLD_BLOCK),"Saved block lost");
            require(p.getAbilities().mayfly,"Flight permission was not restored after login");
            clearArmor(p);revokeIssued=true;revokeAge=0;return;
        }
        if(++revokeAge<30)return;
        require(!p.getAbilities().mayfly&&!p.getAbilities().flying,"Flight permission remained after unequip");
        flightRevoked=true;reopened=true;write(true);stage=6;
    }
    private static void write(boolean complete)throws Exception{
        var data=new LinkedHashMap<String,Object>();
        data.put("complete",complete);data.put("error",failure==null?null:failure.toString());data.put("stages",rows);
        data.put("reopened",reopened);data.put("process_restart",RESUME&&reopened);data.put("flight_revoked",flightRevoked);data.put("pressure_wait_ticks",pressureTicks);
        data.put("scope","Actual integrated client movement through key mappings; flat fixture pool; survival Lord flight, no teleport during measured phases; 6000-tick travel soak; native save and reopen in a separate client JVM; not multiplayer. Server Pre/Post excludes QA observer work.");
        Path tmp=OUTPUT.resolveSibling("journey.json.tmp");Files.writeString(tmp,new GsonBuilder().setPrettyPrinting().create().toJson(data));Files.move(tmp,OUTPUT,StandardCopyOption.REPLACE_EXISTING);
    }
    private static void restoreCheckpoint()throws Exception{
        var d=com.google.gson.JsonParser.parseString(Files.readString(CHECKPOINT)).getAsJsonObject();
        savedId=UUID.fromString(d.get("uuid").getAsString());var pos=d.getAsJsonArray("position");
        savedPos=new Vec3(pos.get(0).getAsDouble(),pos.get(1).getAsDouble(),pos.get(2).getAsDouble());
        var at=d.getAsJsonArray("marker");marker=new BlockPos(at.get(0).getAsInt(),at.get(1).getAsInt(),at.get(2).getAsInt());
        for(var row:d.getAsJsonArray("stages"))rows.add(new com.google.gson.Gson().fromJson(row,new com.google.gson.reflect.TypeToken<Map<String,Object>>(){}.getType()));
        require(rows.size()==4,"Incomplete first-process stages");pressureTicks=d.get("pressure_wait_ticks").getAsLong();
        stage=5;System.out.println("JOURNEY_QA_RESTART_LOAD uuid="+savedId+" marker="+marker);
    }
    @SubscribeEvent public static void client(ClientTickEvent.Post e){
        if(!enabled())return;var mc=Minecraft.getInstance();
        try{
            if(failure!=null)throw new IllegalStateException("Server journey failed",failure);
            require(Boolean.getBoolean("shipqa.isolated"),"Journey requires isolated profile");
            require(System.nanoTime()-started<(RESUME?600_000_000_000L:3_300_000_000_000L),"Journey phase timeout");
            if(!clientOpened){
                if(mc.screen!=null&&mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")){mc.setScreen(new TitleScreen());return;}
                if(!(mc.screen instanceof TitleScreen)||mc.getOverlay()!=null)return;
                mc.options.pauseOnLostFocus=false;mc.options.renderDistance().set(2);mc.options.simulationDistance().set(5);
                mc.options.enableVsync().set(false);mc.options.framerateLimit().set(30);mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
                if(RESUME){
                    restoreCheckpoint();clientOpened=true;
                    mc.createWorldOpenFlows().openWorld(WORLD,()->failure=new IllegalStateException("Reopen cancelled"));return;
                }
                clientOpened=true;
                mc.createWorldOpenFlows().createFreshLevel(WORLD,new LevelSettings("Journey QA",GameType.SURVIVAL,false,Difficulty.PEACEFUL,true,new GameRules(),WorldDataConfiguration.DEFAULT),
                    new net.minecraft.world.level.levelgen.WorldOptions(20261216L,false,false),
                    registry->registry.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.FLAT).value().createWorldDimensions(),mc.screen);
                return;
            }
            if(stage==6){keys(mc,false,false,false);finished=true;System.out.println("JOURNEY_QA_COMPLETE stages=4 reopened=1");mc.stop();return;}
            if(reopenReady&&!RESUME){
                keys(mc,false,false,false);finished=true;
                System.out.println("JOURNEY_QA_FIRST_PROCESS_COMPLETE");mc.stop();return;
            }
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
            if(stage<0||stage>=4||paused){keys(mc,false,false,false);return;}
            if(mc.screen!=null)mc.setScreen(null);
            if(inputStage!=stage){inputStage=stage;inputAge=0;turn=1;}
            inputAge++;
            if(stage==0){
                if(mc.player.getZ()>86)turn=-1;if(mc.player.getZ()<8)turn=1;
                mc.player.setYRot(turn>0?0:180);
                mc.player.setXRot((float)Math.max(-35,Math.min(35,(mc.player.getY()-67)*25)));
                keys(mc,true,true,false);
            }else if(stage==1){
                mc.player.setYRot(0);mc.player.setXRot(0);keys(mc,true,true,false);
            }else{
                mc.player.setYRot(stage==2?0:(float)((samples/1000)%4*90));mc.player.setXRot(0);
                if(!mc.player.getAbilities().flying){
                    boolean tap=mc.player.getAbilities().mayfly&&(inputAge%24==1||inputAge%24==6);
                    keys(mc,false,false,tap);
                }else keys(mc,true,false,stage==2&&inputAge<75);
            }
        }catch(Throwable ex){
            failure=ex;finished=true;keys(mc,false,false,false);ex.printStackTrace();
            try{write(false);}catch(Exception io){io.printStackTrace();}mc.stop();
        }
    }
    private JourneyQa(){}
}
