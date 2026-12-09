package org.slavicmyths.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.slavicmyths.rpg.classes.ClassState;

/** Full-texture UVs and nine-slice plates independent of the vanilla button atlas. */
public final class ClassTheme {
 public static final int TEXT=0xFFF1E7D0,MUTED=0xFFD4C8B1,GOLD=0xFFD6B46D,ERROR=0xFFFFABA0;
 public static void image(GuiGraphics g,String file,int x,int y,int w,int h,int sw,int sh){g.blit(ClassState.id("textures/gui/classes/"+file+".png"),x,y,w,h,0,0,sw,sh,sw,sh);}
 private static final java.util.List<String> DRUZHINNIK_ICONS=java.util.List.of("bogatyr","chernyi_vityaz","druzhinnik","dushegub","groza_rati","ispolin","khranitel","khranitel_rubezhei","klinok_navi","kostolom","nebesnyi_vityaz","nesokrushimyi","oskvernennyi_strazh","pozhiratel_zhizni","predvestnik_pogibeli","proklyatyi_ispolin","ratnyi_master","ratoborets","strazh","strazh_mora","tenevoi_voin","titan_zemli","velikii_voevoda","vestnik_smerti","vityaz","vladyka_rati","vladyka_tenei","voevoda","voploshchenie_mora","zastupnik","zhnec_dush");
 public static void icon(GuiGraphics g,String id,int x,int y,int size){int ci=org.slavicmyths.rpg.classes.MageClasses.classIconIndex(id),si=org.slavicmyths.rpg.classes.MageClasses.skillIconIndex(id);if(ci>=15){image(g,id,x,y,size,size,64,64);return;}if(ci>=0){g.blit(ClassState.id("textures/gui/classes/mage_class_atlas.png"),x,y,size,size,(ci%4)*32,(ci/4)*32,32,32,128,128);return;}if(si>=0){g.blit(ClassState.id("textures/gui/classes/mage_skill_atlas.png"),x,y,size,size,(si%16)*32,(si/16)*32,32,32,512,256);return;}int hunter=org.slavicmyths.rpg.classes.HunterClasses.classIconIndex(id);if(hunter>=0){g.blit(ClassState.id("textures/gui/classes/hunter_atlas.png"),x,y,size,size,(hunter%8)*32,(hunter/8)*32,32,32,256,128);return;}int hunterSkill=org.slavicmyths.rpg.classes.HunterClasses.skillIconIndex(id);if(hunterSkill>=0){g.blit(ClassState.id("textures/gui/classes/hunter_skills_atlas.png"),x,y,size,size,(hunterSkill%16)*32,(hunterSkill/16)*32,32,32,512,256);return;}int tile=DRUZHINNIK_ICONS.indexOf(id);if(tile>=0){g.blit(ClassState.id("textures/gui/classes/druzhinnik_atlas.png"),x,y,size,size,(tile%8)*32,(tile/8)*32,32,32,256,128);return;}int skillTile=org.slavicmyths.rpg.classes.DruzhinnikClasses.iconIndex(id);if(skillTile>=4){g.blit(ClassState.id("textures/gui/classes/druzhinnik_skills_atlas.png"),x,y,size,size,(skillTile%16)*32,(skillTile/16)*32,32,32,512,256);return;}int source=org.slavicmyths.rpg.classes.ClassDefinitions.BASES.contains(id)?64:32;image(g,id,x,y,size,size,source,source);}
 public static void plate(GuiGraphics g,int x,int y,int w,int h,String state){
  var texture=ClassState.id("textures/gui/classes/ui/button_"+state+".png");
  int[] sx={0,4,92},sy={0,4,20},sw={4,88,4},sh={4,16,4},dx={x,x+4,x+w-4},dy={y,y+4,y+h-4},dw={4,w-8,4},dh={4,h-8,4};
  for(int a=0;a<3;a++)for(int b=0;b<3;b++)g.blit(texture,dx[a],dy[b],dw[a],dh[b],sx[a],sy[b],sw[a],sh[b],96,24);
 }
 public static void panel(GuiGraphics g,int x,int y,int w,int h){g.fill(x,y,x+w,y+h,0xFF211A14);g.fill(x,y,x+w,y+1,0xFF80623D);g.fill(x,y+h-1,x+w,y+h,0xFF59452E);}
 public static final class WoodButton extends Button {
  public boolean selected;private long pressedUntil;
  public WoodButton(int x,int y,int w,int h,Component label,OnPress press){super(x,y,w,h,label,press,DEFAULT_NARRATION);if(!label.getString().isBlank())setTooltip(net.minecraft.client.gui.components.Tooltip.create(label));}
  @Override public void onPress(){pressedUntil=net.minecraft.Util.getMillis()+120;super.onPress();}
  @Override protected void renderWidget(GuiGraphics g,int mx,int my,float delta){String state=!active?"disabled":net.minecraft.Util.getMillis()<pressedUntil?"pressed":selected?"selected":isHoveredOrFocused()?"hover":"normal";plate(g,getX(),getY(),getWidth(),getHeight(),state);var font=Minecraft.getInstance().font;var lines=UiText.lines(font,getMessage(),getWidth()-12,Math.max(1,(getHeight()-4)/10));int y=getY()+(getHeight()-lines.size()*10)/2+1;for(var line:lines){g.drawString(font,line,getX()+6,y,active?TEXT:MUTED,false);y+=10;}}
 }
 private ClassTheme(){}
}
