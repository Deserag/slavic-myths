package org.slavicmyths.enddropqa;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.*;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.slavicmyths.content.weapons.academy.*;
import org.slavicmyths.content.weapons.end.EndWeaponSpec;

@Mod(value="slavicmyths_enddropqa",dist=Dist.CLIENT)
@EventBusSubscriber(modid="slavicmyths_enddropqa",value=Dist.CLIENT)
public final class EndWeaponVisual {
    record Shot(String id,boolean offhand,boolean first,int form) {
        String filename(){return id+(form>=0?"_"+AcademyRewardMode.RING_MODES.get(form).name().toLowerCase(Locale.ROOT):"")+"_"+(offhand?"left":"right")+"_"+(first?"first":"third")+".png";}
    }
    static final List<Shot> SHOTS=new ArrayList<>();
    static final JsonArray RESULTS=new JsonArray();
    static final String RING="academy_arsenal_ring";
    static boolean opened,requested,finished,poseSet;
    static volatile boolean ready,prepared;
    static volatile String error;
    static int index=-1,age;
    static Path out(){return Path.of(System.getProperty("enddrop.visualOutput"));}
    static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
    static Item item(String id){return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id));}
    static void finish(String failure){
        if(finished)return;finished=true;
        try{
            Files.createDirectories(out());var d=new JsonObject();d.addProperty("result",failure==null?"CAPTURE_COMPLETE_NOT_VISUAL_ACCEPTANCE":"FAIL");d.addProperty("failure",failure);d.add("frames",RESULTS);d.addProperty("expected",SHOTS.size());Files.writeString(out().resolve("finished.json"),new GsonBuilder().setPrettyPrinting().create().toJson(d));
        }catch(Exception e){e.printStackTrace();}
        Minecraft.getInstance().stop();
    }
    static void setup(ServerPlayer p){
        var w=p.serverLevel();var server=w.getServer();server.setDifficulty(Difficulty.PEACEFUL,true);
        w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);
        w.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,server);
        w.setDayTime(6000);w.setWeatherParameters(6000,0,false,false);
        for(int x=-12;x<=12;x++)for(int z=-12;z<=12;z++){
            w.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),3);
            for(int y=80;y<=84;y++)w.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),3);
        }
        p.setGameMode(GameType.CREATIVE);p.teleportTo(w,.5,80,.5,0,0);p.getInventory().clearContent();
        for(var spec:EndWeaponSpec.values())add(spec.id());
        for(var spec:AcademyWeaponSpec.values())if(spec!=AcademyWeaponSpec.RING)add(spec.id());
        for(boolean first:new boolean[]{true,false})SHOTS.add(new Shot(RING,true,first,-1));
        for(int mode=0;mode<AcademyRewardMode.RING_MODES.size();mode++)
            for(boolean first:new boolean[]{true,false})SHOTS.add(new Shot(RING,false,first,mode));
        ready=true;
    }
    static void add(String id){for(boolean off:new boolean[]{false,true})for(boolean first:new boolean[]{true,false})SHOTS.add(new Shot(id,off,first,-1));}
    static void next(){
        age=0;prepared=false;poseSet=false;
        if(index==SHOTS.size()){finish(null);return;}
        var mc=Minecraft.getInstance();var shot=SHOTS.get(index);
        mc.getSingleplayerServer().execute(()->{
            try{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
                p.getInventory().selected=0;
                var stack=new ItemStack(item(shot.id()));
                check(!stack.isEmpty(),"Unregistered item "+shot.id());
                if(shot.form()>=0)AcademyRewardState.ledger(p).putInt("Ring",shot.form());
                p.setItemSlot(EquipmentSlot.MAINHAND,shot.offhand()?ItemStack.EMPTY:stack);
                p.setItemSlot(EquipmentSlot.OFFHAND,shot.offhand()?stack:ItemStack.EMPTY);
                p.setYRot(0);p.setXRot(0);p.setYHeadRot(0);p.setYBodyRot(0);
                p.containerMenu.broadcastChanges();prepared=true;
            }catch(Throwable ex){error=ex.toString();ex.printStackTrace();}
        });
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(finished)return;
        try{
            check("true".equals(System.getenv("GITHUB_ACTIONS"))&&"github-hosted".equals(System.getenv("RUNNER_ENVIRONMENT")),"Isolated GitHub-hosted runner only");
            var mc=Minecraft.getInstance();if(error!=null)throw new IllegalStateException(error);
            if(mc.screen!=null&&mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")){mc.setScreen(new TitleScreen());return;}
            if(!opened&&mc.screen instanceof TitleScreen){
                opened=true;Files.createDirectories(out());
                check(net.neoforged.fml.ModList.get().getModFileById("slavicmyths").getFile().getFilePath().toString().endsWith(".jar"),"Production mod must load from JAR");
                mc.options.pauseOnLostFocus=false;mc.options.renderDistance().set(5);mc.options.simulationDistance().set(5);mc.options.framerateLimit().set(60);mc.options.enableVsync().set(false);mc.options.fov().set(65);mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
                mc.createWorldOpenFlows().createFreshLevel("EndWeaponQA-"+System.currentTimeMillis(),new LevelSettings("End weapon visual QA",GameType.CREATIVE,false,Difficulty.PEACEFUL,true,new GameRules(),WorldDataConfiguration.DEFAULT),new WorldOptions(482651L,false,false),r->r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),mc.screen);
                return;
            }
            if(mc.player==null||mc.getSingleplayerServer()==null)return;
            if(!requested){requested=true;mc.getSingleplayerServer().execute(()->{try{setup(mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst());}catch(Throwable ex){error=ex.toString();ex.printStackTrace();}});return;}
            if(!ready)return;
            if(index<0){index=0;next();}
            if(!prepared)return;
            if(!poseSet){
                var shot=SHOTS.get(index);mc.setScreen(null);mc.setCameraEntity(mc.player);
                mc.options.hideGui=false;mc.options.setCameraType(shot.first()?CameraType.FIRST_PERSON:CameraType.THIRD_PERSON_FRONT);
                poseSet=true;
            }
            mc.player.setYRot(0);mc.player.yRotO=0;mc.player.setXRot(0);mc.player.xRotO=0;mc.player.setYHeadRot(0);mc.player.yHeadRotO=0;mc.player.setYBodyRot(0);mc.player.yBodyRotO=0;
            age++;
        }catch(Throwable ex){ex.printStackTrace();finish(ex.toString());}
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(finished||!prepared||!poseSet||age<18)return;
        try{
            var mc=Minecraft.getInstance();var shot=SHOTS.get(index);
            var held=shot.offhand()?mc.player.getOffhandItem():mc.player.getMainHandItem();
            boolean same=held.is(item(shot.id()));
            if(same&&shot.form()>=0)same=AcademyRewards.mode(held,AcademyRewardMode.DAGGER)==AcademyRewardMode.RING_MODES.get(shot.form());
            if(!same){if(age<120)return;throw new IllegalStateException("Client equipment not synchronized: "+shot.filename());}
            var model=mc.getItemRenderer().getModel(held,mc.level,mc.player,0);
            check(model!=mc.getModelManager().getMissingModel(),"Missing baked model: "+shot.filename());
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(out().resolve(shot.filename()));}
            var row=new JsonObject();row.addProperty("file",shot.filename());row.addProperty("item",shot.id());row.addProperty("camera",mc.options.getCameraType().name());row.addProperty("offhand",shot.offhand());row.addProperty("form",shot.form());row.addProperty("bakedModel",model.getClass().getName());RESULTS.add(row);
            Files.writeString(out().resolve("partial.json"),RESULTS.toString());System.out.println("END_WEAPON_FRAME "+shot.filename());index++;next();
        }catch(Throwable ex){ex.printStackTrace();finish(ex.toString());}
    }
}
