package org.slavicmyths.verify;

import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.Screenshot;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Unattended captures in a fresh isolated world; never reads the user's saves. */
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class FullWeaponVisualProbe {
 private static final String[] IDS=java.util.stream.Stream.concat(org.slavicmyths.content.weapons.WeaponDefinitionCatalog.ids().stream(),java.util.stream.Stream.of("badlands_copper_crown")).distinct().sorted().filter(id->System.getProperty("weapon.visual.ids","").isBlank()||Arrays.asList(System.getProperty("weapon.visual.ids").split(",")).contains(id)).flatMap(id->id.equals("academy_arsenal_ring")?java.util.stream.IntStream.range(0,6).mapToObj(n->id+"--form"+n):id.equals("ice_queen_spear_staff")?java.util.stream.Stream.of(id+"--spear",id+"--staff"):java.util.stream.Stream.of(id)).toArray(String[]::new);
 private static boolean opened,ready,requested;private static int ticks=-40,scene=-1;private static final Set<String> frames=new HashSet<>();
 private static final int STRIDE=Integer.getInteger("weapon.visual.sceneTicks",60);
 private static final Path OUT=Path.of(System.getProperty("weapon.visual.output","../../build/visual-qa/weapons/session-"+System.currentTimeMillis()));
 @SubscribeEvent public static void tick(ClientTickEvent.Post e){var mc=Minecraft.getInstance();try{
  mc.options.getSoundSourceOptionInstance(net.minecraft.sounds.SoundSource.MASTER).set(.1D);
  if(mc.screen!=null&&mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")){mc.setScreen(new TitleScreen());return;}
  if(!opened&&mc.screen instanceof TitleScreen&&mc.getOverlay()==null){opened=true;mc.getWindow().setWindowed(1280,720);mc.resizeDisplay();mc.options.pauseOnLostFocus=false;mc.options.framerateLimit().set(60);mc.options.renderDistance().set(3);mc.options.simulationDistance().set(5);mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.createWorldOpenFlows().createFreshLevel("FullWeaponVisualQA-"+System.currentTimeMillis(),new LevelSettings("Steppe visual QA",GameType.CREATIVE,false,Difficulty.NORMAL,true,new GameRules(),WorldDataConfiguration.DEFAULT),new WorldOptions(27112026L,false,false),r->r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),mc.screen);return;}
  if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
  if(!requested){Files.createDirectories(OUT);Files.write(OUT.resolve("registry-ids.txt"),Arrays.asList(IDS));requested=true;mc.getSingleplayerServer().execute(()->{var p=mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();p.getInventory().clearContent();p.serverLevel().setDayTime(6000);p.serverLevel().getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,p.server);p.serverLevel().getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false,p.server);p.serverLevel().setWeatherParameters(0,1000000,false,false);p.serverLevel().getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);p.teleportTo(p.serverLevel(),0,-60,0,180,0);mc.execute(()->ready=true);});}
  if(!ready||mc.getOverlay()!=null)return;if(mc.getMainRenderTarget().width<640||mc.getMainRenderTarget().height<360){// Dev-only fixed offscreen viewport; does not activate or restore an OS window.
   for(String field:new String[]{"width","framebufferWidth"}){var f=mc.getWindow().getClass().getDeclaredField(field);f.setAccessible(true);f.setInt(mc.getWindow(),1280);}
   for(String field:new String[]{"height","framebufferHeight"}){var f=mc.getWindow().getClass().getDeclaredField(field);f.setAccessible(true);f.setInt(mc.getWindow(),720);}
   mc.getMainRenderTarget().resize(1280,720,Minecraft.ON_OSX);return;}ticks++;if(ticks<0)return;
  int next=ticks/STRIDE;if(next!=scene){scene=next;if(scene>=IDS.length*8){Files.createDirectories(OUT);Files.writeString(OUT.resolve("complete.txt"),"Captured "+frames.size()+" client frames in fresh isolated world; master volume 10%.\n");System.out.println("FULL_WEAPON_VISUAL_COMPLETE frames="+frames.size());mc.stop();return;}
   int index=scene/8,view=scene%8;String id=IDS[index];String registered=id.split("--")[0];mc.options.keyUse.setDown(false);if(mc.player.isUsingItem())mc.gameMode.releaseUsingItem(mc.player);mc.setScreen(null);mc.setCameraEntity(mc.player);mc.options.setCameraType(view<2||view==7?CameraType.FIRST_PERSON:view==2?CameraType.THIRD_PERSON_FRONT:CameraType.THIRD_PERSON_BACK);mc.options.hideGui=false;mc.player.setMainArm(view==1||view==6?net.minecraft.world.entity.HumanoidArm.LEFT:net.minecraft.world.entity.HumanoidArm.RIGHT);
   if(view==4||view==5){double side=view==4?4:-4;var camera=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,mc.player.getX(),mc.player.getY(),mc.player.getZ());camera.setYRot(view==4?90:-90);camera.yRotO=camera.getYRot();camera.setYHeadRot(camera.getYRot());camera.yHeadRotO=camera.getYRot();camera.yBodyRot=camera.getYRot();camera.yBodyRotO=camera.getYRot();camera.xo=camera.getX();camera.yo=camera.getY();camera.zo=camera.getZ();mc.setCameraEntity(camera);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);}

   mc.getSingleplayerServer().execute(()->{var p=mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();p.teleportTo(p.serverLevel(),0,-60,0,180,0);p.removeAllEffects();p.stopUsingItem();p.serverLevel().setDayTime(6000);p.getInventory().setItem(0,new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",registered))));if(id.endsWith("--staff")){var stack=p.getInventory().getItem(0);var tag=stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag();tag.putBoolean("WinterStaffMode",true);stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(tag));}
if(id.contains("--form"))org.slavicmyths.content.weapons.academy.AcademyRewardState.ledger(p).putInt("Ring",Integer.parseInt(id.substring(id.length()-1)));p.getInventory().setItem(8,new ItemStack(Items.ARROW,64));p.getInventory().selected=0;p.setMainArm(view==1||view==6?net.minecraft.world.entity.HumanoidArm.LEFT:net.minecraft.world.entity.HumanoidArm.RIGHT);p.inventoryMenu.broadcastChanges();});System.out.println("FULL_WEAPON_VISUAL_SCENE "+id+" view="+view);
  }
 if(scene%8==7&&ticks%STRIDE==2&&(mc.player.getMainHandItem().getItem() instanceof BowItem||mc.player.getMainHandItem().getItem() instanceof CrossbowItem||mc.player.getMainHandItem().getItem() instanceof ShieldItem)){mc.options.keyUse.setDown(true);mc.gameMode.useItem(mc.player,net.minecraft.world.InteractionHand.MAIN_HAND);}
 if(scene%8==7&&ticks%STRIDE==36&&mc.player.getMainHandItem().getItem() instanceof CrossbowItem){mc.options.keyUse.setDown(false);mc.gameMode.releaseUsingItem(mc.player);}
 if(scene%8==7&&CrossbowItem.isCharged(mc.player.getMainHandItem()))mc.options.keyUse.setDown(false);
 if(scene%8==7&&ticks%STRIDE==56&&mc.player.getMainHandItem().getItem() instanceof CrossbowItem){if(!CrossbowItem.isCharged(mc.player.getMainHandItem()))throw new IllegalStateException("Crossbow did not reach actual charged state");System.out.println("VERIFIED_NATIVE_CROSSBOW_CHARGED");}
 if(scene%8==7&&ticks%STRIDE==22&&!(mc.player.getMainHandItem().getItem() instanceof BowItem)&&!(mc.player.getMainHandItem().getItem() instanceof CrossbowItem))mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
 }catch(Throwable t){t.printStackTrace();System.out.println("FULL_WEAPON_VISUAL_FAILURE "+t);mc.stop();}}
 @SubscribeEvent public static void frame(RenderFrameEvent.Post e){var mc=Minecraft.getInstance();if(ready&&scene>=0&&scene<IDS.length*8&&scene%8==7&&(mc.player.getMainHandItem().getItem() instanceof BowItem||mc.player.getMainHandItem().getItem() instanceof CrossbowItem||mc.player.getMainHandItem().getItem() instanceof ShieldItem)&&java.util.Set.of(6,12,24,40,56).contains(ticks%STRIDE)){String draw=IDS[scene/8]+"-draw-"+(ticks%STRIDE);if(frames.add(draw))try{Files.createDirectories(OUT);try(var shot=Screenshot.takeScreenshot(mc.getMainRenderTarget())){shot.writeToFile(OUT.resolve(draw+".png"));}}catch(Exception ex){throw new RuntimeException(ex);}}if(!ready||scene<0||scene>=IDS.length*8||ticks%STRIDE!=26)return;String name=IDS[scene/8]+"-"+scene%8;if(frames.add(name))try { Files.createDirectories(OUT); try(var shot=Screenshot.takeScreenshot(mc.getMainRenderTarget())) { shot.writeToFile(OUT.resolve(name+".png")); } } catch(Exception ex) { throw new RuntimeException(ex); }}
}



