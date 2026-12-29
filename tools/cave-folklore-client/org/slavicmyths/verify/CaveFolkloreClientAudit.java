package org.slavicmyths.verify;

import com.google.gson.GsonBuilder;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.slavicmyths.entity.boss.underground.EncounterMob;
import org.slavicmyths.entity.creatures.underground.*;
import org.slavicmyths.underground.*;

/** Real renderer + native AI in a disposable normal world. Never included in the release JAR. */
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class CaveFolkloreClientAudit {
    private static final String[] KINDS={"shubin","zlyden","skarbnik"};
    private static final Path OUT=Path.of(System.getProperty("slavicmyths.caveAudit.output"));
    private static final Map<String,Object> RESULTS=new LinkedHashMap<>();
    private static final Set<String> SHOTS=java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final Set<String> NATURAL=new LinkedHashSet<>();
    private static final Set<String> OBSERVED=new TreeSet<>();
    private static boolean opened,configured,finished;
    private static volatile boolean busy;
    private static volatile String capture;
    private static volatile String delayedCapture;
    private static volatile int captureDelay;
    private static volatile int actorId=-1,scene;
    private static int age,total,searchWait,searchArea;
    private static boolean shellViewed;
    private static EncounterMob actor;
    private static float startingHealth;
    private static BlockPos naturalAt;
    private static String naturalKind,naturalRoot;
    private static String lastScreen="";

    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();if(finished)return;
        String screen=mc.screen==null?"none":mc.screen.getClass().getSimpleName();
        if(!screen.equals(lastScreen)){lastScreen=screen;System.out.println("CAVE_AUDIT_SCREEN "+screen);}
        if(delayedCapture!=null&&--captureDelay<=0){request(delayedCapture);delayedCapture=null;}
        if(mc.screen!=null&&mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")){mc.setScreen(new TitleScreen());return;}
        if(!opened&&mc.screen instanceof TitleScreen){
            opened=true;mc.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(.1D);mc.options.getSoundSourceOptionInstance(SoundSource.MUSIC).set(0D);
            mc.options.pauseOnLostFocus=false;mc.options.renderDistance().set(4);mc.options.simulationDistance().set(5);
            mc.options.enableVsync().set(false);mc.options.framerateLimit().set(60);mc.options.guiScale().set(2);mc.options.fov().set(60);
            mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.options.save();
            try(var worlds=Files.list(mc.gameDirectory.toPath().resolve("saves"))){
                var existing=worlds.filter(p->p.getFileName().toString().startsWith("CaveFolklore-QA-")&&Files.exists(p.resolve("level.dat"))).sorted().reduce((a,b)->b);
                if(existing.isPresent()){System.out.println("CAVE_AUDIT_REOPEN "+existing.get().getFileName());mc.createWorldOpenFlows().openWorld(existing.get().getFileName().toString(),()->finish(mc,"Reopen cancelled"));return;}
            }catch(java.io.IOException ignored){}
            var rules=new GameRules();rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false,null);rules.getRule(GameRules.RULE_KEEPINVENTORY).set(true,null);
            rules.getRule(GameRules.RULE_SPAWN_RADIUS).set(0,null);rules.getRule(GameRules.RULE_RANDOMTICKING).set(0,null);
            mc.createWorldOpenFlows().createFreshLevel("CaveFolklore-QA-"+System.currentTimeMillis(),
                new LevelSettings("Cave folklore isolated QA",GameType.CREATIVE,false,Difficulty.NORMAL,true,rules,WorldDataConfiguration.DEFAULT),
                new WorldOptions(20261227L,true,false),r->r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(),mc.screen);
            return;
        }
        if(mc.level==null||mc.player==null||mc.getSingleplayerServer()==null)return;
        if(total++>14000){finish(mc,"watchdog timeout");return;}
        if(mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen)mc.setScreen(null);
        if(mc.screen!=null)return; // Finish the initial chunk/teleport handshake before moving the player.
        // Capture client-synchronized native attack states, not fabricated model poses.
        if(scene<3&&mc.level.getEntity(actorId) instanceof CaveFolkloreMob visible){
            var action=visible.action();float t=visible.age(0);String name=null;
            if(action==EncounterMob.Action.THROW&&t>=5&&t<=9)name="shubin-stone-windup";
            if(action==EncounterMob.Action.THROW&&t>=20&&t<=24)name="shubin-stone-impact";
            if(action==EncounterMob.Action.LUNGE&&t>=8&&t<=11)name="zlyden-jump";
            if(action==EncounterMob.Action.LUNGE&&t>=14&&t<=17)name="zlyden-strike";
            if(action==EncounterMob.Action.HEAVY&&t>=8&&t<=12)name="skarbnik-heavy-windup";
            if(visible instanceof Skarbnik s&&s.exposed())name="skarbnik-open-shell";
            if(name!=null)request(name);
        }
        if(!busy){busy=true;mc.getSingleplayerServer().execute(()->{try{advance(mc);}catch(Throwable e){e.printStackTrace();mc.execute(()->finish(mc,e.toString()));}finally{busy=false;}});}
    }
    private static void request(String name){if(SHOTS.add(name))capture=name;}
    private static ServerPlayer player(Minecraft mc){return mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());}
    private static void view(ServerPlayer p,double x,double y,double z, double tx,double ty,double tz){
        double dx=tx-x,dz=tz-z,dy=ty-(y+p.getEyeHeight());
        p.teleportTo(p.serverLevel(),x,y,z,(float)Math.toDegrees(Math.atan2(-dx,dz)),(float)-Math.toDegrees(Math.atan2(dy,Math.sqrt(dx*dx+dz*dz))));
    }
    private static void advance(Minecraft mc)throws Exception{
        var p=player(mc);if(p==null)return;var w=p.serverLevel();
        if(!configured){
            configured=true;Files.createDirectories(OUT);w.setDayTime(6000);w.setWeatherParameters(60000,0,false,false);
            p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);p.setHealth(200);p.setNoGravity(true);
            for(int x=-12;x<=12;x++)for(int z=-12;z<=12;z++){
                w.setBlock(new BlockPos(x,150,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                w.setBlock(new BlockPos(x,159,z),Blocks.STONE.defaultBlockState(),2);
                for(int y=151;y<159;y++)w.setBlock(new BlockPos(x,y,z),(Math.abs(x)==12||Math.abs(z)==12?Blocks.STONE:Blocks.AIR).defaultBlockState(),2);
            }
            for(int x:new int[]{-3,3})for(int z:new int[]{-3,3})w.setBlock(new BlockPos(x,155,z),Blocks.SEA_LANTERN.defaultBlockState(),2);
            scene(w,p);return;
        }
        if(scene<3){
            age++;
            if(age>=90&&actor.isAlive()){
                OBSERVED.add(actor.action().name());
                for(var effect:p.getActiveEffects())if(!effect.getEffect().equals(MobEffects.NIGHT_VISION))OBSERVED.add("effect:"+effect.getEffect().getRegisteredName());
            }
            if(age==30)request(KINDS[scene]+"-front-idle");
            if(age==50)view(p,4.4,151,-4.4,0,152,0);
            if(age==70)request(KINDS[scene]+"-side-idle");
            if(age==90){
                p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(false);p.setNoGravity(false);p.setHealth(200);startingHealth=p.getHealth();p.getFoodData().setFoodLevel(20);
                view(p,0,151,scene==0?-6:scene==1?-2.8:-2.7,0,scene==1?151.4:152,0);
                actor.setNoAi(false);
            }
            if(scene==2&&age==170){
                // Native mining path dispatches the actual Forge BreakEvent after the warning grace.
                boolean mined=p.gameMode.destroyBlock(new BlockPos(0,150,0));
                RESULTS.put("skarbnik_native_ore_mining",Map.of("broken",mined,"target_acquired",actor.getTarget()==p));
            }
            if(scene==2&&!shellViewed&&actor instanceof Skarbnik s&&s.exposed()){
                shellViewed=true;RESULTS.put("skarbnik_heavy_damage_before_view",startingHealth-p.getHealth());
                p.setGameMode(GameType.CREATIVE);view(p,actor.getX(),151,actor.getZ()-5,actor.getX(),152,actor.getZ());
                captureDelay=10;delayedCapture="skarbnik-open-shell-overview";
            }
            int end=scene==0?300:scene==1?260:380;
            if(age==end){
                var effects=p.getActiveEffects().stream().map(e->e.getEffect().getRegisteredName()+":"+e.getDuration()).toList();
                RESULTS.put(KINDS[scene]+"_live_AI",Map.of("damage",startingHealth-p.getHealth(),"effects_at_end",effects,"action",actor.action().name(),"observed_states_and_effects",new TreeSet<>(OBSERVED)));
                p.setGameMode(GameType.CREATIVE);
                for(var drop:w.getEntitiesOfClass(ItemEntity.class,new AABB(-12,150,-12,12,159,12)))drop.discard();
                actor.hurt(actor.damageSources().playerAttack(p),10000);
            }
            if(age==end+5){
                var drops=w.getEntitiesOfClass(ItemEntity.class,new AABB(-12,150,-12,12,159,12)).stream().map(e->BuiltInRegistries.ITEM.getKey(e.getItem().getItem())+" x"+e.getItem().getCount()).toList();
                RESULTS.put(KINDS[scene]+"_native_death_drops",drops);request(KINDS[scene]+"-death-loot");
            }
            if(age>end+30){actor.discard();actor=null;actorId=-1;scene++;age=0;if(scene<3)scene(w,p);else{
                if(Boolean.getBoolean("slavicmyths.caveAudit.visualOnly")){mc.execute(()->finish(mc,null));return;}
                p.setGameMode(GameType.CREATIVE);p.setInvulnerable(true);p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,12000,0,false,false));
                view(p,256,80,256,256,80,266);searchWait=0;
            }}
            return;
        }
        natural(mc,w,p);
    }
    private static void scene(ServerLevel w,ServerPlayer p){
        String kind=KINDS[scene];p.removeAllEffects();p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,12000,0,false,false));p.setHealth(200);p.setInvulnerable(false);p.setGameMode(GameType.CREATIVE);p.setNoGravity(true);
        OBSERVED.clear();
        w.setBlock(new BlockPos(0,150,0),(scene==2?Blocks.IRON_ORE:Blocks.SMOOTH_STONE).defaultBlockState(),2);
        actor=UndergroundMobs.encounter(kind).create(w);actor.moveTo(.5,151,.5,180,0);actor.yBodyRot=actor.yHeadRot=180;
        actor.bind(actor.blockPosition(),"");actor.setNoAi(true);w.addFreshEntity(actor);actorId=actor.getId();
        view(p,.5,151,-4.8,.5,scene==1?151.45:152, .5);
        System.out.println("CAVE_AUDIT_SCENE "+kind+" entity="+actor.getUUID());
    }
    private static void natural(Minecraft mc,ServerLevel w,ServerPlayer p)throws Exception{
        searchWait++;
        if(naturalAt!=null){
            var uuid=UUID.nameUUIDFromBytes((naturalRoot+":0").getBytes(StandardCharsets.UTF_8));
            if(searchWait%20==0&&w.getEntity(uuid)==null){
                var ledger=EncounterPopulation.data(w).save(new net.minecraft.nbt.CompoundTag(),w.registryAccess());
                String state=ledger.getCompound("Consumed").getString(naturalRoot+":0");
                if(state.startsWith("SKIPPED")){RESULTS.put("rejected_site_"+naturalRoot,state);naturalAt=null;searchWait=0;return;}
            }
            if(w.getEntity(uuid) instanceof CaveFolkloreMob mob){
                var ledger=EncounterPopulation.data(w).save(new net.minecraft.nbt.CompoundTag(),w.registryAccess());
                if(ledger.getList("Pending",10).stream().anyMatch(row->((net.minecraft.nbt.CompoundTag)row).getString("Key").startsWith(naturalRoot+":")))return;
                var slotStates=new LinkedHashMap<String,String>();int count=0;
                for(int i=0;i<3;i++){String key=naturalRoot+":"+i;if(ledger.getCompound("Consumed").contains(key))slotStates.put(key,ledger.getCompound("Consumed").getString(key));if(w.getEntity(UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8))) instanceof CaveFolkloreMob)count++;}
                boolean owns=EncounterPopulation.data(w).ownsSpawn(naturalRoot+":0",uuid);
                RESULTS.put("generated_cave_"+naturalKind,Map.of("position",mob.blockPosition().toShortString(),"owned_native_slot",owns,"block_light",w.getBrightness(LightLayer.BLOCK,mob.blockPosition()),"floor",w.getBlockState(mob.blockPosition().below()).toString(),"group_count",count,"slot_states",slotStates));
                Files.writeString(OUT.resolve("generated-population.snbt"),ledger.toString());
                NATURAL.add(naturalKind);p.setGameMode(GameType.CREATIVE);mob.setNoAi(true);
                caveView(w,p,mob);
                captureDelay=20;delayedCapture="generated-cave-"+naturalKind;naturalAt=null;searchWait=-70;
                System.out.println("CAVE_AUDIT_GENERATED_NATIVE_SPAWN "+naturalKind+" owned="+owns+" at="+mob.blockPosition());
            }else if(searchWait>1200){RESULTS.put("generated_cave_failure_"+naturalKind,Map.of("position",naturalAt.toShortString(),"population",EncounterPopulation.data(w).status()));naturalAt=null;searchWait=0;}
            return;
        }
        if(NATURAL.size()==3){if(delayedCapture==null&&capture==null)mc.execute(()->finish(mc,null));return;}
        if(searchWait<60||searchWait%40!=0)return;
        // Survey only already loaded terrain. The audit never builds a cave, edits its light,
        // adds ore, or summons entities here: production habitat/slot/queue code places them.
        int cx=p.blockPosition().getX()>>4,cz=p.blockPosition().getZ()>>4;
        for(int x=(cx-4)*16;x<(cx+4)*16;x+=3)for(int z=(cz-4)*16;z<(cz+4)*16;z+=3){
            if(w.getChunkSource().getChunkNow(x>>4,z>>4)==null)continue;
            for(int y=-55;y<=30;y++){
                var at=new BlockPos(x,y,z);String kind=CaveEncounterRules.pick(CaveEncounterRules.seed(w.getSeed(),x,y,z));
                if(EncounterPopulation.data(w).cavePlanned(CaveEncounterRules.cell(w.dimension().location().toString(),x,y,z)))continue;
                if(!List.of(KINDS).contains(kind)||NATURAL.contains(kind)||!w.getBlockState(at).isAir()||!w.getBlockState(at.below()).isSolid()||!CaveEncounterSpawner.environment(w,at))continue;
                if(kind.equals("skarbnik")&&CaveFolkloreHabitat.ore(w,at).isEmpty())continue;
                if(!w.noCollision(UndergroundMobs.encounter(kind).getDimensions().makeBoundingBox(x+.5,y,z+.5)))continue;
                p.setGameMode(GameType.SURVIVAL);p.setNoGravity(true);p.setHealth(200);p.teleportTo(w,x-30.5,y,z+.5,0,0);
                w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true,w.getServer());
                if(CaveEncounterSpawner.tryPlan(w,at)){
                    naturalAt=at;naturalKind=kind;naturalRoot=CaveEncounterRules.cell(w.dimension().location().toString(),x,y,z);searchWait=0;
                    System.out.println("CAVE_AUDIT_GENERATED_PLAN "+kind+" at="+at);return;
                }
                p.setGameMode(GameType.CREATIVE);
            }
        }
        if(searchWait>=240){searchArea++;searchWait=0;view(p,256+searchArea*192,80,256,256+searchArea*192,80,266);}
        if(searchArea>=6)mc.execute(()->finish(mc,"Could not find all three suitable loaded natural cave habitats"));
    }
    private static void caveView(ServerLevel w,ServerPlayer p,EncounterMob mob){
        var target=mob.position().add(0,mob.getBbHeight()*.6,0);
        for(int radius:new int[]{4,3,2})for(int dy:new int[]{0,1,-1})for(int angle=0;angle<8;angle++){
            double a=angle*Math.PI/4,x=mob.getX()+Math.sin(a)*radius,y=mob.getY()+dy,z=mob.getZ()+Math.cos(a)*radius;
            if(w.getChunkSource().getChunkNow(((int)Math.floor(x))>>4,((int)Math.floor(z))>>4)==null)continue;
            if(!w.noCollision(p,new AABB(x-.3,y,z-.3,x+.3,y+1.8,z+.3)))continue;
            var eye=new net.minecraft.world.phys.Vec3(x,y+p.getEyeHeight(),z);
            if(w.clip(new ClipContext(eye,target,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()!=net.minecraft.world.phys.HitResult.Type.MISS)continue;
            view(p,x,y,z,target.x,target.y,target.z);return;
        }
        view(p,mob.getX(),mob.getY(),mob.getZ()+1.8,target.x,target.y,target.z);
    }
    private static void finish(Minecraft mc,String error){
        if(finished)return;finished=true;
        try{RESULTS.put("error",error==null?"none":error);RESULTS.put("captured_frames",new TreeSet<>(SHOTS));RESULTS.put("generated_cave_types",NATURAL);Files.createDirectories(OUT);Files.writeString(OUT.resolve("runtime-result.json"),new GsonBuilder().setPrettyPrinting().create().toJson(RESULTS));}catch(Exception e){e.printStackTrace();}
        System.out.println("CAVE_AUDIT_COMPLETE error="+error+" natural="+NATURAL);mc.stop();
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        String name=capture;if(name==null)return;var mc=Minecraft.getInstance();if(mc.screen!=null)return;capture=null;
        try{Files.createDirectories(OUT);try(var shot=Screenshot.takeScreenshot(mc.getMainRenderTarget())){shot.writeToFile(OUT.resolve(name+".png"));}System.out.println("CAVE_AUDIT_FRAME "+name);}catch(Exception e){e.printStackTrace();}
    }
}
