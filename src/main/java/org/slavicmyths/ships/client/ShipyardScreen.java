package org.slavicmyths.ships.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slavicmyths.ships.FirstShipItem;
import org.slavicmyths.ships.FirstShipEntity;
import org.slavicmyths.ships.FirstShipHull;
import org.slavicmyths.ships.RaftCharacteristics;
import org.slavicmyths.ships.RaftContent;
import org.slavicmyths.ships.RaftItem;
import org.slavicmyths.ships.RaftSize;
import org.slavicmyths.ships.ShipyardMenu;
import org.slavicmyths.ships.ShipyardUpgrades;
import org.slavicmyths.ships.ShipyardModular;
import org.slavicmyths.ships.ShipBuildConfiguration;
import org.slavicmyths.ships.ShipSectionPlan;
import org.slavicmyths.ships.ShipHullVoxelLayout;

/**
 * Shipwright workshop:
 *  0 Создание корабля — choose a blueprint and preview exact inventory costs;
 *  1 Оснащение — place a vessel in its slot and select an upgrade.
 *  2 Оформление — explicit placeholder until appearance transactions exist.
 * Only the server authorizes craft/install transactions; the GUI never consumes
 * materials or invents vessels on the client.
 */
public final class ShipyardScreen extends AbstractContainerScreen<ShipyardMenu> {
    private static final int FRAME = 0xffae824a, WOOD = 0xff302419;
    private static final int PAPER = 0xffe5d3aa, DARK = 0xff493323;
    private static final String[] VESSELS =
            {"Плот 3×3", "Плот 3×5", "Плот 5×5", "Плот 5×7", "Корабль 7×11"};
    private static final int[] CRAFT_ACTIONS = {2, 30, 31, 32, 11};
    private static final String[] SHIP_OPTIONS =
            {"Парус I", "Парус II", "Парус III", "Оснастка +", "Оснастка −", "Снять всё"};
    private static final int[] SHIP_ACTIONS = {20, 21, 22, 23, 24, 25};
    private static final String[] MODULAR_OPTIONS = {
            "Длина +", "Ширина +", "Парус 1 +", "Парус 2 +",
            "Парус 3 +", "Парус 4 +", "Мачта +", "Палуба +",
            "Мостик", "Каюта"
    };
    private static final int[] MODULAR_ACTIONS = {200, 201, 207, 208, 209, 210, 203, 204, 205, 206};
    private static final String[] MODULAR_CATEGORIES = {"Корпус", "Паруса и мачты", "Палубы", "Капитанские помещения"};
    private static final int[][] MODULAR_GROUPS = {{0, 1}, {6, 2, 3, 4, 5}, {7}, {8, 9}};
    private static final String[] CLASS_NAMES = {
            "Малый", "Торговый струг II", "Большой", "Огромный IV"
    };
    private static final String[] RAFT_OPTIONS =
            {"Борта +", "Парус +", "Руль +", "Вёсла +", "Борта −",
             "Парус −", "Руль −", "Вёсла −", "Размер +"};
    private static final int[] RAFT_ACTIONS = {3, 4, 5, 6, 7, 8, 9, 10, 1};
    private record Cost(String title, ItemStack icon, int need, int have) {}

    private int tab;
    private int woodChoice,woodPage;
    private int appearanceSection,sailColor,sailType,sailSize,sailMast=-1;
    private boolean copyBanner,patternEditor;
    private int patternCategory,patternPage,patternChoice,layerChoice,layerPage,layerColor,costPage;
    private ShipBuildConfiguration sailDraft;
    private org.slavicmyths.ships.ShipSailAppearance copiedSails;

