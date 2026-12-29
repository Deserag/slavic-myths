package org.slavicmyths.skim;

import org.slavicmyths.entity.boss.bogatyr.core.IlyaEntity;
import org.slavicmyths.entity.boss.bogatyr.finist.FinistEntity;
import org.slavicmyths.entity.boss.bogatyr.marinka.DobrynyaEntity;
import org.slavicmyths.entity.boss.bogatyr.skim.AlyoshaEntity;

import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.saveddata.SavedData;
import org.slavicmyths.bogatyr.*;
import org.slavicmyths.marinka.*;
import org.slavicmyths.finist.*;
/** Supplements existing canonical UUID maps with recalled snapshots; never loads distant chunks. */
public final class HeroCalls extends SavedData {
 public final Map<UUID,UUID> alyosha=new HashMap<>(),finist=new HashMap<>();
 public final Map<String,CompoundTag> resting=new HashMap<>();
 public final Map<UUID,CompoundTag> dormant=new HashMap<>(),finistDormant=new HashMap<>();
 public final Set<UUID> retired=new HashSet<>();
 private final Map<UUID,Long> departures=new HashMap<>();
 private final Map<String,CompoundTag> lifecycles=new HashMap<>();
 private static final long HELP_TICKS=HeroLease.HELP_TICKS, COOLDOWN_TICKS=HeroLease.COOLDOWN_TICKS;
 private static String key(UUID owner,String id){return owner+"/"+id;}
 private static long clock(ServerLevel w){return w.getServer().overworld().getGameTime();}
 private static UUID heroOwner(LivingEntity h){return h instanceof IlyaEntity a?a.owner:h instanceof DobrynyaEntity a?a.owner:h instanceof AlyoshaEntity a?a.owner:h instanceof FinistEntity a?a.owner:null;}
 private static String heroId(LivingEntity h){return h instanceof IlyaEntity?"ilya_muromets":h instanceof DobrynyaEntity?"dobrynya_nikitich":h instanceof AlyoshaEntity?"alyosha_popovich":h instanceof FinistEntity?"finist":null;}
 private CompoundTag lifecycle(UUID owner,String id){return lifecycles.computeIfAbsent(key(owner,id),k->new CompoundTag());}
 public static boolean hasSummonedProof(ServerPlayer p,String id){var n=get(p.serverLevel()).lifecycles.get(key(p.getUUID(),id));return n!=null&&n.hasUUID("Entity")&&n.getString("Hero").equals(id);}
 public static boolean available(ServerPlayer p,String id){var n=get(p.serverLevel()).lifecycle(p.getUUID(),id);long remaining=n.getLong("ReadyAt")-clock(p.serverLevel());if(remaining<=0)return true;p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.slavicmyths.hero.cooldown",(remaining+19)/20));return false;}
 public static void summoned(ServerPlayer p,String id,LivingEntity h){var d=get(p.serverLevel());var n=d.lifecycle(p.getUUID(),id);n.putUUID("Owner",p.getUUID());n.putUUID("Entity",h.getUUID());n.putString("Hero",id);HeroLease.start(n,clock(p.serverLevel()));h.getPersistentData().remove("HeroRecoveryMarked");p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.slavicmyths.hero.available",600));d.setDirty();}
 public static void rebound(ServerLevel w,UUID owner,String id,LivingEntity h){var d=get(w);var n=d.lifecycle(owner,id);if(n.getBoolean("Active")){n.putUUID("Entity",h.getUUID());d.setDirty();}}
 public static boolean beginRecovery(LivingEntity h){if(!(h.level() instanceof ServerLevel w))return false;UUID owner=heroOwner(h);String id=heroId(h);if(owner==null||id==null||h.getPersistentData().getBoolean("HeroRecalling"))return false;var d=get(w);if(!h.getUUID().equals(map(w,id).get(owner)))return false;var n=d.lifecycle(owner,id);if(n.getLong("ReadyAt")>clock(w))return false;if(h.getPersistentData().getBoolean("HeroRecoveryMarked"))return true;if(!n.getBoolean("Active")){n.putUUID("Owner",owner);n.putUUID("Entity",h.getUUID());n.putString("Hero",id);HeroLease.start(n,clock(w));}HeroLease.advance(n,clock(w),mandatory(w,owner,id,h.getUUID()));if(!HeroLease.recovery(n,clock(w)))return false;h.getPersistentData().putBoolean("HeroRecoveryMarked",true);var p=w.getServer().getPlayerList().getPlayer(owner);if(p!=null)p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.slavicmyths.hero.recovering",n.getInt("Recoveries")));d.setDirty();return true;}
 public static void recovered(LivingEntity h){h.getPersistentData().remove("HeroRecoveryMarked");}
 private static void end(LivingEntity h,boolean remove){if(!(h.level() instanceof ServerLevel w))return;UUID owner=heroOwner(h);String id=heroId(h);if(owner==null||id==null)return;var d=get(w);var map=map(w,id);if(!h.getUUID().equals(map.get(owner)))return;var n=d.lifecycle(owner,id);n.putUUID("Owner",owner);n.putString("Hero",id);HeroLease.end(n,clock(w));map.remove(owner,h.getUUID());d.resting.remove(key(owner,id));if(id.equals("alyosha_popovich"))d.dormant.remove(owner);if(id.equals("finist"))d.finistDormant.remove(owner);d.retired.add(h.getUUID());d.departures.remove(h.getUUID());d.setDirty();dirty(w);var p=w.getServer().getPlayerList().getPlayer(owner);if(p!=null)p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.slavicmyths.hero.returning",1800));if(remove){h.getPersistentData().putBoolean("HeroRecalling",true);if(h instanceof Mob m){m.setTarget(null);m.getNavigation().stop();}h.discard();}}
 public static void retire(LivingEntity h){
  if(h.level() instanceof ServerLevel w){UUID owner=heroOwner(h);String id=heroId(h);
   if(owner!=null&&id!=null&&mandatory(w,owner,id,h.getUUID())){
    var d=get(w);d.lifecycle(owner,id).putBoolean("Exhausted",true);d.setDirty();
    h.getPersistentData().putBoolean("HeroSpent",true);if(h instanceof Mob m){m.setTarget(null);m.getNavigation().stop();}return;
   }
  }end(h,true);
 }
 public static void defeated(LivingEntity h){end(h,false);}
 public static void recalled(LivingEntity h){if(!(h.level() instanceof ServerLevel w))return;UUID owner=heroOwner(h);String id=heroId(h);if(owner==null||id==null)return;var d=get(w);var n=d.lifecycle(owner,id);HeroLease.end(n,clock(w));var p=w.getServer().getPlayerList().getPlayer(owner);if(p!=null)p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.slavicmyths.hero.returning",1800));d.setDirty();}
 /** Only canonical, addressed hero records are visited; no world or player tick scan. */
 public CompoundTag ownerView(UUID owner,long now){
  var view=new CompoundTag();for(var id:List.of("ilya_muromets","dobrynya_nikitich","alyosha_popovich","finist")){
   var n=lifecycles.get(key(owner,id));if(n==null)continue;var row=new CompoundTag();
   row.putInt("Seconds",(int)Math.max(0,(n.getLong("ExpiresAt")-now+19)/20));row.putInt("Cooldown",(int)Math.max(0,(n.getLong("ReadyAt")-now+19)/20));
   row.putInt("Recoveries",n.getInt("Recoveries"));row.putBoolean("Active",n.getBoolean("Active"));row.putBoolean("Returning",n.getBoolean("Exhausted"));view.put(id,row);
  }return view;
 }
 public void tickLifecycles(net.minecraft.server.MinecraftServer server){
  var w=server.overworld();long now=clock(w);
  if(now%20==0)for(var id:List.of("ilya_muromets","dobrynya_nikitich","alyosha_popovich","finist"))
   for(var entry:map(w,id).entrySet())if(!lifecycles.containsKey(key(entry.getKey(),id))){
    var n=lifecycle(entry.getKey(),id);n.putUUID("Owner",entry.getKey());n.putUUID("Entity",entry.getValue());n.putString("Hero",id);HeroLease.start(n,now);setDirty();
   }
  for(var n:new ArrayList<>(lifecycles.values())){
   if(!n.getBoolean("Active")||!n.hasUUID("Owner")||!n.hasUUID("Entity"))continue;
   UUID owner=n.getUUID("Owner"),entityId=n.getUUID("Entity");String id=n.getString("Hero");
   if(!entityId.equals(map(w,id).get(owner))){HeroLease.end(n,now);setDirty();continue;}
   boolean pause=mandatory(w,owner,id,entityId);HeroLease.advance(n,now,pause);setDirty();
   if(pause||!HeroLease.expired(n,now))continue;
   LivingEntity found=null;for(var level:server.getAllLevels())if(level.getEntity(entityId) instanceof LivingEntity h){found=h;break;}
   if(found!=null)end(found,true);else{
    map(w,id).remove(owner,entityId);HeroLease.end(n,now);
    if(id.equals("alyosha_popovich"))dormant.remove(owner);if(id.equals("finist"))finistDormant.remove(owner);
    resting.remove(key(owner,id));retired.add(entityId);dirty(w);
   }
  }
  if(now%20==0){var owners=new HashSet<UUID>();for(var n:lifecycles.values())if(n.hasUUID("Owner"))owners.add(n.getUUID("Owner"));
   for(var owner:owners){var p=server.getPlayerList().getPlayer(owner);if(p!=null){retireExtra(p);HeroLifecycleNetwork.send(p,ownerView(owner,now));}}
  }
 }
 private static boolean mandatory(ServerLevel w,UUID owner,String id,UUID entity){
  var k=org.slavicmyths.kalin.KalinEncounter.get(w).owner(owner);
  if(k!=null&&(entity.equals(k.heroA)||entity.equals(k.heroB)))return true;
  if(id.equals("finist")){var e=KartausEncounter.get(w).owner(owner);return e!=null&&entity.equals(e.hero);}
  if(id.equals("alyosha_popovich")){var e=SkimValley.get(w).lock(owner);return e!=null&&entity.equals(e.hero);}
  if(id.equals("dobrynya_nikitich")){var e=WitchYard.get(w).lock(owner);return e!=null&&entity.equals(e.hero);}
  if(id.equals("ilya_muromets"))for(var level:w.getServer().getAllLevels())
   if(level.getEntity(entity) instanceof IlyaEntity h&&h.boss()!=null&&!h.boss().debug)return true;
  return false;
 }


 public static HeroCalls get(ServerLevel w){return w.getServer().overworld().getDataStorage().computeIfAbsent(new Factory<>(HeroCalls::new,HeroCalls::load),"slavicmyths_hero_calls_173");}
 public static HeroCalls load(CompoundTag n,HolderLookup.Provider p){var d=new HeroCalls();for(var t:n.getList("Alyosha",Tag.TAG_COMPOUND)){var a=(CompoundTag)t;d.alyosha.put(a.getUUID("Owner"),a.getUUID("Entity"));}for(var t:n.getList("Finist",Tag.TAG_COMPOUND)){var a=(CompoundTag)t;d.finist.put(a.getUUID("Owner"),a.getUUID("Entity"));}var s=n.getCompound("Resting");for(var k:s.getAllKeys())d.resting.put(k,s.getCompound(k));s=n.getCompound("Dormant");for(var k:s.getAllKeys())d.dormant.put(UUID.fromString(k),s.getCompound(k));s=n.getCompound("FinistDormant");for(var k:s.getAllKeys())d.finistDormant.put(UUID.fromString(k),s.getCompound(k));for(var t:n.getList("Retired",Tag.TAG_STRING))d.retired.add(UUID.fromString(t.getAsString()));s=n.getCompound("HeroLifecycles");for(var k:s.getAllKeys())d.lifecycles.put(k,s.getCompound(k));return d;}
 @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider p){var a=new ListTag();alyosha.forEach((k,v)->{var t=new CompoundTag();t.putUUID("Owner",k);t.putUUID("Entity",v);a.add(t);});n.put("Alyosha",a);var fs=new ListTag();finist.forEach((k,v)->{var t=new CompoundTag();t.putUUID("Owner",k);t.putUUID("Entity",v);fs.add(t);});n.put("Finist",fs);var s=new CompoundTag();resting.forEach(s::put);n.put("Resting",s);s=new CompoundTag();for(var e:dormant.entrySet())s.put(e.getKey().toString(),e.getValue());n.put("Dormant",s);var fd=new CompoundTag();for(var e:finistDormant.entrySet())fd.put(e.getKey().toString(),e.getValue());n.put("FinistDormant",fd);var retiredTags=new ListTag();retired.forEach(id->retiredTags.add(StringTag.valueOf(id.toString())));n.put("Retired",retiredTags);var live=new CompoundTag();lifecycles.forEach(live::put);n.put("HeroLifecycles",live);return n;}
 public static Map<UUID,UUID> map(ServerLevel w,String id){return switch(id){case "ilya_muromets"->BogatyrLedger.get(w).heroes;case "dobrynya_nikitich"->WitchYard.get(w.getServer().overworld()).heroes;case "finist"->get(w).finist;default->get(w).alyosha;};}
 public static boolean battleLocked(ServerPlayer p){var v=SkimValley.get(p.serverLevel());var near=v.near(p.position());var y=WitchYard.get(p.serverLevel().getServer().overworld());var yard=y.near(p.position());return org.slavicmyths.kalin.KalinEncounter.get(p.serverLevel()).owner(p.getUUID())!=null||org.slavicmyths.kalin.KalinEncounter.get(p.serverLevel()).nearBattle(p.serverLevel(),p.position())||KartausEncounter.get(p.serverLevel()).owner(p.getUUID())!=null||KartausEncounter.get(p.serverLevel()).near(p.serverLevel(),p.position())||v.lock(p.getUUID())!=null||(near!=null&&(near.status==SkimValley.Status.STARTING||near.status==SkimValley.Status.ACTIVE))||y.lock(p.getUUID())!=null||(yard!=null&&yard.status==WitchYard.Status.COMBAT)||BogatyrLedger.active(p);}
 public static int serverCount(ServerLevel w){int n=0;for(String id:org.slavicmyths.bogatyr.HeroIntroductions.IDS)n+=map(w,id).size();return n;}
 public static List<String> party(ServerPlayer p){
  return HeroIntroductions.IDS.stream().filter(id->map(p.serverLevel(),id).containsKey(p.getUUID())).toList();
 }
 public static int count(ServerPlayer p){return party(p).size();}
 private void retireExtra(ServerPlayer p){
  var ids=party(p);
  if(ids.size()<=2||org.slavicmyths.poloz.PolozEvent.get(p.serverLevel()).running())return;
  String extra=null;
  long newest=Long.MIN_VALUE;
  for(String id:ids){
   var uuid=map(p.serverLevel(),id).get(p.getUUID());
   if(departures.containsKey(uuid))return;
   var n=lifecycles.get(key(p.getUUID(),id));
   if(n==null||!n.getBoolean("Active"))return;
   long time=n.getLong("SummonedAt");
   if(time>=newest){extra=id;newest=time;}
  }
  if(extra!=null&&!battleLocked(p)&&loaded(p,extra) instanceof LivingEntity entity&&entity.level()==p.level())toggle(p,extra);
 }
 public static Entity loaded(ServerPlayer p,String id){var uuid=map(p.serverLevel(),id).get(p.getUUID());if(uuid==null)return null;for(var w:p.serverLevel().getServer().getAllLevels()){var e=w.getEntity(uuid);if(e!=null)return e;}return null;}
 public static void dirty(ServerLevel w){get(w).setDirty();BogatyrLedger.get(w).setDirty();WitchYard.get(w.getServer().overworld()).setDirty();}
 public static void message(ServerPlayer p,String k){long now=p.level().getGameTime();var n=p.getPersistentData();if(now<n.getLong("HeroCallMessageUntil"))return;n.putLong("HeroCallMessageUntil",now+60);p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.slavicmyths."+k));}
 public static void messageOwner(AlyoshaEntity a,String k){if(a.level() instanceof ServerLevel w&&a.owner!=null){var p=w.getServer().getPlayerList().getPlayer(a.owner);if(p!=null)message(p,k);}}
 public static boolean safeSpot(ServerLevel w,net.minecraft.world.phys.Vec3 at,double width,double height){if(at==null)return false;var box=new net.minecraft.world.phys.AABB(at.x-width/2,at.y,at.z-width/2,at.x+width/2,at.y+height,at.z+width/2);for(var q:net.minecraft.core.BlockPos.betweenClosed(net.minecraft.core.BlockPos.containing(box.minX,box.minY,box.minZ),net.minecraft.core.BlockPos.containing(box.maxX-.001,box.maxY-.001,box.maxZ-.001))){if(!w.hasChunkAt(q)||!w.getWorldBorder().isWithinBounds(q)||!w.getFluidState(q).isEmpty()||w.getBlockState(q).is(net.minecraft.world.level.block.Blocks.FIRE)||w.getBlockState(q).is(net.minecraft.world.level.block.Blocks.SOUL_FIRE)||w.getBlockState(q).is(net.minecraft.world.level.block.Blocks.WITHER_ROSE)||w.getBlockState(q).is(net.minecraft.world.level.block.Blocks.SWEET_BERRY_BUSH))return false;if(q.getY()==net.minecraft.core.BlockPos.containing(at).getY()&&!org.slavicmyths.sivka.SivkaWhistle.safeFloor(w,q.below()))return false;}return w.noCollision(box);}
 public static void sleep(AlyoshaEntity a){if(a.owner==null||!(a.level() instanceof ServerLevel w))return;var n=new CompoundTag();a.saveWithoutId(n);get(w).dormant.put(a.owner,n);get(w).setDirty();a.discard();}
 public static void sleepFinist(FinistEntity f){if(f.owner==null||!(f.level() instanceof ServerLevel w))return;var n=new CompoundTag();f.saveWithoutId(n);get(w).finistDormant.put(f.owner,n);get(w).setDirty();f.discard();}
 public void recover(ServerLevel w){if(w.getGameTime()%20==0)for(var entry:new ArrayList<>(finistDormant.entrySet())){var p=w.getServer().getPlayerList().getPlayer(entry.getKey());if(p==null||!lifecycles.getOrDefault(key(p.getUUID(),"finist"),new CompoundTag()).getBoolean("Active"))continue;var n=entry.getValue();n.putFloat("Health",Math.min(119,n.getFloat("Health")+8));setDirty();if(org.slavicmyths.kalin.KalinEncounter.get(w).owner(p.getUUID())!=null||KartausEncounter.get(w).owner(p.getUUID())!=null||n.getFloat("Health")<119)continue;var at=BogatyrLedger.safe(p.serverLevel(),p.position(),.76,3,3);if(!safeSpot(p.serverLevel(),at,.76,2.25))continue;var f=FinistContent.FINIST.get().create(p.serverLevel());f.load(n);f.encounter=null;f.moveTo(at.x,at.y,at.z,p.getYRot()+180,0);if(p.serverLevel().addFreshEntity(f)){finist.put(p.getUUID(),f.getUUID());rebound(w,p.getUUID(),"finist",f);finistDormant.remove(p.getUUID());setDirty();}}if(w.getGameTime()%40!=0)return;for(var entry:new ArrayList<>(dormant.entrySet())){var p=w.getServer().getPlayerList().getPlayer(entry.getKey());if(p==null||!lifecycles.getOrDefault(key(p.getUUID(),"alyosha_popovich"),new CompoundTag()).getBoolean("Active"))continue;var n=entry.getValue();n.putFloat("Health",Math.min(122.5F,n.getFloat("Health")+4));setDirty();if(org.slavicmyths.kalin.KalinEncounter.get(w).owner(p.getUUID())!=null||SkimValley.get(w).lock(p.getUUID())!=null)continue;var at=BogatyrLedger.safe(p.serverLevel(),p.position(),.72,3,3);if(at==null||n.getFloat("Health")<122.5F)continue;var h=SkimContent.ALYOSHA.get().create(p.serverLevel());h.load(n);h.arena=null;h.moveTo(at.x,at.y,at.z,p.getYRot()+180,0);if(p.serverLevel().addFreshEntity(h)){alyosha.put(p.getUUID(),h.getUUID());rebound(w,p.getUUID(),"alyosha_popovich",h);dormant.remove(p.getUUID());setDirty();}}}
 public void reconcile(Entity e){if(!e.getPersistentData().getBoolean("HeroRecalling")||!(e.level() instanceof ServerLevel w))return;UUID owner=e instanceof IlyaEntity a?a.owner:e instanceof DobrynyaEntity a?a.owner:e instanceof AlyoshaEntity a?a.owner:e instanceof FinistEntity a?a.owner:null;if(owner==null)return;String id=e instanceof IlyaEntity?"ilya_muromets":e instanceof DobrynyaEntity?"dobrynya_nikitich":e instanceof FinistEntity?"finist":"alyosha_popovich";if(resting.containsKey(owner+"/"+id))departures.put(e.getUUID(),w.getGameTime()+1);}
 public static boolean toggle(ServerPlayer p,String id){
  if(!p.isAlive()||p.isSpectator())return false;
  var w=p.serverLevel();var d=get(w);var maps=map(w,id);String key=p.getUUID()+"/"+id;
  if(maps.containsKey(p.getUUID())){
   if(battleLocked(p)){message(p,"summon.battle_locked");return false;}
   var e=loaded(p,id);if(!(e instanceof LivingEntity h)||e.level()!=w||d.departures.containsKey(e.getUUID())){message(p,"summon.already_present");return false;}
   var n=new CompoundTag();h.saveWithoutId(n);d.resting.put(key,n);recalled(h);d.departures.put(e.getUUID(),w.getGameTime()+18);h.getPersistentData().putBoolean("HeroRecalling",true);if(h instanceof Mob m){m.getNavigation().stop();m.setTarget(null);}if(h instanceof AlyoshaEntity a)a.begin(SkimAction.RECALL);if(h instanceof FinistEntity a)a.begin(FalconAction.RECALL);d.setDirty();return true;
  }
  if(!StoryPolicy.canSummon(p,id)||!available(p,id))return false;
  float width=id.equals("finist")?.76F:id.equals("ilya_muromets")?.93F:id.equals("dobrynya_nikitich")?.8F:.72F;float height=id.equals("finist")?2.2F:id.equals("ilya_muromets")?2.45F:id.equals("dobrynya_nikitich")?2.2F:2.15F;
  var at=BogatyrLedger.safe(w,p.position(),width,height,3);if(!safeSpot(w,at,width,height)){message(p,"summon.unsafe");return false;}
  LivingEntity h=switch(id){case "ilya_muromets"->BogatyrContent.ILYA.get().create(w);case "dobrynya_nikitich"->MarinkaContent.DOBRYNYA.get().create(w);case "finist"->FinistContent.FINIST.get().create(w);default->SkimContent.ALYOSHA.get().create(w);};if(h==null)return false;
  h.setUUID(UUID.randomUUID());h.getPersistentData().remove("HeroRecalling");
  if(h instanceof FinistEntity a){a.owner=p.getUUID();a.begin(FalconAction.IDLE);}if(h instanceof IlyaEntity a)a.owner=p.getUUID();if(h instanceof DobrynyaEntity a)a.owner=p.getUUID();if(h instanceof AlyoshaEntity a){a.owner=p.getUUID();a.begin(SkimAction.IDLE);}
  h.moveTo(at.x,at.y,at.z,p.getYRot()+180,0);if(!w.addFreshEntity(h))return false;maps.put(p.getUUID(),h.getUUID());d.resting.remove(key);summoned(p,id,h);dirty(w);return true;
 }
 public void departures(net.minecraft.server.MinecraftServer server){long now=server.overworld().getGameTime();for(var entry:new ArrayList<>(departures.entrySet())){if(now<entry.getValue())continue;Entity entity=null;for(var w:server.getAllLevels()){var found=w.getEntity(entry.getKey());if(found!=null){entity=found;break;}}if(entity!=null){UUID owner=entity instanceof IlyaEntity a?a.owner:entity instanceof DobrynyaEntity a?a.owner:entity instanceof AlyoshaEntity a?a.owner:entity instanceof FinistEntity a?a.owner:null;String id=entity instanceof IlyaEntity?"ilya_muromets":entity instanceof DobrynyaEntity?"dobrynya_nikitich":entity instanceof FinistEntity?"finist":"alyosha_popovich";if(owner!=null)map(server.overworld(),id).remove(owner,entry.getKey());entity.discard();}else{for(var snap:resting.entrySet())if(snap.getValue().hasUUID("UUID")&&entry.getKey().equals(snap.getValue().getUUID("UUID"))){var pieces=snap.getKey().split("/");map(server.overworld(),pieces[1]).remove(UUID.fromString(pieces[0]),entry.getKey());retired.add(entry.getKey());break;}}departures.remove(entry.getKey());dirty(server.overworld());}}
}
