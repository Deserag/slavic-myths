package org.slavicmyths.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.combat.WeaponInputHandler.Action;
import org.slavicmyths.combat.abilities.LegendaryAbilityCatalog;
import org.slavicmyths.combat.abilities.LegendaryAbilityLookup;
import org.slavicmyths.combat.abilities.LegendaryAbilityTuning;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

/** Additional slots only. Existing weapon actions and their ledgers remain authoritative. */
@EventBusSubscriber(modid="slavicmyths")
public final class LegendaryExtraSkills {
    /**
     * Compatibility facade for existing server callers and exhaustive execution switches.
     * Metadata is owned only by LegendaryAbilityCatalog.
     */
    public enum Skill {
        LOMEYA(LegendaryAbilityCatalog.Skill.LOMEYA),
        NEVEYA(LegendaryAbilityCatalog.Skill.NEVEYA),
        SPEAR(LegendaryAbilityCatalog.Skill.SPEAR),
        AXE(LegendaryAbilityCatalog.Skill.AXE),
        POLOZ(LegendaryAbilityCatalog.Skill.POLOZ),
        KARACHUN(LegendaryAbilityCatalog.Skill.KARACHUN),
        PHARAOHKA(LegendaryAbilityCatalog.Skill.PHARAOHKA),
        ANCHOR(LegendaryAbilityCatalog.Skill.ANCHOR),
        HARPOON(LegendaryAbilityCatalog.Skill.HARPOON),
        ASHEN_ARC(LegendaryAbilityCatalog.Skill.ASHEN_ARC),
        ASHEN_CUT(LegendaryAbilityCatalog.Skill.ASHEN_CUT),
        TUGARIN_CROSS(LegendaryAbilityCatalog.Skill.TUGARIN_CROSS),
        TUGARIN_THRUST(LegendaryAbilityCatalog.Skill.TUGARIN_THRUST),
        OSTROGA_SWEEP(LegendaryAbilityCatalog.Skill.OSTROGA_SWEEP),
        OSTROGA_SEAL(LegendaryAbilityCatalog.Skill.OSTROGA_SEAL),
        SHADOW_VEIL(LegendaryAbilityCatalog.Skill.SHADOW_VEIL),
        VOLCANIC_LASH(LegendaryAbilityCatalog.Skill.VOLCANIC_LASH),
        INFERNAL_QUICK(LegendaryAbilityCatalog.Skill.INFERNAL_QUICK),
        EMPOWERED_QUICK(LegendaryAbilityCatalog.Skill.EMPOWERED_QUICK);

        public final String weapon, icon, description;
        public final Action action;
        public final int cooldown, wear;
        private final LegendaryAbilityCatalog.Skill definition;

        Skill(LegendaryAbilityCatalog.Skill definition) {
            this.definition = definition;
            this.weapon = definition.weapon;
            this.icon = definition.icon;
            this.description = definition.description;
            this.action = Action.valueOf(definition.input.name());
            this.cooldown = definition.cooldown;
            this.wear = definition.wear;
        }

        public String key() {
            return definition.key();
        }

        public String label() {
            return definition.label();
        }

        public Component tooltip() {
            return Component.translatableWithFallback(definition.translationKey(), definition.tooltipFallback());
        }
    }
    private static final Map<String,List<Skill>> BY_WEAPON=Arrays.stream(Skill.values()).collect(
        Collectors.groupingBy(s->s.weapon,Collectors.toUnmodifiableList()));
    public static List<Skill> skills(ItemStack stack) {
        var definitions = LegendaryAbilityLookup.skills(stack);
        return definitions.isEmpty() ? List.of() : BY_WEAPON.getOrDefault(definitions.getFirst().weapon, List.of());
    }

