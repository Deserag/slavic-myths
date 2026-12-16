package org.slavicmyths.client;
import java.util.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.slavicmyths.marine.*;
import org.slavicmyths.content.weapons.marine.MarineWeapons;
import org.slavicmyths.content.weapons.marine.PharaohkaTrident;
import org.slavicmyths.content.weapons.marine.ZhelvaShield;

/** Approved V2 marine geometry. Weapon coordinates use native model pixels; shield is unchanged. */
public final class MarineWeaponModels {
 static final int TEAL=0xff24bbc2,NAVY=0xff173b50,BRONZE=0xffb68b47,LIGHT=0xff72e6df,DARK=0xff26343d,WOOD=0xff4f3a2b;
 static final ResourceLocation WHITE=ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
 static final ResourceLocation WEAPON_WHITE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/item/marine_weapon_v2_white.png");
 final FolkModelGeometry geometry=new FolkModelGeometry();
 final Map<String,Map<Integer,ModelPart>> meshes=new HashMap<>();
 public MarineWeaponModels(){MarineWeaponGeometryV2.add(this);shield();}
 void box(String model,int color,float x,float y,float z,float w,float h,float d){var part=meshes.computeIfAbsent(model,k->new LinkedHashMap<>()).computeIfAbsent(color,k->geometry.part(model.equals("shield")||model.equals("guard_rim")?16:64,model.equals("shield")||model.equals("guard_rim")?16:64));geometry.box(part,x,y,z,w,h,d);}


 void shield(){
  String m="shield";
  // A shaped bronze shell, inset navy plate and raised teal scales.
  for(int y=-9;y<9;y+=3){
   float w=(float)Math.sqrt(Math.max(0,81-(y+1.5F)*(y+1.5F)));
   box(m,BRONZE,-w,y,-1.25F,2*w,3,2.5F);
   float inner=Math.max(0,w-1.05F);
   if(inner>0)box(m,NAVY,-inner,y+.22F,-1.90F,2*inner,2.56F,.65F);
   box("guard_rim",LIGHT,-w-.08F,y+.05F,-2.08F,.55F,2.9F,3.46F);
   box("guard_rim",LIGHT,w-.47F,y+.05F,-2.08F,.55F,2.9F,3.46F);
  }
  for(int y=-5;y<=5;y+=5)for(int x=-4;x<=4;x+=4){
   box(m,TEAL,x-1.15F,y-1.35F,-2.48F,2.3F,2.7F,.58F);
   box(m,LIGHT,x-.56F,y-.95F,-2.63F,1.12F,.52F,.15F);
  }
  box(m,WOOD,-2.9F,-3.6F,1.25F,.8F,7.2F,2.1F);
  box(m,WOOD,2.1F,-3.6F,1.25F,.8F,7.2F,2.1F);
  box(m,WOOD,-2.1F,-3.6F,2.55F,4.2F,.8F,.8F);
  box(m,WOOD,-2.1F,2.8F,2.55F,4.2F,.8F,.8F);
 }

 public void render(String model,PoseStack pose,MultiBufferSource out,int light,int overlay){render(model,pose,out,light,overlay,false);}
 public void render(String model,PoseStack pose,MultiBufferSource out,int light,int overlay,boolean foil){
  for(var part:meshes.get(model).entrySet()){
   boolean shieldPart=model.equals("shield")||model.equals("guard_rim");
   var texture=shieldPart?WHITE:WEAPON_WHITE;
   var type=shieldPart?RenderType.entityCutoutNoCull(texture):RenderType.entityCutout(texture);
   var buffer=net.minecraft.client.renderer.entity.ItemRenderer.getFoilBufferDirect(out,type,true,foil);
   part.getValue().render(pose,buffer,model.equals("staff")&&part.getKey()==0xffbcf0d7?0xF000F0:light,overlay,part.getKey());
  }
 }
 public void renderGuard(PoseStack pose,MultiBufferSource out,int overlay){
  render("guard_rim",pose,out,0xF000F0,overlay,false);
 }
 public static String name(ItemStack stack){return stack.is(ZhelvaShield.ITEM.get())?"shield":stack.is(MarineWeapons.ANCHOR.get())?"anchor":stack.is(MarineWeapons.STAFF.get())?"staff":stack.is(PharaohkaTrident.ITEM.get())?"trident":"harpoon";}
}