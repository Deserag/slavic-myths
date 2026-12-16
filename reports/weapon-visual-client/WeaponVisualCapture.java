package org.slavicmyths.verify.safety;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

@EventBusSubscriber(modid="ship_client_safety",value=Dist.CLIENT)
public final class WeaponVisualCapture {
    private record Shot(String name, CameraType camera, InteractionHand hand, int ticks, boolean swing, float pitch) {}
    private static final List<Shot> shots=new ArrayList<>();
    private static List<String> ids;
    private static int itemIndex,shotIndex,ticks,frames;
    private static boolean requested,finished,configured,ready;
    private static long progress=System.nanoTime();
    private static final Path OUTPUT=Path.of("weapon-frames");
    private static boolean enabled(){return Boolean.getBoolean("slavicmyths.weaponVisual")&&!finished;}

    private static void configure() throws Exception {
        ids=Files.readAllLines(Path.of("weapon-ids.txt")).stream().map(String::strip).filter(s->!s.isEmpty()).toList();
        if(ids.isEmpty()||ids.stream().distinct().count()!=ids.size())throw new IllegalStateException("Empty or duplicate weapon manifest");
        for(String id:ids)if(!id.matches("[a-z0-9_]+"))throw new IllegalStateException("Invalid item ID "+id);
        String mode=Files.readString(Path.of("weapon-mode.txt")).strip();
        if(mode.equals("grip")||mode.equals("all")){
            for(var hand:InteractionHand.values())for(var camera:CameraType.values())
                shots.add(new Shot("grip-"+hand.name().toLowerCase(Locale.ROOT)+"-"+camera.name().toLowerCase(Locale.ROOT),camera,hand,14,false,0));
        }
        if(mode.equals("flicker")||mode.equals("all")){
            for(int i=0;i<9;i++)shots.add(new Shot("flicker-"+i,CameraType.FIRST_PERSON,InteractionHand.MAIN_HAND,4,false,-12+i*3));
        }
        if(mode.equals("motion")||mode.equals("all")){
            for(var camera:new CameraType[]{CameraType.FIRST_PERSON,CameraType.THIRD_PERSON_FRONT})
                shots.add(new Shot("swing-"+camera.name().toLowerCase(Locale.ROOT),camera,InteractionHand.MAIN_HAND,14,true,0));
        }
        if(shots.isEmpty())throw new IllegalStateException("Unknown capture mode "+mode);
        Files.createDirectories(OUTPUT);
        configured=true;
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!enabled())return;
        var mc=Minecraft.getInstance();
        try{
            if(!Boolean.getBoolean("shipqa.isolated"))throw new IllegalStateException("Weapon QA requires isolated world");
            if(System.nanoTime()-progress>180_000_000_000L)throw new IllegalStateException("No weapon QA progress for 180 seconds");
            if(!configured)configure();
            if(!requested){
                if(mc.screen!=null&&mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")){
                    mc.setScreen(new TitleScreen());return;
                }
                if(!(mc.screen instanceof TitleScreen)||mc.getOverlay()!=null)return;
                requested=true;progress=System.nanoTime();
                mc.options.pauseOnLostFocus=false;
                mc.options.hideGui=false;
                mc.options.renderDistance().set(4);
                mc.options.simulationDistance().set(5);
                mc.options.enableVsync().set(false);
                mc.options.framerateLimit().set(60);
                mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
                mc.createWorldOpenFlows().createFreshLevel("WeaponVisual-"+System.currentTimeMillis(),
                    new net.minecraft.world.level.LevelSettings("Isolated weapon visual QA",GameType.CREATIVE,false,
                        net.minecraft.world.Difficulty.PEACEFUL,true,new net.minecraft.world.level.GameRules(),
                        net.minecraft.world.level.WorldDataConfiguration.DEFAULT),
                    new net.minecraft.world.level.levelgen.WorldOptions(20261216L,false,false),
                    registry->registry.registryOrThrow(net.minecraft.core.registries.Registries.WORLD_PRESET)
                        .getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.FLAT).value().createWorldDimensions(),mc.screen);
                return;
            }
            if(mc.player==null||mc.level==null||mc.getOverlay()!=null||mc.screen!=null||mc.getSingleplayerServer()==null)return;
            if(itemIndex==ids.size()){
                Files.writeString(Path.of("weapon-complete.txt"),"checked="+itemIndex+" total="+ids.size()+" shots="+shots.size()+"\n");
                System.out.printf("WEAPON_VISUAL_COMPLETE checked=%d total=%d shots=%d%n",itemIndex,ids.size(),shots.size());
                finished=true;mc.stop();return;
            }
            String id=ids.get(itemIndex);
            var shot=shots.get(shotIndex);
            var item=BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("slavicmyths",id)).orElseThrow();
            if(ticks==0){
                ready=false;frames=0;
                mc.options.setCameraType(shot.camera());
                mc.player.setXRot(shot.pitch());
                var server=mc.getSingleplayerServer();
                var uuid=mc.player.getUUID();
                server.execute(()->{
                    var p=server.getPlayerList().getPlayer(uuid);
                    if(p==null)return;
                    p.setItemInHand(InteractionHand.MAIN_HAND,shot.hand()==InteractionHand.MAIN_HAND?new ItemStack(item):ItemStack.EMPTY);
                    p.setItemInHand(InteractionHand.OFF_HAND,shot.hand()==InteractionHand.OFF_HAND?new ItemStack(item):ItemStack.EMPTY);
                    p.containerMenu.broadcastChanges();
                });
                ticks=1;return;
            }
            if(!mc.player.getItemInHand(shot.hand()).is(item)||!mc.player.getItemInHand(shot.hand()==InteractionHand.MAIN_HAND?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND).isEmpty())return;
            if(ready)return;
            ticks++;
            if(ticks>=shot.ticks()){
                if(shot.swing()&&frames==0)mc.player.swing(shot.hand());
                ready=true;
            }
        }catch(Exception ex){fail(mc,ex);}
    }

    @SubscribeEvent public static void capture(RenderFrameEvent.Post event){
        if(!enabled()||!ready)return;
        var mc=Minecraft.getInstance();
        try{
            if(mc.player==null||mc.level==null||mc.screen!=null||mc.getOverlay()!=null)return;
            var shot=shots.get(shotIndex);
            String id=ids.get(itemIndex);
            if(!BuiltInRegistries.ITEM.getKey(mc.player.getItemInHand(shot.hand()).getItem()).toString().equals("slavicmyths:"+id))return;
            Path dir=OUTPUT.resolve(id);
            Files.createDirectories(dir);
            String name=shot.name()+(shot.swing()?String.format(Locale.ROOT,"-%02d",frames):"")+".png";
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(dir.resolve(name));}
            ready=false;progress=System.nanoTime();
            if(shot.swing()&&++frames<8)return;
            ticks=0;
            if(++shotIndex==shots.size()){
                shotIndex=0;
                System.out.println("WEAPON_VISUAL_ITEM "+id);
                itemIndex++;
            }
        }catch(Exception ex){fail(mc,ex);}
    }

    private static void fail(Minecraft mc,Exception ex){
        finished=true;ex.printStackTrace();
        System.err.println("WEAPON_VISUAL_ERROR "+ex);
        mc.stop();
    }
    private WeaponVisualCapture(){}
}
