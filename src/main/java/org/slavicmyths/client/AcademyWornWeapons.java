package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.slavicmyths.content.weapons.academy.AcademyRewards;
import org.slavicmyths.content.weapons.academy.AcademyWeaponSpec;

/** One fitted arm mesh per glove; inventory icons are never drawn on the player.
 * The second bracer is a render of the same real stack, not a second inventory item. */
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class AcademyWornWeapons {
 private static final String[] IDS={"academy_mentor_bracers","academy_alchemist_gauntlet","end_void_gauntlet","mor_abyss_hand","badlands_malachite_gauntlets","four_winds_fists","div_claws"};
 private static boolean voidGauntlet(ItemStack stack){return !stack.isEmpty()&&net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ResourceLocation.fromNamespaceAndPath("slavicmyths","end_void_gauntlet"));}
 private static boolean abyssHand(ItemStack stack){return !stack.isEmpty()&&net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ResourceLocation.fromNamespaceAndPath("slavicmyths","mor_abyss_hand"));}
 private static boolean malachite(ItemStack stack){return !stack.isEmpty()&&net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ResourceLocation.fromNamespaceAndPath("slavicmyths","badlands_malachite_gauntlets"));}
 private static boolean fourWinds(ItemStack stack){return !stack.isEmpty()&&net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ResourceLocation.fromNamespaceAndPath("slavicmyths","four_winds_fists"));}
 private static boolean divClaws(ItemStack stack){return !stack.isEmpty()&&net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ResourceLocation.fromNamespaceAndPath("slavicmyths","div_claws"));}
 public static boolean isWorn(ItemStack stack){if(divClaws(stack)||fourWinds(stack)||malachite(stack)||voidGauntlet(stack)||abyssHand(stack))return true;var spec=AcademyRewards.spec(stack);return spec==AcademyWeaponSpec.MENTOR||spec==AcademyWeaponSpec.ALCHEMY;}
 private static boolean pair(ItemStack stack){return divClaws(stack)||fourWinds(stack)||malachite(stack)||AcademyRewards.spec(stack)==AcademyWeaponSpec.MENTOR;}
 private static ModelResourceLocation model(String id,String suffix){return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath("slavicmyths","item/"+id+suffix));}
 public static void registerModels(ModelEvent.RegisterAdditional e){for(String id:IDS)e.register(model(id,id.equals("div_claws")?"_held":"_cuff"));}
 public static void layers(EntityRenderersEvent.AddLayers e){for(var skin:e.getSkins()){PlayerRenderer r=e.getSkin(skin);if(r!=null)r.addLayer(new WornLayer(r));}}
 private static ModelPart arm(PlayerModel<?> model,HumanoidArm side){return side==HumanoidArm.LEFT?model.leftArm:model.rightArm;}
 private static void mesh(ItemStack stack,String id,String suffix,PoseStack pose,MultiBufferSource out,int light){
  var mc=Minecraft.getInstance();
  mc.getItemRenderer().render(stack,ItemDisplayContext.NONE,false,pose,out,light,OverlayTexture.NO_OVERLAY,mc.getModelManager().getModel(model(id,suffix)));
 }
 private static void worn(AbstractClientPlayer player,ItemStack stack,HumanoidArm side,PoseStack pose,MultiBufferSource out,int light){
  boolean mentor=pair(stack),slim=player.getSkin().model()==PlayerSkin.Model.SLIM;
  String id=IDS[divClaws(stack)?6:fourWinds(stack)?5:malachite(stack)?4:abyssHand(stack)?3:voidGauntlet(stack)?2:mentor?0:1];float center=(side==HumanoidArm.LEFT?1:-1)*(slim?.5F:1F),width=slim?.79F:1F;
  pose.pushPose();try{
   // Native arm coordinates: shoulder pivot, y down, hand ends at y=10.
   pose.translate(center/16F,6.15F/16F,0);
   pose.mulPose(Axis.XP.rotationDegrees(180));pose.scale(width,1F,1F);
   mesh(stack,id,divClaws(stack)?"_held":"_cuff",pose,out,light);
  }finally{pose.popPose();}
 }
 private static final class WornLayer extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>>{
  WornLayer(PlayerRenderer r){super(r);}
  @Override public void render(PoseStack pose,MultiBufferSource out,int light,AbstractClientPlayer p,float swing,float amount,float partial,float age,float yaw,float pitch){
   if(p.isInvisible())return;
   var main=p.getMainHandItem();var off=p.getOffhandItem();var side=p.getMainArm();
   if(isWorn(main))attach(p,main,side,pose,out,light);
   if(pair(main)&&off.isEmpty())attach(p,main,side.getOpposite(),pose,out,light);
   else if(isWorn(off))attach(p,off,side.getOpposite(),pose,out,light);
  }
  private void attach(AbstractClientPlayer p,ItemStack stack,HumanoidArm side,PoseStack pose,MultiBufferSource out,int light){
   pose.pushPose();try{arm(getParentModel(),side).translateAndRotate(pose);worn(p,stack,side,pose,out,light);}finally{pose.popPose();}
  }
 }
 @SubscribeEvent public static void firstPerson(RenderHandEvent e){
  var mc=Minecraft.getInstance();var p=mc.player;if(p==null)return;
  boolean main=e.getHand()==InteractionHand.MAIN_HAND;
  var stack=e.getItemStack();
  if(!main&&pair(p.getMainHandItem())&&stack.isEmpty()&&p.getOffhandItem().isEmpty()){e.setCanceled(true);return;}
  if(!isWorn(stack))return;
  e.setCanceled(true);if(p.isInvisible())return;
  var side=main?p.getMainArm():p.getMainArm().getOpposite();
  float swing=p.getAttackAnim(e.getPartialTick());
  var swinging=(fourWinds(stack)||divClaws(stack))?TugarinPairClient.slash(p,e.getPartialTick()):p.swingingArm;
  firstArm(e,p,stack,side,swinging==e.getHand()?swing:0);
  if(main&&pair(stack)&&p.getOffhandItem().isEmpty())firstArm(e,p,stack,side.getOpposite(),swinging==InteractionHand.OFF_HAND?swing:0);
 }
 private static void firstArm(RenderHandEvent e,AbstractClientPlayer p,ItemStack stack,HumanoidArm side,float swing){
  var pose=e.getPoseStack();int sign=side==HumanoidArm.LEFT?-1:1;
  float punch=(float)Math.sin(Math.sqrt(swing)*Math.PI);
  pose.pushPose();try{
   float wind=WeaponMotionClient.ease(swing/.22F)*(1-WeaponMotionClient.ease((swing-.22F)/.22F));
   if(divClaws(stack))pose.translate(sign*(.48-.08*punch+.04*wind),-.25+.08*punch-.05*wind-e.getEquipProgress()*.38,-1.18-.24*punch+.10*wind);
   else pose.translate(sign*(.43-.13*punch+.06*wind),-.36+.11*punch-.08*wind-e.getEquipProgress()*.45,-1.04-.30*punch+.12*wind);
   pose.mulPose(Axis.YP.rotationDegrees(sign*(8+20*punch-16*wind)));
   pose.mulPose(Axis.XP.rotationDegrees(7-18*punch+20*wind));
   pose.mulPose(Axis.ZP.rotationDegrees(sign*(-8+13*punch)));
   WeaponHands.renderGrip(e,sign);
   var renderer=(PlayerRenderer)Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(p);
   var part=arm(renderer.getModel(),side);
   WeaponHands.gripArm(pose,part);
   // renderGrip sets arm rotation to zero while drawing the arm; use that same pivot.
   pose.translate(part.x/16F,part.y/16F,part.z/16F);
   worn(p,stack,side,pose,e.getMultiBufferSource(),e.getPackedLight());
  }finally{pose.popPose();}
 }
 private AcademyWornWeapons(){}
}
