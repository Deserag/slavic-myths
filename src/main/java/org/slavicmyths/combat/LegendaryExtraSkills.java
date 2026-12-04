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
import net.minecraft.core.registries.BuiltInRegistries;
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

/** Additional slots only. Existing weapon actions and their ledgers remain authoritative. */
@EventBusSubscriber(modid="slavicmyths")
public final class LegendaryExtraSkills {
    public enum Skill {
        LOMEYA("lomeya_hammer","lomeya_cross_strike",Action.SHIFT_LEFT_CLICK,200,2,
            "Скрещённый удар: до 4 целей, 32 урона, отталкивание, откат 10 с."),
        NEVEYA("neveya_scythe","neveya_mark_rupture",Action.SHIFT_LEFT_CLICK,180,2,
            "Разрыв метки: 20 урона (40 по своей метке), дальность 6 блоков, откат 9 с."),
        SPEAR("nine_mor_spear","nine_mor_spear_pierce",Action.SHIFT_LEFT_CLICK,160,2,
            "Пронзающий выпад: до 3 целей на линии, 42 урона, дальность 8 блоков, откат 8 с."),
        AXE("nine_mor_axe","nine_mor_axe_bone_guard",Action.SHIFT_LEFT_CLICK,280,2,
            "Костяной заслон: 8 ед. поглощения на 6 с., откат 14 с."),
        POLOZ("poloz_whip","poloz_serpent_grasp",Action.SHIFT_LEFT_CLICK,200,1,
            "Змеиный захват: 32 урона и притягивание доступной цели, 8 блоков, откат 10 с."),
        KARACHUN("karachun_scythe","karachun_shadow_step",Action.RIGHT_CLICK,240,2,
            "Сумрачный шаг: Скорость II на 4 с. и Сопротивление I на 2 с., откат 12 с."),
        PHARAOHKA("pharaohka_trident","pharaohka_water_lance",Action.SHIFT_LEFT_CLICK,160,2,
            "Водяное копьё: 30 урона и замедление на 2 с., дальность 8 блоков, откат 8 с."),
        ANCHOR("storm_anchor","storm_anchor_brace",Action.SHIFT_LEFT_CLICK,240,2,
            "Якорная стойка: Сопротивление II и Замедление I на 3 с., откат 12 с."),
        HARPOON("storm_harpoon","storm_harpoon_pierce",Action.SHIFT_LEFT_CLICK,140,0,
            "Пробивающий выпад: до 2 целей на линии, 34 урона, 5 блоков, откат 7 с."),
        ASHEN_ARC("ashen_greatsword","ashen_ash_arc",Action.RIGHT_CLICK,160,2,
            "Пепельная дуга: до 3 целей, 38 урона и огонь на 2 с., откат 8 с."),
        ASHEN_CUT("ashen_greatsword","ashen_coal_cut",Action.SHIFT_LEFT_CLICK,200,2,
            "Угольный разрез: 42 урона и огонь на 4 с., дальность 6 блоков, откат 10 с."),
        TUGARIN_CROSS("tugarin_sword","tugarin_cross_slash",Action.RIGHT_CLICK,140,2,
            "Перекрёстный удар: до 3 целей, 24 урона и кровотечение, откат 7 с."),
        TUGARIN_THRUST("tugarin_sword","tugarin_serpent_thrust",Action.SHIFT_LEFT_CLICK,160,2,
            "Змеиный выпад: 28 урона и замедление на 2 с., дальность 5 блоков, откат 8 с."),
        TUGARIN_RING("tugarin_sword","tugarin_fire_ring",Action.SHIFT_RIGHT_CLICK,240,2,
            "Огненный круг: до 5 целей, 24 урона и огонь на 3 с., радиус 4 блока, откат 12 с."),
        OSTROGA_SWEEP("navya_ostroga","navya_ostroga_spectral_sweep",Action.SHIFT_LEFT_CLICK,160,2,
            "Призрачный размах: 28 урона до 3 целей, радиус 4,5 блока, отталкивание; откат 8 с."),
        OSTROGA_SEAL("navya_ostroga","navya_ostroga_grave_seal",Action.SHIFT_RIGHT_CLICK,240,2,
            "Печать Нави: 34 урона на расстоянии до 7 блоков; замедление на 2 с., а по уже замедленной цели — иссушение на 3 с.; откат 12 с."),
        SHADOW_VEIL("shadow_throwing_knife","shadow_knife_veil",Action.SHIFT_LEFT_CLICK,280,2,
            "Завеса теней: Невидимость и Скорость I на 3 с.; откат 14 с."),
        VOLCANIC_LASH("volcanic_heart_flail","volcanic_heart_lash",Action.SHIFT_LEFT_CLICK,180,2,
            "Раскалённая цепь: 36 урона до 6 блоков, огонь на 3 с. и отталкивание; откат 9 с."),
        INFERNAL_QUICK("infernal_bow","infernal_bow_ember_shot",Action.SHIFT_LEFT_CLICK,120,0,
            "Угольная стрела: быстрый выстрел без натяжения, 20 базового урона; расходует стрелу по обычным правилам; откат 6 с."),
        EMPOWERED_QUICK("empowered_infernal_bow","empowered_infernal_bow_ash_shot",Action.SHIFT_LEFT_CLICK,120,0,
            "Пепельная стрела: быстрый выстрел без натяжения, 26 базового урона и замедление усиленного лука; расходует стрелу по обычным правилам; откат 6 с.");

