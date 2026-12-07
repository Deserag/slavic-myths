package org.slavicmyths.client;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import java.util.WeakHashMap;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import org.slavicmyths.registry.*;
@net.neoforged.fml.common.EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class GusliClient {
 private static final WeakHashMap<AbstractClientPlayer,Music> sounds=new WeakHashMap<>();private static boolean rendering;private static PlayerRenderer normal,slim;
 private static boolean playing(AbstractClientPlayer p){return p.isAlive()&&!p.isPassenger()&&p.getOffhandItem().isEmpty()&&p.isUsingItem()&&p.getUseItem().getItem()==ModItems.GUSLI.get();}
 @SubscribeEvent public static void update(net.neoforged.neoforge.event.tick.EntityTickEvent.Post e){if(!(e.getEntity() instanceof AbstractClientPlayer))return;AbstractClientPlayer p=(AbstractClientPlayer)e.getEntity();if(playing(p)&&p.getTicksUsingItem()>=10&&!sounds.containsKey(p)){Music s=new Music(p);sounds.put(p,s);Minecraft.getInstance().getSoundManager().play(s);}if(!playing(p)){Music old=sounds.remove(p);if(old!=null)old.halt();}}
 private static final class Music extends AbstractTickableSoundInstance {
  final AbstractClientPlayer player;Music(AbstractClientPlayer p){super(ModSounds.GUSLI_LOOP.get(),SoundSource.PLAYERS,net.minecraft.util.RandomSource.create());player=p;looping=true;delay=0;volume=.55F;pitch=1;x=p.getX();y=p.getY();z=p.getZ();}
  void halt(){stop();}
  public void tick(){if(!playing(player)||player.isRemoved()||Minecraft.getInstance().level!=player.level()){stop();sounds.remove(player,this);return;}x=player.getX();y=player.getY()+1;z=player.getZ();if(player.tickCount%30==0)player.level().addParticle(net.minecraft.core.particles.ParticleTypes.ENCHANT,x,y,z,0,.015,0);}
 }
 public static void renderers(EntityRendererProvider.Context context){FolkInstrumentRender.renderers(context);}

 // Separate first-person presentation for the trophy: use the real baked instrument and both visible wrists.
 // No change to ordinary Gusli use, cooldowns, or server skill timing.
 @SubscribeEvent public static void steppeHand(RenderHandEvent e){
  Minecraft mc=Minecraft.getInstance();var p=mc.player;
  if(p==null||mc.level==null||!p.isAlive()||p.isUsingItem()
      ||!p.getOffhandItem().isEmpty()
      ||org.slavicmyths.content.weapons.steppe.SteppeWeapons.kind(p.getMainHandItem())!=org.slavicmyths.content.weapons.steppe.SteppeWeapons.Kind.SKARAPEYA_GUSLI)return;
  if(e.getHand()==net.minecraft.world.InteractionHand.OFF_HAND){if(e.getItemStack().isEmpty())e.setCanceled(true);return;}
  if(org.slavicmyths.content.weapons.steppe.SteppeWeapons.kind(e.getItemStack())!=org.slavicmyths.content.weapons.steppe.SteppeWeapons.Kind.SKARAPEYA_GUSLI)return;
  e.setCanceled(true);
  int sign=p.getMainArm()==net.minecraft.world.entity.HumanoidArm.LEFT?-1:1;
  float strum=Mth.sin((float)Math.sqrt(Mth.clamp(e.getSwingProgress(),0,1))*Mth.PI);
  var pose=e.getPoseStack();
  pose.pushPose();try{
   pose.translate(0,-.52-.55*e.getEquipProgress(),-.94);
   // Both wrists are in the same instrument-local coordinate frame.
   pose.pushPose();try{
    pose.translate(sign*.29,-.10,.04);
    WeaponHands.renderGrip(e,sign);
   }finally{pose.popPose();}
   pose.pushPose();try{
    pose.translate(-sign*(.22-.14*strum),.045+.055*strum,.04);
    pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(sign*(13+25*strum)));
    WeaponHands.renderGrip(e,-sign);
   }finally{pose.popPose();}
   pose.pushPose();try{
    pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(42));
    pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(sign*4));
    pose.scale(.73F,.73F,.73F);
    mc.getItemRenderer().renderStatic(e.getItemStack(),ItemDisplayContext.NONE,e.getPackedLight(),
       net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,pose,e.getMultiBufferSource(),mc.level,0);
   }finally{pose.popPose();}
  }finally{pose.popPose();}
 }
}
