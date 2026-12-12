package org.slavicmyths.bossaudit;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.common.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import java.util.*;
import java.nio.file.*;
import com.google.gson.*;
@Mod(value="slavicmyths_bossaudit",dist=Dist.CLIENT) @EventBusSubscriber(modid="slavicmyths_bossaudit",value=Dist.CLIENT)
public final class BossAuditVisual {
 record Shot(String id,String view,double distance,String mode){}
 static final List<Mob> sceneActors=new ArrayList<>();static final List<Long> frameIntervals=new ArrayList<>();static long lastFrame;
 static final List<Shot> SHOTS=new ArrayList<>();static final JsonArray RESULTS=new JsonArray();static boolean opened,requested,prepared,finished;static volatile boolean ready;static volatile String error;static int index=-1,age;static Mob actor;static ServerPlayer target;static double hpBefore;
 static Path out(){return Path.of(System.getProperty("bossaudit.visualOutput"));}
 static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
 static void finish(String failure){if(finished)return;finished=true;try{Files.createDirectories(out());var d=new JsonObject();d.addProperty("result",failure==null?"CAPTURE_COMPLETE_NOT_VISUAL_ACCEPTANCE":"FAIL");d.addProperty("failure",failure);d.addProperty("renderer",org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER));d.add("frames",RESULTS);Files.writeString(out().resolve("finished.json"),new GsonBuilder().setPrettyPrinting().create().toJson(d));}catch(Exception ex){ex.printStackTrace();}Minecraft.getInstance().stop();}
 static void setup(ServerPlayer camera)throws Exception{
  var w=camera.serverLevel();w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,w.getServer());w.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,w.getServer());w.setDayTime(6000);camera.setGameMode(GameType.SPECTATOR);camera.setNoGravity(true);camera.teleportTo(w,100,80,120,180,0);
  for(int x=36;x<=164;x++)for(int z=36;z<=164;z++)w.setBlock(new BlockPos(x,69,z),Blocks.STONE.defaultBlockState(),2);
  target=AuditPlayers.create(w,"VisualPoseTarget");target.setGameMode(GameType.SURVIVAL);target.getAbilities().invulnerable=true;target.setNoGravity(true);target.setPos(100,72,106);w.addNewPlayer(target);
  for(String id:System.getProperty("bossaudit.ids").split(",")){
   if(id.equals("academy_bookworm")){
    for(int phase=1;phase<=4;phase++)for(String view:new String[]{"front","right","back","threequarter"})SHOTS.add(new Shot(id,view,34,"bookworm_"+phase+"_"+(phase==4?"FUSION_299":"IDLE_0")));
    for(var skill:org.slavicmyths.entity.boss.end.academy.BookwormSkill.values())if(skill!=org.slavicmyths.entity.boss.end.academy.BookwormSkill.IDLE&&skill!=org.slavicmyths.entity.boss.end.academy.BookwormSkill.DEATH){
      int frame=skill==org.slavicmyths.entity.boss.end.academy.BookwormSkill.FUSION?72:Math.round(skill.duration*.72F);
      int phase=skill==org.slavicmyths.entity.boss.end.academy.BookwormSkill.FUSION?4:Math.max(1,skill.phase);
      SHOTS.add(new Shot(id,"threequarter",34,"bookworm_"+phase+"_"+skill.name()+"_"+frame));
    }
    SHOTS.add(new Shot(id,"right",34,"bookworm_3_DEATH_0"));
    continue;
   }
   if(id.equals("academy_mentor")){
    for(int phase=1;phase<=4;phase++)for(String view:new String[]{"front","right","back","threequarter"})SHOTS.add(new Shot(id,view,10,"mentor_"+phase+"_"+(phase==4?"ABSOLUTE_100":"NONE_0")));
    for(var skill:org.slavicmyths.entity.boss.end.academy.MentorSkill.values())if(skill!=org.slavicmyths.entity.boss.end.academy.MentorSkill.NONE){
      int impact=Math.round(skill.duration*.57F);int phase=skill==org.slavicmyths.entity.boss.end.academy.MentorSkill.ABSOLUTE?4:skill.phase;
      SHOTS.add(new Shot(id,"threequarter",10,"mentor_"+phase+"_"+skill.name()+"_"+impact));
    }
    SHOTS.add(new Shot(id,"right",10,"mentor_3_DEATH_0"));
    continue;
   }
   if(id.equals("academy_magister")){
    for(int phase=1;phase<=3;phase++)for(String view:new String[]{"front","right","back","threequarter"})SHOTS.add(new Shot(id,view,8,"magister_"+phase+"_NONE_0"));
    for(var skill:org.slavicmyths.entity.boss.end.academy.MagisterSkill.values())if(skill!=org.slavicmyths.entity.boss.end.academy.MagisterSkill.NONE)
      for(int frame:new int[]{Math.max(1,skill.windup*2/3),skill.windup,Math.min(skill.duration-1,skill.windup+8)})
        SHOTS.add(new Shot(id,"threequarter",9,"magister_"+skill.phase+"_"+skill.name()+"_"+frame));
    SHOTS.add(new Shot(id,"right",8,"magister_3_DEATH_0"));
    continue;
   }
   if(id.equals("chernorizets")){
    for(int phase=1;phase<=3;phase++)for(String view:new String[]{"front","right","back","threequarter"})SHOTS.add(new Shot(id,view,8,"chernorizets_"+phase+"_IDLE"));
    for(String mode:new String[]{"chernorizets_1_AXE","chernorizets_2_RIFT","chernorizets_3_PRAYER","chernorizets_3_MANIFEST"})for(String view:new String[]{"front","right"})SHOTS.add(new Shot(id,view,mode.endsWith("MANIFEST")?16:8,mode));
    continue;
   }
   if(id.equals("mother_of_dragons")){
    for(String mode:new String[]{"mother_1_IDLE","mother_1_AXE","mother_1_HAMMER","mother_1_COMBO"})for(String view:new String[]{"front","right"})SHOTS.add(new Shot(id,view,7,mode));
    for(int phase=2;phase<=4;phase++)for(String view:new String[]{"front","right","back","top","bottom","threequarter"})SHOTS.add(new Shot(id,view,phase==4?36:33,"mother_"+phase+"_FLY"));
    for(String mode:new String[]{"mother_2_GROUND","mother_3_JAWS","mother_4_WINGS"})SHOTS.add(new Shot(id,"threequarter",30,mode));
    continue;
   }
   if(Boolean.getBoolean("bossaudit.posesOnly")){int[] actions=switch(id){case "gneteya"->new int[]{1,2,3,4,5};case "tryaseya"->new int[]{6,7,8,9,10};case "agneya"->new int[]{1};case "ledeya"->new int[]{0,1,2};case "lomeya"->new int[]{1,2,3,4,5};default->new int[]{1,2,3,4,5,6,7,8,9};};for(int a:actions)for(int f:new int[]{1,8,14})for(String view:new String[]{"front","right"})SHOTS.add(new Shot(id,view,8,"pose_"+a+"_"+f));continue;}
   if(Boolean.getBoolean("bossaudit.performance")){for(int n:new int[]{0,1,5,10})SHOTS.add(new Shot(id,"front",16,"performance_"+n));continue;}
   if(Boolean.getBoolean("bossaudit.metadataOnly")){SHOTS.add(new Shot(id,"front",8,"model_metadata"));continue;}
   for(String view:new String[]{"front","back","left","right","top","head","body"})SHOTS.add(new Shot(id,view,8,"idle"));
   for(int distance:new int[]{1,3,8,16})SHOTS.add(new Shot(id,"front",distance,"idle"));
   SHOTS.add(new Shot(id,"front",8,"hitboxes"));SHOTS.add(new Shot(id,"front",8,"walk"));SHOTS.add(new Shot(id,"front",8,"hurt"));SHOTS.add(new Shot(id,"front",8,"death"));
   if(Set.of("gneteya","tryaseya","agneya","ledeya","lomeya","neveya","viy").contains(id))SHOTS.add(new Shot(id,"front",8,"controlled_attack_pose"));
   if(id.equals("lighthouse_guardian")){
    SHOTS.add(new Shot(id,"front",8,"guardian_levitate"));
    SHOTS.add(new Shot(id,"back",8,"guardian_levitate"));
    for(String skill:new String[]{"STAFF_SWEEP","LIGHT_RAY","DARK_ORB","HALO_BLADES","HALO_GUARD","HALO_ECLIPSE","HALO_GRID","HALO_ULTIMATE","BEACON_POLARITY"})
     for(String view:new String[]{"front","right"})SHOTS.add(new Shot(id,view,skill.equals("HALO_ECLIPSE")||skill.equals("HALO_GRID")?16:8,"guardian_"+skill));
   }
  }ready=true;
 }
 static JsonObject modelInfo(Mob mob)throws Exception{
  var result=new JsonObject();var renderer=Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(mob);Object model=null;
  if(renderer instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer<?,?> living)model=living.getModel();
  if(model==null){result.addProperty("status","NO_STANDARD_ENTITY_MODEL");return result;}
  result.addProperty("model_class",model.getClass().getName());var roots=Collections.newSetFromMap(new IdentityHashMap<net.minecraft.client.model.geom.ModelPart,Boolean>());var parts=Collections.newSetFromMap(new IdentityHashMap<net.minecraft.client.model.geom.ModelPart,Boolean>());
  var nodes=new JsonArray();
  for(Class<?> c=model.getClass();c!=null;c=c.getSuperclass())for(var field:c.getDeclaredFields())if(net.minecraft.client.model.geom.ModelPart.class.isAssignableFrom(field.getType())){field.setAccessible(true);var part=(net.minecraft.client.model.geom.ModelPart)field.get(model);if(part!=null){roots.add(part);var node=new JsonObject();node.addProperty("field",c.getSimpleName()+"."+field.getName());node.addProperty("xScale",part.xScale);node.addProperty("yScale",part.yScale);node.addProperty("zScale",part.zScale);node.addProperty("x",part.x);node.addProperty("y",part.y);node.addProperty("z",part.z);nodes.add(node);}}
  for(var part:roots)part.getAllParts().forEach(parts::add);var cubesField=net.minecraft.client.model.geom.ModelPart.class.getDeclaredField("cubes");cubesField.setAccessible(true);int cubes=0,flat=0;
  for(var part:parts)for(Object o:(List<?>)cubesField.get(part)){var cube=(net.minecraft.client.model.geom.ModelPart.Cube)o;cubes++;if(cube.maxX-cube.minX<.01||cube.maxY-cube.minY<.01||cube.maxZ-cube.minZ<.01)flat++;}
  result.addProperty("unique_model_parts",parts.size());result.addProperty("cuboids",cubes);result.addProperty("near_zero_dimension_cuboids",flat);result.add("named_part_transforms",nodes);result.addProperty("note","Actual renderer model after captured frame; not exact world-space mesh bounds or visual acceptance");return result;
 }
 static void configureVisualFixture(Mob mob,ServerPlayer camera){
  // Isolated pose fixtures only: these are not successful encounter-entry tests.
  if(mob instanceof org.slavicmyths.entity.boss.winter.karachun.Karachun k){k.session=UUID.randomUUID();k.owner=camera.getUUID();k.anchor=mob.position();}
  if(mob instanceof org.slavicmyths.entity.boss.winter.morozko.Morozko m){m.session=UUID.randomUUID();m.owner=camera.getUUID();m.anchor=mob.position();}
  if(mob instanceof org.slavicmyths.entity.boss.bogatyr.marinka.MarinkaEntity m){m.owner=camera.getUUID();m.active=true;}
  if(mob instanceof org.slavicmyths.entity.boss.nether.islands.IslandsMob m)m.bindArena(mob.blockPosition().offset(index+1,0,0));
 }
 static double clientFrame(Mob mob){try{for(String method:new String[]{"actionFrame","attackPoseTicks","attackTicks"})try{return ((Number)(method.equals("actionFrame")?mob.getClass().getMethod(method).invoke(mob):mob.getClass().getMethod(method,float.class).invoke(mob,0F))).doubleValue();}catch(NoSuchMethodException ignored){}}catch(Exception ignored){}return -1;}
 static boolean clientPoseMatches(Shot shot,Mob client)throws Exception{if(client==null)return false;int expected=Integer.parseInt(shot.mode.split("_")[1]);int action=shot.id.equals("agneya")?(clientFrame(client)>=0?1:0):InterruptionAudit.state(client);return action==expected&&clientFrame(client)>=Integer.parseInt(shot.mode.split("_")[2]);}
 static void prepare(Shot shot)throws Exception{
  var mc=Minecraft.getInstance();var s=mc.getSingleplayerServer();var w=s.overworld();if(actor!=null)actor.discard();actor=(Mob)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",shot.id)).create(w);check(actor!=null,"Unregistered mob "+shot.id);actor.setNoAi(true);actor.moveTo(100,70,100,0,0);w.addFreshEntity(actor);hpBefore=actor.getHealth();
  configureVisualFixture(actor,s.getPlayerList().getPlayers().getFirst());
  sceneActors.clear();frameIntervals.clear();lastFrame=0;
  if(shot.mode.startsWith("performance_")){
   int count=Integer.parseInt(shot.mode.substring(12));
   for(var old:w.getEntitiesOfClass(Mob.class,new net.minecraft.world.phys.AABB(36,60,36,164,160,164),m->m!=actor))old.discard();
   if(count==0)actor.discard();else sceneActors.add(actor);
   for(int n=1;n<count;n++){var other=(Mob)actor.getType().create(w);other.setNoAi(true);double radius=Math.max(4,actor.getBbWidth()*.65+2),angle=2*Math.PI*(n-1)/Math.max(1,count-1);other.moveTo(100+Math.sin(angle)*radius,70,100+Math.cos(angle)*radius,0,0);configureVisualFixture(other,s.getPlayerList().getPlayers().getFirst());if(other instanceof org.slavicmyths.entity.boss.nether.islands.IslandsMob m)m.bindArena(other.blockPosition().offset(index*16+n,0,0));w.addFreshEntity(other);sceneActors.add(other);}
  }
  if(shot.mode.equals("hurt"))actor.hurt(actor.damageSources().magic(),5);
  if(shot.mode.equals("death"))actor.setHealth(0);
  if(shot.mode.startsWith("pose_")){var bits=shot.mode.split("_");InterruptionAudit.enter(actor,target,Integer.parseInt(bits[1]),Integer.parseInt(bits[2]));}
  if(shot.mode.equals("controlled_attack_pose"))InterruptionAudit.enter(actor,target,shot.id.equals("tryaseya")?6:shot.id.equals("ledeya")?0:1,14);
  if(shot.mode.equals("walk"))actor.setDeltaMovement(.12,0,0);
  if(actor instanceof org.slavicmyths.entity.boss.end.lighthouse.LighthouseGuardian guardian&&shot.mode.startsWith("guardian_")){
   String mode=shot.mode.substring("guardian_".length());
   var type=guardian.getClass();
   if(mode.equals("levitate")){
    var fly=type.getDeclaredField("FLY");fly.setAccessible(true);
    @SuppressWarnings("unchecked") var accessor=(net.minecraft.network.syncher.EntityDataAccessor<Boolean>)fly.get(null);
    guardian.getEntityData().set(accessor,true);guardian.setNoGravity(true);guardian.moveTo(100,72,100,0,0);
   }else{
    var skill=org.slavicmyths.entity.boss.end.lighthouse.GuardianSkill.valueOf(mode);
    var publish=type.getDeclaredMethod("publish",boolean.class,skill.getClass(),int.class);publish.setAccessible(true);
    publish.invoke(guardian,skill.halo,skill,skill.windup+Math.min(14,(skill.duration-skill.windup)/2));
    if(skill==org.slavicmyths.entity.boss.end.lighthouse.GuardianSkill.HALO_BLADES){
     var positions=type.getDeclaredMethod("haloPositions",int[].class);positions.setAccessible(true);
     positions.invoke(guardian,(Object)new int[]{0,512,768,768,1,-512,896,256});
    }
    if(skill==org.slavicmyths.entity.boss.end.lighthouse.GuardianSkill.HALO_ECLIPSE||skill==org.slavicmyths.entity.boss.end.lighthouse.GuardianSkill.HALO_GRID){
     var positions=type.getDeclaredMethod("haloPositions",int[].class);positions.setAccessible(true);int[] track=new int[24];
     for(int i=0;i<6;i++){track[i*4]=i;track[i*4+1]=(int)(Math.cos(i*Math.PI/3)*2048);track[i*4+2]=skill.name().equals("HALO_GRID")?2560:512;track[i*4+3]=(int)(Math.sin(i*Math.PI/3)*2048);}
     positions.invoke(guardian,(Object)track);
    }
   }
  }
  if(actor instanceof org.slavicmyths.entity.boss.end.dragonmother.MotherDragon mother&&shot.mode.startsWith("mother_")){
    var bits=shot.mode.split("_");int phase=Integer.parseInt(bits[1]);String pose=bits[2];
    var nbt=mother.saveWithoutId(new net.minecraft.nbt.CompoundTag());
    nbt.putInt("MotherPhase",phase);nbt.putBoolean("MotherDragonForm",phase>1);nbt.putBoolean("MotherAir",phase>1&&!pose.equals("GROUND"));
    nbt.putFloat("Health",switch(phase){case 1->3600F;case 2->2600F;case 3->1700F;default->800F;});
    mother.load(nbt);mother.setNoAi(true);mother.setNoGravity(true);mother.moveTo(100,phase>1&&!pose.equals("GROUND")?84:70,100,0,0);
    if(!Set.of("FLY","GROUND").contains(pose)){
      var type=mother.getClass();var skill=org.slavicmyths.entity.boss.end.dragonmother.MotherDragonRules.Skill.valueOf(pose);
      var action=type.getDeclaredMethod("action",skill.getClass());action.setAccessible(true);action.invoke(mother,skill);
      var field=type.getDeclaredField("AGE");field.setAccessible(true);
      @SuppressWarnings("unchecked") var accessor=(net.minecraft.network.syncher.EntityDataAccessor<Integer>)field.get(null);
      mother.getEntityData().set(accessor,pose.equals("COMBO")?40:pose.equals("HAMMER")?25:20);
    }
  }
  if(actor instanceof org.slavicmyths.entity.boss.end.chernorizets.Chernorizets boss&&shot.mode.startsWith("chernorizets_")){
    var bits=shot.mode.split("_");int phase=Integer.parseInt(bits[1]);var skill=org.slavicmyths.entity.boss.end.chernorizets.ChernorizetsRules.Skill.valueOf(bits[2]);
    var tag=boss.saveWithoutId(new net.minecraft.nbt.CompoundTag());tag.putFloat("Health",phase==1?3200:phase==2?2000:900);
    boss.load(tag);boss.setNoAi(true);boss.setNoGravity(true);boss.moveTo(100,70,100,0,0);
    var action=boss.getClass().getDeclaredMethod("action",skill.getClass());action.setAccessible(true);action.invoke(boss,skill);
    var field=boss.getClass().getDeclaredField("AGE");field.setAccessible(true);
    @SuppressWarnings("unchecked") var accessor=(net.minecraft.network.syncher.EntityDataAccessor<Integer>)field.get(null);
    boss.getEntityData().set(accessor,skill.name().equals("MANIFEST")?65:skill.name().equals("IDLE")?0:24);
  }
  if(actor instanceof org.slavicmyths.entity.boss.end.academy.Bookworm worm&&shot.mode.startsWith("bookworm_")){
    var bits=shot.mode.split("_");int phase=Integer.parseInt(bits[1]);var skill=org.slavicmyths.entity.boss.end.academy.BookwormSkill.valueOf(bits[2]);
    int frame=Integer.parseInt(bits[3]);var tag=worm.saveWithoutId(new net.minecraft.nbt.CompoundTag());tag.putFloat("Health",phase==1?2600:phase==2?1400:600);
    worm.load(tag);worm.setNoAi(true);worm.setNoGravity(true);worm.bind(new BlockPos(100,70,100));
    var mark=new BlockPos(104,70,106);var entry=skill.name().equals("WALL")?new BlockPos(116,73,106):skill.name().equals("CEILING")?new BlockPos(104,84,106):mark;
    var direction=skill.name().equals("WALL")?net.minecraft.core.Direction.WEST:skill.name().equals("CEILING")?net.minecraft.core.Direction.DOWN:net.minecraft.core.Direction.UP;
    if(skill.name().equals("FUSION")&&frame>=200){entry=new BlockPos(104,84,106);direction=net.minecraft.core.Direction.DOWN;}
    var aim=worm.getClass().getDeclaredMethod("aim",BlockPos.class,BlockPos.class,net.minecraft.core.Direction.class);aim.setAccessible(true);aim.invoke(worm,mark,entry,direction);
    if(skill.name().equals("DEATH"))worm.setHealth(0);
    var publish=worm.getClass().getDeclaredMethod("publish",skill.getClass(),int.class);publish.setAccessible(true);publish.invoke(worm,skill,frame);
  }
  if(actor instanceof org.slavicmyths.entity.boss.end.academy.Mentor mentor&&shot.mode.startsWith("mentor_")){
    var bits=shot.mode.split("_");int phase=Integer.parseInt(bits[1]);String name=String.join("_",Arrays.copyOfRange(bits,2,bits.length-1));int frame=Integer.parseInt(bits[bits.length-1]);
    var tag=mentor.saveWithoutId(new net.minecraft.nbt.CompoundTag());tag.putFloat("Health",phase==1?2800:phase==2?1400:600);
    mentor.load(tag);mentor.setNoAi(true);mentor.setNoGravity(true);mentor.moveTo(100,70,100,0,0);mentor.setYBodyRot(0);mentor.setYHeadRot(0);
    if(name.equals("DEATH"))mentor.setHealth(0);
    else{
      var skill=org.slavicmyths.entity.boss.end.academy.MentorSkill.valueOf(name);
      var publish=mentor.getClass().getDeclaredMethod("publish",skill.getClass(),int.class);publish.setAccessible(true);publish.invoke(mentor,skill,frame);
    }
  }
  if(actor instanceof org.slavicmyths.entity.boss.end.academy.Magister magister&&shot.mode.startsWith("magister_")){
    var bits=shot.mode.split("_");int phase=Integer.parseInt(bits[1]);String name=bits[2];
    var tag=magister.saveWithoutId(new net.minecraft.nbt.CompoundTag());tag.putFloat("Health",phase==1?2400:phase==2?1400:600);
    magister.load(tag);magister.setNoAi(true);magister.setNoGravity(true);magister.moveTo(100,phase==3?71:70,100,0,0);magister.setYBodyRot(0);magister.setYHeadRot(0);
    if(name.equals("DEATH"))magister.setHealth(0);
    else{
      var skill=org.slavicmyths.entity.boss.end.academy.MagisterSkill.valueOf(name);
      var publish=magister.getClass().getDeclaredMethod("publish",skill.getClass(),int.class);publish.setAccessible(true);publish.invoke(magister,skill,Integer.parseInt(bits[3]));
    }
  }
  double radius=actor.getBbWidth()/2.,h=actor.getBbHeight(),x=100,z=100,y=actor.getY()+h*.5,d=radius+shot.distance,tx=x,ty=y,tz=z;
  if(shot.mode.startsWith("bookworm_")){x=108;tx=x;z=99;tz=z;y=74;ty=y;}
  if(shot.mode.equals("chernorizets_3_MANIFEST")){y+=4;ty=y;}
  switch(shot.view){case "back"->z-=d;case "left"->x-=d;case "right"->x+=d;case "top"->y=actor.getY()+h+shot.distance;case "bottom"->y=actor.getY()-10;case "threequarter"->{x+=d*.72;z+=d*.72;y+=d*.22;}case "head"->{z+=radius+3;y=70+h*.88;ty=y;}case "body"->{z+=radius+3;y=70+h*.45;ty=y;}default->z+=d;}
  var p=s.getPlayerList().getPlayers().getFirst();double dx=tx-x,dz=tz-z,dy=ty-y;p.teleportTo(w,x,y-p.getEyeHeight(),z,(float)Math.toDegrees(Math.atan2(-dx,dz)),(float)-Math.toDegrees(Math.atan2(dy,Math.hypot(dx,dz))));prepared=true;
 }
 @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(finished)return;try{
  check("true".equals(System.getenv("GITHUB_ACTIONS"))&&"github-hosted".equals(System.getenv("RUNNER_ENVIRONMENT")),"Hosted runner only; no desktop bypass");var mc=Minecraft.getInstance();if(error!=null)throw new IllegalStateException(error);
  if(mc.screen!=null&&mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")){mc.setScreen(new TitleScreen());return;}
  if(!opened&&mc.screen instanceof TitleScreen){opened=true;Files.createDirectories(out());var jar=net.neoforged.fml.ModList.get().getModFileById("slavicmyths").getFile().getFilePath();check(jar.toString().endsWith(".jar"),"Production mod must load from JAR");mc.options.pauseOnLostFocus=false;mc.options.renderDistance().set(5);mc.options.simulationDistance().set(5);mc.options.framerateLimit().set(Boolean.getBoolean("bossaudit.performance")?260:60);mc.options.enableVsync().set(false);mc.options.hideGui=true;mc.options.fov().set(70);mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
   mc.createWorldOpenFlows().createFreshLevel("BossAudit-"+System.currentTimeMillis(),new LevelSettings("Disposable hosted audit",GameType.SPECTATOR,false,net.minecraft.world.Difficulty.NORMAL,true,new GameRules(),WorldDataConfiguration.DEFAULT),new WorldOptions(5738403L,false,false),r->r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),mc.screen);return;}
  if(mc.player==null||mc.getSingleplayerServer()==null)return;
  if(!requested){requested=true;mc.getSingleplayerServer().execute(()->{try{setup(mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst());}catch(Throwable ex){error=ex.toString();ex.printStackTrace();}});return;}
  if(!ready)return;
  if(index<0){index=0;next();}if(prepared)age++;
 }catch(Throwable ex){ex.printStackTrace();finish(ex.toString());}}
 static void next(){prepared=false;age=0;if(index==SHOTS.size()){finish(null);return;}var mc=Minecraft.getInstance();mc.getEntityRenderDispatcher().setRenderHitBoxes(SHOTS.get(index).mode.equals("hitboxes"));mc.getSingleplayerServer().execute(()->{try{prepare(SHOTS.get(index));}catch(Throwable ex){error=ex.toString();ex.printStackTrace();}});}
 @SubscribeEvent public static void render(RenderFrameEvent.Post e){if(finished||!ready||!prepared||index<0)return;try{var shot=SHOTS.get(index);int wait=(shot.mode.equals("controlled_attack_pose")||shot.mode.startsWith("pose_"))?2:shot.mode.equals("death")||shot.mode.equals("hurt")?5:25;if(shot.mode.startsWith("performance_"))wait=60;if(shot.mode.contains("_DEATH_"))wait=5;if(age<wait)return;if(shot.mode.startsWith("performance_")){long now=System.nanoTime();if(lastFrame!=0)frameIntervals.add(now-lastFrame);lastFrame=now;if(frameIntervals.size()<120)return;}var mc=Minecraft.getInstance();var rendered=mc.level.getEntity(actor.getId()) instanceof Mob mob?mob:null;if(shot.mode.startsWith("mother_")){if(!(rendered instanceof org.slavicmyths.entity.boss.end.dragonmother.MotherDragon mother)){if(age<120)return;throw new IllegalStateException("Mother Dragon missing from client");}int phase=Integer.parseInt(shot.mode.split("_")[1]);if(mother.phase()!=phase){if(age<120)return;throw new IllegalStateException("Mother Dragon phase not synchronized");}}if(shot.mode.startsWith("bookworm_")){
   var bits=shot.mode.split("_");int form=Integer.parseInt(bits[1]);String skill=bits[2];int frame=Integer.parseInt(bits[3]);
   if(!(rendered instanceof org.slavicmyths.entity.boss.end.academy.Bookworm worm)||worm.form()!=form||!skill.equals("DEATH")&&(!worm.skill().name().equals(skill)||worm.skillTick()!=frame)){if(age<120)return;throw new IllegalStateException("Bookworm pose not synchronized: "+shot.mode);}
  }if(shot.mode.startsWith("mentor_")){
   var bits=shot.mode.split("_");int phase=Integer.parseInt(bits[1]);String name=String.join("_",Arrays.copyOfRange(bits,2,bits.length-1));int frame=Integer.parseInt(bits[bits.length-1]);
   if(!(rendered instanceof org.slavicmyths.entity.boss.end.academy.Mentor mentor)||mentor.form()!=phase||!name.equals("DEATH")&&(!mentor.skill().name().equals(name)||mentor.skillTick()!=frame)){if(age<120)return;throw new IllegalStateException("Mentor pose not synchronized: "+shot.mode);}
  }if(shot.mode.startsWith("magister_")){
   var bits=shot.mode.split("_");int phase=Integer.parseInt(bits[1]);
   if(!(rendered instanceof org.slavicmyths.entity.boss.end.academy.Magister magister)||magister.phase()!=phase||!bits[2].equals("DEATH")&&(!magister.skill().name().equals(bits[2])||magister.skillTick()!=Integer.parseInt(bits[3]))){if(age<120)return;throw new IllegalStateException("Magister pose not synchronized: "+shot.mode);}
  }if(shot.mode.startsWith("pose_")&&!clientPoseMatches(shot,rendered)&&age<40)return;String file=String.format("%04d-%s-%s-d%.0f-%s.png",index,shot.id,shot.view,shot.distance,shot.mode);try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(out().resolve(file));}
  var row=new JsonObject();row.addProperty("file",file);row.addProperty("id",shot.id);row.addProperty("view",shot.view);row.addProperty("camera_distance_beyond_aabb_radius",shot.distance);row.addProperty("mode",shot.mode);row.addProperty("renderer",mc.getEntityRenderDispatcher().getRenderer(actor).getClass().getName());row.addProperty("hp_before",hpBefore);row.addProperty("hp_at_capture",actor.getHealth());row.addProperty("removed_at_capture",actor.isRemoved());row.addProperty("fps_sample_not_performance_acceptance",mc.getFps());row.addProperty("note","Controlled geometry/pose capture, not live combat or owner art acceptance; death pose is forced health0; frames need human review");if(shot.mode.equals("controlled_attack_pose")||shot.mode.startsWith("pose_"))row.addProperty("server_action_at_capture",InterruptionAudit.state(actor));if(shot.mode.startsWith("pose_")){row.addProperty("client_actor_present",rendered!=null);row.addProperty("client_frame_at_capture",rendered==null?-1:clientFrame(rendered));row.addProperty("client_pose_matches_requested",clientPoseMatches(shot,rendered));if(rendered!=null&&!shot.id.equals("agneya"))row.addProperty("client_action_at_capture",InterruptionAudit.state(rendered));}if(rendered instanceof org.slavicmyths.entity.boss.end.academy.Bookworm worm){row.addProperty("bookworm_form",worm.form());row.addProperty("bookworm_skill",worm.skill().name());row.addProperty("bookworm_skill_tick",worm.skillTick());int visible=0;for(int i=0;i<14;i++)if(worm.exposed(i))visible++;row.addProperty("bookworm_visible_sections",visible);}if(rendered instanceof org.slavicmyths.entity.boss.end.academy.Mentor n){row.addProperty("mentor_form",n.form());row.addProperty("mentor_skill",n.skill().name());row.addProperty("mentor_skill_tick",n.skillTick());}if(rendered instanceof org.slavicmyths.entity.boss.end.academy.Magister m){row.addProperty("magister_phase",m.phase());row.addProperty("magister_skill",m.skill().name());row.addProperty("magister_skill_tick",m.skillTick());}row.add("model_metadata",modelInfo(rendered==null?actor:rendered));if(shot.mode.startsWith("performance_")){var intervals=new JsonArray();frameIntervals.forEach(intervals::add);row.add("render_frame_intervals_ns",intervals);row.addProperty("requested_count",Integer.parseInt(shot.mode.substring(12)));row.addProperty("alive_count",sceneActors.stream().filter(Mob::isAlive).count());row.addProperty("client_loaded_actors",sceneActors.stream().filter(m->mc.level.getEntity(m.getId())!=null).count());row.addProperty("visible_scene_note","60 client tick warmup;120 frame intervals; llvmpipe software rendering; NoAI controlled scene; not hardware FPS or full combat load; camera may cull large actors");}RESULTS.add(row);Files.writeString(out().resolve("partial.json"),new GsonBuilder().setPrettyPrinting().create().toJson(RESULTS));System.out.println("BOSS_AUDIT_FRAME "+file);index++;next();
 }catch(Throwable ex){ex.printStackTrace();finish(ex.toString());}}
}
