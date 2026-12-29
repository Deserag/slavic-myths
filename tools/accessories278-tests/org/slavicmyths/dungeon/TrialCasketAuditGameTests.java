package org.slavicmyths.dungeon;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.content.runes.TrialRunes;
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
 @GameTest(template="empty",timeoutTicks=1200) public static void naturalDesertCasketLifecycle(GameTestHelper h)throws Exception{natural(h,"desert");}
 @GameTest(template="empty",timeoutTicks=1200) public static void naturalBadlandsCasketLifecycle(GameTestHelper h)throws Exception{natural(h,"badlands");}
 @GameTest(template="empty",timeoutTicks=1200) public static void naturalWinterCasketLifecycle(GameTestHelper h)throws Exception{natural(h,"winter");}
 @GameTest(template="empty",timeoutTicks=1200) public static void naturalSavannaCasketLifecycle(GameTestHelper h)throws Exception{natural(h,"savanna");}
 @GameTest(template="empty",timeoutTicks=1200) public static void creativeWinterGuardianActivation(GameTestHelper h)throws Exception{natural(h,"winter",true);}
 private static void natural(GameTestHelper h,String region)throws Exception{natural(h,region,false);}
 private static void natural(GameTestHelper h,String region,boolean creative)throws Exception{
  boolean badlands=region.equals("badlands");
  h.assertTrue(TrialRegionalLoot.ENABLED,"explicit QA casket JVM property must be enabled");var w=h.getLevel();var manifest=java.nio.file.Path.of("trial-claims-"+region+(creative?"-creative":"")+".nbt");if(java.nio.file.Files.exists(manifest)){var previous=NbtIo.readCompressed(manifest,NbtAccounter.unlimitedHeap());var data=DungeonRecords.get(w).save(new CompoundTag(),w.registryAccess());var claimed=new HashSet<Long>();for(long pos:data.getLongArray("ClaimedTrialCaskets"))claimed.add(pos);if(previous.getBoolean("IOFlushed"))for(long pos:previous.getLongArray("Opened"))h.assertTrue(claimed.contains(pos),"previous Java process claims retained on real server restart");System.out.println("TRIAL_PROCESS_RESTART region="+region+" priorClaims="+previous.getLongArray("Opened").length);}var p=Accessories278GameTests.player(h);
  var biome=w.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(switch(region){case "badlands"->Biomes.BADLANDS;case "winter"->Biomes.SNOWY_PLAINS;case "savanna"->Biomes.SAVANNA;default->Biomes.DESERT;});
  var settings=new FlatLevelGeneratorSettings(Optional.empty(),biome,List.of());settings.getLayersInfo().add(new FlatLayerInfo(220,Blocks.STONE));settings.updateLayers();var generator=new FlatLevelSource(settings);
  var structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ResourceLocation.fromNamespaceAndPath("slavicmyths",region+"_trial_dungeon"));
  var oldOrigins=new ArrayList<BlockPos>();for(var entry:DungeonRecords.get(w).save(new CompoundTag(),w.registryAccess()).getList("Sites",10))oldOrigins.add(BlockPos.of(((CompoundTag)entry).getLong("Origin")));
  StructureStart start=StructureStart.INVALID_START;var chunk=new ChunkPos(h.absolutePos(BlockPos.ZERO).offset(1200+List.of("desert","badlands","winter","savanna").indexOf(region)*1000,0,1200));
  // Probe real placement cells in both axes; a fixed Z row can be completely blocked by parallel grids.
  var grid=(net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement)w.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).get(ResourceLocation.fromNamespaceAndPath("slavicmyths",region+"_trial_dungeon")).placement();
  int baseX=chunk.x,baseZ=chunk.z;
  for(int attempt=0;attempt<512&&!start.isValid();attempt++){
   chunk=grid.getPotentialStructureChunk(582100+attempt,baseX+(attempt%23+1)*grid.spacing(),baseZ+(attempt/23+1)*grid.spacing());start=structure.generate(w.registryAccess(),generator,generator.getBiomeSource(),w.getChunkSource().randomState(),w.getStructureManager(),582100+attempt,chunk,0,w,b->true);if(start.isValid()){var center=start.getBoundingBox().getCenter();if(oldOrigins.stream().anyMatch(previous->Math.abs((long)previous.getX()-center.getX())<512&&Math.abs((long)previous.getZ()-center.getZ())<512))start=StructureStart.INVALID_START;} }
  h.assertTrue(start.isValid(),"native natural generation point accepts matching biome and terrain");
  var piece=(DungeonPiece)start.getPieces().getFirst();var n=new CompoundTag();piece.addAdditionalSaveData(null,n);var origin=BlockPos.of(n.getLong("Origin"));var plan=DungeonPlan.create(n.getLong("Seed"),n.getInt("Floors"),n.getInt("PlanVersion"),region);var bounds=start.getBoundingBox();
  // Native structure postProcess in actual server chunks, with the natural registration callback.
  for(int x=bounds.minX()>>4;x<=bounds.maxX()>>4;x++)for(int z=bounds.minZ()>>4;z<=bounds.maxZ()>>4;z++)w.getChunk(x,z);
  start.placeInChunk(w,w.structureManager(),generator,net.minecraft.util.RandomSource.create(5821),bounds,chunk);
  var records=DungeonRecords.get(w);h.assertTrue(!records.describe(origin.offset(plan.floors.getFirst().rooms().getFirst().x0()+1,1,plan.floors.getFirst().rooms().getFirst().z0()+1)).isEmpty(),"native postProcess registers actual generated site");
  p.moveTo(origin.getX(),origin.getY()+plan.top()+3,origin.getZ());for(int tick=0;tick<21;tick++){p.tick();p.doTick();}
  var saved=records.save(new CompoundTag(),w.registryAccess());var c=saved.getCompound("TrialCaskets");var positions=new ArrayList<BlockPos>();int[] floors=new int[plan.floors.size()];boolean legendary=false;
  for(String key:c.getAllKeys()){var at=BlockPos.of(Long.parseLong(key));if(plan.boxes.stream().noneMatch(box->box.contains(at.getX()-origin.getX(),at.getY()-origin.getY(),at.getZ()-origin.getZ())))continue;if(at.getX()<bounds.minX()||at.getX()>bounds.maxX()||at.getZ()<bounds.minZ()||at.getZ()>bounds.maxZ())continue;int tier=c.getInt(key);h.assertTrue(w.getBlockState(at).is(TrialCaskets.block(TrialRewardRules.Key.values()[tier])),"generated casket exists in actual world");positions.add(at);for(var f:plan.floors)if(f.rooms().stream().anyMatch(b->b.contains(at.getX()-origin.getX(),at.getY()-origin.getY(),at.getZ()-origin.getZ())))floors[f.index()]++;legendary|=tier==2;}
  for(int f=0;f<floors.length;f++)h.assertTrue(floors[f]==5,"five natural caskets on floor "+f+" actual="+floors[f]);h.assertTrue(legendary,"final floor includes legendary casket");
  var spawned=new ArrayList<net.minecraft.world.entity.Mob>();var keyDrops=new ArrayList<ItemStack>();var physicalKeys=new ArrayList<ItemEntity>();java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> listener=event->{if(event.getLevel()==w){if(event.getEntity() instanceof net.minecraft.world.entity.Mob mob&&DungeonGuardians.guardian(mob))spawned.add(mob);if(event.getEntity() instanceof ItemEntity item&&Arrays.stream(TrialRewardRules.Key.values()).anyMatch(k->item.getItem().is(TrialKeys.item(k)))){keyDrops.add(item.getItem().copy());physicalKeys.add(item);}}};
  net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(listener);
  try{
   var normal=EntityType.PILLAGER.create(w);var room=plan.floors.getFirst().rooms().getFirst();normal.moveTo(origin.getX()+room.x0()+3,origin.getY()+room.y0()+1,origin.getZ()+room.z0()+3);w.addFreshEntity(normal);h.assertTrue(records.keyEnemy(normal)==TrialRewardRules.Enemy.NORMAL,"ordinary hostile naturally inside site classified");long seed=0;while(!TrialRewardRules.keys(TrialRewardRules.Enemy.NORMAL,0,0,new Random(net.minecraft.util.RandomSource.create(seed).nextLong())).contains(TrialRewardRules.Key.NORMAL))seed++;p.moveTo(normal.position().add(0,0,2));normal.hurt(p.damageSources().playerAttack(p),1);p.getRandom().setSeed(seed);keyDrops.clear();normal.invulnerableTime=0;normal.hurt(normal.damageSources().onFire(),10000);h.assertTrue(keyDrops.stream().anyMatch(stack->stack.is(TrialKeys.item(TrialRewardRules.Key.NORMAL))),"actual recent-player fire kill drops seeded key");normal.discard();
   var seen=EnumSet.noneOf(TrialRewardRules.Enemy.class);
   if(creative){p.setGameMode(GameType.CREATIVE);var last=plan.floors.getLast();enter(p,origin,last.rooms().get(last.boss()));h.assertTrue(spawned.stream().anyMatch(mob->mob.isAlive()&&mob.getPersistentData().getInt(DungeonGuardians.FLOOR)==last.index()),"creative preview activates final floor before previous gates cleared");p.setGameMode(GameType.SURVIVAL);}
   for(var floor:plan.floors){
    if(creative&&floor.index()==0)p.setGameMode(GameType.CREATIVE);
    enter(p,origin,floor.rooms().get(floor.boss()));
    h.assertTrue(spawned.stream().anyMatch(mob->mob.getPersistentData().getInt(DungeonGuardians.FLOOR)==floor.index()&&mob.getPersistentData().getInt("SlavicDungeonEncounter")==floor.index()),"normal survival entry spawns mandatory guardian on floor "+floor.index());
    p.setGameMode(GameType.SURVIVAL);
    defeat(h,w,p,records,spawned,keyDrops,seen,floor.index());
    for(var encounter:plan.encounters(floor)){enter(p,origin,floor.rooms().get(encounter.room()));defeat(h,w,p,records,spawned,keyDrops,seen,floor.index());}
   }
   h.assertTrue(seen.contains(TrialRewardRules.Enemy.FINAL)&&seen.contains(TrialRewardRules.Enemy.FLOOR),"floor and final native deaths tested");

  }finally{net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(listener);for(var mob:spawned)mob.discard();}
  for(var entity:physicalKeys){p.moveTo(entity.position());entity.setNoPickUpDelay();entity.playerTouch(p);}var first=p.getInventory().removeItem(0,64);if(!first.isEmpty()){for(int slot=1;slot<p.getInventory().getContainerSize();slot++)if(p.getInventory().getItem(slot).isEmpty()){p.getInventory().setItem(slot,first);break;}}
  int[] required=new int[3];for(var at:positions)required[c.getInt(Long.toString(at.asLong()))]++;for(var key:TrialRewardRules.Key.values())h.assertTrue(p.getInventory().countItem(TrialKeys.item(key))==required[key.ordinal()],"obtained key count covers actual caskets of type "+key);System.out.println("TRIAL_KEY_BUDGET region="+region+" caskets="+Arrays.toString(required)+" obtained="+Arrays.toString(Arrays.stream(TrialRewardRules.Key.values()).mapToInt(key->p.getInventory().countItem(TrialKeys.item(key))).toArray()));
  for(var at:positions){var tier=TrialRewardRules.Key.values()[c.getInt(Long.toString(at.asLong()))];p.moveTo(Vec3Helper.at(at));var wrong=TrialRewardRules.Key.values()[(tier.ordinal()+1)%3];p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(TrialKeys.item(wrong),2));click(p,at);h.assertTrue(!w.isEmptyBlock(at)&&p.getMainHandItem().getCount()==2,"wrong key neither opens nor consumes");p.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);ItemStack earned=ItemStack.EMPTY;for(int slot=1;slot<p.getInventory().getContainerSize();slot++)if(p.getInventory().getItem(slot).is(TrialKeys.item(tier))){earned=p.getInventory().removeItem(slot,1);break;}h.assertTrue(!earned.isEmpty(),"use a genuinely earned key");p.setItemSlot(EquipmentSlot.MAINHAND,earned);h.assertTrue(click(p,at)>0,"actual opening creates physical reward items");h.assertTrue(w.isEmptyBlock(at)&&p.getMainHandItem().isEmpty(),"exact key opens and disappears, consuming one");h.assertTrue(records.casketRegion(at,tier)==null,"claim immediately unavailable");click(p,at);h.assertTrue(p.getMainHandItem().isEmpty(),"second interaction consumes nothing");}
  h.assertTrue(records.save(new CompoundTag(),w.registryAccess()).getCompound("TrialKeyBudgets").getCompound(Long.toString(origin.asLong())).getBoolean("Settled"),"one-time key deficit settled on genuine gate completion");
  w.getDataStorage().save();net.neoforged.neoforge.common.IOUtilities.waitUntilIOWorkerComplete();var field=net.minecraft.world.level.storage.DimensionDataStorage.class.getDeclaredField("dataFolder");field.setAccessible(true);var storage=new net.minecraft.world.level.storage.DimensionDataStorage((java.io.File)field.get(w.getDataStorage()),net.minecraft.util.datafix.DataFixers.getDataFixer(),w.registryAccess());var load=DungeonRecords.class.getDeclaredMethod("load",CompoundTag.class);load.setAccessible(true);var loaded=storage.computeIfAbsent(new net.minecraft.world.level.saveddata.SavedData.Factory<>(DungeonRecords::new,(tag,regs)->{try{return (DungeonRecords)load.invoke(null,tag);}catch(Exception e){throw new RuntimeException(e);}}),"slavicmyths_trial_dungeons");
  var diskClaims=new HashSet<Long>();for(long value:loaded.save(new CompoundTag(),w.registryAccess()).getLongArray("ClaimedTrialCaskets"))diskClaims.add(value);for(var at:positions)h.assertTrue(diskClaims.contains(at.asLong()),"actual flushed disk data contains claimed position");
  for(var at:positions)for(var tier:TrialRewardRules.Key.values())h.assertTrue(loaded.casketRegion(at,tier)==null&&!loaded.consumeCasket(w,at,tier),"fresh disk storage reload cannot award claimed casket");
  h.assertTrue(loaded.keyRewards(spawned.getFirst(),List.of()).isEmpty(),"disk reload cannot repeat settled key top-up");
  var current=DungeonRecords.get(w);w.getDataStorage().set("slavicmyths_trial_dungeons",loaded);p.moveTo(origin.getX(),origin.getY()+plan.top()+3,origin.getZ());for(int tick=0;tick<21;tick++){p.tick();p.doTick();}for(var at:positions)h.assertTrue(w.isEmptyBlock(at),"visit after disk reload cannot regenerate claimed casket");w.getDataStorage().set("slavicmyths_trial_dungeons",current);
  var manifestData=new CompoundTag();manifestData.putBoolean("IOFlushed",true);manifestData.putLongArray("Opened",positions.stream().mapToLong(BlockPos::asLong).toArray());NbtIo.writeCompressed(manifestData,manifest);
  System.out.println("TRIAL_NATURAL_LIFECYCLE region="+region+" floors="+Arrays.toString(floors)+" opened="+positions.size());p.discard();h.succeed();
 }
 private static void enter(ServerPlayer p,BlockPos origin,DungeonPlan.Box room){p.moveTo(origin.getX()+(room.x0()+room.x1())/2.0,origin.getY()+room.y0()+1,origin.getZ()+(room.z0()+room.z1())/2.0);for(int tick=0;tick<21;tick++){p.tick();p.doTick();}}
 private static void defeat(GameTestHelper h,ServerLevel w,ServerPlayer p,DungeonRecords records,List<net.minecraft.world.entity.Mob> spawned,List<ItemStack> keyDrops,Set<TrialRewardRules.Enemy> seen,int floor){
  for(var mob:List.copyOf(spawned)){
   if(!mob.isAlive()||mob.getPersistentData().getInt(DungeonGuardians.FLOOR)!=floor)continue;var enemy=records.keyEnemy(mob);if(enemy==null)continue;
   if(mob instanceof org.slavicmyths.entity.boss.savanna.Polkan polkan)h.assertTrue(polkan.spawnHerd(w,p),"native dungeon Polkan herd prepares underground");
   if(mob instanceof org.slavicmyths.entity.boss.savanna.SavannaAnimal animal&&animal.hyenaRole()==org.slavicmyths.entity.boss.savanna.SavannaAnimal.HyenaRole.LEADER){mob.tick();h.assertTrue(!mob.isRemoved(),"native dungeon hyena pack persists underground");}
   if(mob instanceof org.slavicmyths.entity.boss.savanna.Polkan||mob instanceof org.slavicmyths.entity.boss.savanna.SavannaAnimal)near(h,mob.getHealth(),mob.getMaxHealth(),.01,"native pack initialization preserves dungeon guardian health");
   seen.add(enemy);keyDrops.clear();p.moveTo(mob.position().add(0,0,2));p.getRandom().setSeed(5821);mob.setHealth(0);mob.die(p.damageSources().playerAttack(p));h.assertTrue(mob.getPersistentData().getBoolean("SlavicTrialKeyRollPaid"),"native death executes one key roll for "+enemy);
   h.assertTrue(keyDrops.stream().allMatch(stack->Arrays.stream(TrialRewardRules.Key.values()).anyMatch(key->stack.is(TrialKeys.item(key)))),"only valid native keys emitted");
  }
 }
 @GameTest(template="empty") public static void regionalPaletteShells(GameTestHelper h){
  var box=new DungeonPlan.Box(0,0,0,20,10,20,DungeonPlan.Kind.HALL,0);
  h.assertTrue(DungeonBuild.sample(box,0,0,2,4,"winter").is(Blocks.STONE_BRICKS),"winter wall uses stone, not desert sandstone");
  h.assertTrue(DungeonBuild.sample(box,2,4,3,4,"winter").is(Blocks.BLUE_ICE),"winter pillar uses stable blue ice");
  h.assertTrue(DungeonBuild.sample(box,0,3,0,3,"savanna").is(Blocks.ACACIA_PLANKS),"savanna floor uses regional acacia");
  h.assertTrue(DungeonBuild.sample(box,0,0,2,4,"desert").is(Blocks.SANDSTONE),"desert palette preserved");h.succeed();
 }
 private static final class Vec3Helper {static net.minecraft.world.phys.Vec3 at(BlockPos p){return net.minecraft.world.phys.Vec3.atBottomCenterOf(p).add(0,0,2);}}
 private static int click(ServerPlayer p,BlockPos at){int[] drops={0};java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> listener=event->{if(event.getLevel()==p.level()&&event.getEntity() instanceof ItemEntity item&&item.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(at))<9)drops[0]++;};net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(listener);try{p.gameMode.useItemOn(p,p.level(),p.getMainHandItem(),net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at),Direction.UP,at,false));}finally{net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(listener);}return drops[0];}

 @GameTest(template="empty",timeoutTicks=2400) public static void actualOverworldNoisePlacementFourRegions(GameTestHelper h){
  var w=h.getLevel();long seed=5821555L;var generator=w.registryAccess().registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.NORMAL).value().createWorldDimensions().overworld();var state=RandomState.create(w.registryAccess().lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(NoiseGeneratorSettings.OVERWORLD).value(),w.registryAccess().lookupOrThrow(Registries.NOISE),seed);
  for(String region:List.of("desert","badlands","winter","savanna")){
   var id=ResourceLocation.fromNamespaceAndPath("slavicmyths",region+"_trial_dungeon");var structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(id);var placement=(net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement)w.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).get(id).placement();StructureStart accepted=StructureStart.INVALID_START;int examined=0;
   search:for(int radius=0;radius<=30;radius++)for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++){
    if(Math.max(Math.abs(x),Math.abs(z))!=radius)continue;var chunk=placement.getPotentialStructureChunk(seed,x*placement.spacing(),z*placement.spacing());var biome=generator.getBiomeSource().getNoiseBiome((chunk.x<<2)+2,16,(chunk.z<<2)+2,state.sampler());if(!structure.biomes().contains(biome))continue;examined++;
    var start=structure.generate(w.registryAccess(),generator,generator.getBiomeSource(),state,w.getStructureManager(),seed,chunk,0,w,structure.biomes()::contains);if(start.isValid()){accepted=start;break search;}
   }
   h.assertTrue(accepted.isValid(),"actual NORMAL world biome/terrain/placement produces "+region+" dungeon; candidates="+examined);var tag=new CompoundTag();((DungeonPiece)accepted.getPieces().getFirst()).addAdditionalSaveData(null,tag);var origin=BlockPos.of(tag.getLong("Origin"));h.assertTrue(tag.getString("TrialRegion").equals(region),"generated region persisted");var plan=DungeonPlan.create(tag.getLong("Seed"),tag.getInt("Floors"),tag.getInt("PlanVersion"),region);var entry=plan.entrance();var well=origin.offset(entry.x(),tag.getInt("WellY"),entry.z());var actualBiome=generator.getBiomeSource().getNoiseBiome(well.getX()>>2,well.getY()>>2,well.getZ()>>2,state.sampler());h.assertTrue(structure.biomes().contains(actualBiome),"actual generated entrance biome belongs to requested region");System.out.println("TRIAL_REAL_NOISE_PLACEMENT region="+region+" seed="+seed+" origin="+origin.toShortString()+" entrance="+well.toShortString()+" biome="+actualBiome.unwrapKey().orElseThrow().location()+" candidates="+examined);
  }h.succeed();
 }
 @GameTest(template="empty",timeoutTicks=1200) public static void casketNativePoolStatistics(GameTestHelper h){
  for(String region:List.of("desert","badlands","winter","savanna"))for(var tier:TrialRewardRules.Key.values()){
   double luck=TrialRegionalLoot.rewardLuck(region,0);var random=new Random(5821+tier.ordinal());int runs=10000,weapons=0,armor=0,runes=0,accessories=0,extras=0,enchanted=0,socketed=0,installed=0;
   for(int n=0;n<runs;n++){var rewards=TrialCaskets.accessory(tier,TrialRegionalLoot.registered(region),luck,random);accessories+=rewards.size();h.assertTrue(new HashSet<>(rewards.stream().map(TrialRewardRules.Reward::id).toList()).size()==rewards.size()&&rewards.stream().filter(r->r.rank()==TrialRewardRules.Rank.LEGENDARY).count()<=1,"unique accessories, one legendary maximum");runes+=TrialCaskets.runes(tier,luck,random).size();extras+=TrialCaskets.extras(region,tier,luck,random).size();for(var stack:TrialGearLoot.rewards(h.getLevel(),region,tier,random)){if(Runes.armor(stack))armor++;else weapons++;if(stack.isEnchanted())enchanted++;if(Runes.slots(stack)>0)socketed++;if(Runes.occupied(stack)>0)installed++;h.assertTrue(Runes.slots(stack)<=Runes.capacity(stack)&&Runes.occupied(stack)<=Runes.slots(stack),"native slot capacity");for(var id:Runes.list(stack))h.assertTrue(TrialRunes.rune(id)&&Runes.compatible(stack,id),"native installed trial rune compatible");for(var entry:stack.getEnchantments().entrySet())h.assertTrue(entry.getKey().value().canEnchant(stack)&&entry.getIntValue()<=entry.getKey().value().getMaxLevel(),"valid native enchantment");}}
   int t=tier.ordinal();near(h,weapons/(double)runs,TrialGearLoot.pool(region,false).isEmpty()?0:new double[]{.02,.06,.16}[t],.018,"weapon roll "+region+t);near(h,armor/(double)runs,TrialGearLoot.pool(region,true).isEmpty()?0:new double[]{.02,.06,.16}[t],.018,"armor roll "+region+t);near(h,runes/(double)runs,new double[]{.175,.325,1}[t],.02,"rune roll "+region+t);near(h,accessories/(double)runs,new double[]{.10,.25,1}[t],.035,"accessory count "+region+t);near(h,extras/(double)runs,2+t+(region.equals("winter")?1.0/60:0),.035,"minor loot count "+region+t);if(weapons+armor>0)near(h,enchanted/(double)(weapons+armor),new double[]{.20,.45,.80}[t],.05,"actual gear enchantment rate "+region+t);h.assertTrue(TrialGearLoot.pool(region,false).isEmpty()||enchanted>0&&socketed>0&&installed>0,"all enhancement pools exercised region="+region+" tier="+t+" enchanted="+enchanted+" socketed="+socketed+" installed="+installed);System.out.println("TRIAL_STATS region="+region+" tier="+(t+1)+" N="+runs+" accessories="+accessories+" runes="+runes+" resources="+extras+" weapons="+weapons+" armor="+armor+" enchanted="+enchanted+" socketed="+socketed+" installed="+installed);
  }h.succeed();
 }

 @GameTest(template="empty",timeoutTicks=200)
 public static void trialSupplyBalance(GameTestHelper h){
  Random rng=new Random(29012026);
  for(var tier:TrialRewardRules.Key.values()){
   int accessories=0;boolean food=false,potion=false,metal=false;
   for(int i=0;i<2000;i++){
    var rolled=TrialCaskets.accessory(tier,TrialRegionalLoot.DESERT,0,rng);
    h.assertTrue(rolled.size()<=1,"multiple accessories per casket");
    accessories+=rolled.size();
    for(var stack:TrialCaskets.extras("desert",tier,0,rng)){
     food|=stack.is(Items.BREAD);
     potion|=stack.is(Items.POTION);
     metal|=stack.is(Items.IRON_INGOT);
     h.assertTrue(!stack.isEmpty()&&stack.getCount()<=stack.getMaxStackSize(),"invalid trial supply");
    }
   }
   h.assertTrue(food&&potion&&metal,"missing food, potions or metal "+tier);
   near(h,accessories/2000.0,new double[]{.10,.25,1}[tier.ordinal()],.035,"accessory rate "+tier);
   if(tier==TrialRewardRules.Key.LEGENDARY)h.assertTrue(accessories==2000,"legendary accessory guarantee");
   System.out.println("TRIAL_SUPPLY "+tier+" accessories="+accessories+"/2000");
  }
  h.succeed();
 }
 @GameTest(template="empty",timeoutTicks=200)
 public static void roamingAndCasketPlan(GameTestHelper h){
  for(var region:DungeonRegion.values()){
   var seen=new HashSet<String>();
   for(int seed=-32;seed<32;seed++){
    var plan=DungeonPlan.create(seed,3+(seed&1),DungeonPlan.VERSION,region.id());
    var list=DungeonRecords.plannedCaskets(plan);
    h.assertTrue(list.size()==5*plan.floors.size()&&list.stream().map(DungeonRecords.CasketRoom::room).distinct().count()==list.size(),"casket count "+region+" "+seed);
    for(var floor:plan.floors)for(var encounter:plan.encounters(floor))if(encounter.roaming())seen.addAll(encounter.bosses());
   }
   h.assertTrue(seen.containsAll(List.of("upyr","nav","kurgan_druzhinnik")),"roaming pool "+region);
  }
  h.succeed();
 }
}
