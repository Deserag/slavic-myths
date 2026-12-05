package org.slavicmyths.dungeon;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.flat.*;
import net.minecraft.world.level.levelgen.structure.*;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.rpg.*;
import org.slavicmyths.verify.Accessories278GameTests;
@GameTestHolder("slavicmyths_accessories278") @PrefixGameTestTemplate(false)
public final class TrialCasketAuditGameTests {
 private static void near(GameTestHelper h,double a,double b,double tolerance,String s){h.assertTrue(Math.abs(a-b)<tolerance,s+" actual="+a+" expected="+b);}
 @GameTest(template="empty",timeoutTicks=1200) public static void naturalDesertCasketLifecycle(GameTestHelper h)throws Exception{natural(h,false);}
 @GameTest(template="empty",timeoutTicks=1200) public static void naturalBadlandsCasketLifecycle(GameTestHelper h)throws Exception{natural(h,true);}
 private static void natural(GameTestHelper h,boolean badlands)throws Exception{
  h.assertTrue(TrialRegionalLoot.ENABLED,"explicit QA casket JVM property must be enabled");var w=h.getLevel();var manifest=java.nio.file.Path.of("trial-claims-"+(badlands?"badlands":"desert")+".nbt");if(java.nio.file.Files.exists(manifest)){var previous=NbtIo.readCompressed(manifest,NbtAccounter.unlimitedHeap());var data=DungeonRecords.get(w).save(new CompoundTag(),w.registryAccess());var claimed=new HashSet<Long>();for(long pos:data.getLongArray("ClaimedTrialCaskets"))claimed.add(pos);for(long pos:previous.getLongArray("Opened"))h.assertTrue(claimed.contains(pos),"previous Java process claims retained on real server restart");System.out.println("TRIAL_PROCESS_RESTART region="+(badlands?"badlands":"desert")+" priorClaims="+previous.getLongArray("Opened").length);}var p=Accessories278GameTests.player(h);
  var biome=w.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(badlands?Biomes.BADLANDS:Biomes.DESERT);
  var settings=new FlatLevelGeneratorSettings(Optional.empty(),biome,List.of());settings.getLayersInfo().add(new FlatLayerInfo(220,Blocks.STONE));settings.updateLayers();var generator=new FlatLevelSource(settings);
  var structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ResourceLocation.fromNamespaceAndPath("slavicmyths",badlands?"badlands_trial_dungeon":"desert_trial_dungeon"));
  StructureStart start=StructureStart.INVALID_START;var chunk=new ChunkPos(h.absolutePos(BlockPos.ZERO).offset(badlands?2200:1200,0,1200));
  for(int attempt=0;attempt<128&&!start.isValid();attempt++){chunk=new ChunkPos(chunk.x+32,chunk.z);start=structure.generate(w.registryAccess(),generator,generator.getBiomeSource(),w.getChunkSource().randomState(),w.getStructureManager(),582100+attempt,chunk,0,w,b->true); }
  h.assertTrue(start.isValid(),"native natural generation point accepts matching biome and terrain");
  var piece=(DungeonPiece)start.getPieces().getFirst();var n=new CompoundTag();piece.addAdditionalSaveData(null,n);var origin=BlockPos.of(n.getLong("Origin"));var plan=DungeonPlan.create(n.getLong("Seed"),n.getInt("Floors"),n.getInt("PlanVersion"),badlands);var bounds=start.getBoundingBox();
  // Native structure postProcess in actual server chunks, with the natural registration callback.
  for(int x=bounds.minX()>>4;x<=bounds.maxX()>>4;x++)for(int z=bounds.minZ()>>4;z<=bounds.maxZ()>>4;z++)w.getChunk(x,z);
  start.placeInChunk(w,w.structureManager(),generator,net.minecraft.util.RandomSource.create(5821),bounds,chunk);
  var records=DungeonRecords.get(w);h.assertTrue(!records.describe(origin.offset(plan.floors.getFirst().rooms().getFirst().x0()+1,1,plan.floors.getFirst().rooms().getFirst().z0()+1)).isEmpty(),"native postProcess registers actual generated site");
  p.moveTo(origin.getX(),origin.getY()+plan.top()+3,origin.getZ());for(int tick=0;tick<21;tick++){p.tick();p.doTick();}
  var saved=records.save(new CompoundTag(),w.registryAccess());var c=saved.getCompound("TrialCaskets");var positions=new ArrayList<BlockPos>();int[] floors=new int[plan.floors.size()];boolean legendary=false;
  for(String key:c.getAllKeys()){var at=BlockPos.of(Long.parseLong(key));if(at.getX()<bounds.minX()||at.getX()>bounds.maxX()||at.getZ()<bounds.minZ()||at.getZ()>bounds.maxZ())continue;int tier=c.getInt(key);h.assertTrue(w.getBlockState(at).is(TrialCaskets.block(TrialRewardRules.Key.values()[tier])),"generated casket exists in actual world");positions.add(at);for(var f:plan.floors)if(f.rooms().stream().anyMatch(b->b.contains(at.getX()-origin.getX(),at.getY()-origin.getY(),at.getZ()-origin.getZ())))floors[f.index()]++;legendary|=tier==2;}
  for(int f=0;f<floors.length;f++)h.assertTrue(floors[f]>=2&&floors[f]<=3,"two or three natural caskets on floor "+f+" actual="+floors[f]);h.assertTrue(legendary,"final floor includes legendary casket");
  for(var at:positions){var tier=TrialRewardRules.Key.values()[c.getInt(Long.toString(at.asLong()))];p.moveTo(Vec3Helper.at(at));var wrong=TrialRewardRules.Key.values()[(tier.ordinal()+1)%3];p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(TrialKeys.item(wrong),2));click(p,at);h.assertTrue(!w.isEmptyBlock(at)&&p.getMainHandItem().getCount()==2,"wrong key neither opens nor consumes");p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(TrialKeys.item(tier),2));h.assertTrue(click(p,at)>0,"actual opening creates physical reward items");h.assertTrue(w.isEmptyBlock(at)&&p.getMainHandItem().getCount()==1,"exact key opens and disappears, consuming one");h.assertTrue(records.casketRegion(at,tier)==null,"claim immediately unavailable");click(p,at);h.assertTrue(p.getMainHandItem().getCount()==1,"second interaction consumes nothing");}
  var spawned=new ArrayList<net.minecraft.world.entity.Mob>();var keyDrops=new ArrayList<ItemStack>();java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> listener=event->{if(event.getLevel()==w){if(event.getEntity() instanceof net.minecraft.world.entity.Mob mob&&DungeonGuardians.guardian(mob))spawned.add(mob);if(event.getEntity() instanceof ItemEntity item&&Arrays.stream(TrialRewardRules.Key.values()).anyMatch(k->item.getItem().is(TrialKeys.item(k))))keyDrops.add(item.getItem().copy());}};
  net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(listener);
  try{
   int count=records.spawnManualGuardians(w,origin);h.assertTrue(count>0&&!spawned.isEmpty(),"native generated rooms spawn registered guardians");var seen=EnumSet.noneOf(TrialRewardRules.Enemy.class);
   for(var mob:spawned){var enemy=records.keyEnemy(mob);h.assertTrue(enemy!=null,"native guardian registered for key attribution");if(!seen.add(enemy))continue;keyDrops.clear();p.moveTo(mob.position().add(0,0,2));p.getRandom().setSeed(5821);mob.setHealth(0);mob.die(p.damageSources().playerAttack(p));h.assertTrue(mob.getPersistentData().getBoolean("SlavicTrialKeyRollPaid"),"native death executes one key roll for "+enemy);if(enemy==TrialRewardRules.Enemy.FINAL)for(var tier:TrialRewardRules.Key.values())h.assertTrue(keyDrops.stream().anyMatch(stack->stack.is(TrialKeys.item(tier))),"final native guardian guarantees key tier "+tier);}
   h.assertTrue(seen.contains(TrialRewardRules.Enemy.FINAL)&&seen.contains(TrialRewardRules.Enemy.FLOOR),"floor and final native deaths tested");
   var normal=EntityType.PILLAGER.create(w);var room=plan.floors.getFirst().rooms().getFirst();normal.moveTo(origin.getX()+room.x0()+3,origin.getY()+room.y0()+1,origin.getZ()+room.z0()+3);w.addFreshEntity(normal);h.assertTrue(records.keyEnemy(normal)==TrialRewardRules.Enemy.NORMAL,"ordinary hostile naturally inside site classified");long seed=0;while(!TrialRewardRules.keys(TrialRewardRules.Enemy.NORMAL,0,0,new Random(net.minecraft.util.RandomSource.create(seed).nextLong())).contains(TrialRewardRules.Key.NORMAL))seed++;p.getRandom().setSeed(seed);keyDrops.clear();normal.setHealth(0);normal.die(p.damageSources().playerAttack(p));h.assertTrue(keyDrops.stream().anyMatch(stack->stack.is(TrialKeys.item(TrialRewardRules.Key.NORMAL))),"actual ordinary hostile death drops seeded key");normal.discard();
  }finally{net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(listener);for(var mob:spawned)mob.discard();}
  w.getDataStorage().save();var field=net.minecraft.world.level.storage.DimensionDataStorage.class.getDeclaredField("dataFolder");field.setAccessible(true);var storage=new net.minecraft.world.level.storage.DimensionDataStorage((java.io.File)field.get(w.getDataStorage()),net.minecraft.util.datafix.DataFixers.getDataFixer(),w.registryAccess());var load=DungeonRecords.class.getDeclaredMethod("load",CompoundTag.class);load.setAccessible(true);var loaded=storage.computeIfAbsent(new net.minecraft.world.level.saveddata.SavedData.Factory<>(DungeonRecords::new,(tag,regs)->{try{return (DungeonRecords)load.invoke(null,tag);}catch(Exception e){throw new RuntimeException(e);}}),"slavicmyths_trial_dungeons");
  for(var at:positions)for(var tier:TrialRewardRules.Key.values())h.assertTrue(loaded.casketRegion(at,tier)==null&&!loaded.consumeCasket(w,at,tier),"fresh disk storage reload cannot award claimed casket");
  var current=DungeonRecords.get(w);w.getDataStorage().set("slavicmyths_trial_dungeons",loaded);p.moveTo(origin.getX(),origin.getY()+plan.top()+3,origin.getZ());for(int tick=0;tick<21;tick++){p.tick();p.doTick();}for(var at:positions)h.assertTrue(w.isEmptyBlock(at),"visit after disk reload cannot regenerate claimed casket");w.getDataStorage().set("slavicmyths_trial_dungeons",current);
  var manifestData=new CompoundTag();manifestData.putLongArray("Opened",positions.stream().mapToLong(BlockPos::asLong).toArray());NbtIo.writeCompressed(manifestData,manifest);
  System.out.println("TRIAL_NATURAL_LIFECYCLE region="+(badlands?"badlands":"desert")+" floors="+Arrays.toString(floors)+" opened="+positions.size());p.discard();h.succeed();
 }
 private static final class Vec3Helper {static net.minecraft.world.phys.Vec3 at(BlockPos p){return net.minecraft.world.phys.Vec3.atBottomCenterOf(p).add(0,0,2);}}
 private static int click(ServerPlayer p,BlockPos at){int[] drops={0};java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> listener=event->{if(event.getLevel()==p.level()&&event.getEntity() instanceof ItemEntity item&&item.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(at))<9)drops[0]++;};net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(listener);try{p.gameMode.useItemOn(p,p.level(),p.getMainHandItem(),net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at),Direction.UP,at,false));}finally{net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(listener);}return drops[0];}

 @GameTest(template="empty",timeoutTicks=1200) public static void casketNativePoolStatistics(GameTestHelper h){
  for(String region:List.of("desert","badlands"))for(var tier:TrialRewardRules.Key.values()){
   var random=new Random(5821+tier.ordinal());int runs=10000,weapons=0,armor=0,runes=0,accessories=0,extras=0,enchanted=0,socketed=0,installed=0;
   for(int n=0;n<runs;n++){var rewards=TrialRewardRules.casket(tier,TrialRegionalLoot.registered(region),0,random);accessories+=rewards.size();h.assertTrue(new HashSet<>(rewards.stream().map(TrialRewardRules.Reward::id).toList()).size()==rewards.size()&&rewards.stream().filter(r->r.rank()==TrialRewardRules.Rank.LEGENDARY).count()<=1,"unique accessories, one legendary maximum");runes+=TrialRunes.rewards(tier,0,random).size();extras+=TrialCaskets.extras(region,tier,0,random).size();for(var stack:TrialGearLoot.rewards(h.getLevel(),region,tier,random)){if(Runes.armor(stack))armor++;else weapons++;if(stack.isEnchanted())enchanted++;if(Runes.slots(stack)>0)socketed++;if(Runes.occupied(stack)>0)installed++;h.assertTrue(Runes.slots(stack)<=Runes.capacity(stack)&&Runes.occupied(stack)<=Runes.slots(stack),"native slot capacity");for(var id:Runes.list(stack))h.assertTrue(TrialRunes.rune(id)&&Runes.compatible(stack,id),"native installed trial rune compatible");for(var entry:stack.getEnchantments().entrySet())h.assertTrue(entry.getKey().value().canEnchant(stack)&&entry.getIntValue()<=entry.getKey().value().getMaxLevel(),"valid native enchantment");}}
   int t=tier.ordinal();near(h,weapons/(double)runs,new double[]{.05,.15,.30}[t],.018,"weapon roll "+region+t);near(h,armor/(double)runs,new double[]{.05,.15,.30}[t],.018,"armor roll "+region+t);near(h,runes/(double)runs,new double[]{.35,.65,1}[t],.02,"rune roll "+region+t);near(h,accessories/(double)runs,new double[]{1.4,1.85,2.25}[t],.035,"accessory count "+region+t);near(h,extras/(double)runs,2+t,.035,"minor loot count "+region+t);h.assertTrue(enchanted>0&&socketed>0&&installed>0,"all enhancement pools exercised");System.out.println("TRIAL_STATS region="+region+" tier="+(t+1)+" N="+runs+" accessories="+accessories+" runes="+runes+" resources="+extras+" weapons="+weapons+" armor="+armor+" enchanted="+enchanted+" socketed="+socketed+" installed="+installed);
  }h.succeed();
 }
}
