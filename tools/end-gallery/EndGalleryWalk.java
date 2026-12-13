package org.slavicmyths.verify.safety;

import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid="ship_client_safety")
public final class EndGalleryWalk {
    static volatile int stage=-1;
    static volatile int seen=-1;
    private static volatile boolean saved;
    private static int wait;

    static boolean finished(){return stage==EndGallery.BOSSES.length+2;}

    @SubscribeEvent
    public static void visit(ServerTickEvent.Post event){
        if(!Boolean.getBoolean("slavicmyths.endGallery")||saved)return;
        if(finished()){
            if(EndGallerySurvey.finished()&&EndGalleryNaturalCheck.finished()){
                if(!event.getServer().saveEverything(false,true,true))
                    throw new IllegalStateException("Could not save gallery before closing the client");
                saved=true;
                System.out.println("END_GALLERY_SAVE_COMPLETE");
            }
            return;
        }
        var level=event.getServer().overworld();
        if(level.players().isEmpty()||stage>EndGallery.BOSSES.length+1)return;
        if(stage>=0&&seen!=stage&&++wait<200)return;
        if(stage>=0&&seen!=stage){System.out.println("END_GALLERY_CAPTURE_TIMEOUT "+stage);}
        wait=0;
        var player=level.players().getFirst();
        if(++stage==EndGallery.BOSSES.length+2){
            player.teleportTo(level,3.5,65,.5,-90,0);
            System.out.println("END_GALLERY_WALK_COMPLETE");
            return;
        }
        int x=stage<EndGallery.BOSSES.length?EndGallery.center(stage):23;
        float yaw=stage<EndGallery.BOSSES.length?180:stage==EndGallery.BOSSES.length?15:-15;
        player.teleportTo(level,x+.5,65,.5,yaw,stage<EndGallery.BOSSES.length?-6:2);
    }

    @EventBusSubscriber(modid="ship_client_safety",value=Dist.CLIENT)
    public static final class Capture {
        private static int frameStage=-1,frames;
        private static boolean done;

        @SubscribeEvent
        public static void frame(RenderFrameEvent.Post event) throws Exception {
            if(!Boolean.getBoolean("slavicmyths.endGallery")||done)return;
            var mc=Minecraft.getInstance();
            int current=stage;
            if(mc.level==null||mc.player==null||mc.getOverlay()!=null||current<0)return;
            if(finished()){
                if(saved){
                    done=true;
                    System.out.println("END_GALLERY_VERIFICATION_COMPLETE");
                    mc.stop();
                }
                return;
            }
            if(seen==current)return;
            if(frameStage!=current){frameStage=current;frames=0;}
            double x=(current<EndGallery.BOSSES.length?EndGallery.center(current):23)+.5;
            if(Math.abs(mc.player.getX()-x)>.5||++frames<18)return;
            String name="blocks";
            if(current<EndGallery.BOSSES.length){
                name=EndGallery.BOSSES[current];
                boolean found=false;
                for(var entity:mc.level.entitiesForRendering()){
                    if(!BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath().equals(name)
                            ||Math.abs(entity.getX()-x)>.5)continue;
                    var renderer=mc.getEntityRenderDispatcher().getRenderer(entity);
                    System.out.printf("END_GALLERY_RENDERER %s %s%n",name,renderer.getClass().getSimpleName());
                    found=true;
                    break;
                }
                if(!found)return;
            }
            Path out=Path.of("frames");
            Files.createDirectories(out);
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
                image.writeToFile(out.resolve(String.format("%02d-%s.png",current,name)));
            }
            seen=current;
        }
    }
}
