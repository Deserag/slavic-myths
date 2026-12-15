package org.slavicmyths.verify.safety;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerPlayer;
import org.slavicmyths.entity.boss.end.academy.DreamEater;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid="ship_client_safety")
public final class EndBossVisualCheck {
    private static final Subject[] SUBJECTS=Boolean.getBoolean("slavicmyths.academyStageTwo")?new Subject[]{
        new Subject(2,"TAIL","AGE",56,3.8F,13),
        new Subject(6,"MOR","AGE",42,1.8F,8),
        new Subject(5,"THREADS","AGE",80,3.5F,11)
    }:new Subject[]{
        new Subject(1,"BOLTS","TICK",42,3.8F,8),
        new Subject(3,"THROW","TICK",72,3.9F,9),
        new Subject(9,"GRAVITY","TICK",84,3.3F,11),
        new Subject(8,"WING_SLAP","AGE",24,2.1F,10),
        new Subject(0,"WINGS","AGE",46,2.0F,8)
    };
    private static final double[] ANGLES={0,Math.PI/2,Math.PI,Math.PI/4};
    private static final int SHOTS=ANGLES.length+1;
    private static volatile int stage=-1,ack=-1;
    private static volatile boolean saved;
    private static final int ARENA_Y=240;
    private static net.minecraft.world.entity.Mob arenaBoss;
    private static volatile String waiting="world initialization";
    private static volatile Viewpoint camera;
    private record Viewpoint(double x,double z,float yaw,float pitch){}
    private record Subject(int galleryIndex,String skill,String tickField,int ticks,float targetHeight,int radius){}

    @SubscribeEvent
    public static void position(ServerTickEvent.Post event){
        if(!Boolean.getBoolean("slavicmyths.bossVisuals")||saved||stage!=ack)return;
        var level=event.getServer().overworld();
        if(level.players().isEmpty())return;
        if(++stage==SUBJECTS.length*SHOTS){
            if(Boolean.getBoolean("slavicmyths.academyStageTwo")&&!Boolean.getBoolean("slavicmyths.academyBaseline"))
                verifyDressHits(level.players().getFirst());
            saved=true;
            return;
        }
        var subject=SUBJECTS[stage/SHOTS];
        int shot=stage%SHOTS;
        double angle=ANGLES[shot==ANGLES.length?3:shot];
        double x=16.5,z=-18.5;
        if(shot==0)prepareArena(level,subject,x,z);
        System.out.printf("END_BOSS_STAGE %d %s shot=%d%n",stage,EndGallery.BOSSES[subject.galleryIndex],shot);
        double radius=shot==1?Math.min(10,subject.radius):subject.radius;
        double dx=radius*Math.sin(angle),dz=radius*Math.cos(angle);
        float yaw=(float)Math.toDegrees(Math.atan2(dx,-dz));
        float pitch=(float)Math.toDegrees(Math.atan2(1.62-subject.targetHeight,radius));
        camera=new Viewpoint(x+dx,z+dz,yaw,pitch);
        var player=level.players().getFirst();
        if(!player.isSpectator())player.setGameMode(GameType.SPECTATOR);
        player.setDeltaMovement(Vec3.ZERO);
        player.teleportTo(level,x+dx,ARENA_Y,z+dz,yaw,pitch);
    }

