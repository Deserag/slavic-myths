package org.slavicmyths.content.armor.travel;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import java.util.UUID;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.item.*;
import static org.slavicmyths.item.FolkEquipmentEffects.*;
public final class SevenLeagueBootsEffects {
private static final net.minecraft.resources.ResourceLocation SPEED=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","e058a1ec-73b8-4309-92d7-e917d4fdbf52");

public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
  Player p=event.getEntity();if(p.level().isClientSide)return;
  CompoundTag data=p.getPersistentData();AttributeInstance speed=p.getAttribute(Attributes.MOVEMENT_SPEED);
  boolean boots=p.getItemBySlot(EquipmentSlot.FEET).getItem()==ModItems.SEVEN_LEAGUE_BOOTS.get();
  int ramp=data.getInt("SlavicBootRamp");
  if(boots&&p.isSprinting()&&p.onGround()&&!p.isInWater()&&Math.abs(Mth.wrapDegrees(p.getYRot()-data.getFloat("SlavicBootYaw")))<18&&p.getDeltaMovement().lengthSqr()>.006)ramp=Math.min(60,ramp+1);else ramp=0;
  if(ramp!=data.getInt("SlavicBootRamp")){
   speed.removeModifier(SPEED);if(ramp>0)speed.addTransientModifier(new AttributeModifier(SPEED,.3*ramp/60,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
   data.putInt("SlavicBootRamp",ramp);
  }else if(!boots&&speed.getModifier(SPEED)!=null)speed.removeModifier(SPEED);
  if(boots)data.putFloat("SlavicBootYaw",p.getYRot());
  if(ramp>30&&p.tickCount%8==0)((ServerLevel)p.level()).sendParticles(ParticleTypes.CLOUD,p.getX(),p.getY()+.1,p.getZ(),1,.08,.02,.08,.005);
 }
 private SevenLeagueBootsEffects() {}
}
