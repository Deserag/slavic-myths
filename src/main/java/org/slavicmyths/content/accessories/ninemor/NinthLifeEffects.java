package org.slavicmyths.content.accessories.ninemor;
import java.util.UUID;
import org.slavicmyths.combat.IndependentWeaponCooldowns;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import top.theillusivec4.curios.api.CuriosApi;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import org.joml.Vector3f;
import org.slavicmyths.ninemor.*;
public final class NinthLifeEffects {
static final String NINTH_LIFE="SlavicNineMorNinthLifeReady";
public static void ninthLife(LivingDamageEvent.Pre event,net.minecraft.core.particles.DustParticleOptions MOR){
  if(!(event.getEntity() instanceof ServerPlayer player)||player.isCreative()||player.isSpectator()||event.getNewDamage()<=0)return;
  if(event.getNewDamage()<player.getHealth()+player.getAbsorptionAmount())return;
  long now=player.serverLevel().getServer().overworld().getGameTime();
  var saved=org.slavicmyths.rpg.PathData.data(player);
  long previous=player.getPersistentData().getLong(NINTH_LIFE);
  if(previous>saved.getLong(NINTH_LIFE))saved.putLong(NINTH_LIFE,previous);
  player.getPersistentData().remove(NINTH_LIFE);
  if(now<saved.getLong(NINTH_LIFE))return;
  boolean equipped=CuriosApi.getCuriosInventory(player)
      .map(inv->inv.findCurios(stack->stack.is(NineMorContent.AMULET.get())).stream()
          .anyMatch(curio->"necklace".equals(curio.slotContext().identifier()))).orElse(false);
  if(!equipped)return;
  saved.putLong(NINTH_LIFE,now+6000L);
  event.setNewDamage(0F);
  player.setHealth(Math.max(1F,player.getHealth()));
  player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,100,1));
  player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,120,1));
  player.serverLevel().sendParticles(MOR,player.getX(),player.getEyeY(),player.getZ(),65,.7D,1.2D,.7D,.05D);
  player.playSound(SoundEvents.TOTEM_USE,1F,.7F);
 }
 private NinthLifeEffects(){}
}
