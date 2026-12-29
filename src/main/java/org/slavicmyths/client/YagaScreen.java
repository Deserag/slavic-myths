package org.slavicmyths.client;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.*;
import org.slavicmyths.yaga.*;
/** Standard Forge menu UI. Help is opt-in, and reward visibility follows synchronized server stage. */
public final class YagaScreen extends AbstractContainerScreen<YagaMenu>{
 private boolean guides,topics;
 private static final int BASE_CONTROLS=5;
 private int popup,page,last=-1;private final List<Button> controls=new ArrayList<>();private final Map<Button,Integer> tabs=new HashMap<>();
 public YagaScreen(YagaMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=320;imageHeight=236;}
 private Component tr(String key,Object...args){return Component.translatable("yaga."+key,args);}private void send(int action){minecraft.gameMode.handleInventoryButtonClick(menu.containerId,action);}
 private Button button(int x,int y,int w,String text,Runnable run){Component label=tr(text);Button b=addRenderableWidget(FolkUi.button(leftPos+x,topPos+y,w,16,label,false,v->run.run()));if(font.width(label)<=w-10)b.setTooltip(null);controls.add(b);return b;}
 @Override protected void init(){super.init();controls.clear();tabs.clear();last=-1;page=0;popup=0;String[] names={"talk","quests","exchange","cauldron"};for(int i=0;i<4;i++){final int tab=i;Button b=button(8+i*77,126,74,"tab."+names[i],()->{menu.clientTab(tab);send(tab);page=0;popup=0;topics=false;guides=false;last=-1;});tabs.put(b,i);}button(300,5,14,"help",()->popup=menu.tab()<2?1:2);refresh();}
 private void refresh(){if(controls.size()>BASE_CONTROLS){for(int i=controls.size()-1;i>=BASE_CONTROLS;i--){Button b=controls.remove(i);removeWidget(b);}}int tab=menu.tab();if(tab==0){
   if(!topics){button(112,87,97,"talk.work",()->send(10));button(213,87,97,"talk.question",()->{topics=true;send(11);last=-1;});button(112,106,97,"talk.forest",()->send(12));}
   else{Button mor=addRenderableWidget(Button.builder(org.slavicmyths.quest185.Quest185Story.text("about_mor"),v->send(700)).bounds(leftPos+112,topPos+87,97,16).build());controls.add(mor);
    Button night=addRenderableWidget(Button.builder(org.slavicmyths.karachun.NightContent.text("npc_title"),v->send(702)).bounds(leftPos+213,topPos+87,97,16).build());controls.add(night);
    Button frost=addRenderableWidget(Button.builder(org.slavicmyths.morozko.FrostContent.text("npc_title"),v->send(701)).bounds(leftPos+112,topPos+106,97,16).build());controls.add(frost);button(213,106,97,"talk.back",()->{topics=false;send(0);last=-1;});}
   button(12,107,84,"talk.bye",()->send(13));}

  if(tab==1){button(12,64,84,"guides",()->{guides=!guides;last=-1;});
   if(guides){for(int i=0;i<7;i++){final int target=i;String id=i<3?org.slavicmyths.guides.GuideQuests.TARGETS[i]:org.slavicmyths.bogatyr.HeroIntroductions.IDS.get(i-3);var b=addRenderableWidget(Button.builder(Component.translatable("entity.slavicmyths."+id),v->send(704+target)).bounds(leftPos+112,topPos+33+i*13,198,12).build());b.active=menu.stage()>=1;b.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable(i<3?"hero_intro.direction":"hero_route.dialogue")));controls.add(b);}}
   else{
    button(12,85,84,"research",()->send(703));
    button(112,25,95,"ui.story",()->{page=0;last=-1;}).active=menu.stage()<3&&page!=0;
    button(212,25,98,"ui.contract",()->{page=1;last=-1;}).active=menu.stage()<3&&page!=1;
    boolean repeat=repeatQuest(),active=repeat?menu.contractActive():menu.mainActive();
    int stage=menu.stage();
    Button action=button(223,104,87,active?"submit":"accept",()->send(repeat?(active?220:120):(active?200+stage:100+stage)));
    action.active=!repeat||stage>=questEntry().stage&&menu.contractWait()==0;
   }}

  if(tab==2){button(265,22,14,"next",()->{page=(page+1)%((YagaServices.EXCHANGES.length+2)/3);last=-1;});for(int row=0;row<3;row++){final int id=page*3+row;if(id>=YagaServices.EXCHANGES.length)break;Button b=button(234,44+row*25,76,"exchange",()->send(400+id));b.active=(!YagaServices.EXCHANGES[id].id.equals("veles_oath_iv")||menu.oathUnlocked())&&menu.stage()>=YagaServices.EXCHANGES[id].stage&&YagaServices.has(minecraft.player.getInventory(),YagaServices.EXCHANGES[id].inputs);}button(12,107,84,"accessories",()->send(711)).active=menu.stage()>=3;}
  if(tab==3){button(112,44,16,"previous",()->send(500+Math.floorMod(menu.recipe()-1,YagaServices.BREWS.length)));button(294,44,16,"next",()->send(500+(menu.recipe()+1)%YagaServices.BREWS.length));Button b=button(230,81,80,"brew",()->send(600));b.active=menu.stage()>=YagaServices.BREWS[menu.recipe()].stage;}
 }
 @Override protected void containerTick(){super.containerTick();int signature=Objects.hash(menu.tab(),menu.stage(),menu.mainActive(),menu.contractActive(),menu.contract(),menu.contractWait()>0,menu.recipe(),page);if(signature!=last){last=signature;refresh();}if(menu.tab()==2){for(int row=0;row<3&&page*3+row<YagaServices.EXCHANGES.length;row++){int index=BASE_CONTROLS+1+row;if(index<controls.size()){var offer=YagaServices.EXCHANGES[page*3+row];controls.get(index).active=(!offer.id.equals("veles_oath_iv")||menu.oathUnlocked())&&menu.stage()>=offer.stage&&YagaServices.has(minecraft.player.getInventory(),offer.inputs);}}}for(Map.Entry<Button,Integer> e:tabs.entrySet())e.getKey().active=e.getValue()!=menu.tab();}
 private boolean repeatQuest(){return page==1||menu.stage()>=3;}
 private YagaServices.Entry questEntry(){
  return repeatQuest()?YagaServices.CONTRACTS[YagaServices.POOL[menu.contract()]]:YagaServices.MAIN[menu.stage()];
 }
 private void text(GuiGraphics m,Component t,int x,int y,int width,int max,int color){List<net.minecraft.util.FormattedCharSequence> lines=font.split(t,width);for(int i=0;i<Math.min(lines.size(),max);i++)m.drawString(font,lines.get(i),x,y+i*9,color,false);}
 private void icon(GuiGraphics m,ItemStack s,int x,int y){m.renderItem(s,x,y);m.renderItemDecorations(font,s,x,y);}
 @Override protected void renderBg(GuiGraphics m,float partial,int mx,int my){FolkUi.frame(m,leftPos,topPos,imageWidth,imageHeight);m.fill(leftPos+104,topPos+24,leftPos+312,topPos+122,0xffeee0c1);for(net.minecraft.world.inventory.Slot slot:menu.slots)if(slot.isActive()){m.fill(leftPos+slot.x-1,topPos+slot.y-1,leftPos+slot.x+17,topPos+slot.y+17,0xff241b17);m.fill(leftPos+slot.x,topPos+slot.y,leftPos+slot.x+16,topPos+slot.y+16,0xff9b8664);}Entity e=minecraft.level.getEntity(menu.npcId);if(menu.tab()!=1&&e instanceof BabaYaga)preview(m,mx,my,(BabaYaga)e);}
 @Override protected void renderLabels(GuiGraphics m,int mx,int my){m.drawString(font,title,12,7,0xffefd5a0,false);m.drawString(font,tr("ui.trust",menu.stage(),tr("favor."+menu.stage())),137,7,0xffefd5a0,false);
  for(int i=0;i<3;i++)m.fill(137+i*25,18,159+i*25,21,i<menu.stage()?0xffd8b36a:0xff463025);
  if(menu.tab()==0){text(m,tr(menu.dialogue()==1?"dialogue.question":menu.dialogue()==2?"dialogue.forest":"dialogue.stage"+menu.stage()),112,44,198,4,0xff2c211b);}
  if(menu.tab()==1&&!guides){
   var entry=questEntry();boolean repeat=repeatQuest(),active=repeat?menu.contractActive():menu.mainActive();
   text(m,tr("quest."+entry.id+".title"),112,44,198,1,FolkUi.INK);
   text(m,tr("quest."+entry.id+".desc"),112,54,198,2,FolkUi.INK);
   if(entry.inputs.length==0)text(m,tr("quest.boss_proof"),112,75,198,2,FolkUi.INK);
   else for(int i=0;i<entry.inputs.length;i++){FolkUi.slot(m,112+i*25,76,19,false);icon(m,entry.inputs[i].stack(),113+i*25,77);}
   if(menu.stage()>0){text(m,tr("reward"),112,107,69,1,FolkUi.INK);icon(m,entry.output(),185,103);}
   else text(m,tr("reward.hidden"),112,104,105,2,FolkUi.INK);
   if(repeat&&menu.contractWait()>0)text(m,tr("cooldown",menu.contractWait()),13,108,84,1,FolkUi.INK);
   else text(m,tr("ui."+(repeat&&menu.stage()<entry.stage?"locked":active?"active":"available")),13,107,85,2,FolkUi.INK);
  }

  if(menu.tab()==2){for(int row=0;row<3;row++){if(page*3+row>=YagaServices.EXCHANGES.length)break;YagaServices.Entry e=YagaServices.EXCHANGES[page*3+row];for(int i=0;i<e.inputs.length;i++)icon(m,e.inputs[i].stack(),112+i*22,44+row*25);m.drawString(font,tr("arrow"),190,48+row*25,0xff44382b,false);icon(m,e.output(),204,44+row*25);}}
  if(menu.tab()==3){YagaServices.Entry e=YagaServices.BREWS[menu.recipe()];text(m,e.output().getHoverName(),132,47,156,1,0xff36271b);text(m,tr("recipe."+e.id),112,59,198,2,0xff44382b);m.drawString(font,tr("ingredients"),120,96,0xff36271b,false);m.drawString(font,tr("vessel"),213,96,0xff36271b,false);icon(m,e.output(),208,81);for(int i=0;i<4;i++)if(menu.input.getItem(i).isEmpty())icon(m,e.inputs[i].stack(),126+i*28,108);if(menu.stage()<e.stage)text(m,tr("locked"),112,83,94,1,0xff652c23);}
 }
 @Override public void render(GuiGraphics m,int x,int y,float partial){for(Button b:controls)b.visible=popup==0;super.render(m,x,y,partial);if(popup==0){renderTooltip(m,x,y);if(menu.tab()==0&&x>=leftPos+112&&x<leftPos+310&&y>=topPos+44&&y<topPos+82)m.renderTooltip(font,font.split(tr(menu.dialogue()==1?"dialogue.question":menu.dialogue()==2?"dialogue.forest":"dialogue.stage"+menu.stage()),235),x,y);if(menu.tab()==1&&!guides){
   var entry=questEntry();
   for(int i=0;i<entry.inputs.length;i++){
    int sx=leftPos+113+i*25;
    if(x>=sx&&x<sx+16&&y>=topPos+77&&y<topPos+93)
     m.renderTooltip(font,List.of(entry.inputs[i].stack().getHoverName(),tr("ui.source."+entry.inputs[i].id.substring(entry.inputs[i].id.indexOf(':')+1))),java.util.Optional.empty(),x,y);
   }
   if(menu.stage()>0&&x>=leftPos+185&&x<leftPos+201&&y>=topPos+103&&y<topPos+119)m.renderTooltip(font,entry.output(),x,y);
  }if(menu.tab()==2)for(int row=0;row<3;row++){if(page*3+row>=YagaServices.EXCHANGES.length)break;YagaServices.Entry e=YagaServices.EXCHANGES[page*3+row];if(y>=topPos+44+row*25&&y<topPos+60+row*25){for(int i=0;i<e.inputs.length;i++)if(x>=leftPos+112+i*22&&x<leftPos+128+i*22)m.renderTooltip(font,e.inputs[i].stack(),x,y);if(x>=leftPos+204&&x<leftPos+220)m.renderTooltip(font,e.output(),x,y);}}if(menu.tab()==3){YagaServices.Entry e=YagaServices.BREWS[menu.recipe()];for(int i=0;i<4;i++)if(menu.input.getItem(i).isEmpty()&&x>=leftPos+126+i*28&&x<leftPos+142+i*28&&y>=topPos+108&&y<topPos+124)m.renderTooltip(font,e.inputs[i].stack(),x,y);}}else{m.pose().pushPose();m.pose().translate(0,0,500);try{m.fill(leftPos+30,topPos+35,leftPos+290,topPos+124,0xff241b17);m.fill(leftPos+32,topPos+37,leftPos+288,topPos+122,0xffdac6a1);m.drawString(font,tr(popup==1?"help.favor.title":"help.services.title"),leftPos+40,topPos+42,0xff36271b,false);text(m,tr(popup==1?"help.favor.body":"help.services.body"),leftPos+40,topPos+55,235,7,0xff44382b);m.drawString(font,tr("close"),leftPos+274,topPos+41,0xff652c23,false);}finally{m.pose().popPose();}}}
 private void preview(GuiGraphics graphics,int mouseX,int mouseY,BabaYaga entity){
  float horizontal=(float)Math.atan((leftPos+54-mouseX)/40F),vertical=(float)Math.atan((topPos+72-mouseY)/40F);
  var pitch=new org.joml.Quaternionf().rotateX(vertical*20*(float)Math.PI/180);
  var rotation=new org.joml.Quaternionf().rotateZ((float)Math.PI).mul(pitch);
  float body=entity.yBodyRot,yaw=entity.getYRot(),oldPitch=entity.getXRot(),head=entity.yHeadRot,oldHead=entity.yHeadRotO;
  graphics.enableScissor(leftPos+12,topPos+38,leftPos+100,topPos+105);
  try{entity.yBodyRot=180+horizontal*20;entity.setYRot(180+horizontal*40);entity.setXRot(-vertical*20);entity.yHeadRot=entity.yHeadRotO=entity.getYRot();
   InventoryScreen.renderEntityInInventory(graphics,leftPos+54,topPos+104,35,new org.joml.Vector3f(),rotation,pitch,entity);
  }finally{graphics.disableScissor();entity.yBodyRot=body;entity.setYRot(yaw);entity.setXRot(oldPitch);entity.yHeadRot=head;entity.yHeadRotO=oldHead;}
 }
 @Override public boolean mouseClicked(double x,double y,int button){if(popup!=0){if(x>=leftPos+270&&y>=topPos+37&&x<=leftPos+290&&y<=topPos+54||x<leftPos+30||x>leftPos+290||y<topPos+35||y>topPos+124)popup=0;return true;}return super.mouseClicked(x,y,button);}
 @Override public boolean keyPressed(int key,int scan,int mods){if(popup!=0){if(key==256)popup=0;return true;}return super.keyPressed(key,scan,mods);}
}
