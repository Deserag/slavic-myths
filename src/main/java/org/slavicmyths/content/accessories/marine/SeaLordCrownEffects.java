package org.slavicmyths.content.accessories.marine;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Guardian;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.content.armor.marine.MarineArmor;
import org.slavicmyths.entity.boss.marine.*;
import org.slavicmyths.entity.boss.marine.abyss.AbyssLord;
import org.slavicmyths.marine.cursedship.boss.Helmsman;

@EventBusSubscriber(modid="slavicmyths")
public final class SeaLordCrownEffects {
    private static final String ID="sea_lord_crown", VISION="BuyanCrownVision";
    private static final ResourceLocation HEALTH=MarineAccessories.key(ID+"_health"), SWIM=MarineAccessories.key(ID+"_swim");
    public static boolean wears(LivingEntity e){
        return e instanceof ServerPlayer p&&p.isAlive()&&!p.isSpectator()&&MarineAccessories.wears(p,ID);
    }
    private static void vision(ServerPlayer p,boolean enabled){
        var data=p.getPersistentData();var old=p.getEffect(MobEffects.NIGHT_VISION);
        if(!enabled){
            if(data.getBoolean(VISION)&&old!=null&&old.getAmplifier()==0&&old.getDuration()<=260&&old.isAmbient()&&!old.isVisible())
                p.removeEffect(MobEffects.NIGHT_VISION);
            data.remove(VISION);return;
        }
        if(old==null){
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,260,0,true,false,true));data.putBoolean(VISION,true);
        }else if(data.getBoolean(VISION)){
            if(old.getAmplifier()!=0||old.getDuration()>260||!old.isAmbient()||old.isVisible())data.remove(VISION);
            else if(old.getDuration()<220)p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,260,0,true,false,true));
        }
    }
    private static void apply(ServerPlayer p,boolean active){
        var health=p.getAttribute(Attributes.MAX_HEALTH);
        if(health!=null){
            // Persist the maximum-health modifier so vanilla loads saved HP against the correct maximum.
            if(active&&health.getModifier(HEALTH)==null)health.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(HEALTH,.15,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            if(!active&&health.getModifier(HEALTH)!=null){health.removeModifier(HEALTH);if(p.isAlive()&&p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());}
        }
        MarineAccessoryEffects.modifier(p.getAttribute(NeoForgeMod.SWIM_SPEED),SWIM,active,.20);
        boolean submerged=active&&p.isEyeInFluid(FluidTags.WATER);
        if(submerged)p.setAirSupply(p.getMaxAirSupply());
        vision(p,submerged&&!MarineArmor.full(p));
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(e.getEntity() instanceof ServerPlayer p)apply(p,wears(p));
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){
        if(e.getEntity() instanceof ServerPlayer p)apply(p,wears(p));
    }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){
        if(e.getEntity() instanceof ServerPlayer p)apply(p,wears(p));
    }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){
        if(e.getEntity() instanceof ServerPlayer p)apply(p,wears(p));
    }
    private static boolean aquatic(LivingEntity target){
        return target instanceof WaterAnimal||target instanceof Turtle||target instanceof Drowned||target instanceof Guardian
            ||target instanceof PharaohkaEntity||target instanceof DeepSeaSerpentEntity||target instanceof OceanZmeyEntity
            ||target instanceof StratimBirdEntity||target instanceof TsarPikeEntity||target instanceof ZhelvaEntity
            ||target instanceof AbyssLord||target instanceof Helmsman;
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Pre e){
        if(e.getNewDamage()>0&&e.getSource().getEntity() instanceof ServerPlayer p&&wears(p)&&aquatic(e.getEntity()))
            e.setNewDamage(e.getNewDamage()*1.1F);
    }
    private SeaLordCrownEffects(){}
}
