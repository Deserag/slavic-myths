package org.slavicmyths.content.runes.end;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.content.runes.RareRuneRuntime;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.combat.MythDamageSources;

@EventBusSubscriber(modid="slavicmyths")
public final class EndRuneArmorEffects {
    private static boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&!(p instanceof FakePlayer);}
    private static boolean has(ServerPlayer p,EquipmentSlot slot,String id){var s=p.getItemBySlot(slot);return eligible(p)&&Runes.has(s,id)&&EndRunes.supports(s,id);}
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    private static CompoundTag data(ServerPlayer p){var root=PathData.data(p);if(!root.contains("EndRuneVArmor",10))root.put("EndRuneVArmor",new CompoundTag());return root.getCompound("EndRuneVArmor");}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void applicable(MobEffectEvent.Applicable e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!has(p,EquipmentSlot.HEAD,"clarity_v")||e.getResult()==MobEffectEvent.Applicable.Result.DO_NOT_APPLY)return;
        var effect=e.getEffectInstance();if(effect.isInfiniteDuration()||effect.getEffect().value().getCategory()!=MobEffectCategory.HARMFUL)return;
        var d=data(p);if(d.getLong("clarity_ready")<=now(p)){e.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);d.putLong("clarity_ready",now(p)+400);}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void added(MobEffectEvent.Added e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!has(p,EquipmentSlot.HEAD,"clarity_v"))return;
        var effect=e.getEffectInstance();if(!effect.isInfiniteDuration()&&effect.getEffect().value().getCategory()==MobEffectCategory.HARMFUL)
            ((org.slavicmyths.equipment.mixin.GorynychEffectDuration)effect).slavicmyths$gorynychDuration(Math.max(1,(int)(effect.getDuration()*.75)));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void defer(LivingDamageEvent.Pre e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!has(p,EquipmentSlot.CHEST,"distortion_v")||e.getNewDamage()<=0||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)||e.getSource().getMsgId().equals("end_rune_debt"))return;
        float damage=e.getNewDamage(),portion=damage*.24F/5F;var d=data(p);var debt=d.getCompound("debt");long first=(now(p)/20+1)*20;
        for(int i=0;i<5;i++){String k=Long.toString(first+i*20);debt.putFloat(k,debt.getFloat(k)+portion);}
        d.put("debt",debt);e.setNewDamage(damage*.7F);
    }
    @SubscribeEvent public static void clone(net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone e){
        if(e.isWasDeath()&&e.getEntity() instanceof ServerPlayer p){var d=data(p);d.remove("debt");releaseFlight(p);}
    }
    public static void releaseFlight(ServerPlayer p){
        var d=data(p);if(!d.getBoolean("flight_lease"))return;var a=p.getAbilities();
        if(Math.abs(a.getFlyingSpeed()-d.getFloat("flight_written"))<.00001F){a.setFlyingSpeed(d.getFloat("flight_base"));p.onUpdateAbilities();}
        d.remove("flight_lease");d.remove("flight_base");d.remove("flight_written");
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;var d=data(p);var a=p.getAbilities();
        if(has(p,EquipmentSlot.LEGS,"weightlessness_v")&&a.mayfly&&a.flying&&!RareRuneRuntime.data(p).getBoolean("FlightLease")){
            if(!d.getBoolean("flight_lease")||Math.abs(a.getFlyingSpeed()-d.getFloat("flight_written"))>.00001F){float base=a.getFlyingSpeed();d.putBoolean("flight_lease",true);d.putFloat("flight_base",base);d.putFloat("flight_written",base*1.2F);a.setFlyingSpeed(base*1.2F);p.onUpdateAbilities();}
        }else releaseFlight(p);
        if(!d.contains("debt",10))return;if(!p.isAlive()){d.remove("debt");return;}
        var debt=d.getCompound("debt");float due=0;long time=now(p);
        for(String k:new java.util.ArrayList<>(debt.getAllKeys())){try{if(Long.parseLong(k)>time)continue;}catch(NumberFormatException ex){debt.remove(k);continue;}due+=debt.getFloat(k);debt.remove(k);}
        if(debt.isEmpty())d.remove("debt");if(due>0)p.hurt(MythDamageSources.unattributed("end_rune_debt",p),due);
    }
    private EndRuneArmorEffects(){}
}