    private static void prepareArena(net.minecraft.server.level.ServerLevel level,Subject subject,double x,double z){
        if(arenaBoss!=null)arenaBoss.discard();
        var server=level.getServer();
        var rules=level.getGameRules();
        rules.getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false,server);
        rules.getRule(net.minecraft.world.level.GameRules.RULE_RANDOMTICKING).set(0,server);
        rules.getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false,server);
        rules.getRule(net.minecraft.world.level.GameRules.RULE_WEATHER_CYCLE).set(false,server);
        level.setWeatherParameters(0,1000000,false,false);
        level.setDayTime(6000);
        int bx=(int)Math.floor(x),bz=(int)Math.floor(z);
        for(int dx=-16;dx<=16;dx++)for(int dz=-16;dz<=16;dz++){
            var floor=new net.minecraft.core.BlockPos(bx+dx,ARENA_Y-1,bz+dz);
            if(!level.hasChunkAt(floor))level.getChunk(floor);
            EndGallery.set(level,floor,net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState());
            for(int dy=1;dy<=16;dy++){
                var at=floor.above(dy);
                if(!level.getBlockState(at).isAir())EndGallery.set(level,at,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
            }
        }
        String id=EndGallery.BOSSES[subject.galleryIndex];
        var type=BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths",id));
        if(!(type.create(level) instanceof net.minecraft.world.entity.Mob boss))throw new IllegalStateException("Missing benchmark boss "+id);
        boss.moveTo(x,ARENA_Y,z,0,0);
        boss.setYBodyRot(0);boss.setYHeadRot(0);boss.setNoAi(true);boss.setNoGravity(true);
        boss.setInvulnerable(true);boss.setPersistenceRequired();
        if(!level.addFreshEntity(boss))throw new IllegalStateException("Could not spawn benchmark boss "+id);
        arenaBoss=boss;
        System.out.println("END_BOSS_ARENA_READY "+id);
    }

    private static void verifyDressHits(ServerPlayer tester){
        var level=tester.serverLevel();
        var boss=level.getEntitiesOfClass(DreamEater.class,tester.getBoundingBox().inflate(34)).stream().findFirst().orElseThrow();
        float health=boss.getHealth();
        boolean invulnerable=boss.isInvulnerable();
        var oldMode=tester.gameMode.getGameModeForPlayer();
        tester.setGameMode(GameType.CREATIVE);
        boss.setInvulnerable(false);
        try{
            var arrow=new Arrow(EntityType.ARROW,level);
            for(float[] point:new float[][]{{0F,5.8F},{0F,2.17F},{1.49F,2.17F},{-1.49F,2.17F}}){
                float x=point[0],y=point[1];
                for(int sign:new int[]{-1,1}){
                    var start=boss.position().add(new Vec3(x,y,sign*3).yRot(-boss.yBodyRot*Mth.DEG_TO_RAD));
                    var end=boss.position().add(new Vec3(x,y,-sign*3).yRot(-boss.yBodyRot*Mth.DEG_TO_RAD));
                    var hit=ProjectileUtil.getEntityHitResult(level,tester,start,end,new AABB(start,end).inflate(.06),
                        target -> target==boss||target instanceof DreamEater.SkirtEdge edge&&edge.getParent()==boss,0F);
                    if(hit==null)throw new IllegalStateException("Dream Eater missed ray x="+x+" direction="+sign);
                    Entity actor=hit.getEntity();
                    if((x==0F)!=(actor==boss))throw new IllegalStateException("Dream Eater ray hit wrong part x="+x);
                    boss.invulnerableTime=0;
                    if(!actor.hurt(tester.damageSources().playerAttack(tester),12F))throw new IllegalStateException("Dream Eater rejected melee x="+x);
                    boss.invulnerableTime=0;
                    if(!actor.hurt(tester.damageSources().arrow(arrow,tester),12F))throw new IllegalStateException("Dream Eater rejected arrow x="+x);
                    boss.setHealth(health);
                }
            }
        }finally{
            boss.setHealth(health);
            boss.invulnerableTime=0;
            boss.setInvulnerable(invulnerable);
            tester.setGameMode(oldMode);
        }
        System.out.println("DREAM_DRESS_HIT_PASS head, center and skirt edges, both directions, melee and arrow");
    }

    @EventBusSubscriber(modid="ship_client_safety",value=Dist.CLIENT)
    public static final class Capture {
        private static final String[] VIEW={"front","side","rear","three-quarter","motion"};
        private static final long[] FRAME_TIMES=new long[120];
        private static int active=-1,warmup,frame,trial,pose;
        private static long last,lastMotionTick,settledAt,probeAt;
        private static int probe;
        private static Field skillField,tickField,phaseField,formField;
        private static Enum<?>[] skills;
        private static int skill;
        private static boolean stopped,worldRequested;

        @SubscribeEvent
        public static void bootstrap(net.neoforged.neoforge.client.event.ClientTickEvent.Post event){
            if(!Boolean.getBoolean("slavicmyths.bossVisuals")||stopped||worldRequested)return;
            var mc=Minecraft.getInstance();
            if(mc.screen!=null&&mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")){
                mc.setScreen(new net.minecraft.client.gui.screens.TitleScreen());
                return;
            }
            if(!(mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen)||mc.getOverlay()!=null)return;
            if(!Boolean.getBoolean("shipqa.isolated"))throw new IllegalStateException("Boss QA requires an isolated world");
            worldRequested=true;
            mc.options.pauseOnLostFocus=false;
            mc.options.hideGui=true;
            mc.options.renderDistance().set(5);
            mc.options.simulationDistance().set(5);
            mc.options.enableVsync().set(false);
            mc.options.framerateLimit().set(260);
            mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
            String name="BossFPS-QA-"+System.currentTimeMillis();
            waiting="creating fresh flat world "+name;
            progressAt=System.nanoTime();
            System.out.println("END_BOSS_WORLD_CREATE "+name);
            mc.createWorldOpenFlows().createFreshLevel(name,
                new net.minecraft.world.level.LevelSettings("Isolated Boss FPS QA",GameType.SPECTATOR,false,
                    net.minecraft.world.Difficulty.NORMAL,true,new net.minecraft.world.level.GameRules(),
                    net.minecraft.world.level.WorldDataConfiguration.DEFAULT),
                new net.minecraft.world.level.levelgen.WorldOptions(20261215L,false,false),
                registry->registry.registryOrThrow(net.minecraft.core.registries.Registries.WORLD_PRESET)
                    .getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.FLAT).value().createWorldDimensions(),
                mc.screen);
        }
        private static long progressAt=System.nanoTime();
        private static int progressStage=-2,progressFrame=-1,progressTrial=-1,progressPose=-1,progressWarmup=-1;

        @SubscribeEvent
        public static void capture(RenderFrameEvent.Post event) throws Exception {
            if(!Boolean.getBoolean("slavicmyths.bossVisuals")||stopped)return;
            var mc=Minecraft.getInstance();
            if(saved){
                stopped=true;
                System.out.println("END_BOSS_VISUAL_COMPLETE");
                mc.stop();
                return;
            }
            int current=stage;
            int warmed=Math.min(warmup,55);
            long nowProgress=System.nanoTime();
            if(current!=progressStage||frame!=progressFrame||trial!=progressTrial||pose!=progressPose||warmed!=progressWarmup){
                progressStage=current;progressFrame=frame;progressTrial=trial;progressPose=pose;progressWarmup=warmed;progressAt=nowProgress;
            }
            if(nowProgress-progressAt>180_000_000_000L){
                System.err.printf("END_BOSS_VISUAL_FAILED stage=%d ack=%d waiting=%s player=%s world=%s%n",current,ack,waiting,mc.player!=null,mc.level!=null);
                stopped=true;mc.stop();return;
            }
            if(current<0||current>=SUBJECTS.length*SHOTS||current==ack||mc.level==null||mc.getOverlay()!=null)return;
            var subject=SUBJECTS[current/SHOTS];
            String id=EndGallery.BOSSES[subject.galleryIndex];
            int shot=current%SHOTS;
            LivingEntity entity=null;
            for(var candidate:mc.level.entitiesForRendering()){
                if(candidate instanceof LivingEntity living && BuiltInRegistries.ENTITY_TYPE.getKey(candidate.getType()).getPath().equals(id)){
                    entity=living;
                    break;
                }
            }
            if(entity==null||mc.player==null||camera==null){waiting="missing client boss/player/camera: "+id;return;}
            var expected=camera;
            if(active!=current&&(mc.player.distanceToSqr(expected.x,ARENA_Y,expected.z)>.08||
                    Math.abs(Mth.wrapDegrees(mc.player.getYRot()-expected.yaw))>1.5F||
                    Math.abs(mc.player.getXRot()-expected.pitch)>1.5F)){waiting="camera mismatch: "+mc.player.position()+" expected="+expected;return;}
            waiting="render capture: "+id;
            if(active!=current){
                active=current;warmup=frame=trial=pose=0;last=0;lastMotionTick=-1;
                settledAt=mc.level.getGameTime();
                probe=-1;
                mc.options.hideGui=true;
                System.out.printf("END_BOSS_CAMERA %s %s renderer=%s%n",id,VIEW[shot],
                    mc.getEntityRenderDispatcher().getRenderer(entity).getClass().getSimpleName());
            }
            if(mc.level.getGameTime()-settledAt<8)return;
            if(warmup<55){warmup++;return;}
            Path folder=Path.of("frames",id);
            if(shot<ANGLES.length){
                screenshot(mc,folder.resolve(VIEW[shot]+".png"));
                ack=current;
                return;
            }
            if(frame==0&&trial==0){
                skillField=accessor(entity,"SKILL");
                tickField=accessor(entity,subject.tickField);
                phaseField=id.equals("academy_primordial_mor")?null:accessor(entity,id.equals("academy_void_architect")?"STANCE":"PHASE");
                formField=id.equals("academy_mentor")?accessor(entity,"FORM"):null;
                var skillType=entity.getClass().getMethod("skill").getReturnType();
                skills=Arrays.stream(skillType.getEnumConstants()).map(v -> (Enum<?>)v).toArray(Enum<?>[]::new);
                skill=Arrays.stream(skills).filter(v -> v.name().equals(subject.skill)).findFirst().orElseThrow().ordinal();
                set(entity,skillField,skill);
            }
            boolean mor=id.equals("academy_primordial_mor");
            int trials=mor?12:3;
            if(trial<trials){
                int scenario=trial/3;
                String scenarioName=switch(scenario){case 1->"idle";case 2->"model-hidden";case 3->"out-of-frame";default->"attack";};
                if(probe!=scenario){
                    probe=scenario;
                    probeAt=mc.level.getGameTime();
                    entity.setInvisible(scenario==2);
                    set(entity,skillField,scenario==0?skill:0);
                    mc.player.setYRot(expected.yaw+(scenario==3?180:0));
                    mc.player.yRotO=mc.player.getYRot();
                }
                if(mc.level.getGameTime()-probeAt<8)return;
                int tick=frame*subject.ticks/FRAME_TIMES.length;
                set(entity,tickField,scenario==0?tick:0);
                long now=System.nanoTime();
                if(last!=0)FRAME_TIMES[frame++]=now-last;
                last=now;
                if(frame==FRAME_TIMES.length){
                    Arrays.sort(FRAME_TIMES);
                    double ms=Arrays.stream(FRAME_TIMES).average().orElseThrow()/1e6;
                    var server=mc.getSingleplayerServer();
                    double mspt=server==null?Double.NaN:server.getAverageTickTimeNanos()/1e6;
                    System.out.printf(Locale.ROOT,"END_BOSS_FRAME_TIMES %s trial=%d fps=%.2f mean_ms=%.2f p99_ms=%.2f scenario=%s mspt=%.2f%n",
                        id,trial%3+1,1000/ms,ms,FRAME_TIMES[118]/1e6,scenarioName,mspt);
                    trial++;frame=0;last=0;
                    if(trial==trials){
                        entity.setInvisible(false);
                        set(entity,skillField,skill);
                        mc.player.setYRot(expected.yaw);
                        mc.player.yRotO=expected.yaw;
                    }
                }
                return;
            }
            if(mc.level.getGameTime()==lastMotionTick)return;
            lastMotionTick=mc.level.getGameTime();
            if(frame<=subject.ticks){
                set(entity,tickField,frame);
                if(frame>0)screenshot(mc,folder.resolve(String.format(Locale.ROOT,"motion-%03d.png",frame-1)));
                frame++;
                return;
            }
            if(pose<skills.length*4){
                int index=pose/4, step=pose%4;
                var action=skills[index];
                int duration=action.getClass().getField("duration").getInt(action);
                set(entity,skillField,index);
                set(entity,tickField,Math.round(duration*(step<=1?.33F:.67F)));
                int phase=switch(id){
                    case "academy_primordial_mor","academy_archalchemist" -> 1;
                    case "sirin" -> Math.max(1,action.getClass().getField("minimum").getInt(action));
                    case "academy_void_architect" -> Math.max(0,action.getClass().getField("stance").getInt(action));
                    default -> Math.max(1,action.getClass().getField("phase").getInt(action));
                };
                if(phaseField!=null)set(entity,phaseField,phase);
                if(formField!=null)set(entity,formField,action.name().equals("ABSOLUTE")?4:phase);
                if(step%2==1)screenshot(mc,folder.resolve("poses/"+action.name()+"-"+step+".png"));
                pose++;
                return;
            }
            if(pose<skills.length*4+12){
                int step=pose++-skills.length*4;
                set(entity,skillField,0);
                set(entity,tickField,0);
                if(phaseField!=null)set(entity,phaseField,id.equals("academy_void_architect")?0:step>=8&&step<10?3:1);
                if(formField!=null)set(entity,formField,step>=8&&step<10?3:1);
                entity.hurtTime=step==0||step==1?7:0;
                entity.deathTime=step==2||step==3?8:0;
                entity.walkAnimation.update(step>=4&&step<=7?.7F:0,1);
                if(step>=4&&step<=7){
                    entity.yBodyRotO=entity.yBodyRot;
                    entity.yBodyRot=90+90*((step-4)/2);
                    entity.yHeadRotO=entity.yHeadRot;
                    entity.yHeadRot=entity.yBodyRot+32;
                }
                if(step%2==1)screenshot(mc,folder.resolve("poses/"+new String[]{"hurt","death","walk-turn90","walk-turn180","phase","rest"}[step/2]+".png"));
                return;
            }
            System.out.printf("END_BOSS_POSES %s skills=%d lifecycle=6%n",id,skills.length-1);
            ack=current;
        }

        private static Field accessor(LivingEntity entity,String name) throws ReflectiveOperationException{
            var field=entity.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field;
        }

        @SuppressWarnings("unchecked")
        private static void set(LivingEntity entity,Field field,int value) throws IllegalAccessException{
            entity.getEntityData().set((EntityDataAccessor<Integer>)field.get(null),value);
        }

        private static void screenshot(Minecraft mc,Path path) throws Exception{
            Files.createDirectories(path.getParent());
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
                image.writeToFile(path);
            }
        }
    }

    private EndBossVisualCheck(){}
}