    private String lastBanner="";
    private ShipBuildConfiguration sailPreview(){
        var c=currentConfig();if(c==null||c.withdrawn())return null;
        try{
            if(sailDraft!=null)c=sailDraft;
            var current=sailMast<0?c.sails():c.sails().forMast(sailMast);
            var look=copyBanner?org.slavicmyths.ships.ShipSailAppearance.fromBanner(menu.bannerTemplate(),sailColor,sailType):current.withColor(sailColor).withType(sailType);
            var next=c.withTallRig().withSails(sailMast<0?look:c.sails().withMast(sailMast,look));
            if(sailSize>0){if(sailMast>=0)next=next.withSail(sailMast,sailSize);else for(int mast=0;mast<c.sailTiers().size();mast++)next=next.withSail(mast,sailSize);}
            return next;
        }catch(IllegalArgumentException ex){return null;}
    }
    private void captureSails(){sailDraft=sailPreview();}
    private org.slavicmyths.ships.ShipSailAppearance selectedLook(){
        var next=sailPreview();if(next==null)return org.slavicmyths.ships.ShipSailAppearance.DEFAULT;
        return sailMast<0?next.sails():next.sails().forMast(sailMast);
    }
    private void editLayers(int operation){
        captureSails();if(sailDraft==null)return;
        var look=sailMast<0?sailDraft.sails():sailDraft.sails().forMast(sailMast);
        var marks=new ArrayList<>(look.marks());
        var catalogue=org.slavicmyths.ships.ShipSailPatterns.catalogue(minecraft.player.registryAccess(),patternCategory);
        boolean selected=layerChoice>=0&&layerChoice<marks.size();
        if(operation==0&&marks.size()<16&&!catalogue.isEmpty()){marks.add(new org.slavicmyths.ships.ShipSailAppearance.Mark(catalogue.get(Math.min(patternChoice,catalogue.size()-1)).toString(),layerColor));layerChoice=marks.size()-1;}
        if(operation==1&&selected&&!catalogue.isEmpty())marks.set(layerChoice,new org.slavicmyths.ships.ShipSailAppearance.Mark(catalogue.get(Math.min(patternChoice,catalogue.size()-1)).toString(),marks.get(layerChoice).color()));
        if(operation==2&&selected)marks.remove(layerChoice);
        if(operation==3&&selected&&layerChoice>0){java.util.Collections.swap(marks,layerChoice,layerChoice-1);layerChoice--;}
        if(operation==4&&selected&&layerChoice+1<marks.size()){java.util.Collections.swap(marks,layerChoice,layerChoice+1);layerChoice++;}
        if(operation==5)marks.clear();
        if(operation==6&&selected){var mark=marks.get(layerChoice);marks.set(layerChoice,new org.slavicmyths.ships.ShipSailAppearance.Mark(mark.id(),layerColor));}
        var changed=new org.slavicmyths.ships.ShipSailAppearance(look.color(),look.type(),marks);
        sailDraft=sailDraft.withSails(sailMast<0?changed:sailDraft.sails().withMast(sailMast,changed));
        copyBanner=false;layerChoice=Math.min(layerChoice,Math.max(0,marks.size()-1));layerPage=layerChoice/4;rebuild();
    }
    private Button sailButton(String text,int x,int y,int width,Runnable action){
        var button=ShipyardWidgets.builder(Component.literal(text),b->action.run()).bounds(leftPos+x,topPos+y,width,18).build();
        addRenderableWidget(button);return button;
    }
    private void resetSailDraft(){
        sailDraft=null;copyBanner=false;sailSize=0;layerChoice=0;layerPage=0;
        var c=currentConfig();if(c!=null){var look=sailMast<0?c.sails():c.sails().forMast(sailMast);sailColor=look.color();sailType=look.type();}
    }
    private void patternControls(){
        if(minecraft.player==null)return;
        String[] categories={"Все","Славянские","Ванильные"};
        for(int i=0;i<3;i++){final int category=i;sailButton(categories[i],178+i*90,102,86,()->{patternCategory=category;patternPage=0;patternChoice=0;rebuild();});}
        var catalogue=org.slavicmyths.ships.ShipSailPatterns.catalogue(minecraft.player.registryAccess(),patternCategory);
        patternPage=Math.max(0,Math.min(patternPage,(Math.max(1,catalogue.size())-1)/4));
        for(int row=0;row<4;row++){
            int index=patternPage*4+row;if(index>=catalogue.size())break;final int choice=index;
            var label=org.slavicmyths.ships.ShipSailPatterns.label(minecraft.player.registryAccess(),catalogue.get(index));
            var button=ShipyardWidgets.builder(label,b->{patternChoice=choice;rebuild();}).bounds(leftPos+178,topPos+126+row*20,132,18).selected(patternChoice==index).build();addRenderableWidget(button);
        }
        sailButton("‹",178,208,28,()->{patternPage--;rebuild();}).active=patternPage>0;
        sailButton((patternPage+1)+" / "+Math.max(1,(catalogue.size()+3)/4),208,208,72,()->{}).active=false;
        sailButton("›",282,208,28,()->{patternPage++;rebuild();}).active=(patternPage+1)*4<catalogue.size();
        var marks=selectedLook().marks();layerPage=Math.max(0,Math.min(layerPage,(Math.max(1,marks.size())-1)/4));
        for(int row=0;row<4;row++){
            int index=layerPage*4+row;if(index>=marks.size())break;final int choice=index;var mark=marks.get(index);
            var name=org.slavicmyths.ships.ShipSailPatterns.label(minecraft.player.registryAccess(),net.minecraft.resources.ResourceLocation.parse(mark.id()));
            var dye=net.minecraft.world.item.DyeItem.byColor(net.minecraft.world.item.DyeColor.byId(mark.color()));
            var button=ShipyardWidgets.builder(Component.literal((index+1)+". ").append(name),b->{layerChoice=choice;layerColor=mark.color();rebuild();}).bounds(leftPos+318,topPos+126+row*20,132,18).style(6).icon(new ItemStack(dye)).selected(layerChoice==index).build();
            button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(name.copy().append(" · ").append(dye.getDescription())));addRenderableWidget(button);
        }
        sailButton("‹",318,208,28,()->{layerPage--;rebuild();}).active=layerPage>0;
        sailButton(marks.size()+" / 16",348,208,72,()->{}).active=false;
        sailButton("›",422,208,28,()->{layerPage++;rebuild();}).active=(layerPage+1)*4<marks.size();
        String[] operations={"+","Заменить","−","↑","↓","Очистить","Цвет слоя"};
        String[] hints={"Добавить выбранный рисунок: до 16 слоёв","Заменить рисунок выбранного слоя","Удалить выбранный слой без возврата ресурсов","Поднять слой: бесплатно","Опустить слой: бесплатно","Удалить все рисунки без возврата ресурсов","Применить цвет из палитры к выбранному слою"};
        int[] widths={24,62,24,24,24,64,64};int x=178;
        for(int i=0;i<operations.length;i++){final int op=i;
            if(i==6){sailButton(operations[i],318,80,132,()->editLayers(op)).active=!marks.isEmpty();continue;}
            var button=sailButton(operations[i],x,232,widths[i],()->editLayers(op));
            button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(hints[i])));
            button.active=i==0?marks.size()<16:!marks.isEmpty();x+=widths[i]+3;
        }
    }
    private boolean scrollSails(double x,double y,double horizontal,double vertical){
        if(tab==2&&appearanceSection==1&&patternEditor&&y>=topPos+102&&y<=topPos+226){
            if(x>=leftPos+178&&x<leftPos+312)patternPage+=vertical>0?-1:1;
            else if(x>=leftPos+318&&x<leftPos+452)layerPage+=vertical>0?-1:1;
            else return false;
            rebuild();return true;
        }
        return false;
    }
    private List<String> woods=List.of();
    private ShipBuildConfiguration woodPreview(){
        var c=currentConfig();return c==null||c.withdrawn()||woods.isEmpty()?null:c.withWood(woods.get(Math.min(woodChoice,woods.size()-1)));
    }
    private int chosen;
    private int modCategory;
    private boolean createRafts;
    private int selectedLength;
    private int selectedWidth;
    private int lastKind = -1;
    private String lastSelectedShip = "";
    private Button primary;

    public ShipyardScreen(ShipyardMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 600;
        imageHeight = 360;
        inventoryLabelX = 198;
        inventoryLabelY = 180;
    }

    private int vesselKind() {
        ItemStack stack = menu.inspected();
        return stack.getItem() instanceof FirstShipItem ? 2
                : stack.getItem() instanceof RaftItem ? 1 : 0;
    }

    private ShipBuildConfiguration currentConfig() {
        ShipBuildConfiguration packed = ShipyardModular.configuration(menu.inspected());
        if (packed != null || !menu.inspected().isEmpty()
                || minecraft == null || minecraft.player == null) return packed;
        var candidates = minecraft.player.level().getEntitiesOfClass(
                FirstShipEntity.class,
                new net.minecraft.world.phys.AABB(menu.shipyardPosition()).inflate(30D, 18D, 30D),
                ship -> ship.isNativeHull() && !ship.isRemoved() && !ship.isMoving()
                        && !ship.isVehicle() && ship.modularConfiguration() != null);
        return candidates.size() == 1 ? candidates.get(0).modularConfiguration() : null;
    }

    private ShipBuildConfiguration creationConfig() {
        if (createRafts || chosen < 0 || chosen >= 4) return null;
        try {
            return ShipBuildConfiguration.initial(
                    ShipSectionPlan.ShipClass.values()[chosen])
                    .resize(selectedLength, selectedWidth);
        } catch (RuntimeException invalid) { return null; }
    }

    private ShipBuildConfiguration nextConfig() {
        ShipBuildConfiguration current = currentConfig();
        if (current == null || current.withdrawn()
                || chosen < 0 || chosen >= MODULAR_ACTIONS.length) return null;
        try {
            return switch (MODULAR_ACTIONS[chosen]) {
                case 200 -> current.resize(current.extraLength() + 1, current.extraWidth());
                case 201 -> current.resize(current.extraLength(), current.extraWidth() + 1);
                case 202 -> current.withSail(current.sailTiers().size() - 1,
                        current.sailTiers().get(current.sailTiers().size() - 1) + 1);
                case 207, 208, 209, 210 -> current.withSail(
                        MODULAR_ACTIONS[chosen] - 207,
                        current.sailTiers().get(MODULAR_ACTIONS[chosen] - 207) + 1);
                case 203 -> current.withSail(current.sailTiers().size(), 1);
                case 204 -> current.withDecks(current.decks() + 1);
                case 205 -> current.withBridge(true);
                case 206 -> current.withCabin(true);
                default -> null;
            };
        } catch (RuntimeException invalid) { return null; }
    }

    @Override protected void init() {
        super.init();
        lastKind = vesselKind();
        rebuild();
    }

    private void switchTab(int id) {
        tab = id;
        chosen = 0;
        modCategory = 0;
        if(id==2){sailDraft=null;woods=org.slavicmyths.ships.ShipWoodTypes.available();var c=currentConfig();
            woodChoice=c==null?0:Math.max(0,woods.indexOf(c.wood()));woodPage=woodChoice/8;
            if(c!=null){sailColor=c.sails().color();sailType=c.sails().type();}sailSize=0;copyBanner=false;sailMast=-1;}
        rebuild();
    }

    private void selectClass(int value) {
        int maximum = createRafts ? VESSELS.length - 1 : 3;
        chosen = Math.max(0, Math.min(maximum, value));
        if (!createRafts) {
            ShipSectionPlan.ShipClass kind = ShipSectionPlan.ShipClass.values()[chosen];
            selectedLength = Math.min(selectedLength, kind.maxLength);
            selectedWidth = Math.min(selectedWidth, kind.maxWidth);
        }
        rebuild();
    }

    private void selectModificationCategory(int category) {
        modCategory = category;
        chosen = MODULAR_GROUPS[category][0];
        rebuild();
    }

    private void rebuild() {
        clearWidgets(); primary=null;
        menu.bannerVisible=tab==2&&appearanceSection==1;
        String[] tabs={"Постройка","Оснащение","Оформление"};
        for(int i=0;i<3;i++) {
            final int id=i;
            addRenderableWidget(ShipyardWidgets.builder(Component.literal(tabs[i]),b->switchTab(id))
                .bounds(leftPos+16+i*190,topPos+22,184,24).style(20+i).selected(tab==i).build());
        }
        if(tab==2){
            addRenderableWidget(ShipyardWidgets.builder(Component.literal("Дерево"),b->{appearanceSection=0;rebuild();}).bounds(leftPos+18,topPos+80,63,18).selected(appearanceSection==0).build());
            addRenderableWidget(ShipyardWidgets.builder(Component.literal("Паруса"),b->{appearanceSection=1;rebuild();}).bounds(leftPos+87,topPos+80,63,18).selected(appearanceSection==1).build());
            if(appearanceSection==1){
                addRenderableWidget(ShipyardWidgets.builder(Component.literal(sailMast<0?"Все паруса":"Мачта "+(sailMast+1)),b->{
                    captureSails();var config=sailDraft;int count=config==null?1:config.sailTiers().size();sailMast=(sailMast+2)%(count+1)-1;
                    if(config!=null){var look=sailMast<0?config.sails():config.sails().forMast(sailMast);sailColor=look.color();sailType=look.type();}
                    sailSize=0;copyBanner=false;rebuild();}).bounds(leftPos+18,topPos+102,132,18).build());
                for(var color:net.minecraft.world.item.DyeColor.values()){
                    final int id=color.getId();var item=net.minecraft.world.item.DyeItem.byColor(color);
                    addRenderableWidget(ShipyardWidgets.builder(item.getDescription(),b->{if(patternEditor)layerColor=id;else{captureSails();sailColor=id;}rebuild();})
                        .bounds(leftPos+18+(id%4)*33,topPos+124+(id/4)*24,30,22).style(7).icon(new ItemStack(item)).selected((patternEditor?layerColor:sailColor)==id).build());
                }
                for(int i=0;i<org.slavicmyths.ships.ShipSailAppearance.TYPES.length;i++){
                    final int id=i;
                    addRenderableWidget(ShipyardWidgets.builder(Component.literal(org.slavicmyths.ships.ShipSailAppearance.TYPES[i]),b->{captureSails();sailType=id;rebuild();})
                        .bounds(leftPos+18,topPos+224+i*23,132,20).selected(sailType==i).build());
                }
                var c=currentConfig();int max=c==null?1:c.shipClass().maxSailTier;
                Button size=ShipyardWidgets.builder(Component.literal(max==1?"Размер: I":"Размер: "+(sailSize==0?"текущий":sailSize)),b->{sailSize=(sailSize+1)%(max+1);rebuild();})
                    .bounds(leftPos+18,topPos+307,132,22).build();
                size.active=c!=null&&max>1;size.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Предел размера для этого класса: "+max+". Размер влияет на тягу.")));addRenderableWidget(size);
                Button banner=ShipyardWidgets.builder(Component.literal(copyBanner?"Узор: со знамени":"Узор со знамени"),b->{captureSails();copyBanner=!copyBanner;rebuild();})
                    .bounds(leftPos+472,topPos+204,110,20).selected(copyBanner).build();
                banner.active=menu.bannerTemplate().getItem() instanceof net.minecraft.world.item.BannerItem;
                banner.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Новый узор расходует одно знамя в выживании. Цвет и размер выбираются отдельно.")));
                addRenderableWidget(banner);
                sailButton(patternEditor?"Предпросмотр":"Рисунки и слои",178,80,132,()->{patternEditor=!patternEditor;rebuild();});
                if(patternEditor)patternControls();
                int pages=Math.max(1,(costs().size()+5)/6);costPage=Math.max(0,Math.min(costPage,pages-1));
                if(pages>1){
                    sailButton("‹",472,184,30,()->{costPage--;rebuild();}).active=costPage>0;
                    sailButton((costPage+1)+"/"+pages,504,184,46,()->{}).active=false;
                    sailButton("›",552,184,30,()->{costPage++;rebuild();}).active=costPage+1<pages;
                }
                sailButton("Копия",472,263,52,()->{copiedSails=selectedLook();rebuild();});
                sailButton("Вставить",528,263,54,()->{
                    captureSails();if(sailDraft==null||copiedSails==null)return;
                    sailDraft=sailDraft.withSails(sailMast<0?copiedSails:sailDraft.sails().withMast(sailMast,copiedSails));
                    sailColor=copiedSails.color();sailType=copiedSails.type();copyBanner=false;rebuild();
                }).active=copiedSails!=null;
                sailButton("На все",472,286,40,()->{captureSails();if(sailDraft!=null){var look=selectedLook();sailDraft=sailDraft.withSails(new org.slavicmyths.ships.ShipSailAppearance(look.color(),look.type(),look.marks()));copyBanner=false;rebuild();}});
                sailButton("Отмена",540,286,42,()->{resetSailDraft();rebuild();});
                primary=ShipyardWidgets.builder(Component.literal("Применить"),b->execute()).bounds(leftPos+472,topPos+319,110,24).style(3).build();
                addRenderableWidget(primary);updateButton();return;
            }
            woods=org.slavicmyths.ships.ShipWoodTypes.available();
            for(int i=woodPage*8;i<Math.min(woods.size(),woodPage*8+8);i++){
                final int id=i;
                addRenderableWidget(ShipyardWidgets.builder(Component.literal(org.slavicmyths.ships.ShipWoodTypes.label(woods.get(i))),b->{woodChoice=id;rebuild();})
                    .bounds(leftPos+18,topPos+104+(i-woodPage*8)*25,132,22).style(6).icon(new ItemStack(org.slavicmyths.ships.ShipWoodTypes.planks(woods.get(i)))).selected(woodChoice==i).build());
            }
            Button prev=ShipyardWidgets.builder(Component.literal("‹"),b->{woodPage--;rebuild();}).bounds(leftPos+18,topPos+313,30,22).build();
            prev.active=woodPage>0;addRenderableWidget(prev);
            Button next=ShipyardWidgets.builder(Component.literal("›"),b->{woodPage++;rebuild();}).bounds(leftPos+120,topPos+313,30,22).build();
            next.active=(woodPage+1)*8<woods.size();addRenderableWidget(next);
            primary=ShipyardWidgets.builder(Component.literal("Применить"),b->execute()).bounds(leftPos+472,topPos+319,110,24).style(3).build();
            addRenderableWidget(primary);updateButton();return;
        }
        if(tab==0) {
            addRenderableWidget(ShipyardWidgets.builder(Component.literal(createRafts?"Плот":"Корабль"),
                b->{createRafts=!createRafts;chosen=0;selectedLength=0;selectedWidth=0;rebuild();})
                .bounds(leftPos+18,topPos+79,132,18).style(5).build());
            int maximum=createRafts?VESSELS.length:CLASS_NAMES.length;
            for(int i=0;i<maximum;i++) {
                final int id=i;
                addRenderableWidget(ShipyardWidgets.builder(Component.literal(createRafts?VESSELS[i]:CLASS_NAMES[i]),b->selectClass(id))
                    .bounds(leftPos+18,topPos+102+i*38,132,34).style(10+i).selected(chosen==i).build());
            }
            if(!createRafts) {
                var kind=ShipSectionPlan.ShipClass.values()[chosen];
                Button lm=ShipyardWidgets.builder(Component.literal("‹"),b->{selectedLength--;rebuild();}).bounds(leftPos+190,topPos+233,18,18).build();
                lm.active=selectedLength>0;addRenderableWidget(lm);
                Button lp=ShipyardWidgets.builder(Component.literal("›"),b->{selectedLength++;rebuild();}).bounds(leftPos+293,topPos+233,18,18).build();
                lp.active=selectedLength<kind.maxLength;addRenderableWidget(lp);
                Button wm=ShipyardWidgets.builder(Component.literal("‹"),b->{selectedWidth--;rebuild();}).bounds(leftPos+326,topPos+233,18,18).build();
                wm.active=selectedWidth>0;addRenderableWidget(wm);
                Button wp=ShipyardWidgets.builder(Component.literal("›"),b->{selectedWidth++;rebuild();}).bounds(leftPos+429,topPos+233,18,18).build();
                wp.active=selectedWidth<kind.maxWidth;addRenderableWidget(wp);
            }
        }else{
            var current=currentConfig();
            if(current!=null){
                for(int i=0;i<MODULAR_CATEGORIES.length;i++){
                    final int id=i;
                    addRenderableWidget(ShipyardWidgets.builder(Component.literal(MODULAR_CATEGORIES[i]),b->selectModificationCategory(id))
                        .bounds(leftPos+18,topPos+82+i*24,132,21).selected(modCategory==i).build());
                }
                int[] options=MODULAR_GROUPS[modCategory];boolean found=false;
                for(int id:options)if(id==chosen)found=true;
                if(!found)chosen=options[0];
                for(int i=0;i<options.length;i++){
                    final int id=options[i];
                    addRenderableWidget(ShipyardWidgets.builder(Component.literal(MODULAR_OPTIONS[id]),b->{chosen=id;rebuild();})
                        .bounds(leftPos+18,topPos+186+i*23,132,20).selected(chosen==id).build());
                }
            }else{
                String[] options=vesselKind()==2?SHIP_OPTIONS:vesselKind()==1?RAFT_OPTIONS:new String[0];
                chosen=Math.min(chosen,Math.max(0,options.length-1));
                for(int i=0;i<options.length;i++){
                    final int id=i;
                    addRenderableWidget(ShipyardWidgets.builder(Component.literal(options[i]),b->{chosen=id;rebuild();})
                        .bounds(leftPos+18,topPos+84+i*24,132,21).selected(chosen==id).build());
                }
            }
        }
        primary=ShipyardWidgets.builder(Component.literal(tab==0?"Построить":"Установить"),b->execute())
            .bounds(leftPos+472,topPos+319,110,24).style(3).build();
        addRenderableWidget(primary);updateButton();
    }

    private void execute() {
        if (minecraft == null || minecraft.gameMode == null || !allowed()) return;
        if(tab==2&&appearanceSection==1){
            var old=currentConfig();var next=sailPreview();if(old==null||next==null)return;
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new org.slavicmyths.ships.FirstShipNetwork.SailRefit(menu.containerId,old.wire(),next.wire(),copyBanner));
            return;
        }
        int action;
        if (tab == 2) action=appearanceSection==0?400+woodChoice:700+(sailMast+1)*2048+sailColor*64+sailType*16+sailSize*2+(copyBanner?1:0);
        else if (tab == 0) {
            if (createRafts) action = CRAFT_ACTIONS[chosen];
            else action = 100 + chosen * 16 + selectedLength * 4 + selectedWidth;
        } else {
            action = currentConfig() != null
                    ? MODULAR_ACTIONS[chosen]
                    : vesselKind() == 2 ? SHIP_ACTIONS[chosen] : RAFT_ACTIONS[chosen];
        }
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
    }

    private int count(Item item) {
        return minecraft == null || minecraft.player == null ? 0
                : minecraft.player.getInventory().countItem(item);
    }

    private int countTag(TagKey<Item> tag) {
        if (minecraft == null || minecraft.player == null) return 0;
        int sum = 0;
        Inventory inv = minecraft.player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++)
            if (inv.getItem(i).is(tag)) sum += inv.getItem(i).getCount();
        return sum;
    }

    private Cost itemCost(String label, Item item, int need) {
        return new Cost(label, new ItemStack(item), need, count(item));
    }

    private void addModularCosts(List<Cost> list, ShipyardModular.Materials price) {
        if (price.logs() > 0)
            list.add(new Cost("Брёвна", new ItemStack(Items.OAK_LOG),
                    price.logs(), countTag(ItemTags.LOGS)));
        if (price.planks() > 0)
            list.add(new Cost("Доски", new ItemStack(Items.OAK_PLANKS),
                    price.planks(), countTag(ItemTags.PLANKS)));
        if (price.iron() > 0) list.add(itemCost("Железо", Items.IRON_INGOT, price.iron()));
        if (price.string() > 0) list.add(itemCost("Нити", Items.STRING, price.string()));
        if (price.deckSections() > 0)
            list.add(itemCost("Секции", RaftContent.DECK_SECTION.get(), price.deckSections()));
        if (price.railKits() > 0)
            list.add(itemCost("Ограждения", RaftContent.RAIL_MODULE.get(), price.railKits()));
        if (price.helms() > 0)
            list.add(itemCost("Штурвал", RaftContent.HELM_MODULE.get(), price.helms()));
        if (price.basicSails() > 0)
            list.add(itemCost("Парус I", RaftContent.SAIL_MODULE.get(), price.basicSails()));
        if (price.linenSails() > 0)
            list.add(itemCost("Парус II", RaftContent.SAIL_LINEN_MODULE.get(), price.linenSails()));
        if (price.reinforcedSails() > 0)
            list.add(itemCost("Парус III", RaftContent.SAIL_REINFORCED_MODULE.get(), price.reinforcedSails()));
    }

    private List<Cost> costs() {
        List<Cost> list = new ArrayList<>();
        if(tab==2){
            var old=currentConfig();var next=appearanceSection==0?woodPreview():sailPreview();
            if(appearanceSection==1){
                if(old!=null&&next!=null){
                    addModularCosts(list,ShipyardModular.costs(old,next));
                    int cloth=org.slavicmyths.ships.ShipSailAppearance.clothCost(old,next);
                    org.slavicmyths.ships.ShipSailAppearance.dyeCosts(old,next,copyBanner).forEach((item,count)->list.add(itemCost(item.getDescription().getString(),item,count)));
                    if(cloth>0)list.add(itemCost("Полотно",Items.WHITE_WOOL,cloth));
                    if(copyBanner&&org.slavicmyths.ships.ShipSailAppearance.marksChanged(old,next))list.add(new Cost("Знамя",menu.bannerTemplate().copyWithCount(1),1,menu.bannerTemplate().getCount()));
                }
                return list;
            }
            if(old!=null&&next!=null){int need=org.slavicmyths.ships.ShipWoodTypes.cost(old,next);
                if(need>0)list.add(itemCost("Дерево",org.slavicmyths.ships.ShipWoodTypes.planks(next.wood()),need));}
            return list;
        }
        ShipBuildConfiguration built = currentConfig();
        if (tab == 0 && !createRafts) {
            ShipBuildConfiguration selected = creationConfig();
            if (selected != null) addModularCosts(list, ShipyardModular.costs(null, selected));
        } else if (tab == 1 && built != null) {
            ShipBuildConfiguration next = nextConfig();
            if (next != null) addModularCosts(list, ShipyardModular.costs(built, next));
        } else if (tab == 0 && chosen < 4) {
            RaftSize size = switch (chosen) {
                case 0 -> RaftSize.SMALL;
                case 1 -> RaftSize.LONG;
                case 2 -> RaftSize.WIDE;
                default -> RaftSize.CARGO;
            };
            list.add(itemCost("Палубные секции", RaftContent.DECK_SECTION.get(),
                    ShipyardUpgrades.raftDeckCost(size)));
            list.add(itemCost("Вёсла", RaftContent.OAR_MODULE.get(), 1));
        } else if (tab == 0) {
            list.add(new Cost("Брёвна", new ItemStack(Items.OAK_LOG), 48, countTag(ItemTags.LOGS)));
            list.add(new Cost("Доски", new ItemStack(Items.OAK_PLANKS), 96, countTag(ItemTags.PLANKS)));
            list.add(itemCost("Железо", Items.IRON_INGOT, 32));
            list.add(itemCost("Нити", Items.STRING, 24));
            list.add(itemCost("Секции", RaftContent.DECK_SECTION.get(), 32));
            list.add(itemCost("Борта", RaftContent.RAIL_MODULE.get(), 4));
            list.add(itemCost("Руль", RaftContent.HELM_MODULE.get(), 1));
        } else if (tab == 1 && vesselKind() == 2) {
            int level = ShipyardUpgrades.shipRigLevel(menu.inspected());
            int fabric = ShipyardUpgrades.shipFabric(menu.inspected());
            if (chosen <= 2) {
                Item module = chosen == 0 ? RaftContent.SAIL_MODULE.get()
                        : chosen == 1 ? RaftContent.SAIL_LINEN_MODULE.get()
                        : RaftContent.SAIL_REINFORCED_MODULE.get();
                list.add(itemCost("Парусная ткань", module, Math.max(1, level)));
            } else if (chosen == 3) {
                list.add(itemCost("Оснастка", RaftContent.SAIL_RIGGING_KIT.get(), 1));
                if (fabric > 0)
                    list.add(itemCost("Парус", fabricItem(fabric), 1));
            }
        } else if (tab == 1 && vesselKind() == 1) {
            int action = RAFT_ACTIONS[chosen];
            if (action >= 3 && action <= 6) {
                Item required = switch (action) {
                    case 3 -> RaftContent.RAIL_MODULE.get();
                    case 4 -> RaftContent.SAIL_MODULE.get();
                    case 5 -> RaftContent.HELM_MODULE.get();
                    default -> RaftContent.OAR_MODULE.get();
                };
                list.add(itemCost("Деталь", required, 1));
            } else if (action == 1 && menu.inspected().getItem() instanceof RaftItem raft
                    && raft.size().next() != null)
                list.add(itemCost("Палубные секции", RaftContent.DECK_SECTION.get(),
                        ShipyardUpgrades.sectionCost(raft.size())));
        }
        return list;
    }

    private Item fabricItem(int quality) {
        return switch (quality) {
            case 1 -> RaftContent.SAIL_MODULE.get();
            case 2 -> RaftContent.SAIL_LINEN_MODULE.get();
            default -> RaftContent.SAIL_REINFORCED_MODULE.get();
        };
    }

    /** Give a concrete explanation for an unavailable modular upgrade. */
    private String unavailableReason(ShipBuildConfiguration current) {
        if (current == null) return "Судно не выбрано";
        if (current.withdrawn()) return "Корабли III–IV уровня сняты для полной переработки";
        int action = MODULAR_ACTIONS[chosen];
        ShipSectionPlan.ShipClass kind = current.shipClass();
        if (action == 200 && current.extraLength() >= kind.maxLength) return "Предел длины корпуса";
        if (action == 201 && current.extraWidth() >= kind.maxWidth) return "Предел ширины корпуса";
        if (action == 203 && current.sailTiers().size() >= kind.maxMasts)
            return "Все мачты этого класса установлены";
        if (action >= 207 && action <= 210) {
            int number = action - 207;
            if (number >= current.sailTiers().size())
                return "Сначала установите мачту №" + (number + 1);
            if (current.sailTiers().get(number) >= kind.maxSailTier)
                return "Парус достиг максимального уровня";
        }
        if (action == 204 && current.decks() >= kind.maxDecks)
            return "Достигнут предел палуб этого класса";
        if (action == 205 && current.bridge()) return "Капитанский мостик уже установлен";
        if (action == 206 && current.cabin()) return "Капитанская каюта уже установлена";
        return "Увеличьте корпус или проверьте ограничения";
    }

    private boolean allowed() {
        if (minecraft == null || minecraft.player == null) return false;
        if(tab==2){var old=currentConfig();var next=appearanceSection==0?woodPreview():sailPreview();
            return old!=null&&next!=null&&!old.equals(next)&&!old.sailTiers().isEmpty()
                &&org.slavicmyths.ships.ShipWoodTypes.canPay(minecraft.player,old,next)
                &&org.slavicmyths.ships.ShipSailAppearance.canPay(minecraft.player,old,next,copyBanner)
                &&ShipyardModular.canPay(minecraft.player,ShipyardModular.costs(old,next));}
        if (tab == 0 && !menu.inspected().isEmpty()) return false;
        if (tab == 1 && vesselKind() == 0 && currentConfig() == null) return false;
        if (!minecraft.player.getAbilities().instabuild)
            for (Cost cost : costs()) if (cost.have() < cost.need()) return false;

        if (tab == 0) return createRafts || creationConfig() != null;
        ShipBuildConfiguration modular = currentConfig();
        if (modular != null) {
            ShipBuildConfiguration next = nextConfig();
            return next != null && !next.equals(modular);
        }
        ItemStack stack = menu.inspected();
        if (vesselKind() == 2) {
            int level = ShipyardUpgrades.shipRigLevel(stack);
            int fabric = ShipyardUpgrades.shipFabric(stack);
            if (level < 0 || fabric < 0) return false;
            int action = SHIP_ACTIONS[chosen];
            if (action >= 20 && action <= 22) return fabric != action - 19;
            if (action == 23) return level >= 1 && level < 4;
            if (action == 24) return level >= 2;
            return level >= 1;
        }
        RaftCharacteristics.Info info = RaftCharacteristics.fromItem(stack);
        if (info == null || info.invalid()) return false;
        RaftItem raft = (RaftItem)stack.getItem();
        return switch (RAFT_ACTIONS[chosen]) {
            case 3 -> !info.rails();
            case 4 -> info.sails() < raft.size().maxSails();
            case 5 -> !info.helm();
            case 6 -> !info.extraOars() && raft.size().length > 3;
            case 7 -> info.rails();
            case 8 -> info.sails() > 0;
            case 9 -> info.helm();
            case 10 -> info.extraOars();
            case 1 -> raft.size().next() != null;
            default -> false;
        };
    }

    private void updateButton() {
        if (primary != null) primary.active = allowed();
    }

    @Override protected void containerTick() {
        super.containerTick();
        int kind = vesselKind();
        ShipBuildConfiguration shown = currentConfig();
        String key = shown == null ? "" : shown.wire();
        if (lastKind != kind || !key.equals(lastSelectedShip)) {
            lastKind = kind;
            lastSelectedShip = key;
            chosen = 0;sailDraft=null;
            if(tab==2&&shown!=null){
                if(sailMast>=shown.sailTiers().size())sailMast=-1;
                var look=sailMast<0?shown.sails():shown.sails().forMast(sailMast);sailColor=look.color();sailType=look.type();sailSize=0;copyBanner=false;
                woods=org.slavicmyths.ships.ShipWoodTypes.available();woodChoice=Math.max(0,woods.indexOf(shown.wood()));woodPage=woodChoice/8;
            }
            rebuild();
        }
        String bannerKey=menu.bannerTemplate().toString()+menu.bannerTemplate().getComponents().hashCode();
        if(!bannerKey.equals(lastBanner)){lastBanner=bannerKey;
            if(!(menu.bannerTemplate().getItem() instanceof net.minecraft.world.item.BannerItem))copyBanner=false;
            rebuild();}
        updateButton();
    }

    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY) {
        g.fill(leftPos,topPos,leftPos+600,topPos+360,0xff242b2b);
        g.fill(leftPos+2,topPos+2,leftPos+598,topPos+358,0xff8a6743);
        for(int x=5;x<595;x+=16)for(int y=5;y<355;y+=16)
            g.blit(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/block/shipyard_wood.png"),
                leftPos+x,topPos+y,0F,0F,Math.min(16,595-x),Math.min(16,355-y),16,16);
        panel(g,12,54,144,294,0xffdfceaa);
        panel(g,164,54,292,210,0xffeee0bd);
        panel(g,464,54,124,210,0xffe7d6af);
        panel(g,164,272,292,84,0xff715739);
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)drawSlot(g,leftPos+175+col*18,topPos+279+row*18);
        for(int col=0;col<9;col++)drawSlot(g,leftPos+175+col*18,topPos+336);
        drawSlot(g,leftPos+516,topPos+283);
        if(menu.bannerVisible)drawSlot(g,leftPos+548,topPos+239);
        for(int x:new int[]{5,587})for(int y:new int[]{5,347}){
            g.fill(leftPos+x,topPos+y,leftPos+x+8,topPos+y+8,0xff343b3c);
            g.fill(leftPos+x+2,topPos+y+2,leftPos+x+5,topPos+y+5,0xff99978a);
        }
    }
    private void panel(GuiGraphics g,int x,int y,int w,int h,int fill){
        g.fill(leftPos+x,topPos+y,leftPos+x+w,topPos+y+h,0xff493c2b);
        g.fill(leftPos+x+1,topPos+y+1,leftPos+x+w-1,topPos+y+h-1,0xffbaa079);
        g.fill(leftPos+x+3,topPos+y+3,leftPos+x+w-3,topPos+y+h-3,fill);
    }
    private static void drawSlot(GuiGraphics g,int x,int y){
        g.fill(x,y,x+18,y+18,0xffe2d9bf);g.fill(x,y,x+17,y+17,0xff3d4140);g.fill(x+1,y+1,x+17,y+17,0xff85867e);
    }
    private void centered(GuiGraphics g,String text,int x,int y,int color){
        g.drawString(font,text,x-font.width(text)/2,y,color,false);
    }
    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY){
        centered(g,"Верстак корабела",300,8,0xffefdfbb);
        g.drawString(font,tab==0?"Каталог проектов":tab==1?"Оборудование":"Оформление",20,64,DARK,false);
        g.drawString(font,"Инвентарь",352,261,0xffebd8af,false);
        centered(g,"Судно",525,308,0xffebd8af);
        var design=tab==2?(appearanceSection==0?woodPreview():sailPreview()):tab==0?creationConfig():nextConfig();
        if(design==null)design=currentConfig();
        if(design!=null&&design.withdrawn())design=null;
        String heading=tab==2?(design==null?"Поместите корабль в ячейку":(appearanceSection==0?org.slavicmyths.ships.ShipWoodTypes.label(design.wood()):org.slavicmyths.ships.ShipSailAppearance.TYPES[sailType]+" парус")):tab==0?(createRafts?VESSELS[chosen]:CLASS_NAMES[chosen]):currentConfig()!=null?MODULAR_OPTIONS[chosen]:"Выберите судно";
        centered(g,heading,310,65,DARK);
        boolean editing=tab==2&&appearanceSection==1&&patternEditor;
        if(!editing)drawBlueprint(g,design);
        if(tab==2&&!editing){
            g.drawWordWrap(font,Component.literal(design==null?"Выберите упакованный корабль или оставьте один свободный корабль рядом с верстаком.":(appearanceSection==0?"Меняется дерево конструкции. Груз и оснастка сохраняются.":"Размеры: "+design.sailTiers()+". Слоёв узора: "+(sailMast<0?design.sails():design.sails().forMast(sailMast)).marks().size())),184,228,252,DARK);
        }else if(tab!=2&&design!=null){
            centered(g,"Длина: "+design.length(),251,239,DARK);
            centered(g,"Ширина: "+design.width(),386,239,DARK);
            centered(g,design.sailTiers().size()+" мачт · "+design.decks()+" пал.",310,218,0xff6d614b);
        }
        if(menu.bannerVisible)g.drawString(font,"Знамя",475,243,DARK,false);
        g.drawString(font,"Материалы",475,65,DARK,false);
        var requirements=costs();
        boolean creative=minecraft!=null&&minecraft.player!=null&&minecraft.player.getAbilities().instabuild;
        int start=tab==2&&appearanceSection==1?Math.min(costPage*6,Math.max(0,requirements.size()-1)):0;
        int limit=tab==2&&appearanceSection==1?Math.min(requirements.size(),start+6):requirements.size();
        for(int i=start;i<limit;i++){
            var cost=requirements.get(i);int y=83+(i-start)*17;
            g.renderItem(cost.icon(),474,y);
            g.drawString(font,font.plainSubstrByWidth(cost.title(),69),493,y,DARK,false);
            g.drawString(font,creative?"×"+cost.need():cost.have()+"/"+cost.need(),493,y+8,
                creative||cost.have()>=cost.need()?0xff426044:0xffa04934,false);
        }
        if(requirements.isEmpty())g.drawWordWrap(font,Component.literal(tab==1&&currentConfig()==null?"Поместите судно в ячейку справа":"Дополнительные ресурсы не нужны"),474,86,104,DARK);
        if(tab==1&&currentConfig()!=null&&nextConfig()==null)
            g.drawWordWrap(font,Component.literal(unavailableReason(currentConfig())),20,310,125,0xff934d36);
    }
    private ShipBuildConfiguration renderedDesign;
    private java.util.Map<net.minecraft.core.BlockPos,net.minecraft.world.level.block.state.BlockState> previewBlocks=java.util.Map.of();
    private int previewHeight;
    private void drawBlueprint(GuiGraphics g,ShipBuildConfiguration design){
        if(design==null){
            ItemStack icon=menu.inspected();
            if(tab==0&&createRafts){
                icon=chosen==4?new ItemStack(RaftContent.FIRST_SHIP_ITEM.get()):
                    new ItemStack(RaftContent.raftItem(switch(chosen){case 0->RaftSize.SMALL;case 1->RaftSize.LONG;case 2->RaftSize.WIDE;default->RaftSize.CARGO;}));
            }
            if(!icon.isEmpty()){
                g.pose().pushPose();g.pose().translate(278,116,0);g.pose().scale(4F,4F,1F);
                g.renderItem(icon,0,0);g.pose().popPose();
            }
            return;
        }
        if(renderedDesign==null||!design.structure().equals(renderedDesign.structure())||!design.wood().equals(renderedDesign.wood())){
            renderedDesign=design;
            var all=org.slavicmyths.ships.ShipModularBlockHull.localPalette(design);
            var surface=new java.util.LinkedHashMap<net.minecraft.core.BlockPos,net.minecraft.world.level.block.state.BlockState>();
            previewHeight=1;
            for(var entry:all.entrySet()){
                var p=entry.getKey();previewHeight=Math.max(previewHeight,p.getY());
                boolean exposed=false;
                for(var direction:net.minecraft.core.Direction.values()) if(!all.containsKey(p.relative(direction))) {exposed=true;break;}
                if(exposed)surface.put(p,entry.getValue());
            }
            previewBlocks=surface;
        }
        float scale=(float)Math.min(250D/(design.length()*.87D+design.width()*.5D+4D),
                119D/(previewHeight+design.length()*.23D+design.width()*.15D));
        g.flush();
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        var pose=g.pose();pose.pushPose();pose.translate(310D,149D,150D);
        pose.scale(scale,-scale,scale);
        pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(20F));
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-60F));
        pose.translate(0D,-previewHeight*.5D,0D);
        var buffers=minecraft.renderBuffers().bufferSource();
        for(var entry:previewBlocks.entrySet()){
            var p=entry.getKey();pose.pushPose();pose.translate(p.getX()-.5D,p.getY(),p.getZ()-.5D);
            minecraft.getBlockRenderer().renderSingleBlock(entry.getValue(),pose,buffers,
                net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        ShipSailRenderer.render(design,minecraft.level.registryAccess(),pose,buffers,net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,0D,.12D);
        buffers.endBatch();pose.popPose();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1F,1F,1F,1F);
        com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
        g.fill(184,207,436,208,0xff9b9275);g.fill(184,204,185,211,0xff9b9275);g.fill(435,204,436,211,0xff9b9275);
    }

    /** Fit the complete workshop to the
     * actual viewport even at the player's maximum Minecraft GUI scale.
     * Every pointer event uses the inverse of the render transform.
     */
    private float screenScale() {
        return Math.min(1F, Math.max(.1F,
                Math.min((width - 12F) / imageWidth, (height - 12F) / imageHeight)));
    }

    private float renderShiftX() {
        float scale = screenScale();
        return (width - imageWidth * scale) * .5F - leftPos * scale;
    }

    private float renderShiftY() {
        float scale = screenScale();
        return (height - imageHeight * scale) * .5F - topPos * scale;
    }

    private double logicalX(double screenX) {
        return (screenX - renderShiftX()) / screenScale();
    }

    private double logicalY(double screenY) {
        return (screenY - renderShiftY()) / screenScale();
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        return super.mouseClicked(logicalX(x), logicalY(y), button);
    }

    @Override public boolean mouseReleased(double x, double y, int button) {
        return super.mouseReleased(logicalX(x), logicalY(y), button);
    }

    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        float scale = screenScale();
        return super.mouseDragged(logicalX(x), logicalY(y), button, dx / scale, dy / scale);
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if(scrollSails(logicalX(x),logicalY(y),horizontal,vertical))return true;
        return super.mouseScrolled(logicalX(x), logicalY(y), horizontal, vertical);
    }

    @Override public void mouseMoved(double x, double y) {
        super.mouseMoved(logicalX(x), logicalY(y));
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        float scale = screenScale();
        graphics.pose().pushPose();
        graphics.pose().translate(renderShiftX(), renderShiftY(), 0F);
        graphics.pose().scale(scale, scale, 1F);
        int x = (int)Math.round(logicalX(mouseX)), y = (int)Math.round(logicalY(mouseY));
        super.render(graphics, x, y, partial);
        graphics.pose().popPose();
    }

    @Override protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (hoveredSlot == menu.slots.get(0) && !hasShiftDown()) return;
        super.renderTooltip(graphics, mouseX, mouseY);
    }
}
