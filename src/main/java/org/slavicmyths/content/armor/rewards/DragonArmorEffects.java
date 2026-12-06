package org.slavicmyths.content.armor.rewards;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.effect.*;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import org.slavicmyths.gorynych.*;
import static org.slavicmyths.gorynych.GorynychEquipment.*;
public final class DragonArmorEffects {
public static boolean worn(LivingEntity e,EquipmentSlot slot){return e.getItemBySlot(slot).is(GorynychContent.ARMOR.get(slot).get());}

public static void damage(LivingDamageEvent.Pre e){if(e.getEntity().level().isClientSide)return;var target=e.getEntity();if(worn(target,EquipmentSlot.CHEST)&&(e.getSource().is(DamageTypeTags.IS_FIRE)||e.getSource().is(DamageTypeTags.IS_EXPLOSION)))e.setNewDamage(e.getNewDamage()*.85f);if(worn(target,EquipmentSlot.FEET)&&e.getSource().is(net.minecraft.world.damagesource.DamageTypes.FALL))e.setNewDamage(e.getNewDamage()*.65f);}

public static void knock(LivingKnockBackEvent e){if(!e.getEntity().level().isClientSide&&worn(e.getEntity(),EquipmentSlot.LEGS))e.setStrength(e.getStrength()*.7f);}

public static void effect(MobEffectEvent.Added e){var effect=e.getEffectInstance();if(!e.getEntity().level().isClientSide&&worn(e.getEntity(),EquipmentSlot.HEAD)&&!effect.isInfiniteDuration()&&(effect.is(MobEffects.BLINDNESS)||effect.is(MobEffects.DARKNESS)||effect.is(MobEffects.CONFUSION)))((org.slavicmyths.equipment.mixin.GorynychEffectDuration)effect).slavicmyths$gorynychDuration(Math.max(1,(int)(effect.getDuration()*.75)));}

public static void player(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%20!=0||!p.isAlive())return;var n=GorynychLedger.part(org.slavicmyths.rpg.PathData.data(p),"GorynychEquipment");long now=p.serverLevel().getGameTime();if(p.getHealth()<p.getMaxHealth()*.3&&GorynychContent.ARMOR.keySet().stream().allMatch(s->worn(p,s))&&now>=n.getLong("StandReady")){n.putLong("StandReady",now+3600);p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,100,0));GorynychContent.sound(p.level(),p.blockPosition(),"armor_fullset_proc");}}
 private DragonArmorEffects() {}
}
