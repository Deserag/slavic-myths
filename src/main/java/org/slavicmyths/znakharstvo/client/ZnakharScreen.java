package org.slavicmyths.znakharstvo.client;

import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.slavicmyths.znakharstvo.*;

public final class ZnakharScreen extends AbstractContainerScreen<ZnakharMenu> {
    private static final int BOOK_W=192,GAP=4,COLS=4,ROWS=7,PER_PAGE=COLS*ROWS;
    private static final int INK=0xff33271f,PAPER=0xffe4d1aa,EDGE=0xff594331;
    private static final String[] ICONS={"herbal_powder","vitality_1_1","bandage_heal","coating_poison","staff_heal","relic_guard","doll_blank","template_vitality"};
    private Button craft;
    private EditBox search;
    private boolean bookOpen,onlyCraftable,captured;
    private int category=-1,page;
    private final List<Integer> shown=new ArrayList<>();
    private boolean[] available;
    private ItemStack[] snapshot;
    private int snapshotSelected=-1;
    private String query="";
    public ZnakharScreen(ZnakharMenu menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=224;imageHeight=230;inventoryLabelX=32;inventoryLabelY=137;
    }
    public static void register(RegisterMenuScreensEvent event){event.register(ZnakharContent.MENU.get(),ZnakharScreen::new);}
    private Component tr(String id,String fallback){return Component.translatableWithFallback("screen.slavicmyths.znakhar."+id,fallback);}
    private boolean wide(){return width>=imageWidth+BOOK_W+GAP+12;}
    private int bx(){return wide()?leftPos-BOOK_W-GAP:Math.max(0,(width-BOOK_W)/2);}
    private int by(){return topPos;}
    public boolean isBookOpen(){return bookOpen;}
    public int bookX(){return bx();}
    public int bookY(){return by();}
    public int bookWidth(){return BOOK_W;}
    public int bookHeight(){return imageHeight;}
    @Override protected void init(){
        super.init();
        craft=addRenderableWidget(Button.builder(tr("craft","Приготовить"),b->send(0)).bounds(leftPos+91,topPos+102,119,18).build());
        search=new EditBox(font,0,0,135,18,tr("search","Поиск..."));
        search.setMaxLength(80);search.setHint(tr("search","Поиск..."));search.setValue(query);
        search.setResponder(s->{query=s;page=0;rebuild();});
        relayout();
        refresh();
    }
    private void send(int action){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,action);}
    private void relayout(){
        leftPos=bookOpen&&wide()?(width-imageWidth-BOOK_W-GAP)/2+BOOK_W+GAP:(width-imageWidth)/2;
        craft.setX(leftPos+91);craft.setY(topPos+102);
        search.setX(bx()+7);search.setY(by()+23);
    }
    private void toggle(){
        bookOpen=!bookOpen;search.setFocused(false);relayout();
        if(bookOpen)refresh();
    }
    private void refresh(){
        var all=ZnakharRecipes.all();available=new boolean[all.size()];
        for(int i=0;i<all.size();i++)available[i]=menu.canFill(all.get(i));
        snapshot=new ItemStack[menu.slots.size()];
        for(int i=0;i<snapshot.length;i++)snapshot[i]=menu.slots.get(i).getItem().copy();
        snapshotSelected=menu.selected;
        rebuild();
    }
    private void rebuild(){
        if(available==null)return;
        shown.clear();String q=query.strip().toLowerCase(Locale.ROOT);
        var all=ZnakharRecipes.all();
        for(int i=0;i<all.size();i++){
            var r=all.get(i);
            if(!ZnakharRecipes.valid(r)||category>=0&&ZnakharRecipes.category(r)!=category||onlyCraftable&&!available[i])continue;
            if(!q.isEmpty()&&!r.result().getHoverName().getString().toLowerCase(Locale.ROOT).contains(q)&&!r.id().contains(q))continue;
            shown.add(i);
        }
        page=Math.max(0,Math.min(page,pages()-1));
    }
    private int pages(){return Math.max(1,(shown.size()+PER_PAGE-1)/PER_PAGE);}
    private boolean inventoryChanged(){
        if(snapshot==null||snapshotSelected!=menu.selected||snapshot.length!=menu.slots.size())return true;
        for(int i=0;i<snapshot.length;i++){
            var now=menu.slots.get(i).getItem();var before=snapshot[i];
            if(now.getCount()!=before.getCount()||!now.isEmpty()&&!ItemStack.isSameItemSameComponents(now,before))return true;
        }
        return false;
    }
    @Override protected void containerTick(){super.containerTick();if(bookOpen&&inventoryChanged())refresh();}
    private static boolean inside(double x,double y,int l,int t,int w,int h){return x>=l&&x<l+w&&y>=t&&y<t+h;}
    private void frame(GuiGraphics g,int x,int y,int w,int h,int fill){
        g.fill(x,y,x+w,y+h,EDGE);g.fill(x+1,y+1,x+w-1,y+h-1,0xffbda27c);g.fill(x+3,y+3,x+w-3,y+h-3,fill);
    }
    private void centered(GuiGraphics g,String s,int x,int y,int color,int max){
        String text=font.plainSubstrByWidth(s,max);
        g.drawString(font,text,x-font.width(text)/2,y,color,false);
    }
    private void label(GuiGraphics g,String id,String name,int x,int y){g.drawString(font,tr(id,name),leftPos+x,topPos+y,INK,false);}
    private void slot(GuiGraphics g,int x,int y){
        g.fill(x-1,y-1,x+17,y+17,0xff6d5943);g.fill(x,y,x+16,y+16,0xffb9a583);g.fill(x,y+15,x+16,y+16,0xfff0dfbf);
    }
    private void ghost(GuiGraphics g,int index,ZnakharRecipes.Part part){
        var s=menu.slots.get(index);
        if(s.hasItem())return;
        ItemStack stack=part.stack();if(stack.isEmpty())return;
        int x=leftPos+s.x,y=topPos+s.y;
        g.renderItem(stack,x,y);g.renderItemDecorations(font,stack,x,y);
        g.fill(x,y,x+16,y+16,0x88d7c3a0);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
        frame(g,leftPos,topPos,imageWidth,imageHeight,PAPER);
        g.fill(leftPos+5,topPos+5,leftPos+imageWidth-5,topPos+20,0xff594331);
        centered(g,title.getString(),leftPos+imageWidth/2,topPos+9,0xfff8ecd0,imageWidth-16);
        label(g,"catalysts","Катализаторы",8,25);
        label(g,"ingredients","Сырьё",92,25);
        label(g,"result","Результат",166,43);
        for(var s:menu.slots)slot(g,leftPos+s.x,topPos+s.y);
        g.fill(leftPos+73,topPos+34,leftPos+74,topPos+108,0xffb69b74);
        g.drawString(font,"→",leftPos+155,topPos+65,EDGE,false);
        var r=menu.recipe();
        for(int i=0;i<r.input().size()&&i<9;i++)ghost(g,i,r.input().get(i));
        for(int i=0;i<r.catalysts().size()&&i<4;i++)ghost(g,9+i,r.catalysts().get(i));
        if(!menu.slots.get(13).hasItem()){
            int x=leftPos+182,y=topPos+61;g.renderItem(r.result(),x,y);g.fill(x,y,x+16,y+16,0x88d7c3a0);
        }
        frame(g,leftPos+8,topPos+113,20,20,bookOpen?0xffa38b67:0xffd5bd90);
        g.renderItem(new ItemStack(Items.KNOWLEDGE_BOOK),leftPos+10,topPos+115);
        String station=ZnakharRecipes.station(r);
        String name=r.result().getHoverName().getString();
        if(!station.isEmpty())name=station+": "+name;
        g.drawString(font,font.plainSubstrByWidth(name,182),leftPos+34,topPos+123,INK,false);
        g.fill(leftPos+8,topPos+134,leftPos+imageWidth-8,topPos+135,0xffb69b74);
    }
    private void drawBook(GuiGraphics g,int mx,int my,float delta){
        int x=bx(),y=by();frame(g,x,y,BOOK_W,imageHeight,0xff3d352e);
        centered(g,"Книга рецептов",x+BOOK_W/2,y+8,0xfff4e3bf,BOOK_W-40);
        frame(g,x+BOOK_W-20,y+4,15,15,0xff9a7858);centered(g,"×",x+BOOK_W-12,y+8,0xffffffff,14);
        search.render(g,mx,my,delta);
        int fx=x+146,fy=y+23;
        frame(g,fx,fy,39,18,onlyCraftable?0xff416e42:0xff827364);
        centered(g,onlyCraftable?"✓":"Все",fx+19,fy+5,0xffffffff,36);
        for(int row=0;row<=ZnakharRecipes.CATEGORIES.size();row++){
            int cy=y+44+row*19,idx=row-1;
            boolean selected=category==idx,hover=inside(mx,my,x+6,cy,92,18);
            frame(g,x+6,cy,92,18,selected?0xffd9be86:hover?0xff9c876b:0xff64574a);
            ItemStack icon=idx<0?new ItemStack(Items.CRAFTING_TABLE):new ItemStack(ZnakharContent.item(ICONS[idx]));
            g.renderItem(icon,x+8,cy+1);
            String name=idx<0?"Все рецепты":ZnakharRecipes.CATEGORIES.get(idx);
            g.drawString(font,font.plainSubstrByWidth(name,69),x+27,cy+5,selected?INK:0xfff5e8d2,false);
        }
        for(int i=0;i<PER_PAGE;i++){
            int rx=x+101+(i%COLS)*21,ry=y+45+(i/COLS)*21,at=page*PER_PAGE+i;
            if(at>=shown.size())continue;
            int index=shown.get(at);var r=ZnakharRecipes.all().get(index);
            int color=index==menu.selected?0xffdfbc69:available[index]?0xff527750:0xff7c4944;
            g.fill(rx,ry,rx+20,ry+20,color);
            g.fill(rx+1,ry+1,rx+19,ry+19,0xff9a8974);
            if(inside(mx,my,rx,ry,20,20))g.fill(rx+1,ry+1,rx+19,ry+19,0xffd4bd96);
            var stack=r.result();g.renderItem(stack,rx+2,ry+2);g.renderItemDecorations(font,stack,rx+2,ry+2);
        }
        if(shown.isEmpty())centered(g,"Нет рецептов",x+144,y+90,0xffe6d5bd,86);
        frame(g,x+101,y+198,20,18,0xff827364);centered(g,"‹",x+111,y+203,0xffffffff,18);
        frame(g,x+165,y+198,20,18,0xff827364);centered(g,"›",x+175,y+203,0xffffffff,18);
        centered(g,(page+1)+"/"+pages(),x+143,y+203,0xfff4e3bf,40);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,INK,false);}
    @Override public void render(GuiGraphics g,int x,int y,float t){
        String station=ZnakharRecipes.station(menu.recipe());
        craft.setMessage(station.isEmpty()?tr("craft","Приготовить"):Component.literal(station));craft.active=menu.ready()&&(!bookOpen||wide());
        super.render(g,x,y,t);
        if(bookOpen){g.pose().pushPose();g.pose().translate(0,0,200);drawBook(g,x,y,t);g.pose().popPose();}
        if(bookOpen&&inside(x,y,bx(),by(),BOOK_W,imageHeight)){
            int rx=x-bx()-101,ry=y-by()-45;
            if(rx>=0&&rx<COLS*21&&ry>=0&&ry<ROWS*21){
                int at=page*PER_PAGE+(ry/21)*COLS+rx/21;
                if(at<shown.size())recipeTooltip(g,ZnakharRecipes.all().get(shown.get(at)),x,y);
            }else if(inside(x,y,bx()+146,by()+23,39,18)){
                g.renderTooltip(font,Component.literal(onlyCraftable?"Только доступные для крафта":"Все рецепты"),x,y);
            }
            return;
        }
        if(inside(x,y,leftPos+8,topPos+113,20,20)){
            g.renderTooltip(font,Component.literal(bookOpen?"Закрыть книгу":"Открыть книгу рецептов"),x,y);return;
        }
        var r=menu.recipe();
        if(inside(x,y,leftPos+34,topPos+121,182,12)||!menu.slots.get(13).hasItem()&&inside(x,y,leftPos+182,topPos+61,16,16)){
            recipeTooltip(g,r,x,y);return;
        }
        for(int i=0;i<r.input().size()&&i<9;i++){
            var slot=menu.slots.get(i);
            if(!slot.hasItem()&&inside(x,y,leftPos+slot.x,topPos+slot.y,16,16)){
                g.renderTooltip(font,r.input().get(i).stack(),x,y);return;
            }
        }
        for(int i=0;i<r.catalysts().size()&&i<4;i++){
            var slot=menu.slots.get(9+i);
            if(!slot.hasItem()&&inside(x,y,leftPos+slot.x,topPos+slot.y,16,16)){
                var p=r.catalysts().get(i);
                g.renderComponentTooltip(font,List.of(p.stack().getHoverName(),Component.literal(catalystHint(p))),x,y);return;
            }
        }
        renderTooltip(g,x,y);
    }
    private String catalystHint(ZnakharRecipes.Part p){
        return switch(p.mode()){
            case KEEP->"Катализатор сохраняется";
            case CONSUME->"Катализатор расходуется";
            case DAMAGE->"Тратится прочность: "+p.count();
        };
    }
    private void recipeTooltip(GuiGraphics g,ZnakharRecipes.Recipe r,int x,int y){
        List<Component> lines=new ArrayList<>();
        lines.add(r.result().getHoverName());
        String station=ZnakharRecipes.station(r);
        lines.add(Component.literal(station.isEmpty()?"Знахарский стол":station).withStyle(net.minecraft.ChatFormatting.GOLD));
        if(r.id().equals("berry_extract")){
            lines.add(Component.literal("Любые 3 ягоды + стеклянная бутылка"));
        }else for(var p:r.input())lines.add(Component.literal(p.count()+" × "+p.stack().getHoverName().getString()));
        for(var p:r.catalysts())lines.add(Component.literal(p.stack().getHoverName().getString()+" — "+catalystHint(p)).withStyle(net.minecraft.ChatFormatting.GRAY));
        if(r.id().equals("doll_bound"))lines.add(Component.literal("Игла должна содержать образец").withStyle(net.minecraft.ChatFormatting.YELLOW));
        if(!station.isEmpty())lines.add(Component.literal("На столе не готовится").withStyle(net.minecraft.ChatFormatting.GRAY));
        else {boolean can=menu.canFill(r);lines.add(Component.literal(can?"Нажмите для раскладки":"Недостаточно подходящих ингредиентов или места").withStyle(can?net.minecraft.ChatFormatting.GREEN:net.minecraft.ChatFormatting.RED));}
        g.renderComponentTooltip(font,lines,x,y);
    }
    private boolean bookClick(double x,double y,int button){
        int l=bx(),t=by();
        if(button!=0)return true;
        if(inside(x,y,l+BOOK_W-20,t+4,15,15)){toggle();return true;}
        if(inside(x,y,l+7,t+23,135,18)){search.setFocused(true);search.mouseClicked(x,y,button);return true;}
        search.setFocused(false);
        if(inside(x,y,l+146,t+23,39,18)){onlyCraftable=!onlyCraftable;page=0;refresh();return true;}
        for(int row=0;row<=ZnakharRecipes.CATEGORIES.size();row++)if(inside(x,y,l+6,t+44+row*19,92,18)){category=row-1;page=0;rebuild();return true;}
        if(inside(x,y,l+101,t+198,20,18)){page=Math.max(0,page-1);return true;}
        if(inside(x,y,l+165,t+198,20,18)){page=Math.min(pages()-1,page+1);return true;}
        int rx=(int)(x-l-101),ry=(int)(y-t-45);
        if(rx>=0&&rx<COLS*21&&ry>=0&&ry<ROWS*21){
            int at=page*PER_PAGE+(ry/21)*COLS+rx/21;
            if(at<shown.size()){
                send(ZnakharMenu.SELECT_RECIPE+shown.get(at));
                if(!wide())toggle();
            }
        }
        return true;
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        captured=false;
        if(bookOpen&&inside(x,y,bx(),by(),BOOK_W,imageHeight)){captured=true;return bookClick(x,y,button);}
        if(bookOpen&&!wide()){captured=true;if(button==0)toggle();return true;}
        if(inside(x,y,leftPos+8,topPos+113,20,20)){captured=true;if(button==0)toggle();return true;}
        if(bookOpen)search.setFocused(false);
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean mouseReleased(double x,double y,int button){
        if(captured||bookOpen&&!wide()){captured=false;return true;}
        return super.mouseReleased(x,y,button);
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
        if(captured||bookOpen&&!wide())return true;
        return super.mouseDragged(x,y,button,dx,dy);
    }
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){
        if(bookOpen&&inside(x,y,bx(),by(),BOOK_W,imageHeight)){
            if(vertical!=0)page=Math.max(0,Math.min(pages()-1,page+(vertical<0?1:-1)));
            return true;
        }
        return super.mouseScrolled(x,y,horizontal,vertical);
    }
    @Override protected boolean hasClickedOutside(double x,double y,int guiLeft,int guiTop,int button){
        return !(bookOpen&&inside(x,y,bx(),by(),BOOK_W,imageHeight))&&super.hasClickedOutside(x,y,guiLeft,guiTop,button);
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(bookOpen&&search.isFocused()){
            if(key==256){search.setFocused(false);return true;}
            search.keyPressed(key,scan,mods);return true;
        }
        if(bookOpen&&!wide()){
            if(key==256)toggle();
            return true;
        }
        return super.keyPressed(key,scan,mods);
    }
    @Override public boolean charTyped(char c,int mods){
        if(bookOpen&&search.isFocused())return search.charTyped(c,mods);
        return super.charTyped(c,mods);
    }
}
