package org.slavicmyths.verify;
import org.slavicmyths.content.accessories.finist.FinistQuiver;
import org.slavicmyths.content.accessories.finist.GreyPackRing;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.content.runes.RuneBalance;
import org.slavicmyths.content.runes.RuneFoundation;
import org.slavicmyths.content.runes.Runes;

import org.slavicmyths.entity.boss.kurgan.KurganCreature;
import org.slavicmyths.entity.boss.story.wolf.GreyWolf;


import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.finist.*;
import org.slavicmyths.item.*;
import org.slavicmyths.kurgan.*;
import org.slavicmyths.military.*;
import org.slavicmyths.registry.*;
import org.slavicmyths.rpg.*;
import org.slavicmyths.wolf.*;
import top.theillusivec4.curios.api.*;

@GameTestHolder("slavicmyths_wolf_story") @PrefixGameTestTemplate(false)
public final class WolfStoryGameTests {
 private static final class Connection extends net.minecraft.network.Connection {
  private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
  Connection(){super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);} public io.netty.channel.Channel channel(){return channel;}
 }
 private static final class Listener extends net.minecraft.server.network.ServerGamePacketListenerImpl {
  Listener(ServerPlayer p){super(p.getServer(),new Connection(),p,net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false));}
  public void send(net.minecraft.network.protocol.Packet<?> packet){} public void send(net.minecraft.network.protocol.Packet<?> packet,net.minecraft.network.PacketSendListener listener){}
 }
 private static ServerPlayer actor(GameTestHelper t){var p=new ServerPlayer(t.getLevel().getServer(),t.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"StoryProbe"),ClientInformation.createDefault());p.connection=new Listener(p);p.setGameMode(GameType.SURVIVAL);p.moveTo(t.absoluteVec(new Vec3(3,20,3)));p.setNoGravity(true);for(int i=0;i<61;i++)p.tick();t.getLevel().addNewPlayer(p);return p;}
 private static GreyWolf wolf(GameTestHelper t,ServerPlayer p)throws Exception{var w=ModEntities.GREY_WOLF.get().create(t.getLevel());w.moveTo(p.position().add(0,0,2));w.setNoGravity(true);w.setOnGround(true);w.debug(true);t.getLevel().addFreshEntity(w);t.assertTrue(w.start(p),"native trial start");elapsed(w,30);w.tick();w.finish();elapsed(w,160);w.tick();t.assertTrue(w.state()==WolfTimeline.State.POST_TRIAL_NPC&&WolfProgress.passed(p),"native trial did not complete");return w;}
 private static void elapsed(GreyWolf w,int ticks)throws Exception{var f=GreyWolf.class.getDeclaredField("CLOCK");f.setAccessible(true);w.getEntityData().set((net.minecraft.network.syncher.EntityDataAccessor<Long>)f.get(null),w.level().getGameTime()-ticks);}
 private static void unlock(ServerPlayer p,int i){WolfProgress.data(p).putBoolean("wolf_test_passed",true);for(int n=0;n<i;n++)GreyWolfStory.quest(p,n).putBoolean("Claimed",true);}
 private static void active(ServerPlayer p,int i){unlock(p,i);GreyWolfStory.quest(p,i).putBoolean("Accepted",true);}
 private static int count(ServerPlayer p,Item item){int n=0;for(var s:p.getInventory().items)if(s.is(item))n+=s.getCount();return n;}
 private static ItemStack equip(ServerPlayer p,String slot,Item item){var inv=CuriosApi.getCuriosInventory(p).orElseThrow();inv.setEquippedCurio(slot,0,new ItemStack(item));return inv.findCurio(slot,0).orElseThrow().stack();}
 private static SlotContext context(ServerPlayer p,String slot){return new SlotContext(slot,p,0,false,true);}
 private static void floor(GameTestHelper t,ServerPlayer p){var origin=p.blockPosition();for(int x=-7;x<=7;x++)for(int z=-7;z<=7;z++){t.getLevel().setBlockAndUpdate(origin.offset(x,-1,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());for(int y=0;y<=5;y++)t.getLevel().setBlockAndUpdate(origin.offset(x,y,z),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());}}
 private static KurganInstance site(ServerPlayer p,int tier,BlockPos pos){var s=new KurganInstance(UUID.randomUUID(),pos,KurganPlan.create(tier,142));BurialRecords.get(p.serverLevel()).instances.put(s.id,s);return s;}
 private static void bind(KurganInstance s,KurganCreature boss){boss.kurgan=s.id;boss.room=0;var state=new KurganEncounterState();state.triggered=true;var slot=new KurganEncounterState.Slot(boss.kind);slot.uuid=boss.getUUID();state.slots.add(slot);state.alive.add(slot.uuid);s.encounters.put(0,state);}

 @GameTest(template="empty") public static void trialUnlockAndLinearStates(GameTestHelper t)throws Exception{
  var p=actor(t);t.assertTrue(GreyWolfStory.stage(p,0)==GreyWolfStory.Stage.LOCKED,"unverified unlocked");var w=wolf(t,p);t.assertTrue(GreyWolfStory.action(p,w,0,0),"accept");t.assertTrue(GreyWolfStory.stage(p,0)==GreyWolfStory.Stage.ACTIVE&&GreyWolfStory.stage(p,1)==GreyWolfStory.Stage.LOCKED&&GreyWolfStory.stage(p,3)==GreyWolfStory.Stage.LOCKED,"linear state");t.assertTrue(!GreyWolfStory.action(p,w,1,0)&&!GreyWolfStory.action(p,w,3,0),"future accepted");t.succeed();
 }
 @GameTest(template="empty") public static void banditsNativeDeathLedgerAndCap(GameTestHelper t)throws Exception{
  var p=actor(t);var w=wolf(t,p);var before=ModEntities.BANDIT_FIGHTER.get().create(t.getLevel());before.moveTo(p.position().add(2,0,0));before.hurt(before.damageSources().playerAttack(p),10000);t.assertTrue(GreyWolfStory.quest(p,0).getInt("Progress")==0,"pre-accept counted");GreyWolfStory.action(p,w,0,0);
  for(int i=0;i<18;i++){var b=ModEntities.BANDIT_FIGHTER.get().create(t.getLevel());b.moveTo(p.position().add(2,0,0));b.hurt(b.damageSources().playerAttack(p),10000);}t.assertTrue(GreyWolfStory.quest(p,0).getInt("Progress")==15&&GreyWolfStory.stage(p,0)==GreyWolfStory.Stage.REWARD_READY,"native 15 kills");t.succeed();
 }
 @GameTest(template="empty") public static void banditsIgnoreWrongOwnersAndEnvironmentalCredit(GameTestHelper t){
  var p=actor(t);var other=actor(t);active(p,0);var cow=EntityType.COW.create(t.getLevel());GreyWolfStory.killed(p,cow);var b=ModEntities.BANDIT_FIGHTER.get().create(t.getLevel());b.moveTo(p.position().add(2,0,0));b.hurt(b.damageSources().playerAttack(other),10000);t.assertTrue(GreyWolfStory.quest(p,0).getInt("Progress")==0,"wrong owner/type");b=ModEntities.BANDIT_FIGHTER.get().create(t.getLevel());b.moveTo(p.position().add(2,0,0));b.hurt(b.damageSources().playerAttack(p),1);b.invulnerableTime=0;b.hurt(b.damageSources().fall(),10000);t.assertTrue(GreyWolfStory.quest(p,0).getInt("Progress")==1,"last native player damage lost");t.succeed();
 }
 @GameTest(template="empty") public static void hiddenRewardDisclosureAndAtomicClaim(GameTestHelper t)throws Exception{
  var p=actor(t);var w=wolf(t,p);GreyWolfStory.action(p,w,0,0);t.assertTrue(!GreyWolfStory.snapshot(p,w).getList("Quests",10).getCompound(0).contains("Rewards"),"hidden reward leaked");GreyWolfStory.action(p,w,0,1);t.assertTrue(GreyWolfStory.known(p,0),"ask not persisted");GreyWolfStory.ready(p,0);t.assertTrue(GreyWolfStory.action(p,w,0,2)&&!GreyWolfStory.action(p,w,0,2),"claim replay");t.assertTrue(count(p,Items.DIAMOND)==3&&GreyWolfStory.stage(p,1)==GreyWolfStory.Stage.OFFERED,"wrong grant/unlock");t.succeed();
 }
 @GameTest(template="empty") public static void partialInventoryCannotLoseReward(GameTestHelper t)throws Exception{
  var p=actor(t);var w=wolf(t,p);active(p,0);GreyWolfStory.ready(p,0);for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));p.getInventory().setItem(0,new ItemStack(Items.DIAMOND,63));t.assertTrue(!GreyWolfStory.action(p,w,0,2)&&count(p,Items.DIAMOND)==63&&GreyWolfStory.stage(p,0)==GreyWolfStory.Stage.REWARD_READY,"partial inventory transaction");p.getInventory().setItem(1,ItemStack.EMPTY);t.assertTrue(GreyWolfStory.action(p,w,0,2)&&count(p,Items.DIAMOND)==66,"pending delivery retry");t.succeed();
 }
 @GameTest(template="empty") public static void savedAttachmentAndCloneKeepProgress(GameTestHelper t){
  var p=actor(t);active(p,0);var q=GreyWolfStory.quest(p,0);q.putInt("Progress",7);q.putBoolean("Discovered",true);var n=new CompoundTag();p.saveWithoutId(n);var restored=actor(t);restored.load(n);t.assertTrue(GreyWolfStory.quest(restored,0).getInt("Progress")==7&&GreyWolfStory.known(restored,0),"native player NBT");var clone=actor(t);clone.copyAttachmentsFrom(p,true);t.assertTrue(GreyWolfStory.quest(clone,0).getInt("Progress")==7,"death attachment clone");t.succeed();
 }
 @GameTest(template="empty") public static void existingKurganTierPreferenceAndEmptyFallback(GameTestHelper t){
  var p=actor(t);active(p,1);var home=new BlockPos(1200000,64,1200000);GreyWolfStory.data(p).putLong("WolfHome",home.asLong());GreyWolfStory.refreshTarget(p);t.assertTrue(!GreyWolfStory.quest(p,1).hasUUID("Site"),"invented kurgan");var second=site(p,1,home.offset(100,0,0));GreyWolfStory.refreshTarget(p);t.assertTrue(GreyWolfStory.quest(p,1).getUUID("Site").equals(second.id),"tier II fallback");GreyWolfStory.quest(p,1).remove("Site");var third=site(p,2,home.offset(200,0,0));GreyWolfStory.refreshTarget(p);t.assertTrue(GreyWolfStory.quest(p,1).getUUID("Site").equals(third.id),"tier III preference");var records=BurialRecords.get(p.serverLevel());records.instances.remove(second.id);records.instances.remove(third.id);t.succeed();
 }
 @GameTest(template="empty") public static void nativeKurganBossClearAndHistoricalEvidence(GameTestHelper t){
  var p=actor(t);active(p,1);var s=site(p,1,p.blockPosition());var boss=ModEntities.VOEVODA.get().create(t.getLevel());boss.moveTo(p.position().add(2,0,0));bind(s,boss);GreyWolfStory.quest(p,1).putUUID("Site",s.id);boss.hurt(boss.damageSources().playerAttack(p),10000);t.assertTrue(s.bossDefeated&&s.bossContributors.contains(p.getUUID())&&GreyWolfStory.stage(p,1)==GreyWolfStory.Stage.REWARD_READY,"boss clear/credit");var loaded=KurganInstance.load(s.save());t.assertTrue(loaded.bossDefeated&&loaded.bossContributors.contains(p.getUUID())&&loaded.encounters.get(0).slots.get(0).defeated,"boss persistence");var innocent=actor(t);active(innocent,1);GreyWolfStory.quest(innocent,1).putUUID("Site",s.id);GreyWolfStory.refreshTarget(innocent);t.assertTrue(GreyWolfStory.stage(innocent,1)==GreyWolfStory.Stage.ACTIVE,"unproven historic credit");BurialRecords.get(p.serverLevel()).instances.remove(s.id);t.succeed();
 }
 @GameTest(template="empty") public static void exactTierTwoRuneSavedAndNoPreviewReroll(GameTestHelper t)throws Exception{
  var p=actor(t);var w=wolf(t,p);active(p,1);GreyWolfStory.ready(p,1);String choice=GreyWolfStory.quest(p,1).getString("Rune");for(int i=0;i<12;i++)GreyWolfStory.snapshot(p,w);t.assertTrue(choice.equals(GreyWolfStory.quest(p,1).getString("Rune")),"preview reroll");t.assertTrue(RuneBalance.DEFINITIONS.stream().anyMatch(d->d.tier()==2&&d.id().equals(choice)),"not actual II rune");t.assertTrue(GreyWolfStory.action(p,w,1,2)&&count(p,RuneFoundation.item("empowered_soul"))==1&&GreyWolfStory.stage(p,2)==GreyWolfStory.Stage.OFFERED,"wrong soul/unlock");t.succeed();
 }
 @GameTest(template="empty") public static void fuzzyClueGeometry(GameTestHelper t){
  var anchor=new BlockPos(98765,73,-87654);for(int i=0;i<1000;i++){var hint=StoryLikho.clue(anchor,new Random(i));double dist=StoryLikho.distance(anchor,hint);t.assertTrue(dist>=79&&dist<=321&&hint.getX()%100==0&&hint.getZ()%100==0&&!hint.equals(anchor)&&hint.getY()==64,"unsafe clue "+hint);}t.succeed();
 }
 @GameTest(template="empty") public static void targetSpecificLikhoAndNoExactSnapshot(GameTestHelper t)throws Exception{
  var p=actor(t);var w=wolf(t,p);active(p,2);var a=ModEntities.LIKHO_ONE_EYED.get().create(t.getLevel());a.encounter="fixture_likho";var q=GreyWolfStory.quest(p,2);q.putString("BossKey",a.encounter);q.putUUID("Target",a.getUUID());q.putLong("Hint",new BlockPos(1000,64,2000).asLong());var wrong=ModEntities.LIKHO_ONE_EYED.get().create(t.getLevel());wrong.encounter=a.encounter;GreyWolfStory.killed(p,wrong);t.assertTrue(GreyWolfStory.stage(p,2)==GreyWolfStory.Stage.ACTIVE,"wrong UUID credited");var view=GreyWolfStory.snapshot(p,w).getList("Quests",10).getCompound(2);t.assertTrue(!view.contains("Target")&&!view.contains("BossKey")&&!view.contains("Rewards"),"exact target or reward leaked");GreyWolfStory.killed(p,a);t.assertTrue(GreyWolfStory.action(p,w,2,2)&&count(p,FinistItems.RING.get())==1&&GreyWolfStory.stage(p,3)==GreyWolfStory.Stage.OFFERED,"ring/fourth offer");t.succeed();
 }
 @GameTest(template="empty") public static void ringInventoryDeniedAndRapidCooldown(GameTestHelper t){
  var p=actor(t);floor(t,p);p.getInventory().add(new ItemStack(FinistItems.RING.get()));t.assertTrue(!GreyPackRing.activate(p),"inventory activated");equip(p,"ring",FinistItems.RING.get());t.assertTrue(GreyPackRing.activate(p),"equipped ring failed spots="+GreyPackRing.spots(p).size()+" alive="+p.isAlive()+" equipped="+!FolkAccessoryItem.equipped(p,FinistItems.RING.get()).isEmpty()+" ready="+GreyPackRing.data(p));for(int i=0;i<10;i++)t.assertTrue(!GreyPackRing.activate(p),"replay activation");t.assertTrue(GreyPackRing.data(p).getLong("Ready")==GreyPackRing.now(p)+1800&&GreyPackRing.data(p).getLong("SpawnAt")==GreyPackRing.now(p)+10,"cooldown/delay");var other=actor(t);floor(t,other);equip(other,"ring",FinistItems.RING.get());t.assertTrue(GreyPackRing.activate(other),"shared cooldown");t.succeed();
 }
 @GameTest(template="empty") public static void ringNativeSummonsAndOwnerCleanup(GameTestHelper t){
  var p=actor(t);floor(t,p);equip(p,"ring",FinistItems.RING.get());t.assertTrue(GreyPackRing.activate(p),"activate");GreyPackRing.data(p).putLong("SpawnAt",GreyPackRing.now(p));GreyPackRing.tick(p);var pack=t.getLevel().getEntitiesOfClass(org.slavicmyths.entity.creatures.wildlife.WildlifeEntity.class,p.getBoundingBox().inflate(12),e->e.getPersistentData().hasUUID("GreyPackOwner")&&e.getPersistentData().getUUID("GreyPackOwner").equals(p.getUUID()));t.assertTrue(pack.size()==2,"pack size "+pack.size());for(var ally:pack){t.assertTrue(ally.getMaxHealth()==20&&ally.getHealth()==20&&ally.getAttributeValue(Attributes.ATTACK_DAMAGE)==6,"ally stats");var n=new CompoundTag();ally.saveWithoutId(n);var clone=ModEntities.FOREST_WOLF.get().create(t.getLevel());clone.load(n);t.assertTrue(clone.getMaxHealth()==20&&clone.getAttributeValue(Attributes.ATTACK_DAMAGE)==6,"ally stats reload");ally.getPersistentData().putLong("GreyPackExpires",GreyPackRing.now(p));ally.aiStep();ally.getPersistentData().putLong("GreyPackFade",GreyPackRing.now(p)-8);ally.aiStep();t.assertTrue(ally.isRemoved(),"expired orphan");}t.succeed();
 }
 @GameTest(template="empty") public static void alliesProtectPetsAndNpc(GameTestHelper t)throws Exception{
  var p=actor(t);var w=wolf(t,p);var pet=EntityType.WOLF.create(t.getLevel());pet.tame(p);t.assertTrue(!GreyPackRing.enemy(p,w)&&!GreyPackRing.enemy(p,pet)&&!GreyPackRing.enemy(p,p),"protected target");var zombie=EntityType.ZOMBIE.create(t.getLevel());t.assertTrue(GreyPackRing.enemy(p,zombie),"hostile rejected");var ally=ModEntities.FOREST_WOLF.get().create(t.getLevel());ally.getPersistentData().putBoolean("GreyPackAlly",true);t.assertTrue(!GreyPackRing.enemy(p,ally),"ally hostile");t.succeed();
 }
 @GameTest(template="empty",timeoutTicks=190) public static void quiverChargeRechargeAndSwap(GameTestHelper t){
  var p=actor(t);var s=equip(p,"belt",FinistItems.QUIVER.get());var item=(FinistQuiver)FinistItems.QUIVER.get();var c=context(p,"belt");item.onEquip(c,ItemStack.EMPTY,s);for(int i=0;i<12;i++)t.assertTrue(FinistQuiver.spend(s),"charge "+i);t.assertTrue(!FinistQuiver.spend(s),"negative charge");t.runAtTickTime(161,()->{item.curioTick(c,s);t.assertTrue(FinistQuiver.charges(s)==1,"8s recharge");var q=FinistQuiver.state(s);s.set(ItemState.FINIST_QUIVER.get(),new ItemState.QuiverState(1,0,q.identity()));item.onUnequip(c,ItemStack.EMPTY,s);item.onEquip(c,ItemStack.EMPTY,s);item.curioTick(c,s);t.assertTrue(FinistQuiver.charges(s)==1,"offline/swap recharge");var tag=s.save(p.registryAccess());t.assertTrue(FinistQuiver.charges(ItemStack.parseOptional(p.registryAccess(),(CompoundTag)tag))==1,"typed component save");t.succeed();});
 }
 private static AbstractArrow shot(GameTestHelper t,ServerPlayer p,ItemStack bow){p.setItemSlot(EquipmentSlot.MAINHAND,bow);p.getInventory().setItem(10,new ItemStack(Items.ARROW,10));p.startUsingItem(InteractionHand.MAIN_HAND);var before=t.getLevel().getEntitiesOfClass(AbstractArrow.class,p.getBoundingBox().inflate(12));bow.releaseUsing(p.level(),p,bow.getUseDuration(p)-30);return t.getLevel().getEntitiesOfClass(AbstractArrow.class,p.getBoundingBox().inflate(12)).stream().filter(a->!before.contains(a)&&a.getOwner()==p).findFirst().orElseThrow();}
 @GameTest(template="empty") public static void nativeBowDamageBenchmarkAndRunes(GameTestHelper t){
  var p=actor(t);var heavy=shot(t,p,new ItemStack(org.slavicmyths.content.weapons.WeaponCatalog.item("heavy_bow")));var finist=shot(t,p,new ItemStack(FinistItems.BOW.get()));double h=Math.ceil(heavy.getDeltaMovement().length()*heavy.getBaseDamage()),f=Math.ceil(finist.getDeltaMovement().length()*finist.getBaseDamage());t.assertTrue(f>h&&Math.abs(heavy.getBaseDamage()-2.3)<.001&&Math.abs(finist.getBaseDamage()-2.8)<.001,"baseline "+h+"/"+f);System.out.println("FINIST_NATIVE_BASELINE heavy="+h+" finist="+f+" heavyVelocity="+heavy.getDeltaMovement().length()+" finistVelocity="+finist.getDeltaMovement().length());t.assertTrue(Runes.max(new ItemStack(FinistItems.BOW.get()))==2,"rune capacity");t.succeed();
 }
 @GameTest(template="empty") public static void magicShotSpendsOneAndOrdinaryFallback(GameTestHelper t){
  var p=actor(t);var quiver=equip(p,"belt",FinistItems.QUIVER.get());var s=new ItemStack(FinistItems.BOW.get());var a=shot(t,p,s);t.assertTrue(a instanceof FinistArrow&&a.pickup==AbstractArrow.Pickup.DISALLOWED&&FinistQuiver.charges(quiver)==11&&p.getInventory().getItem(10).getCount()==10,"magic ammo consumption");var q=FinistQuiver.state(quiver);quiver.set(ItemState.FINIST_QUIVER.get(),new ItemState.QuiverState(0,q.recharge(),q.identity()));a=shot(t,p,s);t.assertTrue(!(a instanceof FinistArrow)&&p.getInventory().getItem(10).getCount()==9,"ordinary fallback");t.succeed();
 }
 @GameTest(template="empty") public static void steeringAnglePersistenceAndBehindGuard(GameTestHelper t){
  var v=new Vec3(3.6,0,0);var turned=FinistArrow.steer(v,new Vec3(1,0,1));double degrees=Math.toDegrees(Math.acos(v.normalize().dot(turned.normalize())));t.assertTrue(Math.abs(degrees-6)<.001&&Math.abs(turned.length()-3.6)<1E-6,"turn limit");t.assertTrue(FinistArrow.steer(v,new Vec3(-1,0,0)).equals(v),"behind retarget");var a=new FinistArrow(actor(t),t.getLevel(),new ItemStack(FinistItems.BOW.get()));UUID id=UUID.randomUUID();a.guide(id);var n=new CompoundTag();a.saveWithoutId(n);var b=ModEntities.FINIST_ARROW.get().create(t.getLevel());b.load(n);t.assertTrue(id.equals(b.guide()),"guide persistence");t.succeed();
 }
 @GameTest(template="empty") public static void serverInteractionBoundsAndMalformedActions(GameTestHelper t)throws Exception{
  var p=actor(t);var w=wolf(t,p);t.assertTrue(!GreyWolfStory.action(p,w,-1,2)&&!GreyWolfStory.action(p,w,999,2)&&!GreyWolfStory.action(p,w,0,999),"invalid action");p.moveTo(w.position().add(0,0,9));t.assertTrue(!GreyWolfStory.action(p,w,0,0),"remote action");p.moveTo(w.position().add(0,0,2));p.setGameMode(GameType.SPECTATOR);t.assertTrue(!GreyWolfStory.action(p,w,0,0),"spectator");t.succeed();
 }
 private static net.minecraft.world.entity.monster.Vindicator enemy(GameTestHelper t,ServerPlayer p){var e=EntityType.VINDICATOR.create(t.getLevel());e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);e.setHealth(100);e.moveTo(p.position().add(0,0,5));e.setNoGravity(true);t.getLevel().addFreshEntity(e);return e;}
 private static void impact(AbstractArrow arrow,LivingEntity target)throws Exception{var m=AbstractArrow.class.getDeclaredMethod("onHitEntity",EntityHitResult.class);m.setAccessible(true);m.invoke(arrow,new EntityHitResult(target));}
 @GameTest(template="empty") public static void nativeMagicMultiplierMarkAndSafePolarity(GameTestHelper t)throws Exception{
  var p=actor(t);equip(p,"belt",FinistItems.QUIVER.get());var bow=new ItemStack(FinistItems.BOW.get());var e=enemy(t,p);var a=shot(t,p,bow);a.setCritArrow(false);a.setDeltaMovement(0,0,3.6);impact(a,e);float damage=100-e.getHealth();t.assertTrue(Math.abs(damage-16.5)<.001,"exact native x1.5 damage="+damage);t.assertTrue(e.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS)&&FinistMarks.target(p)==e,"effect/mark");t.assertTrue(PathData.data(p).getCompound("FinistMark").getLong("Until")==GreyPackRing.now(p)+1200,"mark TTL");a=shot(t,p,bow);t.assertTrue(a instanceof FinistArrow&&((FinistArrow)a).guide().equals(e.getUUID()),"follow-up guide");var undead=EntityType.ZOMBIE.create(t.getLevel());undead.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);undead.setHealth(100);undead.moveTo(p.position().add(0,0,7));p.setShiftKeyDown(true);a=shot(t,p,bow);a.setCritArrow(false);a.setDeltaMovement(0,0,3.6);impact(a,undead);t.assertTrue(undead.getHealth()<84&&undead.isInvertedHealAndHarm()&&!undead.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),"undead healed or wrong status "+undead.getHealth());t.succeed();
 }
 @GameTest(template="empty") public static void incidentalCollisionIsNormalAndManualRetarget(GameTestHelper t)throws Exception{
  var p=actor(t);equip(p,"belt",FinistItems.QUIVER.get());var bow=new ItemStack(FinistItems.BOW.get());p.setItemSlot(EquipmentSlot.MAINHAND,bow);var first=enemy(t,p);var second=enemy(t,p);second.moveTo(p.position().add(2,0,5));FinistMarks.hit(p,first,true);var a=shot(t,p,bow);a.setCritArrow(false);a.setDeltaMovement(0,0,3.6);impact(a,second);t.assertTrue(Math.abs(100-second.getHealth()-11)<.001&&!second.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS)&&FinistMarks.target(p)==first,"incidental enhancement/retarget");p.setShiftKeyDown(true);a=shot(t,p,bow);a.setCritArrow(false);a.setDeltaMovement(0,0,3.6);second.invulnerableTime=0;impact(a,second);t.assertTrue(FinistMarks.target(p)==second,"manual retarget failed");second.discard();t.assertTrue(FinistMarks.target(p)==null,"unloaded mark remains");t.succeed();
 }
 @GameTest(template="empty") public static void nativeProjectileStoneCollision(GameTestHelper t){
  var p=actor(t);var a=new FinistArrow(p,t.getLevel(),new ItemStack(FinistItems.BOW.get()));a.moveTo(p.position().add(0,.8,0));a.setDeltaMovement(0,0,3.6);var wall=p.blockPosition().offset(0,0,2);for(int y=0;y<4;y++)t.getLevel().setBlockAndUpdate(wall.above(y),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());t.getLevel().addFreshEntity(a);a.tick();var n=new CompoundTag();a.saveWithoutId(n);t.assertTrue(a.getZ()<wall.getZ()+.1&&n.getBoolean("inGround"),"stone collision ignored "+a.position());t.succeed();
 }
 @GameTest(template="empty") public static void nativeEnchantAndRunicAnvilPreserveWeapon(GameTestHelper t){
  var p=actor(t);var bow=new ItemStack(FinistItems.BOW.get());var ench=p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.POWER);t.assertTrue(ench.value().isSupportedItem(bow),"Power support");bow.enchant(ench,3);bow.setDamageValue(17);bow.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("FinistProbe"));Runes.write(bow,2,List.of());var inv=new SimpleContainer(2);inv.setItem(0,bow);String compatible=RuneBalance.DEFINITIONS.stream().filter(d->d.tier()==2&&Runes.compatible(bow,d.id())).map(d->d.id()).findFirst().orElseThrow();inv.setItem(1,new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","rune_"+compatible))));var preview=Runes.preview(inv,1);t.assertTrue(!preview.isEmpty()&&Runes.has(preview,compatible)&&preview.getDamageValue()==17&&preview.getEnchantments().getLevel(ench)==3&&preview.getHoverName().getString().equals("FinistProbe"),"anvil lost data");p.setItemSlot(EquipmentSlot.MAINHAND,bow);var e=enemy(t,p);var a=shot(t,p,bow);a.setCritArrow(false);a.setDeltaMovement(0,0,3.6);try{impact(a,e);}catch(Exception ex){throw new RuntimeException(ex);}t.assertTrue(100-e.getHealth()>11,"Power had no native effect");t.succeed();
 }

 @GameTest(template="empty") public static void nativeBoundLikhoDeathAndUnexpectedRemoval(GameTestHelper t){
  var p=actor(t);active(p,2);var records=org.slavicmyths.hunt.HuntRecords.get(t.getLevel());var boss=ModEntities.LIKHO_ONE_EYED.get().create(t.getLevel());boss.moveTo(p.position().add(2,0,0));boss.encounter="story_native_"+UUID.randomUUID();var encounter=new org.slavicmyths.hunt.HuntRecords.Boss(boss.encounter,org.slavicmyths.hunt.BossKind.LIKHO,boss.blockPosition(),false);encounter.target=boss.getUUID();encounter.active=true;records.bosses.put(encounter.key,encounter);var q=GreyWolfStory.quest(p,2);q.putString("BossKey",encounter.key);q.putUUID("Target",boss.getUUID());t.getLevel().addFreshEntity(boss);boss.discard();t.assertTrue(!encounter.active&&GreyWolfStory.stage(p,2)==GreyWolfStory.Stage.ACTIVE,"discard credited or encounter stuck");GreyWolfStory.data(p).putLong("WolfHome",boss.blockPosition().offset(-1250,0,0).asLong());GreyWolfStory.refreshTarget(p);t.assertTrue(q.getString("BossKey").isEmpty(),"discard did not rebind");records.bosses.remove(encounter.key);
  boss=ModEntities.LIKHO_ONE_EYED.get().create(t.getLevel());boss.moveTo(p.position().add(2,0,0));boss.encounter="story_native_"+UUID.randomUUID();encounter=new org.slavicmyths.hunt.HuntRecords.Boss(boss.encounter,org.slavicmyths.hunt.BossKind.LIKHO,boss.blockPosition(),false);encounter.target=boss.getUUID();encounter.active=true;records.bosses.put(encounter.key,encounter);q.putString("BossKey",encounter.key);q.putUUID("Target",boss.getUUID());boss.hurt(boss.damageSources().playerAttack(p),10000);t.assertTrue(!encounter.active&&GreyWolfStory.stage(p,2)==GreyWolfStory.Stage.REWARD_READY,"real bound death not credited");records.bosses.remove(encounter.key);t.succeed();
 }
 @GameTest(template="empty") public static void ownedSummonAndProjectileKillCredit(GameTestHelper t){
  var p=actor(t);active(p,0);var ally=ModEntities.FOREST_WOLF.get().create(t.getLevel());ally.getPersistentData().putBoolean("GreyPackAlly",true);ally.getPersistentData().putUUID("GreyPackOwner",p.getUUID());var b=ModEntities.BANDIT_FIGHTER.get().create(t.getLevel());b.moveTo(p.position().add(2,0,0));b.hurt(b.damageSources().mobAttack(ally),10000);t.assertTrue(GreyWolfStory.quest(p,0).getInt("Progress")==1,"owned ally attribution");b=ModEntities.BANDIT_FIGHTER.get().create(t.getLevel());b.moveTo(p.position().add(2,0,0));var arrow=new Arrow(t.getLevel(),p,new ItemStack(Items.ARROW),new ItemStack(Items.BOW));b.hurt(b.damageSources().arrow(arrow,p),10000);t.assertTrue(GreyWolfStory.quest(p,0).getInt("Progress")==2,"native projectile attribution");t.succeed();
 }

}
