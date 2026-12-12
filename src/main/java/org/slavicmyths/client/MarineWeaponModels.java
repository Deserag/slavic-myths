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


 void shield(){for(int y=-10;y<10;y+=2){float w=(float)Math.sqrt(Math.max(0,100-(y+1)*(y+1)));box("guard_rim",LIGHT,-w-.04F,y-.04F,-2.08F,1.08F,2.08F,4.16F);box("guard_rim",LIGHT,w-1.04F,y-.04F,-2.08F,1.08F,2.08F,4.16F);}String m="shield";for(int y=-10;y<10;y+=2){float width=(float)Math.sqrt(Math.max(0,100-(y+1)*(y+1)));box(m,BRONZE,-width,y,-2,width*2,2,4);float inner=Math.max(0,width-1.5F);if(inner>0)box(m,NAVY,-inner,y+.2F,-3.1F,inner*2,1.6F,2);}for(int y=-7;y<8;y+=4)for(int x=-6;x<=6;x+=6)if(x*x+y*y<72)box(m,(x+y)%3==0?LIGHT:TEAL,x-2.3F,y-1.5F,-4.2F,4.6F,3,2);box(m,WOOD,-3,-4,2,1,8,3);box(m,WOOD,2,-4,2,1,8,3);box(m,WOOD,-3,-4,4,6,1,1);box(m,WOOD,-3,3,4,6,1,1);}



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