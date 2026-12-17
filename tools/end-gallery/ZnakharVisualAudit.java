package org.slavicmyths.verify.safety;

import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.slavicmyths.znakharstvo.ZnakharContent;
import org.slavicmyths.znakharstvo.client.ZnakharLayout;
import org.slavicmyths.znakharstvo.client.ZnakharScreen;

/** Real client screenshots, no gameplay or production changes. Only the dedicated profile runs this. */
@EventBusSubscriber(modid="ship_client_safety",value=Dist.CLIENT)
public final class ZnakharVisualAudit {
    private static final Path OUT=Path.of("znakhar-visual");
    private record Scene(String id,CameraType camera,boolean offhand){
        String name(){return id+"-"+(offhand?"offhand":camera==CameraType.FIRST_PERSON?"first":"third");}
    }
    private static final List<Scene> SCENES=new ArrayList<>();
    static {
        for(String id:List.of("clay_vessel","herbal_powder","healing_extract","coating_poison_3","vitality_4_4",
                "bandage_heal","staff_heal","staff_cleanse","staff_vital","staff_reflection","charge_heal",
                "ritual_needle","doll_blank","doll_bound","ritual_death","relic_ghost","template_last_chance")){
            SCENES.add(new Scene(id,CameraType.FIRST_PERSON,false));
            SCENES.add(new Scene(id,CameraType.THIRD_PERSON_FRONT,false));
            if(id.startsWith("staff_")||id.equals("ritual_needle"))SCENES.add(new Scene(id,CameraType.FIRST_PERSON,true));
        }
    }
    private static final List<String> ACTIONS=List.of("bandage_heal","decoction_cleanse","staff_vital");
    private static final int ACTION_FRAMES=ACTIONS.size()*2;
    private static final List<String> captured=new ArrayList<>();
    private static boolean actionSent;
    private static volatile boolean actionSetup,actionConfirmed;
    private static int expected(){return SCENES.size()+3+ACTION_FRAMES;}
    private static boolean active,done,inventoryPass,requested,ready;
    private static int stage,settle;
    private static long progress;
    private static volatile BlockPos table;
    public static void begin(Minecraft mc,boolean iconPass){
        if(!Boolean.getBoolean("slavicmyths.znakharVisual"))return;
        active=true;inventoryPass=iconPass;progress=System.nanoTime();
        mc.options.guiScale().set(2);mc.resizeDisplay();mc.setScreen(null);
        server(mc,p->{
            var w=p.serverLevel();var at=p.blockPosition();
            for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++){
                w.setBlock(at.offset(x,-1,z),Blocks.SPRUCE_PLANKS.defaultBlockState(),3);
                for(int y=0;y<4;y++)w.setBlock(at.offset(x,y,z),Blocks.AIR.defaultBlockState(),3);
            }
            table=at.offset(0,0,-3);w.setBlock(table,ZnakharContent.TABLE.get().defaultBlockState(),3);
            w.setDayTime(6000);w.setWeatherParameters(0,12000,false,false);
            p.setGameMode(GameType.CREATIVE);
            p.teleportTo(w,at.getX()+.5,at.getY(),at.getZ()+.5,180,8);
            p.getInventory().clearContent();p.inventoryMenu.broadcastChanges();
        });
    }
    private static void server(Minecraft mc,java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> action){
        var s=mc.getSingleplayerServer();
        if(s==null){finish(mc,"missing integrated server");return;}
        s.execute(()->{
            try{action.accept(s.getPlayerList().getPlayers().getFirst());}
            catch(Exception e){mc.execute(()->finish(mc,e.toString()));}
        });
    }
    private static void next(){stage++;settle=0;requested=false;ready=false;actionSent=false;actionSetup=false;actionConfirmed=false;progress=System.nanoTime();}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!active||done)return;
        Minecraft mc=Minecraft.getInstance();
        try{
            if(System.nanoTime()-progress>90_000_000_000L){finish(mc,"stage timeout: "+stage);return;}
            if(mc.player==null||mc.level==null||mc.getOverlay()!=null||table==null||!mc.player.getAbilities().instabuild)return;
            if(stage<SCENES.size()){
                var scene=SCENES.get(stage);var item=ZnakharContent.item(scene.id());
                if(!requested){
                    requested=true;mc.options.setCameraType(scene.camera());mc.setScreen(null);
                    server(mc,p->{
                        p.setItemInHand(InteractionHand.MAIN_HAND,scene.offhand()?ItemStack.EMPTY:new ItemStack(item));
                        p.setItemInHand(InteractionHand.OFF_HAND,scene.offhand()?new ItemStack(item):ItemStack.EMPTY);
                        p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();
                    });
                }
                var stack=mc.player.getItemInHand(scene.offhand()?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND);
                if(!stack.is(item)||mc.screen!=null){settle=0;return;}
            }else if(stage==SCENES.size()){
                if(!requested){
                    requested=true;mc.options.setCameraType(CameraType.FIRST_PERSON);
                    server(mc,p->{
                        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                        p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
                        p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();
                    });
                }
                if(!mc.player.getMainHandItem().isEmpty()||!mc.player.getOffhandItem().isEmpty()||mc.screen!=null){settle=0;return;}
            }else if(stage==SCENES.size()+1){
                if(!requested){
                    requested=true;
                    server(mc,p->{
                        var w=p.serverLevel();var block=ZnakharContent.TABLE.get();
                        block.useWithoutItem(w.getBlockState(table),w,table,p,new BlockHitResult(Vec3.atCenterOf(table),Direction.UP,table,false));
                    });
                }
                if(!(mc.screen instanceof ZnakharScreen screen)||screen.isBookOpen()){settle=0;return;}
            }else if(stage==SCENES.size()+2){
                if(!(mc.screen instanceof ZnakharScreen screen)){settle=0;return;}
                if(!requested){
                    requested=true;var layout=ZnakharLayout.of(screen.width,screen.height,false);
                    screen.mouseClicked(layout.tableX()+18,layout.top()+123,0);
                    screen.mouseReleased(layout.tableX()+18,layout.top()+123,0);
                }
                if(!screen.isBookOpen()){settle=0;return;}
            }else if(stage<expected()){
                int index=stage-SCENES.size()-3;
                String id=ACTIONS.get(index/2);var item=ZnakharContent.item(id);
                if(!requested){
                    requested=true;
                    if(mc.screen!=null){mc.player.closeContainer();mc.setScreen(null);}
                    mc.options.setCameraType(index%2==0?CameraType.FIRST_PERSON:CameraType.THIRD_PERSON_FRONT);
                    server(mc,p->{
                        p.removeAllEffects();p.getCooldowns().removeCooldown(item);
                        p.setHealth(id.equals("bandage_heal")?8:p.getMaxHealth());
                        if(id.equals("decoction_cleanse"))p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,200));
                        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item));
                        p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
                        p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();
                        actionSetup=true;
                    });
                }
                if(!actionSetup||!mc.player.getMainHandItem().is(item)||mc.screen!=null)return;
                if(!actionSent){
                    if(++settle<12)return;
                    actionSent=true;settle=0;
                    var result=mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND);
                    if(result.shouldSwing())mc.player.swing(InteractionHand.MAIN_HAND);
                    return;
                }
                if(++settle==2)server(mc,p->{
                    boolean applied=switch(id){
                        case "bandage_heal"->p.getHealth()>8;
                        case "decoction_cleanse"->!p.hasEffect(net.minecraft.world.effect.MobEffects.POISON);
                        default->p.hasEffect(net.minecraft.world.effect.MobEffects.HEALTH_BOOST);
                    };
                    actionConfirmed=applied&&p.getCooldowns().isOnCooldown(item);
                });
                if(actionConfirmed)ready=true;
                return;
            }else{finish(mc,null);return;}
            if(++settle>=12)ready=true;
        }catch(Exception e){finish(mc,e.toString());}
    }
    @SubscribeEvent public static void capture(RenderFrameEvent.Post event){
        if(!active||done||!ready)return;
        Minecraft mc=Minecraft.getInstance();
        try{
            int offset=stage-SCENES.size();
            String name=stage<SCENES.size()?SCENES.get(stage).name():offset<3?
                switch(offset){case 0->"table-world";case 1->"table-menu";case 2->"table-recipe-book";default->throw new IllegalStateException();}:
                "action-"+ACTIONS.get((offset-3)/2)+"-"+((offset-3)%2==0?"first":"third");
            Files.createDirectories(OUT);
            try(var shot=Screenshot.takeScreenshot(mc.getMainRenderTarget())){shot.writeToFile(OUT.resolve(name+".png"));}
            captured.add(name);System.out.println("ZNAKHAR_VISUAL_FRAME "+name);next();
        }catch(Exception e){finish(mc,e.toString());}
    }
    private static void finish(Minecraft mc,String error){
        if(done)return;done=true;
        try{
            Files.createDirectories(OUT);
            var report=new LinkedHashMap<String,Object>();
            report.put("status",error==null&&inventoryPass&&captured.size()==expected()?"PASS_CAPTURE_ONLY":"FAIL");
            report.put("error",error);report.put("inventory_pixels_pass",inventoryPass);
            report.put("expected_frames",expected());report.put("frames",captured);
            report.put("scope","Actual integrated-client captures: representative held items and table; six action captures after server-confirmed use; not automated artistic acceptance of individual particles or poses.");
            Files.writeString(OUT.resolve("receipt.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(report));
        }catch(Exception e){e.printStackTrace();}
        mc.stop();
    }
    private ZnakharVisualAudit(){}
}
