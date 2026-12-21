package org.slavicmyths.client;

import java.util.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.slavicmyths.rpg.classes.*;

/** Read-only browsing is independent of the player's actual class and equipped abilities. */
public final class ClassPathsScreen extends Screen {
    private static final int GOLD=ClassTheme.GOLD,TEXT=ClassTheme.TEXT,MUTED=ClassTheme.MUTED,GREEN=0xFF9FE09B,ACTIVE=0xFF85D8EE,PASSIVE=0xFFAC94DB;
    private static final int[] SLOTS={0,1,3,4};
    private final ClassTreeViewport camera=new ClassTreeViewport();
    private final Map<String,ClassTreeLayout.Node> treeIndex=new HashMap<>();
    private final List<SkillHit> skillHits=new ArrayList<>();
    private record SkillHit(String id,ClassTreeViewport.Rect rect){}
    private String viewed="",selectedClass="",selectedSkill="",actual="";
    private int page,offset,detailOffset,chosenSlot=-1,capture=-1;
    private boolean allClasses,dragging;
    private ClassTreeLayout.Tree tree;
    private ClassTreeViewport.Rect list,details;
    private ClassPathsLayout layout;
    private boolean expandedDetail;
    private static Component tr(String id,Object...args){return Component.translatable("classes.slavicmyths."+id,args);}
    private static Component name(String id){return ClassClient.label(id);}
    private CompoundTag data(){return ClassClient.data();}
    private boolean creative(){return minecraft.player!=null&&minecraft.player.isCreative();}
    private boolean own(){return viewed.equals(data().getString("Base"));}
    private String slotId(int slot){return data().getString(slot==3?"Passive":slot==4?"Passive2":"Active"+slot);}
    private static boolean active(ClassDefinitions.Skill s){return s.kind()==ClassDefinitions.Kind.ACTIVE;}
    private ClassTheme.WoodButton button(int x,int y,int w,Component label,net.minecraft.client.gui.components.Button.OnPress action){
        return addRenderableWidget(new ClassTheme.WoodButton(x,y,Math.max(12,w),20,label,action));
    }
    public ClassPathsScreen(){super(tr("title"));}
    @Override public boolean isPauseScreen(){return false;}
    @Override protected void renderBlurredBackground(float delta){}
    @Override public void renderBackground(GuiGraphics g,int x,int y,float delta){g.fill(0,0,width,height,0xF0100D0B);}
    public void refresh(){if(minecraft!=null)init();}
    private CompoundTag preview(){if(own())return data();var d=new CompoundTag();d.putString("Base",viewed);return d;}
    private void browse(String base){
        expandedDetail=false;viewed=base;selectedClass=base;selectedSkill="";chosenSlot=-1;offset=detailOffset=0;allClasses=!own();camera.reset();refresh();
    }
    private void tab(int p){expandedDetail=false;page=p;offset=detailOffset=0;chosenSlot=-1;refresh();}
    private List<ClassCatalog.Node> rows(){
        var nodes=ClassCatalog.nodes(viewed);
        if(own()&&!allClasses)return nodes.stream().filter(n->ClassCatalog.onPath(data(),n.id())).toList();
        return nodes;
    }
    private boolean canEquip(ClassDefinitions.Skill s){return own()&&ClassState.available(data(),s.id())&&data().getCompound("Ranks").getInt(s.id())>0;}
    private void chooseSkill(String id){expandedDetail=height<240;selectedSkill=id;detailOffset=0;var s=ClassDefinitions.SKILLS.get(id);if(chosenSlot>=0&&s!=null&&active(s)!=(chosenSlot<2))chosenSlot=-1;refresh();}
    private void assign(int slot){var s=ClassDefinitions.SKILLS.get(selectedSkill);if(s!=null&&canEquip(s)&&active(s)==(slot<2)){ClassNetwork.send(ClassNetwork.EQUIP,s.id(),slot);chosenSlot=slot;refresh();}}
    @Override protected void init(){
        clearWidgets();skillHits.clear();
        String base=data().getString("Base");
        if(viewed.isEmpty()||!base.equals(actual)){
            actual=base;viewed=ClassDefinitions.SELECTABLE_BASES.contains(base)?base:"druzhinnik";selectedClass=ClassCatalog.current(data())==null?viewed:ClassCatalog.current(data()).id();selectedSkill="";allClasses=!own();offset=detailOffset=0;camera.reset();
        }
        layout=ClassPathsLayout.create(width,height,page==1);list=layout.list();details=layout.details();
        if(height>=240||page==2)expandedDetail=false;
        if(expandedDetail){details=new ClassTreeViewport.Rect(8,5,width-16,height-10);initDetailButtons(base);button(details.right()-24,details.y()+3,20,Component.literal("×"),v->{expandedDetail=false;refresh();});return;}
        int gap=4,w=Math.min(110,(width-24-2*gap)/3),x=(width-3*w-2*gap)/2;
        for(String path:ClassDefinitions.SELECTABLE_BASES){var b=button(x,layout.pathY(),w,name(path),v->browse(path));b.selected=viewed.equals(path);x+=w+gap;}
        button(width-24,2,20,Component.literal("×"),v->onClose());
        String[] tabs={"paths_tab","skills_tab","key_settings"};int[] ws=Arrays.stream(tabs).mapToInt(t->font.width(tr(t))+14).toArray();int total=Arrays.stream(ws).sum()+8;x=Math.max(4,(width-total)/2);
        for(int i=0;i<3;i++){int p=i;var b=button(x,layout.tabsY(),ws[i],tr(tabs[i]),v->tab(p));b.selected=i==page;b.active=i!=2||!base.isEmpty();x+=ws[i]+4;}
        int top=layout.top();
        if(page==0){
            tree=ClassTreeLayout.create(viewed);treeIndex.clear();for(var n:tree.nodes())treeIndex.put(n.id(),n);
            camera.resize(new ClassTreeViewport.Rect(list.x()+4,list.y()+4,list.width()-8,list.height()-24));camera.overview(tree);
            button(list.x()+4,list.bottom()-20,Math.min(64,list.width()-8),tr("fit_short"),v->camera.fit(tree));
            initDetailButtons(base);
        }else if(page==1){
            var filter=button(list.x()+3,list.y()+2,list.width()-6,tr(allClasses?"skills_all_classes":"skills_lineage"),v->{allClasses=!allClasses;offset=0;refresh();});filter.active=own();
            offset=Math.clamp(offset,0,Math.max(0,rows().size()-visibleRows()));
            initDetailButtons(base);
            if(chosenSlot>=0&&!slotId(chosenSlot).isEmpty())button(width-78,height-27,70,tr("quick_clear"),v->ClassNetwork.send(ClassNetwork.EQUIP,"",chosenSlot));
            else if(!own()&&!base.isEmpty())button(width-78,height-27,70,tr("skills_configure"),v->browse(base));
        }else{
            int y=top+8;
            for(int i=0;i<3;i++){int k=i;var map=mapping(i);button(width/2,y,Math.max(70,width/2-16),capture==i?tr("press_key"):map.getTranslatedKeyMessage(),v->{capture=k;refresh();});y+=27;}
        }
    }
    private void initDetailButtons(String base){
        if(page==0){
            var n=ClassCatalog.node(preview(),selectedClass);if(n==null){selectedClass=viewed;n=ClassCatalog.node(preview(),viewed);}
            if(n!=null){String id=n.id();
                if(!own()){
                    var b=button(details.x()+4,details.bottom()-23,details.width()-8,tr(base.isEmpty()?"skills_choose_path":"creative_change_path",name(viewed)),v->ClassNetwork.send(ClassNetwork.CHOOSE_BASE,viewed,0));b.active=base.isEmpty()||creative();
                }else{var b=button(details.x()+4,details.bottom()-23,details.width()-8,tr("mage_promote"),v->ClassNetwork.send(ClassNetwork.ADVANCE,id,0));b.active=ClassCatalog.canAdvance(data(),id,creative());}
            }
        }else if(page==1){
            var s=ClassDefinitions.SKILLS.get(selectedSkill);
            if(s!=null&&s.base().equals(viewed)){
                int dx=details.x()+4,dw=details.width()-8,dy=details.bottom()-23;
                if(canEquip(s)){
                    int a=active(s)?0:3,b=a+1,half=(dw-3)/2;
                    var first=button(dx,dy,half,tr("assign_slot",active(s)?1:1),v->assign(a));
                    var second=button(dx+half+3,dy,dw-half-3,tr("assign_slot",2),v->assign(b));
                    first.selected=slotId(a).equals(s.id());second.selected=slotId(b).equals(s.id());
                    first.active=!first.selected;second.active=!second.selected;
                }else{
                    String blocker=own()?ClassState.blocker(data(),s.id(),creative()):"wrong_class";
                    var b=button(dx,dy,dw,tr(!own()?"skills_view_only":blocker.equals("max_rank")?"skills_learned":"study"),v->ClassNetwork.send(ClassNetwork.LEARN,s.id(),0));
                    b.active=own()&&blocker.isEmpty();
                }
            }
        }
    }
    private KeyMapping mapping(int i){return i==2?ClassClient.OPEN:ClassClient.ACTIVE[i];}
    private int visibleRows(){return layout.rowCount();}
    private int cell(){return layout.cell();}
    private ClassTreeViewport.Rect slotRect(int i){return ClassPathsLayout.slot(width,height,i);}
    private int color(ClassDefinitions.Skill s){return active(s)?ACTIVE:PASSIVE;}
    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        renderBackground(g,mx,my,delta);
        if(expandedDetail){if(page==0)renderClass(g);else renderSkill(g);for(var b:renderables)b.render(g,mx,my,delta);return;}
        var d=data();var n=ClassCatalog.current(d);String current=d.getString("Base");
        g.drawString(font,UiText.fit(font,tr("progress_compact",Math.max(1,d.getInt("Level")),d.getLong("Xp"),ClassDefinitions.xpForLevel(Math.max(1,d.getInt("Level"))),d.getInt("Points")).getString()+" · "+(n==null?tr("choose_path"):name(n.id())).getString(),width-34),8,5,GOLD);
        Component status=tr("skills_browsing",current.isEmpty()?tr("empty"):name(current),name(viewed)).copy().append(own()?"":" · ").append(own()?Component.empty():tr("skills_view_only"));
        g.drawCenteredString(font,UiText.fit(font,status.getString(),width-16),width/2,layout.statusY(),MUTED);
        if(page==0){renderTree(g,mx,my);renderClass(g);}else if(page==1){renderSkills(g,mx,my);renderSkill(g);renderSlots(g,mx,my);}else renderKeys(g);
        for(var b:renderables)b.render(g,mx,my,delta);
        if(page==0){String id=camera.hit(tree,mx,my);if(!id.isEmpty()){var cn=ClassCatalog.node(preview(),id);if(cn!=null)tooltip(g,List.of(name(id),tr("mage_stage",cn.stage(),cn.hp()),tr("skills_required_level",cn.level()),tr("class_combat_stats",cn.damage(),cn.armor(),cn.toughness())),mx,my);}}
        if(page==1)for(var hit:skillHits)if(hit.rect().contains(mx,my)){var s=ClassDefinitions.SKILLS.get(hit.id());tooltip(g,List.of(name(s.id()),tr(active(s)?"kind_active":"kind_passive"),tr("skills_required_class",name(s.branch()))),mx,my);break;}
    }
    private void renderTree(GuiGraphics g,int mx,int my){
        ClassTheme.panel(g,list.x(),list.y(),list.width(),list.height());var a=camera.area();g.fill(a.x(),a.y(),a.right(),a.bottom(),0xFF192126);g.enableScissor(a.x(),a.y(),a.right(),a.bottom());
        for(var node:tree.nodes()){var p=treeIndex.get(node.parent());if(p==null)continue;var from=camera.node(p);var to=camera.node(node);int ax=from.x()+from.width()/2,bx=to.x()+to.width()/2,ay=from.bottom(),by=to.y(),mid=(ay+by)/2,col=own()&&ClassCatalog.onPath(data(),node.id())?GREEN:0xFF826746;g.fill(ax,ay,ax+1,mid+1,col);g.fill(Math.min(ax,bx),mid,Math.max(ax,bx)+1,mid+1,col);g.fill(bx,mid,bx+1,by,col);}
        for(var node:tree.nodes()){var r=camera.node(node);if(!a.overlaps(r))continue;boolean on=own()&&ClassCatalog.onPath(data(),node.id()),available=own()&&ClassCatalog.canAdvance(data(),node.id(),creative());ClassTheme.image(g,"ui/node_"+(on?"learned":available?"available":"locked"),r.x(),r.y(),r.width(),r.height(),44,44);ClassTheme.icon(g,node.id(),r.x()+1,r.y()+1,Math.max(1,r.width()-2));if(node.id().equals(selectedClass)||on)g.renderOutline(r.x(),r.y(),r.width(),r.height(),on?GREEN:GOLD);var cn=ClassCatalog.node(preview(),node.id());if(cn!=null&&r.width()>=18&&r.height()>=18){String level=Integer.toString(cn.level());g.fill(r.x()+1,r.bottom()-10,r.right()-1,r.bottom()-1,0xDD100D0B);g.drawCenteredString(font,level,r.x()+r.width()/2,r.bottom()-9,on?GREEN:TEXT);}}
        g.disableScissor();
    }
    private void panel(GuiGraphics g,ClassTreeViewport.Rect r){ClassTheme.panel(g,r.x(),r.y(),r.width(),r.height());}
    private void details(GuiGraphics g,String id,List<Component> lines){
        panel(g,details);int x=details.x()+5,y=details.y()+5,w=details.width()-10-(expandedDetail?22:0);
        ClassTheme.icon(g,id,x,y,20);g.drawString(font,UiText.fit(font,name(id).getString(),w-25),x+25,y+5,GOLD);
        g.fill(x,y+24,x+w,y+25,0xFF80623D);drawLines(g,lines,x,y+29,w,details.bottom()-26);
    }
    private void renderClass(GuiGraphics g){
        var n=ClassCatalog.node(preview(),selectedClass);if(n==null){panel(g,details);return;}
        var lines=new ArrayList<Component>();lines.add(own()?tr("branch_level_short",n.level(),Math.max(1,data().getInt("Level"))):tr("skills_required_level",n.level()));lines.add(tr("mage_stage",n.stage(),n.hp()));lines.add(tr("class_combat_stats",n.damage(),n.armor(),n.toughness()));lines.add(tr("class_speed_stats",n.attackSpeed(),n.movement()));if(n.extra()!=0)lines.add(tr(viewed.equals("okhotnik")?"class_jump_stat":"class_knockback_stat",n.extra()));if(!n.properties().isBlank())lines.add(Component.literal(n.properties()));
        if(!n.parent().isEmpty())lines.add(tr("skills_required_class",name(n.parent())));details(g,n.id(),lines);
    }
    private void renderSkills(GuiGraphics g,int mx,int my){
        panel(g,list);skillHits.clear();var rows=rows();int c=cell(),start=layout.iconStart(),top=layout.rowTop();
        g.drawCenteredString(font,UiText.fit(font,tr("skills_active_short").getString(),2*(c+3)-2),start+c+1,list.y()+25,ACTIVE);
        g.drawCenteredString(font,UiText.fit(font,tr("skills_passive_short").getString(),2*(c+3)-2),start+3*c+7,list.y()+25,PASSIVE);
        g.enableScissor(list.x()+1,top,list.right()-1,list.bottom()-1);
        for(int i=0;i<visibleRows()&&offset+i<rows.size();i++){var n=rows.get(offset+i);int y=top+i*layout.rowHeight();boolean reached=own()&&ClassCatalog.onPath(data(),n.id());
            g.fill(list.x()+3,y,list.right()-3,y+layout.rowHeight()-2,reached?0xFF343326:0xFF22272A);
            g.drawString(font,UiText.fit(font,Component.literal(n.stage()+" · ").append(name(n.id())).getString(),Math.max(12,start-list.x()-9)),list.x()+6,y+4,reached?GOLD:TEXT);
            g.drawString(font,UiText.fit(font,tr("skills_level_short",n.level()).getString(),Math.max(12,start-list.x()-9)),list.x()+6,y+Math.min(16,layout.rowHeight()-10),MUTED);
            for(int j=0;j<4;j++){String id=n.skills().get(j);var s=ClassDefinitions.SKILLS.get(id);var r=layout.icon(i,j);int x=r.x(),ry=r.y();ClassTheme.plate(g,x,ry,c,c,"normal");ClassTheme.icon(g,id,x+2,ry+2,c-4);g.renderOutline(x,ry,c,c,selectedSkill.equals(id)?GOLD:color(s));
                boolean learned=own()&&data().getCompound("Ranks").getInt(id)>0,assigned=Arrays.stream(SLOTS).anyMatch(k->slotId(k).equals(id));
                if(learned)g.drawString(font,Component.literal("✓"),x+1,ry,GREEN);if(assigned)g.renderOutline(x+1,ry+1,c-2,c-2,GOLD);
                if(!reached&&own())g.fill(x+1,ry+1,x+c-1,ry+c-1,0x68100D0B);
                if(r.bottom()<=list.bottom())skillHits.add(new SkillHit(id,r));
            }
        }g.disableScissor();
        if(rows.size()>visibleRows()){int x=list.right()-3,y=top,h=Math.max(1,list.bottom()-top-2);g.fill(x,y,x+2,y+h,0xFF59452E);int size=Math.max(4,h*visibleRows()/rows.size()),at=y+(h-size)*offset/Math.max(1,rows.size()-visibleRows());g.fill(x,at,x+2,at+size,GOLD);}
    }
    private void renderSkill(GuiGraphics g){
        var s=ClassDefinitions.SKILLS.get(selectedSkill);if(s==null||!s.base().equals(viewed)){panel(g,details);g.drawWordWrap(font,tr("skills_pick_hint"),details.x()+5,details.y()+8,details.width()-10,MUTED);return;}
        var lines=new ArrayList<Component>();lines.add(own()?tr("branch_level_short",s.level(),Math.max(1,data().getInt("Level"))):tr("skills_required_level",s.level()));lines.add(tr(active(s)?"kind_active":"kind_passive"));lines.add(Component.translatable(s.key()+".description"));
        if(s.cooldown(1)>0)lines.add(tr("value_cooldown",String.format(Locale.ROOT,"%.1f",(own()?ClassBalance.cooldown(data(),s.id(),1):s.cooldown(1))/20.0)));
        if(s.duration(1)>0)lines.add(tr("value_duration",String.format(Locale.ROOT,"%.1f",s.duration(1)/20.0)));
        if(s.range(1)>0)lines.add(tr("value_range",String.format(Locale.ROOT,"%.1f",s.range(1))));
        lines.add(tr("skills_required_class",name(s.branch())));
        if(!own())lines.add(tr("skills_view_only"));else if(!canEquip(s)){String reason=ClassState.blocker(data(),s.id(),creative());if(!reason.isEmpty())lines.add(tr(reason));else lines.add(tr(creative()?"creative_free":"skills_cost"));}
        else lines.add(tr("skills_learned"));
        details(g,s.id(),lines);
    }
    private void drawLines(GuiGraphics g,List<Component> values,int x,int y,int w,int bottom){
        var lines=new ArrayList<net.minecraft.util.FormattedCharSequence>();for(var v:values)lines.addAll(font.split(v,Math.max(10,w-4)));
        int cap=Math.max(0,(bottom-y)/11);detailOffset=Math.clamp(detailOffset,0,Math.max(0,lines.size()-cap));if(cap==0)return;
        g.enableScissor(x,y,x+w,bottom);for(int i=0;i<cap&&i+detailOffset<lines.size();i++)g.drawString(font,lines.get(i+detailOffset),x,y+i*11,TEXT,false);g.disableScissor();if(lines.size()>cap)g.drawString(font,"↕",x+w-7,bottom-10,GOLD);
    }
    private void renderSlots(GuiGraphics g,int mx,int my){
        g.fill(0,height-43,width,height,0xFF30271E);g.drawString(font,UiText.fit(font,tr("skills_equipped").getString(),Math.max(24,(width-140)/2-12)),8,height-35,GOLD);
        for(int i=0;i<SLOTS.length;i++){int slot=SLOTS[i];var r=slotRect(i);ClassTheme.plate(g,r.x(),r.y(),r.width(),r.height(),"normal");String id=slotId(slot);if(!id.isEmpty())ClassTheme.icon(g,id,r.x()+3,r.y()+3,20);g.renderOutline(r.x(),r.y(),r.width(),r.height(),chosenSlot==slot?GOLD:slot<2?ACTIVE:PASSIVE);g.drawString(font,slot<2?""+(slot+1):"P"+(slot-2),r.x()+2,r.bottom()-9,TEXT);}
    }
    private void renderKeys(GuiGraphics g){int y=list.y()+14;for(int i=0;i<3;i++){g.drawString(font,tr(i==2?"key_menu":"binding_slot",i+1,mapping(i).getTranslatedKeyMessage()),8,y,TEXT);if(ClassClient.conflict(mapping(i)))g.drawString(font,"!",width/2-12,y,ClassTheme.ERROR);y+=27;}}
    private void tooltip(GuiGraphics g,List<Component> text,int x,int y){var lines=new ArrayList<net.minecraft.util.FormattedCharSequence>();for(var t:text)lines.addAll(font.split(t,Math.min(200,width-16)));g.renderTooltip(font,lines,x,y);}
    @Override public boolean mouseClicked(double x,double y,int button){
        if(capture>=0){setKey(InputConstants.Type.MOUSE.getOrCreate(button),hasControlDown()?KeyModifier.CONTROL:hasShiftDown()?KeyModifier.SHIFT:hasAltDown()?KeyModifier.ALT:KeyModifier.NONE);return true;}
        if(super.mouseClicked(x,y,button))return true;
        if(expandedDetail)return true;
        if(page==0&&camera.area().contains(x,y)){String id=camera.hit(tree,x,y);if(id.isEmpty()){dragging=true;}else{selectedClass=id;expandedDetail=height<240;detailOffset=0;refresh();}return true;}
        if(page==1){for(var hit:skillHits)if(hit.rect().contains(x,y)){chooseSkill(hit.id());return true;}
            for(int i=0;i<SLOTS.length;i++)if(slotRect(i).contains(x,y)){chosenSlot=SLOTS[i];String id=slotId(chosenSlot);if(!data().getString("Base").isEmpty()){viewed=data().getString("Base");allClasses=false;selectedSkill=id;offset=detailOffset=0;}refresh();return true;}}
        return false;
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){if(dragging){camera.pan(dx,dy);return true;}return super.mouseDragged(x,y,button,dx,dy);}
    @Override public boolean mouseReleased(double x,double y,int button){dragging=false;return super.mouseReleased(x,y,button);}
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){
        if(details.contains(x,y)){detailOffset-=(int)Math.signum(vertical)*2;return true;}
        if(expandedDetail)return true;
        if(page==1&&list.contains(x,y)){offset=Math.clamp(offset-(int)Math.signum(vertical),0,Math.max(0,rows().size()-visibleRows()));return true;}
        if(page==0&&camera.area().contains(x,y)){camera.zoom(x,y,vertical);return true;}return false;
    }
    private void setKey(InputConstants.Key key,KeyModifier modifier){mapping(capture).setKeyModifierAndCode(modifier,key);KeyMapping.resetMapping();minecraft.options.save();capture=-1;refresh();}
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(capture>=0){if(key==256){capture=-1;refresh();return true;}var code=InputConstants.getKey(key,scan);if(KeyModifier.isKeyCodeModifier(code))return true;setKey(code,hasControlDown()?KeyModifier.CONTROL:hasShiftDown()?KeyModifier.SHIFT:hasAltDown()?KeyModifier.ALT:KeyModifier.NONE);return true;}
        if(key==256&&expandedDetail){expandedDetail=false;refresh();return true;}
        return super.keyPressed(key,scan,mods);
    }
}
