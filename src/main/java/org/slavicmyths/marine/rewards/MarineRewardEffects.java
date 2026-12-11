package org.slavicmyths.marine.rewards;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.*;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.registry.ModEffects;
import static org.slavicmyths.marine.rewards.MarineBossRewards.wears;

@EventBusSubscriber(modid="slavicmyths")
public final class MarineRewardEffects {
    static final String PREFIX="SlavicMarineBossReward_", OWNER=PREFIX+"Owner", UNTIL=PREFIX+"Until";
    private static final Map<LivingEntity,Pressure> PRESSURE=new WeakHashMap<>();
    private static final Set<UUID> SECONDARY=new HashSet<>();
    private record Pressure(int amount,long last,UUID owner){}
    static long now(ServerPlayer p){return p.serverLevel().getGameTime();}
    static long clock(ServerPlayer p){return p.server.overworld().getGameTime();}
    static boolean active(ServerPlayer p){return p!=null&&p.isAlive()&&!p.isSpectator();}
    static boolean ready(ServerPlayer p,String id,int ticks){long now=clock(p);var n=p.getPersistentData();if(n.getLong(PREFIX+id)>now)return false;n.putLong(PREFIX+id,now+ticks);return true;}
    static boolean rune(ItemStack stack,String id){return MarineRewardRunes.supports(stack,id)&&Runes.has(stack,id);}
    static boolean hand(ServerPlayer p,String id){return rune(p.getMainHandItem(),id);}
    static boolean chest(ServerPlayer p,String id){return rune(p.getItemBySlot(EquipmentSlot.CHEST),id);}
    static boolean magic(DamageSource s){return s.is(DamageTypes.MAGIC)||s.is(DamageTypes.INDIRECT_MAGIC);}
    static boolean ranged(DamageSource s){return s.getDirectEntity() instanceof Projectile;}
    static boolean melee(DamageSource s){return s.is(DamageTypes.PLAYER_ATTACK)&&s.getDirectEntity() instanceof ServerPlayer;}
    static boolean harmful(LivingEntity t){return t.getActiveEffects().stream().anyMatch(x->x.getEffect().value().getCategory()==MobEffectCategory.HARMFUL);}
    static boolean hostile(ServerPlayer p,LivingEntity t){return t!=p&&t.isAlive()&&CombatTargeting.canAttack(p,t)&&!(t instanceof ServerPlayer other&&!p.canHarmPlayer(other));}
    static boolean infected(LivingEntity t){String id=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(t.getType()).getPath();return t.hasEffect(ModEffects.MOROVA_PLAGUE)||id.startsWith("mor_")||id.startsWith("morovoy_");}
    static ServerPlayer owner(LivingEntity mob){
        if(!(mob.level() instanceof ServerLevel w)||mob instanceof ServerPlayer)return null;
        var data=mob.getPersistentData();
        for(String k:List.of(OWNER,"MageSummonOwner","SlavicViySummonOwner","SlavicGuardianOwner","MilitiaAccessoryOwner","BadlandsPlayerOwner","GreyPackOwner"))
            if(data.hasUUID(k))return w.getServer().getPlayerList().getPlayer(data.getUUID(k));
        if(mob instanceof net.minecraft.world.entity.TamableAnimal)return null;
        var id=CombatTargeting.affiliation(mob);
        return id==null?null:w.getServer().getPlayerList().getPlayer(id);
    }
    private static void mod(ServerPlayer p,net.minecraft.core.Holder<Attribute> attr,String name,double amount,AttributeModifier.Operation op){
        var a=p.getAttribute(attr);if(a==null)return;
        var id=ResourceLocation.fromNamespaceAndPath("slavicmyths","marine_reward_"+name);
        var old=a.getModifier(id);if(old!=null&&old.amount()==amount)return;
        if(old!=null)a.removeModifier(id);
        if(amount!=0)a.addTransientModifier(new AttributeModifier(id,amount,op));
    }
    private static void apply(ServerPlayer p,boolean on){
        var add=AttributeModifier.Operation.ADD_VALUE;var mult=AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        mod(p,Attributes.MAX_HEALTH,"captain_hp",on&&wears(p,"captain_signet")?5:0,add);
        mod(p,Attributes.MAX_HEALTH,"kindred_hp",on&&wears(p,"kindred_souls_amulet")?12:0,add);
        mod(p,Attributes.MAX_HEALTH,"depth_hp",on&&wears(p,"mor_depths_heart")?16:0,add);
        mod(p,Attributes.ENTITY_INTERACTION_RANGE,"boarding_reach",on&&wears(p,"boarding_belt")?1:0,add);
        boolean rage=on&&wears(p,"kindred_souls_amulet")&&p.getPersistentData().getLong(PREFIX+"RageUntil")>clock(p);
        mod(p,Attributes.MOVEMENT_SPEED,"rage_move",rage?.20:0,mult);
        mod(p,Attributes.ATTACK_SPEED,"rage_attack",rage?.15:0,mult);
        if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        if(!active(p)){apply(p,false);return;}
        var data=p.getPersistentData();long now=clock(p);
        if(p.isSprinting())data.putLong(PREFIX+"Sprint",now+20);
        if(wears(p,"kindred_souls_amulet")&&p.getHealth()<=p.getMaxHealth()*.30F&&ready(p,"Rage",2400))data.putLong(PREFIX+"RageUntil",now+240);
        if(chest(p,"abyss_shell_iv")&&p.getHealth()<=p.getMaxHealth()*.25F&&ready(p,"Shell",1800))data.putLong(PREFIX+"ShellUntil",now+120);
        apply(p,true);
        if(p.tickCount%20==0&&p.isInWaterOrBubble()&&wears(p,"sunken_kingdom_eye")){
            for(var mob:p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(24),t->t.isAlive()&&t.isInWaterOrBubble()&&CombatTargeting.isHostileTo(p,t)&&t.distanceToSqr(p)<=576))
                if(!mob.hasEffect(MobEffects.GLOWING))mob.addEffect(new MobEffectInstance(MobEffects.GLOWING,25,0,false,false),p);
        }
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)apply(p,false);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p)apply(p,active(p));}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)apply(p,active(p));}
    @SubscribeEvent public static void knock(LivingKnockBackEvent e){if(e.getEntity() instanceof ServerPlayer p&&wears(p,"boarding_belt"))e.setStrength(e.getStrength()*.5F);}
    @SubscribeEvent public static void effect(MobEffectEvent.Added e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!wears(p,"dead_sea_earrings"))return;
        var effect=e.getEffectInstance();
        if(!effect.isInfiniteDuration()&&effect.getEffect().value().getCategory()==MobEffectCategory.HARMFUL)
            ((org.slavicmyths.equipment.mixin.GorynychEffectDuration)effect).slavicmyths$gorynychDuration(Math.max(1,(int)(effect.getDuration()*.75)));
    }
    public static boolean blink(ServerPlayer p){
        if(!active(p)||p.isPassenger()||p.getPersistentData().getLong(PREFIX+"Blink")>clock(p))return false;
        var w=p.serverLevel();var start=p.position();var look=p.getLookAngle();
        Vec3 dest=null;
        for(int i=1;i<=20;i++){
            Vec3 next=start.add(look.scale(i*.5));var box=p.getBoundingBox().move(next.subtract(start));
            if(!w.hasChunkAt(net.minecraft.core.BlockPos.containing(next))||!w.getWorldBorder().isWithinBounds(box)||!w.noCollision(p,box))break;
            dest=next;
        }
        if(dest==null||dest.distanceToSqr(start)<1)return false;
        if(!ready(p,"Blink",500))return false;
        p.teleportTo(dest.x,dest.y,dest.z);p.getCooldowns().addCooldown(MarineBossRewards.item("navigator_compass"),500);
        w.sendParticles(ParticleTypes.SOUL,p.getX(),p.getY()+1,p.getZ(),18,.4,.7,.4,.03);
        return true;
    }
    private static ItemStack weapon(ServerPlayer p,DamageSource source){
        if(source.getDirectEntity() instanceof AbstractArrow arrow){var stack=arrow.getWeaponItem();if(stack!=null&&!stack.isEmpty())return stack;}
        if(source.getDirectEntity() instanceof Projectile)return ItemStack.EMPTY;
        return p.getMainHandItem();
    }
    @SubscribeEvent public static void projectile(EntityJoinLevelEvent e){
        if(e.getLevel().isClientSide||!(e.getEntity() instanceof AbstractArrow arrow)||!(arrow.getOwner() instanceof ServerPlayer p))return;
        var stack=arrow.getWeaponItem();if(stack==null||stack.isEmpty()||!rune(stack,"ghost_trail_iii")||arrow.getPersistentData().getBoolean(PREFIX+"Trail"))return;
        arrow.getPersistentData().putBoolean(PREFIX+"Trail",true);arrow.setDeltaMovement(arrow.getDeltaMovement().scale(1.15));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void before(LivingDamageEvent.Pre e){
        var t=e.getEntity();var s=e.getSource();
        if(t.level().isClientSide||e.getNewDamage()<=0||s.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        float damage=e.getNewDamage();
        if(t instanceof ServerPlayer p&&active(p)){
            if(wears(p,"kindred_souls_amulet"))damage*=.90F;
            if(chest(p,"captain_resolve_iii")&&p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(8),x->x.isAlive()&&CombatTargeting.isHostileTo(p,x)&&x.distanceToSqr(p)<=64).size()>=3)damage*=.85F;
            if(chest(p,"abyss_shell_iv")&&p.getPersistentData().getLong(PREFIX+"ShellUntil")>clock(p))damage*=.65F;
            if(damage>=p.getHealth()&&s.getEntity() instanceof LivingEntity enemy&&wears(p,"fallen_crew_medallion")&&ready(p,"Medallion",6000)){
                damage=Math.max(0,p.getHealth()-1);summon(p,enemy);
            }
        }
        if(s.getEntity() instanceof ServerPlayer p&&active(p)&&hostile(p,t)&&!SECONDARY.contains(p.getUUID())){
            var w=weapon(p,s);
            if(magic(s)){
                if(wears(p,"lost_souls_necklace"))damage*=1.12F;
                if(wears(p,"drowned_king_crown"))damage*=1.15F;
                if(rune(w,"sunken_kingdom_iv")&&harmful(t))damage*=1.20F;
            }
            if(wears(p,"mor_depths_heart")&&infected(t))damage*=1.10F;
            if(wears(p,"kindred_souls_amulet")&&p.getPersistentData().getLong(PREFIX+"RageUntil")>clock(p))damage*=1.25F;
            if(melee(s)&&rune(w,"boarding_iii")&&p.getPersistentData().getLong(PREFIX+"Sprint")>clock(p)&&ready(p,"Boarding",120))damage*=1.20F;
            if(ranged(s)&&rune(w,"ghost_trail_iii"))damage*=1.10F;
            // A fifth hit adds its bonus to the original damage, avoiding invulnerability-frame loss.
            if((ranged(s)||magic(s))&&rune(w,"wandering_soul_iv")){
                int hits=p.getPersistentData().getInt(PREFIX+"SoulHits")+1;
                p.getPersistentData().putInt(PREFIX+"SoulHits",hits%5);
                if(hits%5==0){damage+=18;particles(p,t);}
            }
            if((melee(s)||ranged(s)||magic(s))&&rune(w,"depth_pressure_iv")){
                int amount=wears(p,"bottomless_pool_ring")?12:10;
                if(t instanceof ServerPlayer||t.getMaxHealth()>=300)amount=Math.max(1,amount/2);
                var old=PRESSURE.get(t);int pressure=old!=null&&now(p)-old.last()<=100&&old.owner().equals(p.getUUID())?old.amount():0;
                pressure+=amount;
                if(pressure>=100){damage+=t instanceof ServerPlayer||t.getMaxHealth()>=300?20:40;pressure=0;particles(p,t);}
                PRESSURE.put(t,new Pressure(pressure,now(p),p.getUUID()));
            }
        }else if(s.getEntity() instanceof LivingEntity mob){
            var p=owner(mob);
            if(active(p)&&p.level()==t.level()&&hostile(p,t)){
                if(wears(p,"captain_signet"))damage*=1.15F;
                if(wears(p,"drowned_king_crown"))damage*=1.20F;
                if(hand(p,"last_order_iv"))damage*=1.10F;
            }
        }
        if(damage!=e.getNewDamage())e.setNewDamage(damage);
    }
    @SubscribeEvent public static void after(LivingDamageEvent.Post e){
        var t=e.getEntity();var s=e.getSource();
        if(!(s.getEntity() instanceof ServerPlayer p)||!active(p)||e.getNewDamage()<=0||!hostile(p,t)||SECONDARY.contains(p.getUUID()))return;
        var w=weapon(p,s);
        if(ranged(s)&&rune(w,"drowned_iii")&&ready(p,"Drowned",160))t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,0),p);
        if((melee(s)||ranged(s)||magic(s))&&rune(w,"infected_waters_iii")&&ready(p,"Infect",160))t.addEffect(new MobEffectInstance(ModEffects.MOROVA_PLAGUE,100,0),p);
        if((melee(s)||ranged(s))&&rune(w,"abyss_absorption_iv")&&ready(p,"Absorption",40))p.heal(Math.min(4,e.getNewDamage()*.06F));
        var state=PRESSURE.get(t);
        if(state!=null&&state.owner().equals(p.getUUID())&&state.last()==now(p)&&state.amount()>=20){
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,state.amount()>=40?1:0),p);
            if(state.amount()>=60)t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,60,0),p);
            if(state.amount()>=80)t.addEffect(new MobEffectInstance(ModEffects.MOROVA_PLAGUE,60,1),p);
        }
    }
    private static void particles(ServerPlayer p,LivingEntity t){p.serverLevel().sendParticles(ParticleTypes.SOUL,t.getX(),t.getY()+t.getBbHeight()*.6,t.getZ(),14,.4,.5,.4,.025);}
    private static void summon(ServerPlayer p,LivingEntity target){
        var w=p.serverLevel();
        for(int i=0;i<2;i++){
            var mob=EntityType.DROWNED.create(w);if(mob==null)continue;
            double x=p.getX()+(i==0?-1.5:1.5),z=p.getZ();
            mob.setPos(x,p.getY(),z);
            if(!w.noCollision(mob)){mob.discard();continue;}
            mob.setNoAi(true);mob.setPersistenceRequired();
            mob.getPersistentData().putUUID(OWNER,p.getUUID());mob.getPersistentData().putLong(UNTIL,now(p)+300);
            mob.getPersistentData().putUUID(PREFIX+"Target",target.getUUID());mob.getPersistentData().putBoolean("ClassXpArtificial",true);
            w.addFreshEntity(mob);
        }
    }
    @SubscribeEvent public static void entityTick(EntityTickEvent.Post e){
        if(!(e.getEntity() instanceof Mob mob)||!(mob.level() instanceof ServerLevel w))return;
        var n=mob.getPersistentData();
        if(!n.getBoolean(PREFIX+"Extended")){
            for(String[] pair:new String[][]{{"MageSummonOwner","MageSummonUntil"},{"SlavicViySummonOwner","SlavicViySummonUntil"},{OWNER,UNTIL}}){
                if(n.hasUUID(pair[0])&&n.contains(pair[1])){
                    var p=w.getServer().getPlayerList().getPlayer(n.getUUID(pair[0]));
                    long duration=n.getLong(pair[1])-w.getGameTime();
                    if(active(p)&&p.level()==w&&hand(p,"last_order_iv")&&duration>0&&duration<=12000)n.putLong(pair[1],n.getLong(pair[1])+duration/4);
                    n.putBoolean(PREFIX+"Extended",true);break;
                }
            }
        }
        if(!n.hasUUID(OWNER))return;
        var p=owner(mob);if(!active(p)||p.level()!=w||w.getGameTime()>=n.getLong(UNTIL)||mob.distanceToSqr(p)>1024){mob.discard();return;}
        var entity=w.getEntity(n.getUUID(PREFIX+"Target"));
        if(!(entity instanceof LivingEntity t)||!hostile(p,t))return;
        Vec3 delta=t.position().subtract(mob.position());
        if(delta.lengthSqr()>4){Vec3 step=delta.normalize().scale(.20);mob.move(MoverType.SELF,step);}
        else if(mob.tickCount%20==0&&mob.hasLineOfSight(t)){mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);t.hurt(mob.damageSources().mobAttack(mob),8);}
    }
    @SubscribeEvent public static void noSummonLoot(LivingDropsEvent e){if(e.getEntity().getPersistentData().hasUUID(OWNER))e.getDrops().clear();}
    @SubscribeEvent public static void noSummonXp(LivingExperienceDropEvent e){if(e.getEntity().getPersistentData().hasUUID(OWNER))e.setDroppedExperience(0);}
    private MarineRewardEffects(){}
}