        public final String weapon, icon, description;
        public final Action action;
        public final int cooldown, wear;
        Skill(String weapon,String icon,Action action,int cooldown,int wear,String description){
            this.weapon=weapon;this.icon=icon;this.action=action;
            this.cooldown=cooldown;this.wear=wear;this.description=description;
        }
        public String key(){return "LegendaryExtraReady_"+icon;}
        public String label(){return switch(action){case RIGHT_CLICK->"R";case SHIFT_LEFT_CLICK->"S+L";case SHIFT_RIGHT_CLICK->"S+R";default->"L";};}
        public Component tooltip(){String input=switch(action){case RIGHT_CLICK->"ПКМ";case SHIFT_LEFT_CLICK->"Shift+ЛКМ";case SHIFT_RIGHT_CLICK->"Shift+ПКМ";default->"ЛКМ";};
            return Component.translatableWithFallback("tooltip.slavicmyths.legendary."+icon,input+" — "+description);}
    }
    private static final Map<String,List<Skill>> BY_WEAPON=Arrays.stream(Skill.values()).collect(
        Collectors.groupingBy(s->s.weapon,Collectors.toUnmodifiableList()));
    public static List<Skill> skills(ItemStack stack){
        if(stack.isEmpty())return List.of();
        var id=BuiltInRegistries.ITEM.getKey(stack.getItem());
        if(!"slavicmyths".equals(id.getNamespace()))return List.of();
        return BY_WEAPON.getOrDefault(id.getPath(),List.of());
    }
    public static Skill skill(ItemStack stack,Action action){
        for(Skill s:skills(stack))if(s.action==action)return s;
        return null;
    }
    public static boolean supports(ItemStack stack,Action action){return skill(stack,action)!=null;}
    public static long remaining(CompoundTag tag,Skill s,long now){return Math.max(0,tag.getLong(s.key())-now);}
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
        if((action==Action.SHIFT_LEFT_CLICK||action==Action.SHIFT_RIGHT_CLICK)!=p.isShiftKeyDown())return;
        boolean paired=s.weapon.equals("lomeya_hammer")||s.weapon.equals("tugarin_sword");
        if((paired||s.weapon.equals("ashen_greatsword"))&&!p.getOffhandItem().isEmpty())return;
        if(s==Skill.KARACHUN&&p.getPersistentData().contains(org.slavicmyths.karachun.NightCombat.KEY))return;
        var state=PathData.data(p);
        long now=p.level().getGameTime();
        if(state.getLong(s.key())>now)return;
        if(s.wear>0&&held.isDamageableItem()&&!p.hasInfiniteMaterials()&&held.getMaxDamage()-held.getDamageValue()<s.wear)return;
        if(!apply(p,held,s,now))return;
        state.putLong(s.key(),now+s.cooldown);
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
    private static boolean apply(ServerPlayer p,ItemStack held,Skill s,long now){
        switch(s){
            case LOMEYA -> {
                boolean success=false;
                for(var t:cone(p,4.5,.4,4))if(hit(p,t,42,ParticleTypes.SOUL)){
                    if(control(p,t))t.knockback(1.1,p.getX()-t.getX(),p.getZ()-t.getZ());
                    success=true;
                }
                if(success)effect(p,ParticleTypes.CRIT);
                return success;
            }
            case NEVEYA -> {
                var targets=line(p,6,1);if(targets.isEmpty())return false;
                var t=targets.get(0);var n=t.getPersistentData();
                boolean marked=n.getLong("SlavicNeveyaMarkedUntil")>now&&n.hasUUID("SlavicNeveyaMarkOwner")
                    &&n.getUUID("SlavicNeveyaMarkOwner").equals(p.getUUID());
                if(!hit(p,t,marked?50:30,ParticleTypes.SOUL_FIRE_FLAME))return false;
                if(marked){n.remove("SlavicNeveyaMarkedUntil");n.remove("SlavicNeveyaMarkOwner");}
                return true;
            }
            case SPEAR, HARPOON -> {
                boolean success=false;
                for(var t:line(p,s==Skill.SPEAR?8:5,s==Skill.SPEAR?3:2))
                    success|=hit(p,t,s==Skill.SPEAR?42:34,s==Skill.SPEAR?ParticleTypes.SOUL:ParticleTypes.SPLASH);
                return success;
            }
            case AXE -> {
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,120,1));
                effect(p,ParticleTypes.SOUL);return true;
            }
            case POLOZ -> {
                var targets=line(p,8,1);if(targets.isEmpty())return false;
                var t=targets.get(0);if(!hit(p,t,32,ParticleTypes.CRIT))return false;
                if(control(p,t)){Vec3 delta=p.position().subtract(t.position()).multiply(1,0,1).normalize();
                    t.push(delta.x*.9,.12,delta.z*.9);}
                return true;
            }
            case KARACHUN -> {
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,80,1));
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,40,0));
                effect(p,ParticleTypes.SOUL_FIRE_FLAME);return true;
            }
            case PHARAOHKA -> {
                var targets=line(p,8,1);if(targets.isEmpty())return false;
                var t=targets.get(0);if(!hit(p,t,30,ParticleTypes.SPLASH))return false;
                if(control(p,t))t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,1),p);
                return true;
            }
            case ANCHOR -> {
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,60,1));
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,0));
                effect(p,ParticleTypes.SPLASH);return true;
            }
            case ASHEN_ARC -> {
                boolean success=false;
                for(var t:cone(p,4.5,.4,3))if(hit(p,t,38,ParticleTypes.FLAME)){
                    ignite(t,40);success=true;
                }
                if(success)effect(p,ParticleTypes.ASH);
                return success;
            }
            case ASHEN_CUT -> {
                var targets=line(p,6,1);if(targets.isEmpty())return false;
                var t=targets.get(0);if(!hit(p,t,42,ParticleTypes.FLAME))return false;
                ignite(t,80);return true;
            }
            case TUGARIN_CROSS -> {
                boolean success=false;
                for(var t:cone(p,4,.35,3))if(hit(p,t,24,ParticleTypes.SWEEP_ATTACK)){
                    if(t.isAlive())RareBleedEffect.apply(p,t);
                    success=true;
                }
                return success;
            }
            case TUGARIN_THRUST -> {
                var targets=line(p,5,1);if(targets.isEmpty())return false;
                var t=targets.get(0);if(!hit(p,t,28,ParticleTypes.CRIT))return false;
                if(control(p,t))t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,0),p);
                return true;
            }
            case OSTROGA_SWEEP -> {
                boolean success=false;
                for(var t:cone(p,4.5,.4,3))if(hit(p,t,28,ParticleTypes.SOUL)){
                    if(control(p,t))t.knockback(.65,p.getX()-t.getX(),p.getZ()-t.getZ());
                    success=true;
                }
                if(success)effect(p,ParticleTypes.SOUL_FIRE_FLAME);
                return success;
            }
            case OSTROGA_SEAL -> {
                var targets=line(p,7,1);if(targets.isEmpty())return false;
                var t=targets.getFirst();
                boolean slowed=t.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
                if(!hit(p,t,34,ParticleTypes.SOUL_FIRE_FLAME))return false;
                if(t.isAlive()&&control(p,t))t.addEffect(slowed
                    ?new MobEffectInstance(MobEffects.WITHER,60,0)
                    :new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,0),p);
                return true;
            }
            case SHADOW_VEIL -> {
                p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,60,0));
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,60,0));
                effect(p,ParticleTypes.SMOKE);return true;
            }
            case VOLCANIC_LASH -> {
                var targets=line(p,6,1);if(targets.isEmpty())return false;
                var t=targets.getFirst();if(!hit(p,t,36,ParticleTypes.FLAME))return false;
                ignite(t,60);
                if(control(p,t))t.knockback(.8,p.getX()-t.getX(),p.getZ()-t.getZ());
                return true;
            }
            case INFERNAL_QUICK,EMPOWERED_QUICK -> {
                return held.getItem() instanceof org.slavicmyths.nethersmithing.InfernalBow bow
                    && bow.quickShot(p,held);
            }
            case TUGARIN_RING -> {
                boolean success=false;
                for(var t:ring(p,4,5))if(hit(p,t,24,ParticleTypes.FLAME)){
                    ignite(t,60);success=true;
                }
                if(success)for(int i=0;i<32;i++){
                    double a=i*Math.PI/16;
                    p.serverLevel().sendParticles(ParticleTypes.FLAME,p.getX()+Math.cos(a)*3.5,p.getY()+.25,p.getZ()+Math.sin(a)*3.5,1,0,0,0,0);
                }
                return success;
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
