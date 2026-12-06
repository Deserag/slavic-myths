package org.slavicmyths.content.accessories.winter;
import org.slavicmyths.content.accessories.winter.WinterAccessories;
import org.slavicmyths.winter.*;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.*;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;

@EventBusSubscriber(modid="slavicmyths")
public final class RegionalWinterAccessories {
    public record Spec(String id,String slot,Rarity rarity) {}
    public static final List<Spec> SPECS=List.of(
        new Spec("northern_traveler_headband","head",Rarity.UNCOMMON),
        new Spec("snow_tracker_belt","belt",Rarity.UNCOMMON),
        new Spec("winter_hunter_charm","charm",Rarity.UNCOMMON),
        new Spec("ice_crystal_necklace","necklace",Rarity.UNCOMMON),
        new Spec("auka_crown","head",Rarity.RARE),
        new Spec("gluheya_charm","charm",Rarity.RARE),
        new Spec("northern_beast_ring","ring",Rarity.RARE),
        new Spec("polar_vision_headband","head",Rarity.RARE),
        new Spec("ice_captain_charm","charm",Rarity.RARE),
        new Spec("absolute_zero_belt","belt",Rarity.EPIC),
        new Spec("ice_shatter_ring","ring",Rarity.EPIC),
        new Spec("eternal_winter_necklace","necklace",Rarity.EPIC));
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    private static final Map<String,String> TROPHIES=Map.of("auka","auka_crown","gluheya","gluheya_charm","northern_wolverine","northern_beast_ring","winter_owl","polar_vision_headband","ship_captain","ice_captain_charm");
    private static final Set<String> WINTER_MOBS=Set.of("auka","auka_bear","auka_white_wolf","northern_wolverine","winter_owl","winter_owl_spirit","ship_captain","gluheya","ice_queen","ice_queen_wolf","ice_queen_bear","ice_queen_owl","ice_queen_wolverine","ice_queen_golem","ice_queen_large_golem","ice_queen_melee_copy","ice_queen_ranged_copy","morozko","morozko_ice_double","karachun","karachun_raven");
    private static final Set<String> COLD=Set.of("winter_frostbite","winter_weapon_skill","winter_silence_blade","morozko_frost","morozko_icicle_damage","morozko_aura","morozko_stream","auka_frost_blood","auka_frost","winter_accessory_wave","winter_accessory_shatter");
    private static final Set<String> PAIRS=Set.of("ice_captain_axes","snow_wanderer_hammers","silence_blades","northern_beast_claws");
    private static final String P="RegionalWinter",SILENCE=P+"SilenceUntil";
    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean wears(LivingEntity e,String id){return e.isAlive()&&!e.isSpectator()&&!FolkAccessoryItem.equipped(e,item(id)).isEmpty();}
    private static long now(LivingEntity e){return e.level().getGameTime();}
    private static boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer);}
    private static boolean valid(ServerPlayer p,LivingEntity t){return eligible(p)&&p!=t&&CombatTargeting.canAttack(p,t)&&!CombatTargeting.sceneProtected(t);}
    private static boolean hostile(ServerPlayer p,LivingEntity t){return valid(p,t)&&CombatTargeting.isHostileTo(p,t);}
    private static String type(DamageSource s){return s.typeHolder().unwrapKey().map(k->k.location().getPath()).orElse(s.getMsgId());}
    private static boolean cold(DamageSource s){return s.is(DamageTypeTags.IS_FREEZING)||COLD.contains(type(s));}
    private static boolean primary(DamageSource s){return s.getDirectEntity()!=null&&s.getEntity()!=null&&!s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)&&!Set.of("winter_frostbite","winter_accessory_wave","winter_accessory_shatter","reward_reflection","rune_echo","rune_execute","on_fire","thorns","cut","rare_bleeding","poison","wither").contains(type(s));}
    private static boolean skill(DamageSource s){return Set.of("winter_weapon_skill","winter_silence_blade","morozko_frost","morozko_icicle_damage","morozko_stream").contains(type(s));}
    private static boolean ready(ServerPlayer p,String key){return PathData.data(p).getLong(P+key)<=p.server.overworld().getGameTime();}
    private static void cd(ServerPlayer p,String key,int ticks){PathData.data(p).putLong(P+key,p.server.overworld().getGameTime()+ticks);}
    public static double scaleRadius(LivingEntity p,double base){return p instanceof ServerPlayer&&wears(p,"eternal_winter_necklace")?base*1.25:base;}
    public static boolean longShot(LivingEntity p){return p instanceof ServerPlayer&&wears(p,"eternal_winter_necklace");}
    public static int frostDuration(ServerPlayer p,int duration){return wears(p,"auka_crown")?(int)(duration*1.5):duration;}
    public static float frostDamage(ServerPlayer p,float damage){return wears(p,"auka_crown")?damage*1.35F:damage;}
    private static void speed(ServerPlayer p,String name,double value){
        var a=p.getAttribute(Attributes.MOVEMENT_SPEED);if(a==null)return;var k=ResourceLocation.fromNamespaceAndPath("slavicmyths",name);var old=a.getModifier(k);
        if(old!=null&&old.amount()==value)return;a.removeModifier(k);if(value!=0)a.addTransientModifier(new AttributeModifier(k,value,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    public static boolean snowSurface(LivingEntity p){var s=p.level().getBlockState(p.blockPosition().below());return s.is(Blocks.SNOW_BLOCK)||s.is(Blocks.POWDER_SNOW)||s.is(Blocks.ICE)||s.is(Blocks.PACKED_ICE)||s.is(Blocks.BLUE_ICE)||s.is(Blocks.FROSTED_ICE)||p.level().getBlockState(p.blockPosition()).is(Blocks.SNOW);}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        if(wears(p,"northern_traveler_headband"))p.setTicksFrozen(0);
        speed(p,"winter_tracker_speed",wears(p,"snow_tracker_belt")&&snowSurface(p)?.25:0);
        speed(p,"winter_beast_sprint",wears(p,"northern_beast_ring")&&p.isSprinting()?.20:0);
        if(wears(p,"polar_vision_headband")){
            if(!p.hasEffect(MobEffects.NIGHT_VISION)||p.getEffect(MobEffects.NIGHT_VISION).getDuration()<220)p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,240,0,false,false,false));
            if(!MobEffects.BLINDNESS.is(ClassControl.PROTECTED))p.removeEffect(MobEffects.BLINDNESS);
            if(!MobEffects.DARKNESS.is(ClassControl.PROTECTED))p.removeEffect(MobEffects.DARKNESS);
        }
    }
    public static boolean silenced(LivingEntity e){return e.getPersistentData().getLong(SILENCE)>now(e);}
    @SubscribeEvent public static void spell(EntityJoinLevelEvent e){
        if(!e.getLevel().isClientSide&&e.getEntity() instanceof Projectile shot&&shot.getOwner() instanceof LivingEntity caster&&silenced(caster)&&!(shot instanceof net.minecraft.world.entity.projectile.AbstractArrow))e.setCanceled(true);
    }
    @SubscribeEvent(priority=EventPriority.HIGH) public static void incoming(LivingIncomingDamageEvent e){
        var t=e.getEntity();var s=e.getSource();if(t.level().isClientSide||e.getAmount()<=0||s.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        if(s.getEntity() instanceof LivingEntity caster&&silenced(caster)&&(org.slavicmyths.content.accessories.EarlyAccessories.magic(s)||cold(s))){e.setCanceled(true);return;}
        float n=e.getAmount();
        if(t instanceof ServerPlayer p){
            if(wears(p,"northern_traveler_headband")&&s.is(DamageTypes.FREEZE)){e.setCanceled(true);return;}
            if(wears(p,"ice_crystal_necklace")&&cold(s))n*=.7F;
        }
        if(s.getEntity() instanceof ServerPlayer p&&valid(p,t)&&primary(s)){
            var id=BuiltInRegistries.ENTITY_TYPE.getKey(t.getType());if(wears(p,"winter_hunter_charm")&&id.getNamespace().equals("slavicmyths")&&WINTER_MOBS.contains(id.getPath()))n*=1.25F;
            ItemStack weapon=s.getDirectEntity() instanceof org.slavicmyths.combat.WeaponProjectile shot?shot.getItem():s.getDirectEntity()==p?p.getMainHandItem():ItemStack.EMPTY;
            String name=BuiltInRegistries.ITEM.getKey(weapon.getItem()).getPath();
            if(wears(p,"northern_beast_ring")&&(PAIRS.contains(name)||name.contains("claw")))n*=1.3F;
            if(wears(p,"ice_captain_charm")&&(weapon.getItem() instanceof AxeItem||name.endsWith("_axe")||name.endsWith("_axes")))n*=1.3F;
            if(wears(p,"eternal_winter_necklace")&&skill(s))n*=1.35F;
        }
        e.setAmount(n);
    }
    private static void burst(ServerPlayer p,LivingEntity center,double radius,float damage,String source,int stacks){
        org.slavicmyths.morozko.FrostVisuals.ring(p.serverLevel(),center.position(),radius,.15,32);
        for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,center.getBoundingBox().inflate(radius),x->(x==center?valid(p,x):hostile(p,x))&&x.distanceToSqr(center)<=radius*radius&&p.hasLineOfSight(x))){
            if(stacks>0)WinterAccessories.addStacks(p,t,120,stacks);
            t.hurt(MythDamageSources.periodic(source,p),damage);
        }
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void after(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0||e.getEntity().level().isClientSide||!primary(e.getSource()))return;
        var t=e.getEntity();var s=e.getSource();
        if(s.getEntity() instanceof ServerPlayer p&&valid(p,t)){
            if(wears(p,"gluheya_charm")&&ready(p,"Silence")&&CombatTargeting.canControl(p,t)&&!CombatTargeting.controlResistant(t)&&!t.getType().is(CombatTargeting.BOSS)&&p.getRandom().nextFloat()<.2F){
                t.getPersistentData().putLong(SILENCE,now(t)+80);cd(p,"Silence",400);
            }
            if(wears(p,"ice_shatter_ring")&&ready(p,"Shatter")&&WinterAccessories.stacks(t)>=5){cd(p,"Shatter",300);WinterAccessories.clearStacks(t);burst(p,t,3,20,"winter_accessory_shatter",0);}
        }
        if(t instanceof ServerPlayer p&&s.getEntity() instanceof LivingEntity enemy&&hostile(p,enemy)&&wears(p,"absolute_zero_belt")&&ready(p,"Wave")&&p.getRandom().nextFloat()<.2F){
            cd(p,"Wave",600);burst(p,p,5,10,"winter_accessory_wave",3);
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){
        if(!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||!p.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
        var t=e.getEntity();var id=BuiltInRegistries.ENTITY_TYPE.getKey(t.getType());
        if(!id.getNamespace().equals("slavicmyths")||CombatTargeting.affiliation(t)!=null)return;
        String reward=TROPHIES.get(id.getPath());if(reward!=null)e.getDrops().add(new ItemEntity(t.level(),t.getX(),t.getY(),t.getZ(),new ItemStack(item(reward))));
    }
    private RegionalWinterAccessories(){}
}