    public static Skill skill(ItemStack stack, Action action) {
        var definition = LegendaryAbilityLookup.skill(stack, action == null ? null : action.spec());
        return definition == null ? null : Skill.valueOf(definition.name());
    }
    public static boolean supports(ItemStack stack,Action action){return skill(stack,action)!=null;}
    public static long remaining(CompoundTag tag,Skill s,long now){return s.definition.remaining(tag.getLong(s.key()),now);}
    private static boolean control(ServerPlayer p,LivingEntity t){
        return CombatTargeting.canControl(p,t)&&!CombatTargeting.controlResistant(t);
    }
    private static boolean legal(ServerPlayer p,LivingEntity t){
        return CombatTargeting.canAttack(p,t,CombatTargeting.Context.AREA)&&p.hasLineOfSight(t);
    }
    private record RayHit(LivingEntity target,double distance) {}
    private static List<LivingEntity> line(ServerPlayer p,double range,int limit){
        Vec3 eye=p.getEyePosition(),end=eye.add(p.getLookAngle().scale(range));
        var wall=p.serverLevel().clip(new ClipContext(eye,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        if(wall.getType()!=HitResult.Type.MISS)end=wall.getLocation();
        List<RayHit> hits=new ArrayList<>();
        for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(eye,end).inflate(1),e->legal(p,e))){
            var box=t.getBoundingBox().inflate(.35);
            if(box.contains(eye)){hits.add(new RayHit(t,0));continue;}
            var crossing=box.clip(eye,end);
            if(crossing.isPresent())hits.add(new RayHit(t,eye.distanceToSqr(crossing.get())));
        }
        return hits.stream().sorted(Comparator.comparingDouble(RayHit::distance)).limit(limit).map(RayHit::target).toList();
    }
    private static List<LivingEntity> cone(ServerPlayer p,double radius,double dot,int limit){
        Vec3 look=p.getLookAngle().multiply(1,0,1).normalize();
        if(look.lengthSqr()<.01)return List.of();
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(radius,2,radius),t->{
            if(!legal(p,t))return false;
            Vec3 delta=t.position().subtract(p.position());
            Vec3 horizontal=delta.multiply(1,0,1);
            return delta.lengthSqr()<=radius*radius&&(horizontal.lengthSqr()<.01||look.dot(horizontal.normalize())>=dot);
        }).stream().sorted(Comparator.comparingDouble(t->p.distanceToSqr(t))).limit(limit).toList();
    }
    private static boolean hit(ServerPlayer p,LivingEntity t,float damage,SimpleParticleType particle){
        if(!legal(p,t)||!t.hurt(MythDamageSources.caused("reward_sweep",p),damage))return false;
        p.serverLevel().sendParticles(particle,t.getX(),t.getY()+t.getBbHeight()*.5,t.getZ(),16,.3,.4,.3,.03);
        return true;
    }
    private static void ignite(LivingEntity t,int ticks){
        if(!t.fireImmune()&&!t.hasEffect(MobEffects.FIRE_RESISTANCE))
            t.setRemainingFireTicks(Math.max(t.getRemainingFireTicks(),ticks));
    }
    private static List<LivingEntity> ring(ServerPlayer p,double radius,int limit){
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(radius),
            t->legal(p,t)&&p.distanceToSqr(t)<=radius*radius).stream()
            .sorted(Comparator.comparingDouble(t->p.distanceToSqr(t))).limit(limit).toList();
    }
    private static void effect(ServerPlayer p,SimpleParticleType particle){
        p.serverLevel().sendParticles(particle,p.getX(),p.getY()+1,p.getZ(),28,.6,.55,.6,.035);
    }
    public static void cast(ServerPlayer p,ItemStack held,Action action){
        Skill s=skill(held,action);
        if(s==null||held!=p.getMainHandItem()||!p.isAlive()||p.isSpectator()
                ||p.containerMenu!=p.inventoryMenu||p.isUsingItem())return;
        if(action.shifted()!=p.isShiftKeyDown())return;
        boolean paired=s.weapon.equals("lomeya_hammer")||s.weapon.equals("tugarin_sword");
        if((paired||s.weapon.equals("ashen_greatsword"))&&!p.getOffhandItem().isEmpty())return;
        if(s==Skill.KARACHUN&&p.getPersistentData().contains(org.slavicmyths.karachun.NightCombat.KEY))return;
        var state=PathData.data(p);
        long now=p.level().getGameTime();
        if(state.getLong(s.key())>now)return;
        if(s.wear>0&&held.isDamageableItem()&&!p.hasInfiniteMaterials()&&held.getMaxDamage()-held.getDamageValue()<s.wear)return;
        if(!apply(p,held,s,now))return;
        state.putLong(s.key(),now+org.slavicmyths.content.armor.end.EndArmorEffects.weaponCooldown(p,s.cooldown));
        sync(p,held);
        p.swing(InteractionHand.MAIN_HAND,true);
        if(paired)p.swing(InteractionHand.OFF_HAND,true);
        var sound=switch(s){
            case LOMEYA,AXE -> SoundEvents.ANVIL_LAND;
            case NEVEYA,KARACHUN -> SoundEvents.WITHER_SHOOT;
            case PHARAOHKA,HARPOON -> SoundEvents.TRIDENT_THROW.value();
            case ANCHOR,POLOZ,VOLCANIC_LASH -> SoundEvents.CHAIN_HIT;
            case OSTROGA_SWEEP,OSTROGA_SEAL -> SoundEvents.SOUL_ESCAPE.value();
            case SHADOW_VEIL -> SoundEvents.ENDERMAN_TELEPORT;
            case INFERNAL_QUICK,EMPOWERED_QUICK -> SoundEvents.ARROW_SHOOT;
            default -> SoundEvents.PLAYER_ATTACK_SWEEP;
        };
        p.playSound(sound,.7F,s==Skill.LOMEYA?.6F:1F);
        if(s.wear>0&&held.isDamageableItem()&&!p.hasInfiniteMaterials())held.hurtAndBreak(s.wear,p,EquipmentSlot.MAINHAND);
    }
    private static List<LivingEntity> line(ServerPlayer player, LegendaryAbilityTuning.LineStrike strike) {
        return line(player, strike.range(), strike.targets());
    }

    private static List<LivingEntity> cone(ServerPlayer player, LegendaryAbilityTuning.ConeStrike strike) {
        return cone(player, strike.radius(), strike.dot(), strike.targets());
    }

    private static MobEffectInstance timed(Holder<MobEffect> effect, LegendaryAbilityTuning.TimedEffect timing) {
        return new MobEffectInstance(effect, timing.ticks(), timing.amplifier());
    }

    private static boolean apply(ServerPlayer p,ItemStack held,Skill s,long now){
        switch(s){
            case LOMEYA -> {
                var strike = LegendaryAbilityTuning.LOMEYA_STRIKE;
                boolean success=false;
                for(var t:cone(p,strike))if(hit(p,t,strike.damage(),ParticleTypes.SOUL)){
                    if(control(p,t))t.knockback(LegendaryAbilityTuning.LOMEYA_KNOCKBACK,p.getX()-t.getX(),p.getZ()-t.getZ());
                    success=true;
                }
                if(success)effect(p,ParticleTypes.CRIT);
                return success;
            }
            case NEVEYA -> {
                var strike = LegendaryAbilityTuning.NEVEYA_STRIKE;
                var targets=line(p,strike);if(targets.isEmpty())return false;
                var t=targets.get(0);var n=t.getPersistentData();
                boolean marked=n.getLong("SlavicNeveyaMarkedUntil")>now&&n.hasUUID("SlavicNeveyaMarkOwner")
                    &&n.getUUID("SlavicNeveyaMarkOwner").equals(p.getUUID());
                if(!hit(p,t,marked?LegendaryAbilityTuning.NEVEYA_MARKED_DAMAGE:strike.damage(),ParticleTypes.SOUL_FIRE_FLAME))return false;
                if(marked){n.remove("SlavicNeveyaMarkedUntil");n.remove("SlavicNeveyaMarkOwner");}
                return true;
            }
            case SPEAR, HARPOON -> {
                var strike = s == Skill.SPEAR ? LegendaryAbilityTuning.SPEAR_STRIKE : LegendaryAbilityTuning.HARPOON_STRIKE;
                boolean success=false;
                for(var t:line(p,strike))
                    success|=hit(p,t,strike.damage(),s==Skill.SPEAR?ParticleTypes.SOUL:ParticleTypes.SPLASH);
                return success;
            }
            case AXE -> {
                p.addEffect(timed(MobEffects.ABSORPTION,LegendaryAbilityTuning.AXE_ABSORPTION));
                effect(p,ParticleTypes.SOUL);return true;
            }
            case POLOZ -> {
                var strike = LegendaryAbilityTuning.POLOZ_STRIKE;
                var targets=line(p,strike);if(targets.isEmpty())return false;
                var t=targets.get(0);if(!hit(p,t,strike.damage(),ParticleTypes.CRIT))return false;
                if(control(p,t)){Vec3 delta=p.position().subtract(t.position()).multiply(1,0,1).normalize();
                    var pull = LegendaryAbilityTuning.POLOZ_PULL;
                    t.push(delta.x*pull.horizontal(),pull.vertical(),delta.z*pull.horizontal());}
                return true;
            }
            case KARACHUN -> {
                p.addEffect(timed(MobEffects.MOVEMENT_SPEED,LegendaryAbilityTuning.KARACHUN_SPEED));
                p.addEffect(timed(MobEffects.DAMAGE_RESISTANCE,LegendaryAbilityTuning.KARACHUN_RESISTANCE));
                effect(p,ParticleTypes.SOUL_FIRE_FLAME);return true;
            }
            case PHARAOHKA -> {
                var strike = LegendaryAbilityTuning.PHARAOHKA_STRIKE;
                var targets=line(p,strike);if(targets.isEmpty())return false;
                var t=targets.get(0);if(!hit(p,t,strike.damage(),ParticleTypes.SPLASH))return false;
                if(control(p,t))t.addEffect(timed(MobEffects.MOVEMENT_SLOWDOWN,LegendaryAbilityTuning.PHARAOHKA_SLOW),p);
                return true;
            }
            case ANCHOR -> {
                p.addEffect(timed(MobEffects.DAMAGE_RESISTANCE,LegendaryAbilityTuning.ANCHOR_RESISTANCE));
                p.addEffect(timed(MobEffects.MOVEMENT_SLOWDOWN,LegendaryAbilityTuning.ANCHOR_SLOW));
                effect(p,ParticleTypes.SPLASH);return true;
            }
            case ASHEN_ARC -> {
                var strike = LegendaryAbilityTuning.ASHEN_ARC_STRIKE;
                boolean success=false;
                for(var t:cone(p,strike))if(hit(p,t,strike.damage(),ParticleTypes.FLAME)){
                    ignite(t,LegendaryAbilityTuning.ASHEN_ARC_FIRE_TICKS);success=true;
                }
                if(success)effect(p,ParticleTypes.ASH);
                return success;
            }
            case ASHEN_CUT -> {
                var strike = LegendaryAbilityTuning.ASHEN_CUT_STRIKE;
                var targets=line(p,strike);if(targets.isEmpty())return false;
                var t=targets.get(0);if(!hit(p,t,strike.damage(),ParticleTypes.FLAME))return false;
                ignite(t,LegendaryAbilityTuning.ASHEN_CUT_FIRE_TICKS);return true;
            }
            case TUGARIN_CROSS -> {
                var strike = LegendaryAbilityTuning.TUGARIN_CROSS_STRIKE;
                boolean success=false;
                for(var t:cone(p,strike))if(hit(p,t,strike.damage(),ParticleTypes.SWEEP_ATTACK)){
                    if(t.isAlive())RareBleedEffect.applyNativeLevel(p,t,LegendaryAbilityTuning.TUGARIN_BLEED_LEVEL);
                    success=true;
                }
                return success;
            }
            case TUGARIN_THRUST -> {
                var strike = LegendaryAbilityTuning.TUGARIN_THRUST_STRIKE;
                var targets=line(p,strike);if(targets.isEmpty())return false;
                var t=targets.get(0);if(!hit(p,t,strike.damage(),ParticleTypes.CRIT))return false;
                 if(t.isAlive())RareBleedEffect.applyNativeLevel(p,t,LegendaryAbilityTuning.TUGARIN_BLEED_LEVEL);
                if(control(p,t))t.addEffect(timed(MobEffects.MOVEMENT_SLOWDOWN,LegendaryAbilityTuning.TUGARIN_THRUST_SLOW),p);
                return true;
            }
            case OSTROGA_SWEEP -> {
                var strike = LegendaryAbilityTuning.OSTROGA_SWEEP_STRIKE;
                boolean success=false;
                for(var t:cone(p,strike))if(hit(p,t,strike.damage(),ParticleTypes.SOUL)){
                    if(control(p,t))t.knockback(LegendaryAbilityTuning.OSTROGA_SWEEP_KNOCKBACK,p.getX()-t.getX(),p.getZ()-t.getZ());
                    success=true;
                }
                if(success)effect(p,ParticleTypes.SOUL_FIRE_FLAME);
                return success;
            }
            case OSTROGA_SEAL -> {
                var strike = LegendaryAbilityTuning.OSTROGA_SEAL_STRIKE;
                var targets=line(p,strike);if(targets.isEmpty())return false;
                var t=targets.getFirst();
                boolean slowed=t.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
                if(!hit(p,t,strike.damage(),ParticleTypes.SOUL_FIRE_FLAME))return false;
                if(t.isAlive()&&control(p,t))t.addEffect(slowed
                    ?timed(MobEffects.WITHER,LegendaryAbilityTuning.OSTROGA_SEAL_WITHER)
                    :timed(MobEffects.MOVEMENT_SLOWDOWN,LegendaryAbilityTuning.OSTROGA_SEAL_SLOW),p);
                return true;
            }
            case SHADOW_VEIL -> {
                p.addEffect(timed(MobEffects.INVISIBILITY,LegendaryAbilityTuning.SHADOW_VEIL_INVISIBILITY));
                p.addEffect(timed(MobEffects.MOVEMENT_SPEED,LegendaryAbilityTuning.SHADOW_VEIL_SPEED));
                effect(p,ParticleTypes.SMOKE);return true;
            }
            case VOLCANIC_LASH -> {
                var strike = LegendaryAbilityTuning.VOLCANIC_LASH_STRIKE;
                var targets=line(p,strike);if(targets.isEmpty())return false;
                var t=targets.getFirst();if(!hit(p,t,strike.damage(),ParticleTypes.FLAME))return false;
                ignite(t,LegendaryAbilityTuning.VOLCANIC_LASH_FIRE_TICKS);
                if(control(p,t))t.knockback(LegendaryAbilityTuning.VOLCANIC_LASH_KNOCKBACK,p.getX()-t.getX(),p.getZ()-t.getZ());
                return true;
            }
            case INFERNAL_QUICK,EMPOWERED_QUICK -> {
                return held.getItem() instanceof org.slavicmyths.content.weapons.nether.InfernalBow bow
                    && bow.quickShot(p,held);
            }
        }
        return false;
    }
    private static void sync(ServerPlayer p,ItemStack held){
        List<Skill> list=skills(held);if(list.isEmpty())return;
        var data=held.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        var saved=PathData.data(p);boolean changed=false;
        for(var s:list){long deadline=saved.getLong(s.key());if(data.getLong(s.key())!=deadline){data.putLong(s.key(),deadline);changed=true;}}
        if(changed)held.set(DataComponents.CUSTOM_DATA,CustomData.of(data));
    }
    public static void syncHeld(ServerPlayer p){sync(p,p.getMainHandItem());}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(event.getEntity() instanceof ServerPlayer p)syncHeld(p);
    }
    private LegendaryExtraSkills(){}
}
