package org.slavicmyths.verify.safety;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.slavicmyths.registry.CreativeCatalog;

/** Render every actual registered mod item through the normal GUI renderer.
 * Disposable flat world only; no production code or player saves are changed.
 */
@EventBusSubscriber(modid="ship_client_safety",value=Dist.CLIENT)
public final class InventoryIconAudit {
    private static final int CELL=42, LEFT=12, TOP=24, BG=0xff1d2835;
    private static final Path REPORT=Path.of("inventory-icons.json");
    private static final Path PAGES=Path.of("inventory-icon-pages");
    private static final com.google.gson.Gson REPORT_JSON=new com.google.gson.GsonBuilder().setPrettyPrinting().create();
    private static final List<Map<String,Object>> rows=new ArrayList<>();
    private static final Map<Integer,String> renderErrors=new HashMap<>();
    private static boolean requested,finished;
    private static long lastProgress=System.nanoTime();
    private static AuditScreen audit;
    private record Entry(String id,String tab,Item item){}
    private record Pixels(int changed,int magenta,int dark,double area){}

    private static boolean znakharOnly(){return Boolean.getBoolean("slavicmyths.znakharVisual");}
    private static boolean enabled(){
        return Boolean.getBoolean("slavicmyths.inventoryIcons")&&!finished;
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!enabled())return;
        Minecraft mc=Minecraft.getInstance();
        try {
            if(!Boolean.getBoolean("shipqa.isolated"))throw new IllegalStateException("Inventory QA requires an isolated world");
            if(System.nanoTime()-lastProgress>180_000_000_000L)throw new IllegalStateException("Inventory icon audit made no progress for 180 seconds");
            if(!requested){
                if(mc.screen!=null&&mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")){
                    mc.setScreen(new TitleScreen());return;
                }
                if(!(mc.screen instanceof TitleScreen)||mc.getOverlay()!=null)return;
                requested=true;lastProgress=System.nanoTime();
                mc.options.pauseOnLostFocus=false;
                mc.options.hideGui=false;
                mc.options.renderDistance().set(2);
                mc.options.simulationDistance().set(5);
                mc.options.enableVsync().set(false);
                mc.options.framerateLimit().set(30);
                mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
                mc.createWorldOpenFlows().createFreshLevel("InventoryIcons-"+System.currentTimeMillis(),
                    new net.minecraft.world.level.LevelSettings("Isolated inventory icon QA",GameType.SPECTATOR,false,
                        net.minecraft.world.Difficulty.PEACEFUL,true,new net.minecraft.world.level.GameRules(),
                        net.minecraft.world.level.WorldDataConfiguration.DEFAULT),
                    new net.minecraft.world.level.levelgen.WorldOptions(20261216L,false,false),
                    registry->registry.registryOrThrow(net.minecraft.core.registries.Registries.WORLD_PRESET)
                        .getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.FLAT).value().createWorldDimensions(),
                    mc.screen);
                return;
            }
            if(audit==null&&mc.level!=null&&mc.player!=null&&mc.getOverlay()==null){
                // Registry, not a fixed catalog list: includes dedicated tabs and uncatalogued IDs.
                var entries=new ArrayList<Entry>();
                for(Item item:BuiltInRegistries.ITEM){
                    var id=BuiltInRegistries.ITEM.getKey(item);
                    if(!id.getNamespace().equals("slavicmyths"))continue;
                    if(znakharOnly()&&!id.getPath().startsWith("znakhar_"))continue;
                    var entry=CreativeCatalog.entry(id.getPath());
                    entries.add(new Entry(id.toString(),entry==null?"uncatalogued_or_dedicated":entry.tab(),item));
                }
                entries.sort(Comparator.comparing(Entry::id));
                if(entries.isEmpty())throw new IllegalStateException("Mod registry is empty");
                if(znakharOnly()&&entries.size()!=org.slavicmyths.znakharstvo.ZnakharContent.ITEMS.size()+1)throw new IllegalStateException("Znakhar registry/tab coverage mismatch: "+entries.size());
                Files.createDirectories(PAGES);
                audit=new AuditScreen(entries);
                mc.setScreen(audit);
                lastProgress=System.nanoTime();
                System.out.println("INVENTORY_ICON_AUDIT_BEGIN total="+entries.size());
            }
        }catch(Exception ex){fail(mc,ex);}
    }

    private static final class AuditScreen extends Screen {
        final List<Entry> entries;
        int cursor,page,cols,count,renderWidth,renderHeight;
        boolean ready;
        final Map<Integer,Boolean> missingModels=new HashMap<>();
        AuditScreen(List<Entry> entries){super(Component.literal("Inventory icon audit"));this.entries=List.copyOf(entries);}
        @Override public boolean isPauseScreen(){return true;}
        @Override public boolean shouldCloseOnEsc(){return false;}
        int cellX(int i){return LEFT+i%cols*CELL;}
        int cellY(int i){return TOP+i/cols*CELL;}
        private void item(GuiGraphics g,ItemStack stack,int cell){
            int x=cellX(cell),y=cellY(cell);
            g.enableScissor(x+1,y+1,x+CELL-1,y+CELL-1);
            try{g.renderItem(stack,x+(CELL-16)/2,y+(CELL-16)/2);}
            finally{g.disableScissor();}
        }
        @Override public void render(GuiGraphics g,int mx,int my,float delta){
            ready=false;
            cols=(width-2*LEFT)/CELL;
            int lines=(height-TOP-8)/CELL;
            int capacity=cols*lines-2;
            if(cols<2||lines<1||capacity<1){fail(Minecraft.getInstance(),new IllegalStateException("GUI too small for inventory audit"));return;}
            renderWidth=width;renderHeight=height;count=Math.min(capacity,entries.size()-cursor);
            g.fill(0,0,width,height,BG);
            g.drawString(font,"Inventory QA "+(cursor+1)+"-"+(cursor+count)+"/"+entries.size(),LEFT,8,0xffeeeeee,false);
            // Cell zero is an empty control; cell one must render a vanilla apple.
            item(g,new ItemStack(Items.APPLE),1);
            Minecraft mc=Minecraft.getInstance();
            for(int i=0;i<count;i++){
                int index=cursor+i;
                if(renderErrors.containsKey(index))continue;
                var entry=entries.get(index);
                try{
                    var stack=new ItemStack(entry.item());
                    var model=mc.getItemRenderer().getModel(stack,mc.level,mc.player,0);
                    missingModels.put(index,model==null||model==mc.getModelManager().getMissingModel());
                    if(model!=null)item(g,stack,i+2);
                }catch(RuntimeException ex){
                    // Skip the failed item on the next fresh frame so its renderer
                    // cannot prevent the remainder of the registry being inspected.
                    renderErrors.put(index,ex.toString());
                    System.err.println("INVENTORY_ICON_RENDER_EXCEPTION "+entry.id()+" "+ex);
                    return;
                }
            }
            ready=true;
        }
    }

    private static int pixel(BufferedImage im,int x,int y,int w,int h){
        int px=Math.clamp((int)((x+.5)*im.getWidth()/w),0,im.getWidth()-1);
        int py=Math.clamp((int)((y+.5)*im.getHeight()/h),0,im.getHeight()-1);
        return im.getRGB(px,py)&0xffffff;
    }
    private static Pixels pixels(BufferedImage im,AuditScreen s,int cell,int bg){
        int x=s.cellX(cell)+1,y=s.cellY(cell)+1;
        double sx=(double)im.getWidth()/s.renderWidth,sy=(double)im.getHeight()/s.renderHeight;
        int changed=0,magenta=0,dark=0;
        for(int py=(int)Math.ceil(y*sy);py<(int)Math.floor((y+CELL-2)*sy);py++)
            for(int px=(int)Math.ceil(x*sx);px<(int)Math.floor((x+CELL-2)*sx);px++){
                int rgb=im.getRGB(px,py)&0xffffff;
                if(rgb==bg)continue;
                changed++;
                int r=rgb>>16,g=(rgb>>8)&255,b=rgb&255;
                if(r>95&&b>95&&g<Math.min(r,b)/4&&Math.abs(r-b)<70)magenta++;
                if(r<35&&g<35&&b<35)dark++;
            }
        return new Pixels(changed,magenta,dark,changed/(sx*sy));
    }
    private static String status(Pixels p,boolean missing,String error){
        if(error!=null)return "RENDER_EXCEPTION";
        if(missing)return "MISSING_BAKED_MODEL";
        if(p.changed()==0)return "NO_VISIBLE_PIXELS";
        if(p.area()<3)return "SUSPECT_TINY";
        if(p.magenta()>=p.changed()*.35&&p.dark()>=p.changed()*.20
            &&p.magenta()+p.dark()>=p.changed()*.85)return "SUSPECT_MISSING_TEXTURE";
        return "VISIBLE";
    }
    @SubscribeEvent public static void capture(RenderFrameEvent.Post event){
        if(!enabled()||audit==null||!audit.ready)return;
        Minecraft mc=Minecraft.getInstance();
        if(mc.screen!=audit||mc.getOverlay()!=null)return;
        audit.ready=false;
        try{
            Path page=PAGES.resolve(String.format(Locale.ROOT,"page-%03d.png",audit.page));
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(page);}
            BufferedImage im=ImageIO.read(page.toFile());
            try {
            int bg=pixel(im,3,3,audit.renderWidth,audit.renderHeight);
            var empty=pixels(im,audit,0,bg);var apple=pixels(im,audit,1,bg);
            if(empty.changed()!=0||apple.area()<12)
                throw new IllegalStateException("Invalid screenshot controls: empty="+empty+" apple="+apple);
            for(int i=0;i<audit.count;i++){
                int index=audit.cursor+i;var entry=audit.entries.get(index);
                var p=pixels(im,audit,i+2,bg);String error=renderErrors.get(index);
                boolean missing=audit.missingModels.getOrDefault(index,false);
                var row=new LinkedHashMap<String,Object>();
                row.put("id",entry.id());row.put("catalog_tab",entry.tab());
                row.put("status",status(p,missing,error));row.put("visible_pixels",p.changed());
                row.put("gui_area",p.area());row.put("page",page.getFileName().toString());
                row.put("cell",i+2);row.put("gui_x",audit.cellX(i+2));row.put("gui_y",audit.cellY(i+2));
                if(error!=null)row.put("error",error);
                rows.add(row);
                audit.missingModels.remove(index);
                renderErrors.remove(index);
            }
            } finally { im.flush(); }
            audit.cursor+=audit.count;audit.page++;lastProgress=System.nanoTime();
            write(audit.cursor==audit.entries.size(),null);
            System.out.println("INVENTORY_ICON_AUDIT_PROGRESS checked="+audit.cursor+" total="+audit.entries.size());
            if(audit.cursor==audit.entries.size()){
                finished=true;
                System.out.println("INVENTORY_ICON_AUDIT_COMPLETE checked="+rows.size()+" total="+audit.entries.size()
                    +" defects="+defects()+" suspicious="+suspects());
                if(znakharOnly())ZnakharVisualAudit.begin(mc,defects()==0&&suspects()==0);
                else mc.stop();
            }
        }catch(Exception ex){fail(mc,ex);}
    }
    private static long defects(){
        return rows.stream().filter(r->List.of("RENDER_EXCEPTION","MISSING_BAKED_MODEL","NO_VISIBLE_PIXELS").contains(r.get("status"))).count();
    }
    private static long suspects(){
        return rows.stream().filter(r->r.get("status").toString().startsWith("SUSPECT_")).count();
    }
    private static void write(boolean complete,String error)throws Exception{
        var report=new LinkedHashMap<String,Object>();
        report.put("complete",complete);report.put("total",audit==null?0:audit.entries.size());
        report.put("checked",rows.size());report.put("defects",defects());report.put("suspicious",suspects());
        report.put("error",error);
        report.put("scope",znakharOnly()?"Every registered znakhar item and table, actual GUI pixels; held screenshots in separate report.":"Default ItemStack of every registered slavicmyths item, actual GUI pixels; variants, held appearance and artistic acceptance not asserted. Hidden/dedicated items included and catalog tab recorded.");
        report.put("items",rows);
        Path temp=REPORT.resolveSibling(REPORT.getFileName()+".tmp");
        try(var writer=Files.newBufferedWriter(temp)){REPORT_JSON.toJson(report,writer);}
        Files.move(temp,REPORT,java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }
    private static void fail(Minecraft mc,Exception ex){
        finished=true;ex.printStackTrace();
        try{write(false,ex.toString());}catch(Exception io){io.printStackTrace();}
        System.err.println("INVENTORY_ICON_AUDIT_ERROR "+ex);mc.stop();
    }
    private InventoryIconAudit(){}
}
