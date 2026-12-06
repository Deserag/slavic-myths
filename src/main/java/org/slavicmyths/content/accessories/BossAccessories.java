package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.EarlyAccessories;
import org.slavicmyths.content.accessories.MilitiaAccessories;
import org.slavicmyths.content.accessories.*;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.rewards.RewardEvents;
import org.slavicmyths.rewards.RewardLedger;

/** Boss-trophy accessories: authoritative server effects, one effect per equipped item. */
@EventBusSubscriber(modid="slavicmyths")
public final class BossAccessories {
    public record Spec(String id,String slot,Rarity rarity) {}
    public static final List<Spec> SPECS=List.of(
        new Spec("crusher_ring","ring",Rarity.RARE),
        new Spec("suppression_charm","charm",Rarity.RARE),
        new Spec("commander_belt","belt",Rarity.RARE),
        new Spec("beast_essence_ring","ring",Rarity.RARE),
        new Spec("swamp_guard_necklace","necklace",Rarity.UNCOMMON),
        new Spec("mor_blood_ring","ring",Rarity.RARE),
        new Spec("corruption_necklace","necklace",Rarity.RARE),
        new Spec("morok_cloak","charm",Rarity.EPIC),
        new Spec("firebird_amulet","necklace",Rarity.EPIC),
        new Spec("three_elements_headband","head",Rarity.EPIC),
        new Spec("great_poloz_belt","belt",Rarity.EPIC));
    public static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    private static final String PREFIX="BossAccessory";
    private static final String BURN_OWNER=PREFIX+"BurnOwner",BURN_DOUBLE=PREFIX+"BurnDouble";
    private static final String COUNTER=PREFIX+"Counter",COUNTER_UNTIL=PREFIX+"CounterUntil";
    private record SuppressedHit(UUID player,DamageSource source){}
    private static final Map<LivingEntity,SuppressedHit> SUPPRESSED_HITS=new WeakHashMap<>();
    private static final Set<String> DOT=Set.of("cut","rare_bleeding","wolf_cut","bad_blood","morova_plague","death_mark","auka_frost_blood","wither","poison");
    private static final Set<String> COLD=Set.of("freeze","morozko_frost","morozko_aura","morozko_stream","morozko_mirror","morozko_icicle_damage","winter_frostbite","auka_frost");
    private static final Set<String> WIND=Set.of("wind","wind_gust","podvey_wind","wind_wave");
    private static final Set<String> WATER=Set.of("water","water_jet","water_magic","guardian_water","kupala_water");
    private static final Set<String> STORM=Set.of("lightning_bolt","lightningBolt","gorynych_storm","storm_strike","rune_lightning");
    private static final Set<String> MOR=Set.of("gorynych_mor","serpent_hill_mor","mor_bolt","mor_block","morova_plague");
    private static ResourceLocation key(String s){return ResourceLocation.fromNamespaceAndPath("slavicmyths",s);}
    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean wears(LivingEntity p,String id){return p instanceof ServerPlayer player&&player.isAlive()&&!player.isSpectator()&&!FolkAccessoryItem.equipped(player,item(id)).isEmpty();}
    private static boolean eligible(ServerPlayer p){return p!=null&&p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer);}
    private static long now(ServerLevel l){return l.getServer().overworld().getGameTime();}
    private static long now(ServerPlayer p){return now(p.serverLevel());}
    private static net.minecraft.nbt.CompoundTag state(ServerPlayer p){return org.slavicmyths.rpg.PathData.data(p);}
    private static String type(DamageSource s){return s.typeHolder().unwrapKey().map(k->k.location().getPath()).orElse(s.getMsgId());}
    private static boolean valid(ServerPlayer p,LivingEntity target){return eligible(p)&&p!=target&&target.isAlive()&&p.level()==target.level()&&CombatTargeting.canAttack(p,target)&&!CombatTargeting.sceneProtected(target);}
    private static boolean attack(DamageSource s){return s.getEntity()!=null&&s.getDirectEntity()!=null&&!s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)&&!s.is(DamageTypes.THORNS)&&!DOT.contains(type(s))&&!s.is(DamageTypes.ON_FIRE)&&!s.is(DamageTypes.IN_FIRE)&&!Set.of("rune_execute","rune_cost","reward_reflection").contains(type(s));}
    public static boolean pierces(DamageSource s,LivingEntity target){return s.getEntity() instanceof ServerPlayer p&&valid(p,target)&&attack(s)&&wears(p,"crusher_ring");}
    public static MobEffectInstance incomingEffect(LivingEntity target,MobEffectInstance effect){
        if(!target.level().isClientSide&&wears(target,"swamp_guard_necklace")&&effect.getEffect()==MobEffects.MOVEMENT_SLOWDOWN&&!effect.isInfiniteDuration()&&effect.getDuration()>1)
            return new MobEffectInstance(effect.getEffect(),Math.max(1,effect.getDuration()/2),effect.getAmplifier(),effect.isAmbient(),effect.isVisible(),effect.showIcon());
        return effect;
    }
    private static void mod(LivingEntity target,Holder<Attribute> attribute,String id,double amount){
        var a=target.getAttribute(attribute);if(a==null)return;var k=key(id);var old=a.getModifier(k);
        if(old!=null&&Double.compare(old.amount(),amount)==0&&amount!=0)return;
        if(old!=null)a.removeModifier(k);if(amount!=0)a.addTransientModifier(new AttributeModifier(k,amount,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        boolean beast=eligible(p)&&wears(p,"beast_essence_ring")&&p.getHealth()<p.getMaxHealth()*.4F;
        mod(p,Attributes.MOVEMENT_SPEED,"boss_beast_speed",beast?.25:0);mod(p,Attributes.ATTACK_SPEED,"boss_beast_attack",beast?.30:0);
        if(!wears(p,"morok_cloak")||now(p)>=p.getPersistentData().getLong(COUNTER_UNTIL)){p.getPersistentData().remove(COUNTER);p.getPersistentData().remove(COUNTER_UNTIL);}
        if(!wears(p,"suppression_charm"))p.getPersistentData().remove(PREFIX+"Suppression");
        if(!wears(p,"three_elements_headband")){p.getPersistentData().remove(PREFIX+"ElementTarget");p.getPersistentData().remove(PREFIX+"Element");}
    }
    private static UUID summonOwner(LivingEntity mob){
        if(mob instanceof ServerPlayer)return null;var n=mob.getPersistentData();
        if(n.hasUUID(MilitiaAccessories.OWNER))return n.getUUID(MilitiaAccessories.OWNER);
        if(n.hasUUID("SlavicGuardianOwner"))return n.getUUID("SlavicGuardianOwner");
        if(mob instanceof TamableAnimal&&!n.hasUUID("GreyPackOwner"))return null;
        return CombatTargeting.affiliation(mob);
    }
    private static ServerPlayer playerOwner(LivingEntity mob){
        UUID id=summonOwner(mob);return id==null||!(mob.level() instanceof ServerLevel l)?null:l.getServer().getPlayerList().getPlayer(id);
    }
    private static boolean hostileSummon(ServerPlayer p,LivingEntity mob){
        if(!CombatTargeting.isHostileTo(p,mob)||CombatTargeting.sceneProtected(mob))return false;
        if(RewardEvents.ownedSummon(mob))return true;
        var id=summonOwner(mob);if(id==null||id.equals(p.getUUID()))return false;
        return p.serverLevel().getEntity(id) instanceof LivingEntity owner&&CombatTargeting.isHostileTo(p,owner);
    }
    @SubscribeEvent public static void summonTick(EntityTickEvent.Post e){
        if(!(e.getEntity() instanceof LivingEntity mob)||mob instanceof net.minecraft.world.entity.player.Player||!(mob.level() instanceof ServerLevel)||mob.tickCount%20!=0)return;
        var attribute=mob.getAttribute(Attributes.MAX_HEALTH);if(attribute==null)return;
        var old=attribute.getModifier(key("boss_commander_health"));var p=playerOwner(mob);
        boolean active=eligible(p)&&p.level()==mob.level()&&wears(p,"commander_belt");
        if(active==(old!=null))return;
        float fraction=mob.getHealth()/Math.max(1,mob.getMaxHealth());
        mod(mob,Attributes.MAX_HEALTH,"boss_commander_health",active?.30:0);
        if(mob.isAlive())mob.setHealth(Math.max(.01F,Math.min(mob.getMaxHealth(),fraction*mob.getMaxHealth())));
    }
    private static int harmful(LivingEntity t){int n=0;for(var effect:t.getActiveEffects())if(effect.getEffect().value().getCategory()==MobEffectCategory.HARMFUL)n++;return Math.min(4,n);}
    private static String element(DamageSource s){
        String id=type(s);
        if(s.is(DamageTypeTags.IS_FIRE))return "fire";
        if(s.is(DamageTypes.LIGHTNING_BOLT)||STORM.contains(id))return "storm";
        if(COLD.contains(id))return "cold";if(WIND.contains(id))return "wind";if(WATER.contains(id))return "water";if(MOR.contains(id))return "mor";
        return "";
    }
    private static String effectOwnerKey(String effect){return PREFIX+"Effect_"+effect;}
    @SubscribeEvent public static void applied(MobEffectEvent.Added e){
        if(!(e.getEntity().level() instanceof ServerLevel l))return;
        var instance=e.getEffectInstance();String id=instance.getEffect()==MobEffects.POISON?"poison":instance.getEffect()==MobEffects.WITHER?"wither":instance.getEffect().is(org.slavicmyths.registry.ModEffects.MOROVA_PLAGUE.getKey())?"plague":"";
        if(id.isEmpty())return;
        var old=e.getOldEffectInstance();if(old!=null&&old.getAmplifier()>instance.getAmplifier()||old!=null&&old.getAmplifier()==instance.getAmplifier()&&old.getDuration()>=instance.getDuration())return;
        Entity source=e.getEffectSource();if(source instanceof Projectile projectile)source=projectile.getOwner();
        var n=e.getEntity().getPersistentData();String k=effectOwnerKey(id);n.remove(k);n.remove(k+"Until");
        if(source instanceof ServerPlayer p&&valid(p,e.getEntity())&&wears(p,"mor_blood_ring")&&!instance.isInfiniteDuration()){
            n.putUUID(k,p.getUUID());n.putLong(k+"Until",now(l)+Math.max(0,instance.getDuration()));
        }
    }
    private static ServerPlayer tracked(LivingEntity target,String k){
        if(!(target.level() instanceof ServerLevel l))return null;var n=target.getPersistentData();
        if(!n.hasUUID(k)||now(l)>=n.getLong(k+"Until"))return null;
        var p=l.getServer().getPlayerList().getPlayer(n.getUUID(k));return valid(p,target)?p:null;
    }
    private static boolean poison(LivingEntity target,DamageSource s){return (s.is(DamageTypes.MAGIC)||s.is(net.neoforged.neoforge.common.NeoForgeMod.POISON_DAMAGE))&&s.getEntity()==null&&target.hasEffect(MobEffects.POISON);}
    private static boolean plague(LivingEntity target,DamageSource s){return s.is(DamageTypes.MAGIC)&&s.getEntity()==null&&target.hasEffect(org.slavicmyths.registry.ModEffects.MOROVA_PLAGUE);}
    private static ServerPlayer dotOwner(LivingEntity target,DamageSource s){
        if(s.is(DamageTypeTags.IS_FIRE)||s.is(DamageTypes.ON_FIRE))return null;
        if(s.getEntity() instanceof ServerPlayer p&&DOT.contains(type(s))&&valid(p,target))return p;
        if(poison(target,s)&&!plague(target,s))return tracked(target,effectOwnerKey("poison"));
        if(s.is(DamageTypes.WITHER)&&target.hasEffect(MobEffects.WITHER))return tracked(target,effectOwnerKey("wither"));
        if(plague(target,s)&&!poison(target,s))return tracked(target,effectOwnerKey("plague"));
        return null;
    }
    @SubscribeEvent(priority=EventPriority.NORMAL) public static void incoming(LivingIncomingDamageEvent e){
        var target=e.getEntity();if(!(target.level() instanceof ServerLevel)||e.getAmount()<=0||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        var s=e.getSource();float amount=e.getAmount();SUPPRESSED_HITS.remove(target);
        if(s.getEntity() instanceof ServerPlayer p&&valid(p,target)&&attack(s)){
            if(wears(p,"suppression_charm")){if(hostileSummon(p,target)){amount*=1.5F;SUPPRESSED_HITS.put(target,new SuppressedHit(p.getUUID(),s));}if(now(p)<p.getPersistentData().getLong(PREFIX+"Suppression"))amount*=1.2F;}
            if(wears(p,"corruption_necklace"))amount*=1F+.1F*harmful(target);
            var n=p.getPersistentData();String el=element(s);
            if(wears(p,"three_elements_headband")&&!el.isEmpty()&&n.hasUUID(PREFIX+"ElementTarget")&&n.getUUID(PREFIX+"ElementTarget").equals(target.getUUID())&&now(p)<n.getLong(PREFIX+"ElementUntil")&&!el.equals(n.getString(PREFIX+"Element")))amount*=1.4F;
        }else if(s.getEntity() instanceof LivingEntity mob&&attack(s)){
            var p=playerOwner(mob);if(valid(p,target)&&wears(p,"commander_belt"))amount*=1.25F;
        }
        var dot=dotOwner(target,s);if(dot!=null&&wears(dot,"mor_blood_ring"))amount*=1.4F;
        if(s.is(DamageTypes.ON_FIRE)&&target.getPersistentData().getBoolean(BURN_DOUBLE)){
            var p=tracked(target,BURN_OWNER);if(p!=null&&wears(p,"firebird_amulet"))amount*=2F;
        }
        if(wears(target,"swamp_guard_necklace")&&poison(target,s)&&!plague(target,s))amount*=.5F;
        e.setAmount(amount);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void finalDamage(LivingDamageEvent.Pre e){
        if(e.getNewDamage()<=0||!(e.getEntity().level() instanceof ServerLevel)||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        if(e.getSource().getEntity() instanceof ServerPlayer p&&valid(p,e.getEntity())&&EarlyAccessories.melee(e.getSource(),p)&&wears(p,"morok_cloak")){
            var n=p.getPersistentData();if(n.hasUUID(COUNTER)&&n.getUUID(COUNTER).equals(e.getEntity().getUUID())&&now(p)<n.getLong(COUNTER_UNTIL)){e.setNewDamage(e.getNewDamage()*1.5F);n.remove(COUNTER);n.remove(COUNTER_UNTIL);}
        }
        if(e.getEntity() instanceof ServerPlayer p&&eligible(p)&&wears(p,"great_poloz_belt")&&attack(e.getSource())&&e.getNewDamage()>p.getMaxHealth()*.25F&&now(p)>=state(p).getLong(PREFIX+"PolozReady")){
            e.setNewDamage(e.getNewDamage()*.5F);state(p).putLong(PREFIX+"PolozReady",now(p)+600);p.getCooldowns().addCooldown(item("great_poloz_belt"),600);
        }
    }
    private static boolean nativeIgnition(ServerPlayer p,DamageSource s){
        if(s.is(DamageTypeTags.IS_FIRE))return true;
        if(s.getDirectEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow)return arrow.isOnFire();
        if(s.getDirectEntity()!=p||!s.is(DamageTypes.PLAYER_ATTACK))return false;
        var enchant=p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.FIRE_ASPECT);
        return EnchantmentHelper.getItemEnchantmentLevel(enchant,p.getMainHandItem())>0;
    }
    private static void ignite(ServerPlayer p,LivingEntity target,DamageSource s){
        if(target.fireImmune()||target.hasEffect(MobEffects.FIRE_RESISTANCE)||target.isInWaterOrRain())return;
        var n=target.getPersistentData();boolean nativeFire=nativeIgnition(p,s);
        if(nativeFire){n.putUUID(BURN_OWNER,p.getUUID());n.putBoolean(BURN_DOUBLE,true);n.putLong(BURN_OWNER+"Until",now(p)+Math.max(80,target.getRemainingFireTicks()+160));}
        else if(!n.hasUUID(BURN_OWNER)||!n.getUUID(BURN_OWNER).equals(p.getUUID())||now(p)>=n.getLong(BURN_OWNER+"Until")){n.putUUID(BURN_OWNER,p.getUUID());n.putBoolean(BURN_DOUBLE,false);n.putLong(BURN_OWNER+"Until",now(p)+80);}
        target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(),80));
    }
    @SubscribeEvent public static void burnCleanup(EntityTickEvent.Post e){
        if(e.getEntity() instanceof LivingEntity t&&t.level() instanceof ServerLevel l&&t.getPersistentData().contains(BURN_OWNER)&&(!t.isOnFire()||now(l)>=t.getPersistentData().getLong(BURN_OWNER+"Until"))){var n=t.getPersistentData();n.remove(BURN_OWNER);n.remove(BURN_OWNER+"Until");n.remove(BURN_DOUBLE);}
    }
    public static Vec3 behind(ServerPlayer p,LivingEntity attacker){
        if(attacker.distanceToSqr(p)>144||CombatTargeting.bossMode(attacker)&&attacker.isMultipartEntity())return null;
        var l=p.serverLevel();var forward=attacker.getLookAngle().multiply(1,0,1).normalize();if(forward.lengthSqr()<.1)return null;
        double distance=Math.max(1.7,(attacker.getBbWidth()+p.getBbWidth())*.5+1);
        for(double offset:new double[]{0,.5,1})for(int y:new int[]{0,1,-1}){
            Vec3 to=attacker.position().subtract(forward.scale(distance+offset)).add(0,y,0);
            BlockPos pos=BlockPos.containing(to);
            if(!l.hasChunkAt(pos)||!l.getWorldBorder().isWithinBounds(pos)||!l.getFluidState(pos).isEmpty()||!l.getBlockState(pos.below()).isCollisionShapeFullBlock(l,pos.below())||!l.noCollision(p,p.getBoundingBox().move(to.subtract(p.position()))))continue;
            if(l.clip(new ClipContext(p.getEyePosition(),to.add(0,p.getEyeHeight(),0),ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,p)).getType()!=HitResult.Type.MISS)continue;
            return to;
        }return null;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void after(LivingDamageEvent.Post e){
        if(e.getEntity().isAlive())SUPPRESSED_HITS.remove(e.getEntity());
        if(e.getNewDamage()<=0||!(e.getEntity().level() instanceof ServerLevel)||!attack(e.getSource()))return;
        var s=e.getSource();var target=e.getEntity();
        if(s.getEntity() instanceof ServerPlayer p&&valid(p,target)){
            if(wears(p,"firebird_amulet"))ignite(p,target,s);
            String el=element(s);if(wears(p,"three_elements_headband")&&!el.isEmpty()){
                var n=p.getPersistentData();n.putUUID(PREFIX+"ElementTarget",target.getUUID());n.putString(PREFIX+"Element",el);n.putLong(PREFIX+"ElementUntil",now(p)+100);
            }
        }
        if(target instanceof ServerPlayer p&&eligible(p)&&wears(p,"morok_cloak")&&!RewardEvents.wears(p,"trophy_marinka_cloak")&&s.getEntity() instanceof LivingEntity enemy&&valid(p,enemy)&&CombatTargeting.isHostileTo(p,enemy)&&now(p)>=state(p).getLong(PREFIX+"BlinkReady")&&p.getRandom().nextFloat()<.25F){
            Vec3 to=behind(p,enemy);if(to==null)return;
            Vec3 look=enemy.position().subtract(to);float yaw=(float)(Mth.atan2(look.z,look.x)*180/Math.PI)-90;
            p.teleportTo(p.serverLevel(),to.x,to.y,to.z,yaw,0);
            state(p).putLong(PREFIX+"BlinkReady",now(p)+600);var n=p.getPersistentData();n.putUUID(COUNTER,enemy.getUUID());n.putLong(COUNTER_UNTIL,now(p)+100);
            p.getCooldowns().addCooldown(item("morok_cloak"),600);RewardEvents.fx(p,"trophy_marinka_blink");
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true) public static void death(LivingDeathEvent e){
        var hit=SUPPRESSED_HITS.remove(e.getEntity());
        if(e.isCanceled()||!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p))return;
        if(wears(p,"suppression_charm")&&hit!=null&&hit.player().equals(p.getUUID())&&hit.source()==e.getSource())p.getPersistentData().putLong(PREFIX+"Suppression",now(p)+160);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){
        if(!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||e.getEntity().level().isClientSide||!e.getEntity().level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
        var t=e.getEntity();String id=BuiltInRegistries.ENTITY_TYPE.getKey(t.getType()).getPath(),reward=null;
        if(id.equals("cursed_volkolak"))reward="beast_essence_ring";
        if(id.equals("bolotnik")&&t.getCustomName()!=null&&t.getCustomName().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents tr&&tr.getKey().equals("entity.slavicmyths.bolotnik_elite"))reward="swamp_guard_necklace";
        if(reward!=null)e.getDrops().add(new ItemEntity(t.level(),t.getX(),t.getY(),t.getZ(),new ItemStack(item(reward))));
    }
    /** Call from the existing personal victory/claim ledger, not raw mob death for story bosses. */
    public static void storyVictory(ServerPlayer p,int index){
        String reward=index==0?"crusher_ring":index==3?"suppression_charm":null;
        if(reward==null||!eligible(p)||RewardLedger.count(p,index)<=0)return;
        var n=RewardLedger.state(p);String flag=PREFIX+"Granted_"+reward;
        if(n.getBoolean(flag))return;
        n.putBoolean(flag,true);RewardLedger.get(p.serverLevel()).setDirty();
        var stack=new ItemStack(item(reward));if(!p.getInventory().add(stack))p.drop(stack,false);
    }
    private BossAccessories(){}
}
