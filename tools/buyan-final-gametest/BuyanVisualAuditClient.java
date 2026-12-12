package org.slavicmyths.buyan;

import java.nio.file.Files;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.slavicmyths.combat.WeaponInputHandler.Action;
import org.slavicmyths.content.accessories.marine.MarineAccessories;
import org.slavicmyths.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;

/** Native framebuffer capture only. No desktop, mouse, keyboard or existing save access. */
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class BuyanVisualAuditClient {
    private static boolean opened,configured,watchdogStarted,finishing;
    private static int ticks,reopenStage,reopenTicks;
    private static String worldName;
    private static volatile boolean snapshotReady;
    private static float savedHealth,savedMaximum,reopenedHealth;
    private static long reopenedAuraEnd;
    private static final java.util.Map<String,Long> deadlines=new java.util.LinkedHashMap<>();
    private static final java.util.Set<Action> routedActions=java.util.EnumSet.noneOf(Action.class);
    private static volatile String capture;
    private static long started=System.nanoTime();
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("buyan.visualAudit"))return;
        var mc=Minecraft.getInstance();
        if(!watchdogStarted){watchdogStarted=true;java.util.concurrent.CompletableFuture.delayedExecutor(8,java.util.concurrent.TimeUnit.MINUTES).execute(()->mc.execute(()->finish(mc,"Client watchdog: stage="+reopenStage+" screen="+(mc.screen==null?"none":mc.screen.getClass().getName()))));}
        if(System.nanoTime()-started>8L*60*1_000_000_000L){finish(mc,"Client timeout: stage="+reopenStage+" screen="+(mc.screen==null?"none":mc.screen.getClass().getName()));return;}
        if(!opened&&mc.screen instanceof TitleScreen){
            opened=true;mc.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(.1D);
            mc.options.guiScale().set(3);
            if(Boolean.getBoolean("buyan.visualReload")){
                try{
                    var saved=com.google.gson.JsonParser.parseString(Files.readString(mc.gameDirectory.toPath().resolve("visual-checkpoint.json"))).getAsJsonObject();
                    worldName=saved.get("worldName").getAsString();savedHealth=saved.get("savedHealth").getAsFloat();savedMaximum=saved.get("maximumHealth").getAsFloat();
                    saved.getAsJsonObject("deadlines").entrySet().forEach(e->deadlines.put(e.getKey(),e.getValue().getAsLong()));
                    if(saved.get("clientRoutedActions").getAsInt()!=4||deadlines.size()!=4)throw new AssertionError("Incomplete native client action checkpoint");
                    for(Action action:Action.values())routedActions.add(action);
                    configured=true;reopenStage=3;reopenTicks=0;
                    mc.createWorldOpenFlows().openWorld(worldName,()->finish(mc,"Native world reopen cancelled"));
                }catch(Throwable failure){finish(mc,failure.toString());}
                return;
            }
            var rules=new GameRules();rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false,null);
            var settings=new LevelSettings("Buyan visual QA",GameType.SURVIVAL,false,Difficulty.NORMAL,false,rules,WorldDataConfiguration.DEFAULT);
            worldName="buyan-visual-"+UUID.randomUUID();
            mc.createWorldOpenFlows().createFreshLevel(worldName,settings,new WorldOptions(0,false,false),
                registry->registry.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),mc.screen);
            return;
        }
        if(reopenStage>0){reopen(mc);return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        if(!configured){
            configured=true;var id=mc.player.getUUID();
            mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);p.setHealth(4);p.getFoodData().setFoodLevel(17);
                p.getInventory().setItem(0,new ItemStack(ModItems.SEVEN_SEAS_STAFF.get()));
                p.getInventory().setItem(1,new ItemStack(MarineAccessories.SEA_LORD_CROWN.get()));
                p.setYRot(0);p.setXRot(0);p.teleportTo(p.getX(),p.getY()+1,p.getZ());
                var head=CuriosApi.getCuriosInventory(p).orElseThrow().getCurios().get("head");head.getStacks().setStackInSlot(0,new ItemStack(MarineAccessories.SEA_LORD_CROWN.get()));
                var zombie=EntityType.HUSK.create(p.serverLevel());zombie.setNoAi(true);zombie.setNoGravity(true);zombie.moveTo(p.position().add(0,0,8));p.serverLevel().addFreshEntity(zombie);
                p.serverLevel().setDayTime(6000);
            });
        }
        ticks++;
        if(ticks==80){mc.player.setYRot(0);mc.player.setXRot(0);mc.gui.getChat().clearMessages(true);mc.setScreen(inventory(mc,ticks==80));}
        if(ticks==110)capture="buyan-01-inventory.png";
        if(ticks==140){mc.setScreen(null);mc.player.setYRot(0);mc.player.setXRot(0);}
        if(ticks==170)capture="buyan-02-staff-hud.png";
        if(ticks==185)mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT);
        if(ticks==190)action(mc,Action.LEFT_CLICK);
        if(ticks==210)mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
        if(ticks==195)capture="buyan-03-living-water.png";
        if(ticks==220)action(mc,Action.RIGHT_CLICK);
        if(ticks==225)capture="buyan-04-water-prison.png";
        if(ticks==250)action(mc,Action.SHIFT_LEFT_CLICK);
        if(ticks==255)capture="buyan-05-binding-tide.png";
        if(ticks==275)mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
        if(ticks==280)action(mc,Action.SHIFT_RIGHT_CLICK);
        if(ticks==300)mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
        if(ticks==285)capture="buyan-06-blessing.png";
        if(ticks==320){mc.gui.getChat().clearMessages(true);mc.setScreen(inventory(mc,ticks==80));}
        if(ticks==340)capture="buyan-07-inventory-equipped-crown.png";
        if(ticks==380)mc.setScreen(null);
        if(ticks==420){
            reopenStage=1;var id=mc.player.getUUID();
            mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);savedHealth=p.getHealth();savedMaximum=p.getMaxHealth();
                for(String ledger:java.util.List.of(org.slavicmyths.combat.IndependentWeaponCooldowns.HEALING_STAFF,"seven_seas_control"))for(boolean alternate:new boolean[]{false,true}){
                    String key=org.slavicmyths.combat.IndependentWeaponCooldowns.key(ledger,alternate);long deadline=org.slavicmyths.rpg.PathData.data(p).getLong(key);if(deadline<=0)throw new AssertionError("Client input did not reach server skill "+key);deadlines.put(key,deadline);
                }
                snapshotReady=true;
            });
        }
    }
    private static void reopen(Minecraft mc){
        if(reopenStage==1&&snapshotReady){
            if(Boolean.getBoolean("buyan.visualSeparateJvm")){
                reopenStage=11;
                try{
                    var saved=new com.google.gson.JsonObject();saved.addProperty("worldName",worldName);saved.addProperty("savedHealth",savedHealth);saved.addProperty("maximumHealth",savedMaximum);
                    var values=new com.google.gson.JsonObject();deadlines.forEach(values::addProperty);saved.add("deadlines",values);saved.addProperty("clientRoutedActions",routedActions.size());
                    if(routedActions.size()!=4||deadlines.size()!=4)throw new AssertionError("Incomplete native client action checkpoint");
                    Files.writeString(mc.gameDirectory.toPath().resolve("visual-checkpoint.json"),saved.toString());
                    System.out.println("BUYAN_CLIENT_REOPEN closing first native client JVM");mc.stop();
                }catch(Throwable failure){finish(mc,failure.toString());}
                return;
            }
            reopenStage=11;java.util.concurrent.CompletableFuture.runAsync(()->mc.execute(()->{System.out.println("BUYAN_CLIENT_REOPEN disconnect");mc.disconnect(new TitleScreen());reopenStage=2;}));return;
        }
        if(reopenStage==2&&mc.screen instanceof TitleScreen){reopenStage=12;java.util.concurrent.CompletableFuture.runAsync(()->mc.execute(()->{System.out.println("BUYAN_CLIENT_REOPEN open "+worldName);reopenStage=3;reopenTicks=0;mc.createWorldOpenFlows().openWorld(worldName,()->finish(mc,"Native world reopen cancelled"));}));return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        if(reopenStage==3&&++reopenTicks==40){
            reopenStage=30;var id=mc.player.getUUID();
            mc.getSingleplayerServer().execute(()->{
                try{
                    var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);
                    if(Math.abs(p.getMaxHealth()-savedMaximum)>.001||p.getHealth()+.001<savedHealth)throw new AssertionError("Reconnect lost crown maximum or saved health");
                    for(var e:deadlines.entrySet())if(org.slavicmyths.rpg.PathData.data(p).getLong(e.getKey())!=e.getValue())throw new AssertionError("Reconnect changed cooldown "+e.getKey());
                    reopenedHealth=p.getHealth();reopenedAuraEnd=org.slavicmyths.rpg.PathData.data(p).getLong("SevenSeasAuraEnd");mc.execute(()->{mc.setScreen(null);action(mc,Action.SHIFT_RIGHT_CLICK);reopenStage=4;reopenTicks=0;});
                }catch(Throwable failure){mc.execute(()->finish(mc,failure.toString()));}
            });
        }else if(reopenStage==4&&++reopenTicks==10){
            reopenStage=40;var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);
                String key=org.slavicmyths.combat.IndependentWeaponCooldowns.key(org.slavicmyths.combat.IndependentWeaponCooldowns.HEALING_STAFF,true);
                var data=org.slavicmyths.rpg.PathData.data(p);String error=data.getLong("SevenSeasAuraEnd")<=reopenedAuraEnd&&data.getLong(key)==deadlines.get(key)?null:"Actual client packet bypassed aura cooldown after reconnect";
                mc.execute(()->finish(mc,error));
            });
        }
    }
    private static void finish(Minecraft mc,String failure){
        if(finishing)return;finishing=true;System.out.println("BUYAN_CLIENT_REOPEN result "+failure);
        try{
            var result=new com.google.gson.JsonObject();result.addProperty("passed",failure==null);result.addProperty("failure",failure);result.addProperty("savedHealth",savedHealth);result.addProperty("reopenedHealth",reopenedHealth);result.addProperty("maximumHealth",savedMaximum);result.addProperty("preservedCooldowns",deadlines.size());result.addProperty("clientRoutedActions",routedActions.size());
            Files.writeString(mc.gameDirectory.toPath().resolve("visual-lifecycle-result.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(result));
            Files.writeString(mc.gameDirectory.toPath().resolve("visual-audit-completed.txt"),"Native frames and real integrated client disconnect/world reopen completed.\n");
        }catch(Exception e){throw new RuntimeException(e);}
        mc.stop();
    }
    private static InventoryScreen inventory(Minecraft mc,boolean crown){
        return new InventoryScreen(mc.player){
            @Override public void render(net.minecraft.client.gui.GuiGraphics graphics,int mouseX,int mouseY,float partial){
                super.render(graphics,leftPos+8+(crown?18:0)+8,topPos+142+8,partial);
            }
        };
    }
    private static void action(Minecraft mc,Action action){
        mc.options.keyShift.setDown(action.shifted());
        mc.player.input.shiftKeyDown=action.shifted();
        mc.player.setShiftKeyDown(action.shifted());
        if(mc.player.isShiftKeyDown()!=action.shifted())throw new AssertionError("Fixture client shift state mismatch");
        mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player,action.shifted()?ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY:ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY));
        boolean left=action==Action.LEFT_CLICK||action==Action.SHIFT_LEFT_CLICK;
        var event=new net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered(left?0:1,left?mc.options.keyAttack:mc.options.keyUse,InteractionHand.MAIN_HAND);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
        if(!event.isCanceled()||event.shouldSwingHand())throw new AssertionError("Native client input router failed to suppress ordinary interaction: "+action);
        routedActions.add(action);
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(capture==null)return;var mc=Minecraft.getInstance();String name=capture;capture=null;
        Screenshot.grab(mc.gameDirectory,name,mc.getMainRenderTarget(),message->{});
    }
}
