package org.slavicmyths.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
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
            "Пронзающий выпад: до 3 целей на линии, 28 урона, дальность 8 блоков, откат 8 с."),
        AXE("nine_mor_axe","nine_mor_axe_bone_guard",Action.SHIFT_LEFT_CLICK,280,2,
            "Костяной заслон: 8 ед. поглощения на 6 с., откат 14 с."),
        POLOZ("poloz_whip","poloz_serpent_grasp",Action.SHIFT_LEFT_CLICK,200,1,
            "Змеиный захват: 20 урона и притягивание доступной цели, 8 блоков, откат 10 с."),
        KARACHUN("karachun_scythe","karachun_shadow_step",Action.RIGHT_CLICK,240,2,
            "Сумрачный шаг: Скорость II на 4 с. и Сопротивление I на 2 с., откат 12 с."),
        PHARAOHKA("pharaohka_trident","pharaohka_water_lance",Action.SHIFT_LEFT_CLICK,160,2,
            "Водяное копьё: 12 урона и замедление на 2 с., дальность 8 блоков, откат 8 с."),
        ANCHOR("storm_anchor","storm_anchor_brace",Action.SHIFT_LEFT_CLICK,240,2,
            "Якорная стойка: Сопротивление II и Замедление I на 3 с., откат 12 с."),
        HARPOON("storm_harpoon","storm_harpoon_pierce",Action.SHIFT_LEFT_CLICK,140,0,
            "Пробивающий выпад: до 2 целей на линии, 12 урона, 5 блоков, откат 7 с.");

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
    public static List<Skill> skills(ItemStack stack){
        if(stack.isEmpty())return List.of();
        var id=BuiltInRegistries.ITEM.getKey(stack.getItem());
        if(!"slavicmyths".equals(id.getNamespace()))return List.of();
        return Arrays.stream(Skill.values()).filter(s->s.weapon.equals(id.getPath())).toList();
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
    private static void effect(ServerPlayer p,SimpleParticleType particle){
        p.serverLevel().sendParticles(particle,p.getX(),p.getY()+1,p.getZ(),28,.6,.55,.6,.035);
    }
    public static void cast(ServerPlayer p,ItemStack held,Action action){
        Skill s=skill(held,action);
        if(s==null||held!=p.getMainHandItem()||!p.isAlive()||p.isSpectator()
                ||p.containerMenu!=p.inventoryMenu||p.isUsingItem())return;
        if((action==Action.SHIFT_LEFT_CLICK||action==Action.SHIFT_RIGHT_CLICK)!=p.isShiftKeyDown())return;
        if(s==Skill.LOMEYA&&!p.getOffhandItem().isEmpty())return;
        if(s==Skill.KARACHUN&&p.getPersistentData().contains(org.slavicmyths.karachun.NightCombat.KEY))return;
        var state=PathData.data(p);
        long now=p.level().getGameTime();
        if(state.getLong(s.key())>now)return;
        if(!apply(p,s,now))return;
        state.putLong(s.key(),now+s.cooldown);
        sync(p,held);
        p.swing(InteractionHand.MAIN_HAND,true);
        if(s==Skill.LOMEYA)p.swing(InteractionHand.OFF_HAND,true);
        p.playSound(SoundEvents.PLAYER_ATTACK_SWEEP,.8F,s==Skill.LOMEYA?.6F:1F);
        if(s.wear>0&&held.isDamageableItem()&&!p.hasInfiniteMaterials())held.hurtAndBreak(s.wear,p,EquipmentSlot.MAINHAND);
    }
    private static boolean apply(ServerPlayer p,Skill s,long now){
        switch(s){
            case LOMEYA -> {
                boolean success=false;
                for(var t:cone(p,4.5,.4,4))if(hit(p,t,32,ParticleTypes.SOUL)){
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
                if(!hit(p,t,marked?40:20,ParticleTypes.SOUL_FIRE_FLAME))return false;
                if(marked){n.remove("SlavicNeveyaMarkedUntil");n.remove("SlavicNeveyaMarkOwner");}
                return true;
            }
            case SPEAR, HARPOON -> {
                boolean success=false;
                for(var t:line(p,s==Skill.SPEAR?8:5,s==Skill.SPEAR?3:2))
                    success|=hit(p,t,s==Skill.SPEAR?28:12,s==Skill.SPEAR?ParticleTypes.SOUL:ParticleTypes.SPLASH);
                return success;
            }
            case AXE -> {
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,120,1));
                effect(p,ParticleTypes.SOUL);return true;
            }
            case POLOZ -> {
                var targets=line(p,8,1);if(targets.isEmpty())return false;
                var t=targets.get(0);if(!hit(p,t,20,ParticleTypes.CRIT))return false;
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
                var t=targets.get(0);if(!hit(p,t,12,ParticleTypes.SPLASH))return false;
                if(control(p,t))t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,1),p);
                return true;
            }
            case ANCHOR -> {
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,60,1));
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,0));
                effect(p,ParticleTypes.SPLASH);return true;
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
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(event.getEntity() instanceof ServerPlayer p)sync(p,p.getMainHandItem());
    }
    private LegendaryExtraSkills(){}
}
