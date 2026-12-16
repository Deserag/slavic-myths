package org.slavicmyths.client;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.*;
import org.slavicmyths.content.weapons.academy.*;

public final class AcademyArmorClient {
 private static final Map<String,Model> MODELS=new HashMap<>();
 public static void properties(){ItemProperties.register(AcademyRewards.item(AcademyWeaponSpec.RING),ResourceLocation.fromNamespaceAndPath("slavicmyths","academy_ring_form"),(stack,world,entity,seed)->{
  if(entity==null||entity.getMainHandItem()!=stack)return 0F;
  return (AcademyRewardMode.RING_MODES.indexOf(AcademyRewards.mode(stack,AcademyRewardMode.DAGGER))+1)/6F;
 });
  var chain=net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("slavicmyths","end_oblivion_chain")).orElseThrow();
  ItemProperties.register(chain,ResourceLocation.fromNamespaceAndPath("slavicmyths","oblivion_chain_pose"),(stack,world,entity,seed)->{
   if(entity==null||(entity.getMainHandItem()!=stack&&entity.getOffhandItem()!=stack))return .5F;
   double swing=entity.getAttackAnim(0F),walk=entity.walkAnimation.speed();
   double wave=Math.sin(entity.tickCount*.24)*(0.35+0.65*Math.min(1,walk*3))+Math.sin(swing*Math.PI*2)*1.1;
   return Math.round(4+4*Math.max(-1,Math.min(1,wave)))/8F;
  });
  var whip=net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("slavicmyths","quicksand_whip")).orElseThrow();
  ItemProperties.register(whip,ResourceLocation.fromNamespaceAndPath("slavicmyths","quicksand_whip_pose"),(stack,world,entity,seed)->{
   if(entity==null||(entity.getMainHandItem()!=stack&&entity.getOffhandItem()!=stack))return 1F/6F;
   float swing=entity.getAttackAnim(0F);
   if(swing>0){float phase=swing<.80F?swing/.80F*6F:6F-(swing-.80F)/.20F*5F;return Math.clamp(Math.round(phase),0,6)/6F;}
   return (1F+(entity.walkAnimation.speed()>.05F&&Math.sin(entity.tickCount*.35)>0?1F:0F))/6F;
  });
  var steppeWhip=net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("slavicmyths","skarapeya_whip")).orElseThrow();
  ItemProperties.register(steppeWhip,ResourceLocation.fromNamespaceAndPath("slavicmyths","skarapeya_whip_pose"),(stack,world,entity,seed)->{
   if(entity==null||(entity.getMainHandItem()!=stack&&entity.getOffhandItem()!=stack))return 1F/6F;
   float swing=entity.getAttackAnim(0F);
   if(swing>0){float phase=swing<.80F?swing/.80F*6F:6F-(swing-.80F)/.20F*5F;return Math.clamp(Math.round(phase),0,6)/6F;}
   return (entity.walkAnimation.speed()>.05F&&Math.sin(entity.tickCount*.35)>0?0F:1F)/6F;
  });
 }
 public static void register(RegisterClientExtensionsEvent e){
  e.registerItem(new IClientItemExtensions(){
   @Override public HumanoidModel<?> getHumanoidArmorModel(LivingEntity wearer,ItemStack stack,EquipmentSlot slot,HumanoidModel<?> original){
    if(!(stack.getItem() instanceof AcademyRewards.Piece))return original;
    var mode=AcademyRewards.mode(stack,AcademyRewardMode.CREATOR);boolean slim=wearer instanceof AbstractClientPlayer p&&p.getSkin().model()==PlayerSkin.Model.SLIM;
    var model=MODELS.computeIfAbsent(mode.name()+slot.getName()+slim,k->create(mode,slot,slim));model.animate(wearer);
    return ArmorSlotVisibility.apply(model,slot);
   }
  },AcademyRewards.armor().toArray(net.minecraft.world.item.Item[]::new));
  e.registerItem(new IClientItemExtensions(){
   @Override public HumanoidModel<?> getHumanoidArmorModel(LivingEntity wearer,ItemStack stack,EquipmentSlot slot,HumanoidModel<?> original){
    if(!(stack.getItem() instanceof org.slavicmyths.content.armor.end.EndArmor.Piece piece))return original;
    boolean slim=wearer instanceof AbstractClientPlayer p&&p.getSkin().model()==PlayerSkin.Model.SLIM;
    var model=MODELS.computeIfAbsent(piece.definition.id+slot.getName()+slim,k->createRig("/assets/slavicmyths/armor/end_drop/"+piece.definition.id+"_rig.json",slot,slim));
    model.animate(wearer);return ArmorSlotVisibility.apply(model,slot);
   }
  },org.slavicmyths.content.armor.end.EndArmor.items().toArray(net.minecraft.world.item.Item[]::new));
 }
 private static float v(com.google.gson.JsonArray a,int i){return a.get(i).getAsFloat();}
 private static Model create(AcademyRewardMode mode,EquipmentSlot slot,boolean slim){
  String name=mode==AcademyRewardMode.DEVOURER?"devourer":"creator";
  return createRig("/assets/slavicmyths/academy/armor_"+name+"_rig.json",slot,slim);
 }
 private static Model createRig(String path,EquipmentSlot slot,boolean slim){
  try(var stream=AcademyArmorClient.class.getResourceAsStream(path);var r=new InputStreamReader(Objects.requireNonNull(stream),StandardCharsets.UTF_8)){
   var data=JsonParser.parseReader(r).getAsJsonObject();var mesh=new MeshDefinition();var root=mesh.getRoot();
   var atlas=data.getAsJsonArray("atlas");int width=atlas.get(0).getAsInt(),height=atlas.get(1).getAsInt(),columns=width/32;
   if(width<32||height<32||width%32!=0||height%32!=0)throw new IllegalArgumentException("Invalid armor atlas: "+path);
   for(String bone:List.of("head","hat","body","left_arm","right_arm","left_leg","right_leg")){
    float x=bone.equals("left_arm")?5:bone.equals("right_arm")?-5:bone.equals("left_leg")?1.9F:bone.equals("right_leg")?-1.9F:0;
    float y=bone.endsWith("arm")?(slim?2.5F:2F):bone.endsWith("leg")?12F:0;
    root.addOrReplaceChild(bone,CubeListBuilder.create(),PartPose.offset(x,y,0));
   }
   var animated=new ArrayList<String[]>();var groups=new LinkedHashMap<String,Integer>();
   for(var raw:data.getAsJsonArray("parts")){
    var p=raw.getAsJsonObject();if(!p.get("slot").getAsString().equals(slot.getName()))continue;
    String bone=p.get("bone").getAsString(),part=p.get("name").getAsString();int tile=p.get("mat").getAsInt();var off=p.getAsJsonArray("offset");var size=p.getAsJsonArray("size");var pivot=p.getAsJsonArray("pivot");var rot=p.getAsJsonArray("rotation");
    float x=v(off,0),w=v(size,0),px=v(pivot,0);if(slim&&bone.endsWith("arm")){float c=bone.equals("left_arm")?1F:-1F;x=(x-c)*.75F+c*.5F;px*=.75F;w*=.75F;}
    root.getChild(bone).addOrReplaceChild(part,CubeListBuilder.create().texOffs(tile%columns*32,tile/columns*32).addBox(x,v(off,1),v(off,2),w,v(size,1),v(size,2)),PartPose.offsetAndRotation(px,v(pivot,1),v(pivot,2),v(rot,0),v(rot,1),v(rot,2)));
    if(!p.get("animation").getAsString().isEmpty()){
     String group=p.has("group")?bone+"|"+p.get("group").getAsString():bone+"|"+pivot+"|"+p.get("animation").getAsString();
     int phase=groups.computeIfAbsent(group,k->groups.size());animated.add(new String[]{bone,part,Integer.toString(phase)});
    }
   }
   var baked=LayerDefinition.create(mesh,width,height).bakeRoot();var moving=new ArrayList<AnimatedPart>();for(var entry:animated)moving.add(new AnimatedPart(baked.getChild(entry[0]).getChild(entry[1]),Integer.parseInt(entry[2])));
   return new Model(baked,moving);
  }catch(java.io.IOException ex){throw new IllegalStateException("Cannot read primordial armor rig",ex);}
 }
 private record AnimatedPart(ModelPart part,int phase){}
 private static final class Model extends HumanoidModel<LivingEntity>{
  final List<AnimatedPart> moving;
  Model(ModelPart root,List<AnimatedPart> moving){super(root);this.moving=List.copyOf(moving);}
  void animate(LivingEntity e){for(var row:moving){var part=row.part();int i=row.phase();part.resetPose();part.xRot+=(float)Math.sin(e.tickCount*.075-i*.35)*.085F;part.zRot+=(float)Math.cos(e.tickCount*.065-i*.24)*.055F;}}
 }
 private AcademyArmorClient(){}
}
