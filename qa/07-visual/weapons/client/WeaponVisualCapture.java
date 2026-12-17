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
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

@EventBusSubscriber(modid="ship_client_safety",value=Dist.CLIENT)
public final class WeaponVisualCapture {
    private record Shot(String name, CameraType camera, InteractionHand hand, int ticks, boolean swing, float pitch, int count, int useTicks, int load) {
        Shot(String name, CameraType camera, InteractionHand hand, int ticks, boolean swing, float pitch){this(name,camera,hand,ticks,swing,pitch,swing?8:1,0,0);}
        String filename(int frame){return name+(count>1?String.format(Locale.ROOT,"-%02d",frame):"")+".png";}
    }
    private static final List<Shot> shots=new ArrayList<>();
    private static List<String> ids;
    private static int itemIndex,shotIndex,ticks,frames,settledTicks;
    private static boolean requested,finished,configured,ready,startedUse;
    private static String mode;
    private static int plannedItem=-1, captured;
    private static long progress=System.nanoTime();
    private static final Path OUTPUT=Path.of("weapon-frames");
    private static boolean enabled(){return Boolean.getBoolean("slavicmyths.weaponVisual")&&!finished;}

    private static void configure() throws Exception {
        ids=Files.readAllLines(Path.of("weapon-ids.txt")).stream().map(String::strip).filter(s->!s.isEmpty()).toList();
        if(ids.isEmpty()||ids.stream().distinct().count()!=ids.size())throw new IllegalStateException("Empty or duplicate weapon manifest");
        for(String id:ids)if(!id.matches("[a-z0-9_]+"))throw new IllegalStateException("Invalid item ID "+id);
        mode=Files.readString(Path.of("weapon-mode.txt")).strip();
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
        if(shots.isEmpty()&&!mode.equals("regression"))throw new IllegalStateException("Unknown capture mode "+mode);
        Files.createDirectories(OUTPUT);
        configured=true;
    }

    private static void regressionPlan(Minecraft mc, Item item, String id) throws Exception {
        shots.clear();
        for(var hand:InteractionHand.values())for(var camera:CameraType.values()){
            String tag=hand.name().toLowerCase(Locale.ROOT)+"-"+camera.name().toLowerCase(Locale.ROOT);
            shots.add(new Shot("grip-"+tag,camera,hand,14,false,0));
            shots.add(new Shot("swing-"+tag,camera,hand,14,true,0));
        }
        for(int i=0;i<9;i++)shots.add(new Shot("flicker-"+i,CameraType.FIRST_PERSON,InteractionHand.MAIN_HAND,4,false,-12+i*3));
        shots.add(new Shot("idle-fixed",CameraType.FIRST_PERSON,InteractionHand.MAIN_HAND,14,false,0,8,0,0));
        boolean crossbow=item instanceof CrossbowItem, bow=item instanceof BowItem;
        if(crossbow||bow){
            // Trigger each draw stage from the actual registered item predicate, not an assumed duration.
            for(var hand:InteractionHand.values())for(var camera:new CameraType[]{CameraType.FIRST_PERSON,CameraType.THIRD_PERSON_FRONT}){
                String tag=hand.name().toLowerCase(Locale.ROOT)+"-"+camera.name().toLowerCase(Locale.ROOT);
                for(int i=0;i<3;i++)shots.add(new Shot("draw-"+i+"-"+tag,camera,hand,14,false,0,1,1,0));
                if(crossbow){
                    shots.add(new Shot("loaded-arrow-"+tag,camera,hand,14,false,0,1,0,1));
                    shots.add(new Shot("loaded-firework-"+tag,camera,hand,14,false,0,1,0,2));
                }
            }
        }
        Path dir=OUTPUT.resolve(id);
        Files.createDirectories(dir);
        List<String> expected=new ArrayList<>();
        for(Shot shot:shots)for(int i=0;i<shot.count();i++)expected.add(shot.filename(i));
        Files.write(dir.resolve("expected-frames.txt"),expected);
        Files.writeString(dir.resolve("states.tsv"),"frame\titem\tview\thand\tuse_ticks\tcharged\tswing\tclient_tick\tpull\tpulling\n");
    }

    private static float property(Minecraft mc, ItemStack stack, String name){
        var property=ItemProperties.getProperty(stack,ResourceLocation.withDefaultNamespace(name));
        if(property==null)throw new IllegalStateException("Missing model predicate "+name+" on "+stack);
        float result=property.call(stack,mc.level,mc.player,0);
        if(!Float.isFinite(result))throw new IllegalStateException("Nonfinite model predicate "+name);
        return result;
    }

    private static float drawTarget(Shot shot){
        return shot.name().startsWith("draw-0-")?.15F:shot.name().startsWith("draw-1-")?.73F:.96F;
    }

    private static void stopDraw(Minecraft mc){
        mc.options.keyUse.setDown(false);
        if(mc.player==null)return;
        mc.player.stopUsingItem();
        var server=mc.getSingleplayerServer();
        var uuid=mc.player.getUUID();
        if(server!=null)server.execute(()->{var p=server.getPlayerList().getPlayer(uuid);if(p!=null)p.stopUsingItem();});
    }

