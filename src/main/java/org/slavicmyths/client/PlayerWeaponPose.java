package org.slavicmyths.client;

import java.util.Map;
import java.util.HashMap;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Mth;

/** Finite vanilla-player shoulder poses, after setupAnim; no entity AI or server timing. */
public final class PlayerWeaponPose {
 public enum Shape { BLADE,HEAVY,SPEAR,POLEAXE,SICKLE,STAFF,KNIFE,SULITSA,WHIP }
 private static final Map<String,Shape> IDS=new HashMap<>();
 static {
  add(Shape.BLADE,"desert_sword","desert_glass_blade","scorpion_double_sting","four_winds_fists");
  add(Shape.KNIFE,"stinger_dagger","sand_sling");
  add(Shape.HEAVY,"desert_axe","desert_mace","dune_mace","buried_hammer");
  add(Shape.POLEAXE,"desert_halberd","lamya_weapon");
  add(Shape.SICKLE,"desert_scythe");add(Shape.STAFF,"hala_solar_staff","colony_scepter");add(Shape.WHIP,"quicksand_whip");
  add(Shape.BLADE,"absolute_silence_sword","bone_knife","silver_dagger","ancient_carolingian_sword","restored_carolingian_sword","silver_sword","perunite_sword","tugarin_sword","trophy_kalin_sabre","nightingale_dagger");
  add(Shape.HEAVY,"gneteya_great_hammer","ashen_greatsword","club","wooden_mace","stone_mace","mace","silver_mace","perunite_mace","battle_axe","chekan","ancient_chekan","thunder_axe");
  add(Shape.SPEAR,"ice_queen_spear_staff","navya_ostroga","ancient_spear","restored_spear","spear","gold_spear","iron_spear","silver_spear","diamond_spear","zhara_spear","perunite_spear","netherite_spear","pool_spear","thunder_spear","victor_spear");
  add(Shape.POLEAXE,"berdysh");add(Shape.SICKLE,"noon_sickle");add(Shape.STAFF,"carved_staff","storm_staff","veles_staff","likho_staff");
  for(String metal:new String[]{"stone","gold","iron","silver","diamond","perunite","netherite"}){add(Shape.KNIFE,metal+"_throwing_knife");add(Shape.SULITSA,metal+"_sulitsa");}
  add(Shape.KNIFE,"shadow_throwing_knife");
  add(Shape.WHIP,"poloz_whip","skarapeya_whip");
  add(Shape.BLADE,"badlands_sword","badlands_malachite_gauntlets");add(Shape.HEAVY,"badlands_axe","badlands_mace","badlands_gold_tongs");add(Shape.SPEAR,"badlands_spear");add(Shape.POLEAXE,"badlands_berdysh");add(Shape.SICKLE,"badlands_scythe");add(Shape.STAFF,"badlands_wind_horn","badlands_aspid_furnace","badlands_clay_heart","badlands_copper_crown");
  add(Shape.BLADE,"steppe_sword","div_claws","hyena_knuckles","skarapeya_blade");
  add(Shape.KNIFE,"jackal_daggers","skarapeya_needle");
  add(Shape.HEAVY,"steppe_axe","steppe_mace","polkan_axe");
  add(Shape.SPEAR,"steppe_spear","polkan_spear");add(Shape.POLEAXE,"steppe_halberd");add(Shape.SICKLE,"steppe_scythe");add(Shape.STAFF,"div_staff","steppe_veles_staff","skarapeya_gusli");
 }
 private static void add(Shape shape,String... names){for(String name:names)if(IDS.put(name,shape)!=null)throw new IllegalStateException(name);}
 public static Map<String,Shape> coverage(){return java.util.Collections.unmodifiableMap(IDS);}
 public static void apply(PlayerModel<?> model,LivingEntity entity,float age){
  if(!(entity instanceof net.minecraft.client.player.AbstractClientPlayer)||entity.isFallFlying()||entity.isVisuallySwimming()||entity.isSleeping())return;
  poseHand(model,entity,HumanoidArm.RIGHT,age);poseHand(model,entity,HumanoidArm.LEFT,age);
  if((entity.getMainHandItem().getItem() instanceof org.slavicmyths.content.weapons.nether.NetherWeapons.Greatsword||entity.getMainHandItem().getItem() instanceof org.slavicmyths.sisters.GneteyaGreatHammer||twoHanded(entity))&&entity.getOffhandItem().isEmpty()){
   boolean left=entity.getMainArm()==HumanoidArm.LEFT;ModelPart primary=left?model.leftArm:model.rightArm,support=left?model.rightArm:model.leftArm;
   float swing=entity.getAttackAnim(Mth.clamp(age-entity.tickCount,0,1)),wave=Mth.sin((float)Math.sqrt(swing)*Mth.PI);
   primary.xRot=-.85F-.65F*wave;primary.yRot=(left?-1:1)*-.25F;
   support.xRot=-.95F-.65F*wave;support.yRot=(left?-1:1)*.55F;support.zRot=(left?-1:1)*-.25F;
   if(twoHanded(entity)){primary.yRot=(left?-1:1)*-.4F;support.xRot=-1.085F-.43F*wave;support.yRot=(left?-1:1)*(1F-.05F*wave);support.zRot=0;}
  }
  // Gusli are supported from below; the free hand moves over the strings instead of swinging the instrument.
  if(org.slavicmyths.content.weapons.steppe.SteppeWeapons.kind(entity.getMainHandItem())==org.slavicmyths.content.weapons.steppe.SteppeWeapons.Kind.SKARAPEYA_GUSLI
      &&entity.getOffhandItem().isEmpty()&&!entity.isUsingItem()){
   boolean left=entity.getMainArm()==HumanoidArm.LEFT;
   float sign=left?-1F:1F;
   ModelPart holder=left?model.leftArm:model.rightArm,player=left?model.rightArm:model.leftArm;
   float swing=entity.getAttackAnim(Mth.clamp(age-entity.tickCount,0,1));
   float strum=Mth.sin((float)Math.sqrt(swing)*Mth.PI);
   holder.xRot=-.92F;holder.yRot=-sign*.24F;holder.zRot=sign*.06F;
   player.xRot=-1.05F+.18F*strum;player.yRot=sign*(.62F+.22F*strum);player.zRot=0;
  }
  if(org.slavicmyths.content.weapons.steppe.SteppeWeapons.visualPair(entity.getMainHandItem())&&entity.getOffhandItem().isEmpty()&&!entity.isUsingItem()){
   boolean claws=org.slavicmyths.content.weapons.steppe.SteppeWeapons.kind(entity.getMainHandItem())==org.slavicmyths.content.weapons.steppe.SteppeWeapons.Kind.DIV_CLAWS;
   float partial=Mth.clamp(age-entity.tickCount,0,1);for(HumanoidArm arm:HumanoidArm.values()){
    InteractionHand hand=arm==entity.getMainArm()?InteractionHand.MAIN_HAND:InteractionHand.OFF_HAND;
    ModelPart part=arm==HumanoidArm.LEFT?model.leftArm:model.rightArm;
    float swing=entity.swinging&&entity.swingingArm==hand?entity.getAttackAnim(partial):0;
    float hit=Mth.sin((float)Math.sqrt(swing)*Mth.PI);
    if(claws){part.xRot=-.88F-.63F*hit;part.yRot=0;part.zRot=(arm==HumanoidArm.LEFT?-1:1)*(.18F-.06F*hit);}
    else{part.xRot=-.36F-1.0F*hit;part.yRot=0;part.zRot=arm==HumanoidArm.LEFT?-.10F:.10F;}
   }
  }
  if(entity.getMainHandItem().is(org.slavicmyths.registry.ModItems.FOUR_WINDS.get())||org.slavicmyths.content.weapons.badlands.BadlandsWeapons.kind(entity.getMainHandItem())==org.slavicmyths.content.weapons.badlands.BadlandsWeapons.Kind.GAUNTLETS){
   float partial=Mth.clamp(age-entity.tickCount,0,1);
   for(HumanoidArm arm:HumanoidArm.values()){
    InteractionHand hand=arm==entity.getMainArm()?InteractionHand.MAIN_HAND:InteractionHand.OFF_HAND;
    ModelPart part=arm==HumanoidArm.LEFT?model.leftArm:model.rightArm;
    float swing=entity.swinging&&entity.swingingArm==hand?entity.getAttackAnim(partial):0;
    part.xRot=-1.1F-.6F*Mth.sin((float)Math.sqrt(swing)*Mth.PI);part.yRot=arm==HumanoidArm.LEFT?.25F:-.25F;part.zRot=0;
   }
  }
  var academy=org.slavicmyths.content.weapons.academy.AcademyRewards.spec(entity.getMainHandItem());
  if(academy==org.slavicmyths.content.weapons.academy.AcademyWeaponSpec.MENTOR||academy==org.slavicmyths.content.weapons.academy.AcademyWeaponSpec.ALCHEMY){
   float partial=Mth.clamp(age-entity.tickCount,0,1);
   for(HumanoidArm arm:HumanoidArm.values()){
    InteractionHand hand=arm==entity.getMainArm()?InteractionHand.MAIN_HAND:InteractionHand.OFF_HAND;
    if(hand==InteractionHand.OFF_HAND&&(academy!=org.slavicmyths.content.weapons.academy.AcademyWeaponSpec.MENTOR||!entity.getOffhandItem().isEmpty()))continue;
    ModelPart part=arm==HumanoidArm.LEFT?model.leftArm:model.rightArm;
    float t=entity.swingingArm==hand?entity.getAttackAnim(partial):0;
    float hit=Mth.sin((float)Math.sqrt(t)*Mth.PI),wind=WeaponMotionClient.ease(t/.22F)*(1-WeaponMotionClient.ease((t-.22F)/.22F));
    int sign=arm==HumanoidArm.LEFT?-1:1;
    part.xRot=(academy==org.slavicmyths.content.weapons.academy.AcademyWeaponSpec.MENTOR?-.68F:-.38F)-.98F*hit+.42F*wind;
    part.yRot=sign*(-.12F-.28F*hit+.24F*wind);part.zRot=sign*(.09F+.12F*wind);
   }
  }
  model.rightSleeve.copyFrom(model.rightArm);model.leftSleeve.copyFrom(model.leftArm);
 }
 private static void poseHand(PlayerModel<?> model,LivingEntity owner,HumanoidArm arm,float age){
  InteractionHand hand=arm==owner.getMainArm()?InteractionHand.MAIN_HAND:InteractionHand.OFF_HAND;
  var stack=owner.getItemInHand(hand);var id=BuiltInRegistries.ITEM.getKey(stack.getItem());
  if(!id.getNamespace().equals("slavicmyths"))return;
  Shape shape=IDS.get(id.getPath());
  if(id.getPath().equals("academy_arsenal_ring")){var mode=org.slavicmyths.content.weapons.academy.AcademyRewards.mode(stack,org.slavicmyths.content.weapons.academy.AcademyRewardMode.DAGGER);shape=switch(mode){case DAGGER->Shape.KNIFE;case SWORD->Shape.BLADE;case HAMMER,AXE->Shape.HEAVY;case SPEAR->Shape.SPEAR;default->Shape.STAFF;};}
  if(id.getPath().equals("morovoy_staff"))shape=Shape.STAFF;
  if(shape==null)return;
  if(owner.isUsingItem()&&owner.getUsedItemHand()!=hand)return; // Preserve shield/food/two-handed use.
  float partial=Mth.clamp(age-owner.tickCount,0,1);
  float swing=owner.swinging&&owner.swingingArm==hand?owner.getAttackAnim(partial):0;
  float charge=owner.isUsingItem()&&owner.getUsedItemHand()==hand?Mth.clamp((owner.getTicksUsingItem()+partial)/20F,0,1):0;
  pose(arm==HumanoidArm.LEFT?model.leftArm:model.rightArm,shape,arm==HumanoidArm.LEFT,swing,charge,owner.walkAnimation.speed(partial),age);
 }
 private static float ease(float t){t=Mth.clamp(t,0,1);return t*t*(3-2*t);}
 /** Mutates native ModelPart angles only. Vanilla resets these at the next setupAnim. */
 public static void pose(ModelPart arm,Shape shape,boolean left,float swing,float charge,float walk,float age){
  int sign=left?-1:1;
  float t=Mth.clamp(swing,0,1),prep=ease(t/.27F),hit=ease((t-.27F)/.27F),recovery=1-ease((t-.54F)/.46F);
  float windup=(prep-hit)*recovery,follow=hit*recovery;
  float sway=Mth.sin(age*.65F)*Mth.clamp(walk,0,1),use=ease(charge);
  switch(shape){
   case BLADE->{arm.xRot+=-.24F*windup+.18F*follow;arm.yRot+=sign*(-.22F*windup+.35F*follow);arm.zRot+=sign*.10F*follow;}
   case HEAVY->{arm.xRot+=-.48F*windup+.32F*follow;arm.zRot+=sign*(.18F*windup-.25F*follow);}
   case SPEAR->{arm.xRot+=-.18F*windup-.40F*follow;arm.yRot+=sign*(.12F*windup-.10F*follow);}
   case POLEAXE->{arm.xRot+=-.30F*windup+.20F*follow;arm.yRot+=sign*(-.32F*windup+.40F*follow);}
   case SICKLE->{arm.zRot+=sign*(.25F*windup-.40F*follow);arm.xRot+=-.14F*windup+.17F*follow;}
   case STAFF->{arm.xRot+=-.24F*follow;arm.yRot+=sign*.12F*follow;}
   case KNIFE->{arm.xRot+=-.48F*follow;arm.yRot+=sign*.20F*follow;}
   case SULITSA->{arm.xRot+=-.35F*use+.32F*follow;arm.zRot+=sign*.12F*use;}
   case WHIP->{arm.xRot+=-.32F*windup+.35F*follow;arm.yRot+=sign*(-.22F*windup+.28F*follow);}
  }
  arm.zRot+=sign*.025F*sway;
 }
 private static boolean twoHanded(LivingEntity e){var id=BuiltInRegistries.ITEM.getKey(e.getMainHandItem().getItem()).getPath();return java.util.Set.of("badlands_gold_tongs","badlands_berdysh","badlands_scythe","badlands_aspid_furnace","buried_hammer","desert_halberd","desert_scythe","lamya_weapon","steppe_halberd","steppe_scythe","polkan_axe","skarapeya_whip").contains(id)||id.equals("skarapeya_blade")&&!org.slavicmyths.content.weapons.steppe.SteppeWeapons.split(e.getMainHandItem());}
 private PlayerWeaponPose(){}
}
