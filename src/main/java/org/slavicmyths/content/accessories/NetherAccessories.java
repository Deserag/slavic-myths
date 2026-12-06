package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.*;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.combat.MythDamageSources;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.losthalls.ShadowDecoy;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;

@EventBusSubscriber(modid="slavicmyths")
public final class NetherAccessories {
    public record Spec(String id,String slot,Rarity rarity) {}
    public static final List<Spec> SPECS=List.of(
        new Spec("bone_spike_necklace","necklace",Rarity.UNCOMMON),
        new Spec("ash_headband","head",Rarity.UNCOMMON),
        new Spec("pekelnik_headband","head",Rarity.UNCOMMON),
        new Spec("salamander_belt","belt",Rarity.UNCOMMON),
        new Spec("whisper_necklace","necklace",Rarity.UNCOMMON),
        new Spec("spore_charm","charm",Rarity.UNCOMMON),
        new Spec("living_roots_belt","belt",Rarity.RARE),
        new Spec("absorbed_flame_necklace","necklace",Rarity.RARE),
        new Spec("volcanic_heart_ring","ring",Rarity.RARE),
        new Spec("four_faces_accessory_crown","head",Rarity.EPIC),
        new Spec("soul_eater_ring","ring",Rarity.EPIC),
        new Spec("devastation_charm","charm",Rarity.EPIC),
        new Spec("unyielding_crown","head",Rarity.EPIC));
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    private static final Map<String,String> DROPS=Map.of("bone_crawler","bone_spike_necklace","ash_spirit","ash_headband","pekelnik","pekelnik_headband","heat_salamander","salamander_belt","sheptun","whisper_necklace","griboshmyg","spore_charm");
    private static final Map<String,String> BOSSES=Map.of("guardian_head","living_roots_belt","zharenitsa_head","absorbed_flame_necklace","magma","volcanic_heart_ring","posten","four_faces_accessory_crown");
    private static final String P="NetherAccessory";
    private static final Set<String> SECONDARY=Set.of("reward_reflection","rune_echo","rune_execute","rune_cost","cut","rare_bleeding","wolf_cut","bad_blood","morova_plague","death_mark","auka_frost_blood","solar_burn","poison","wither","on_fire","in_fire","thorns","nether_accessory_blast");
    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()).fireResistant(),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static Item bossReward(String kind){String id=BOSSES.get(kind);return id==null?null:item(id);}
    public static boolean wears(LivingEntity e,String id){return e instanceof ServerPlayer p&&p.isAlive()&&!p.isSpectator()&&!FolkAccessoryItem.equipped(p,item(id)).isEmpty();}
    private static boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer);}
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    private static net.minecraft.nbt.CompoundTag state(ServerPlayer p){return PathData.data(p);}
    private static boolean ready(ServerPlayer p,String id){return state(p).getLong(P+id)<=now(p);}
    private static void cooldown(ServerPlayer p,String id,int ticks){state(p).putLong(P+id,now(p)+ticks);}
    private static boolean valid(ServerPlayer p,LivingEntity t){return eligible(p)&&p!=t&&t.isAlive()&&p.level()==t.level()&&CombatTargeting.canAttack(p,t)&&!CombatTargeting.sceneProtected(t);}
    private static boolean hostile(ServerPlayer p,LivingEntity t){return valid(p,t)&&CombatTargeting.isHostileTo(p,t);}
    private static boolean direct(DamageSource s){return s.getEntity()!=null&&s.getDirectEntity()!=null&&!SECONDARY.contains(s.typeHolder().unwrapKey().map(k->k.location().getPath()).orElse(s.getMsgId()))&&!s.is(DamageTypeTags.BYPASSES_INVULNERABILITY);}
    private static boolean hot(DamageSource s){return s.is(DamageTypes.LAVA)||s.is(DamageTypes.HOT_FLOOR);}
    public static MobEffectInstance incomingEffect(LivingEntity entity,MobEffectInstance effect){
        if(!(entity instanceof ServerPlayer p)||effect.isInfiniteDuration()||effect.getEffect().is(ClassControl.PROTECTED))return effect;
        double scale=1;
        if(wears(p,"ash_headband")&&effect.getEffect().value().getCategory()==MobEffectCategory.HARMFUL)scale=.7;
        if(wears(p,"spore_charm")&&effect.getEffect().value().getCategory()==MobEffectCategory.BENEFICIAL&&p.getUseItem().is(Items.POTION))scale=1.3;
        return scale==1?effect:new MobEffectInstance(effect.getEffect(),Math.max(1,(int)Math.ceil(effect.getDuration()*scale)),effect.getAmplifier(),effect.isAmbient(),effect.isVisible(),effect.showIcon());
    }
    @SubscribeEvent(priority=EventPriority.HIGH) public static void incoming(LivingIncomingDamageEvent e){
        if(e.getEntity().level().isClientSide||e.getAmount()<=0||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        var s=e.getSource();var target=e.getEntity();
        if(target instanceof ServerPlayer p&&wears(p,"salamander_belt")&&(hot(s)||s.is(DamageTypes.ON_FIRE)&&p.isInLava())){if(p.isInLava())p.clearFire();e.setCanceled(true);return;}
        if(s.getEntity() instanceof ServerPlayer p&&valid(p,target)&&direct(s)){
            float amount=e.getAmount();
            if(wears(p,"pekelnik_headband")&&target.isOnFire())amount*=1.2F;
            if(wears(p,"devastation_charm")&&target.getHealth()<target.getMaxHealth()*.2F)amount*=1.4F;
            if(wears(p,"soul_eater_ring")&&!ready(p,"SoulUntil"))amount*=1+.04F*Math.clamp(state(p).getInt(P+"Souls"),0,5);
            e.setAmount(amount);
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void pre(LivingDamageEvent.Pre e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!eligible(p)||e.getNewDamage()<=0||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        var s=e.getSource();
        if(direct(s)&&s.getEntity() instanceof LivingEntity enemy&&hostile(p,enemy)&&wears(p,"four_faces_accessory_crown")&&ready(p,"Faces")&&p.getRandom().nextFloat()<.15F){
            if(spawnDecoys(p)>0){cooldown(p,"Faces",1200);e.setNewDamage(0);return;}
        }
        if(wears(p,"absorbed_flame_necklace")&&s.is(DamageTypeTags.IS_FIRE)&&ready(p,"Flame")){
            float absorbed=e.getNewDamage()*.3F;e.setNewDamage(e.getNewDamage()-absorbed);cooldown(p,"Flame",100);p.heal(Math.min(4,absorbed));
        }
        if(wears(p,"unyielding_crown")&&!ready(p,"UnyieldingUntil"))e.setNewDamage(e.getNewDamage()*.6F);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void post(LivingDamageEvent.Post e){
        if(e.getEntity().level().isClientSide||e.getNewDamage()<=0||!direct(e.getSource()))return;
        var target=e.getEntity();var source=e.getSource();
        if(target instanceof ServerPlayer p&&source.getEntity() instanceof LivingEntity enemy&&hostile(p,enemy)){
            if(wears(p,"bone_spike_necklace"))enemy.hurt(MythDamageSources.periodic("reward_reflection",p),e.getNewDamage()*.15F);
            if(wears(p,"living_roots_belt")&&ready(p,"Roots")&&p.getRandom().nextFloat()<.2F){
                cooldown(p,"Roots",300);if(CombatTargeting.canControl(p,enemy)&&!CombatTargeting.controlResistant(enemy)&&!CombatTargeting.bossMode(enemy))ClassControl.apply(enemy,60,false);p.heal(2);
            }
        }
        if(source.getEntity() instanceof ServerPlayer p&&eligible(p)&&p!=target&&p.level()==target.level()&&CombatTargeting.canAttack(p,target)&&!CombatTargeting.sceneProtected(target)&&wears(p,"volcanic_heart_ring")){
            int count=state(p).getInt(P+"Hits")+1;state(p).putInt(P+"Hits",count>=5?0:count);
            if(count>=5){
                p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,target.getX(),target.getY()+.5,target.getZ(),25,.8,.5,.8,.03);
                for(var enemy:p.serverLevel().getEntitiesOfClass(LivingEntity.class,target.getBoundingBox().inflate(3),x->(x==target?valid(p,x):hostile(p,x))&&x.distanceToSqr(target)<=9))enemy.hurt(MythDamageSources.periodic("nether_accessory_blast",p),8);
            }
        }
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!eligible(p))return;
        if(wears(p,"salamander_belt")&&p.isInLava())p.clearFire();
        if(wears(p,"unyielding_crown")){
            if(p.getHealth()<p.getMaxHealth()*.25F&&ready(p,"Unyielding")){cooldown(p,"Unyielding",1800);cooldown(p,"UnyieldingUntil",160);}
            if(!ready(p,"UnyieldingUntil"))p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        }else state(p).remove(P+"UnyieldingUntil");
        if(!wears(p,"volcanic_heart_ring"))state(p).remove(P+"Hits");
        if(!wears(p,"soul_eater_ring")||ready(p,"SoulUntil")){state(p).remove(P+"Souls");state(p).remove(P+"SoulUntil");}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){
        if(e.isCanceled()||!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||!direct(e.getSource())||!wears(p,"soul_eater_ring")||!CombatTargeting.isHostileTo(p,e.getEntity())||CombatTargeting.sceneProtected(e.getEntity()))return;
        int previous=ready(p,"SoulUntil")?0:state(p).getInt(P+"Souls");state(p).putInt(P+"Souls",Math.min(5,previous+1));cooldown(p,"SoulUntil",400);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){
        if(!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||!p.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
        var key=BuiltInRegistries.ENTITY_TYPE.getKey(e.getEntity().getType());if(!key.getNamespace().equals("slavicmyths"))return;
        String reward=DROPS.get(key.getPath());if(reward!=null&&CombatTargeting.affiliation(e.getEntity())==null&&p.getRandom().nextFloat()<.04F){var t=e.getEntity();e.getDrops().add(new ItemEntity(t.level(),t.getX(),t.getY(),t.getZ(),new ItemStack(item(reward))));}
    }
    private static int spawnDecoys(ServerPlayer p){
        int count=0;var l=p.serverLevel();
        for(int i=0;i<12&&count<3;i++){double angle=i*Math.PI/6;Vec3 at=p.position().add(Math.cos(angle)*2.5,0,Math.sin(angle)*2.5);var feet=BlockPos.containing(at);var box=p.getBoundingBox().move(at.subtract(p.position()));
            if(!l.hasChunkAt(feet)||!l.getWorldBorder().isWithinBounds(feet)||!l.getFluidState(feet).isEmpty()||!l.getBlockState(feet.below()).isFaceSturdy(l,feet.below(),net.minecraft.core.Direction.UP)||!l.noCollision(p,box)||!l.getEntities(p,box).isEmpty())continue;
            var copy=ShadowDecoy.TYPE.get().create(l);if(copy==null)continue;copy.owner(p.getUUID());copy.accessoryDecoy();copy.moveTo(at.x,at.y,at.z,p.getYRot(),0);if(l.addFreshEntity(copy))count++;
        }
        return count;
    }
    @SubscribeEvent public static void target(LivingChangeTargetEvent e){
        if(!(e.getEntity() instanceof Mob mob)||!(e.getNewAboutToBeSetTarget() instanceof ServerPlayer p)||!hostile(p,mob)||!wears(p,"four_faces_accessory_crown"))return;
        var copies=p.serverLevel().getEntitiesOfClass(ShadowDecoy.class,mob.getBoundingBox().inflate(16),c->c.isAccessoryDecoy()&&p.getUUID().equals(c.owner())&&c.isAlive()&&mob.hasLineOfSight(c));
        if(!copies.isEmpty())e.setNewAboutToBeSetTarget(copies.get(mob.getRandom().nextInt(copies.size())));
    }
    private NetherAccessories(){}
}