    private static ItemStack fresh(Item item, Shot shot){
        var stack=new ItemStack(item);
        if(shot.load()!=0)stack.set(DataComponents.CHARGED_PROJECTILES,ChargedProjectiles.of(List.of(new ItemStack(shot.load()==1?Items.ARROW:Items.FIREWORK_ROCKET))));
        return stack;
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
                Files.writeString(Path.of("weapon-complete.txt"),"checked="+itemIndex+" total="+ids.size()+" shots="+(mode.equals("regression")?captured:shots.size())+"\n");
                System.out.printf("WEAPON_VISUAL_COMPLETE checked=%d total=%d shots=%d%n",itemIndex,ids.size(),mode.equals("regression")?captured:shots.size());
                finished=true;mc.stop();return;
            }
            String id=ids.get(itemIndex);
            var item=BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("slavicmyths",id)).orElseThrow();
            if(mode.equals("regression")&&plannedItem!=itemIndex){regressionPlan(mc,item,id);plannedItem=itemIndex;}
            var shot=shots.get(shotIndex);
            if(ticks==0){
                ready=false;frames=0;startedUse=false;settledTicks=0;
                if(mode.equals("regression")){mc.options.keyUse.setDown(false);mc.player.stopUsingItem();mc.player.setYRot(0);}
                mc.options.setCameraType(shot.camera());
                mc.player.setXRot(shot.pitch());
                var server=mc.getSingleplayerServer();
                var uuid=mc.player.getUUID();
                server.execute(()->{
                    var p=server.getPlayerList().getPlayer(uuid);
                    if(p==null)return;
                    if(mode.equals("regression")){
                        p.stopUsingItem();
                        p.serverLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false,server);
                        p.serverLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false,server);
                        p.serverLevel().setDayTime(6000);
                        p.serverLevel().setWeatherParameters(12000,0,false,false);
                    }
                    p.setItemInHand(InteractionHand.MAIN_HAND,shot.hand()==InteractionHand.MAIN_HAND?fresh(item,shot):ItemStack.EMPTY);
                    p.setItemInHand(InteractionHand.OFF_HAND,shot.hand()==InteractionHand.OFF_HAND?fresh(item,shot):ItemStack.EMPTY);
                    p.containerMenu.broadcastChanges();
                });
                ticks=1;return;
            }
            if(!mc.player.getItemInHand(shot.hand()).is(item)||!mc.player.getItemInHand(shot.hand()==InteractionHand.MAIN_HAND?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND).isEmpty())return;
            if(mode.equals("regression")&&item instanceof CrossbowItem){
                boolean loaded=CrossbowItem.isCharged(mc.player.getItemInHand(shot.hand()));
                if(loaded!=(shot.load()!=0))return;
                if(loaded&&!mc.player.getItemInHand(shot.hand()).getOrDefault(DataComponents.CHARGED_PROJECTILES,ChargedProjectiles.EMPTY).contains(shot.load()==1?Items.ARROW:Items.FIREWORK_ROCKET))return;
            }
            if(ready)return;
            ticks++;
            if(ticks>=shot.ticks()){
                // The main-hand equip height follows attack-strength recovery, which can exceed 14 ticks for heavy weapons.
                // Wait for recovery and a further six ticks before the first frame; never delay subsequent swing frames.
                if(mode.equals("regression")&&frames==0&&!startedUse){
                    if(mc.player.getAttackStrengthScale(0)<.999F||mc.player.swinging||mc.player.isUsingItem()){settledTicks=0;return;}
                    if(++settledTicks<6)return;
                }
                if(shot.useTicks()>0){
                    if(!startedUse){
                        startedUse=true;
                        mc.player.startUsingItem(shot.hand());
                        mc.options.keyUse.setDown(true);
                        var server=mc.getSingleplayerServer();
                        var uuid=mc.player.getUUID();
                        server.execute(()->{var p=server.getPlayerList().getPlayer(uuid);if(p!=null&&p.getItemInHand(shot.hand()).is(item))p.startUsingItem(shot.hand());});
                        return;
                    }
                    if(!mc.player.isUsingItem()||mc.player.getUsedItemHand()!=shot.hand()||mc.player.getTicksUsingItem()<shot.useTicks())return;
                    var stack=mc.player.getItemInHand(shot.hand());
                    if(property(mc,stack,"pulling")<1||property(mc,stack,"pull")<drawTarget(shot))return;
                }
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
            String name=shot.filename(frames);
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(dir.resolve(name));}
            if(mode.equals("regression")){
                int use=mc.player.isUsingItem()&&mc.player.getUsedItemHand()==shot.hand()?mc.player.getTicksUsingItem():0;
                var stack=mc.player.getItemInHand(shot.hand());
                float pull=shot.useTicks()>0?property(mc,stack,"pull"):0;
                float pulling=shot.useTicks()>0?property(mc,stack,"pulling"):0;
                if(shot.useTicks()>0&&(use<shot.useTicks()||pull<drawTarget(shot)||pulling<1))throw new IllegalStateException("Lost draw state "+id+" "+name);
                if(mc.options.getCameraType()!=shot.camera())throw new IllegalStateException("Camera changed "+id+" "+name);
                Files.writeString(dir.resolve("states.tsv"),name+"\t"+id+"\t"+shot.camera()+"\t"+shot.hand()+"\t"+use+"\t"+CrossbowItem.isCharged(stack)+"\t"+mc.player.getAttackAnim(mc.getTimer().getGameTimeDeltaPartialTick(false))+"\t"+mc.player.tickCount+"\t"+pull+"\t"+pulling+"\n",java.nio.file.StandardOpenOption.APPEND);
                captured++;
                if(shot.useTicks()>0)stopDraw(mc);
            }
            ready=false;progress=System.nanoTime();
            if(++frames<shot.count())return;
            ticks=0;
            if(++shotIndex==shots.size()){
                shotIndex=0;
                System.out.println("WEAPON_VISUAL_ITEM "+id);
                itemIndex++;
            }
        }catch(Exception ex){fail(mc,ex);}
    }

    private static void fail(Minecraft mc,Exception ex){
        finished=true;mc.options.keyUse.setDown(false);ex.printStackTrace();
        System.err.println("WEAPON_VISUAL_ERROR "+ex);
        mc.stop();
    }
    private WeaponVisualCapture(){}
}
