package org.slavicmyths.content.weapons.academy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.slavicmyths.combat.CombatTargeting;

@EventBusSubscriber(modid="slavicmyths")
public final class AcademyRewardDebuffs {
 private static final String UNTIL="AcademySunderUntil";
 private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("slavicmyths","academy_sunder");
 public static void sunder(LivingEntity e){
  if(e.level().isClientSide)return;var a=e.getAttribute(Attributes.ARMOR);if(a==null)return;
  e.getPersistentData().putLong(UNTIL,e.level().getGameTime()+100);
  if(a.getModifier(ID)==null)a.addTransientModifier(new AttributeModifier(ID,CombatTargeting.controlResistant(e)?-.08:-.20,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
 }
 @SubscribeEvent public static void tick(EntityTickEvent.Post e){
  if(!(e.getEntity() instanceof LivingEntity t)||t.level().isClientSide||!t.getPersistentData().contains(UNTIL))return;
  if(t.getPersistentData().getLong(UNTIL)>t.level().getGameTime())return;
  var a=t.getAttribute(Attributes.ARMOR);if(a!=null)a.removeModifier(ID);t.getPersistentData().remove(UNTIL);
 }
 private AcademyRewardDebuffs(){}
}
