package org.slavicmyths.verify;

import java.nio.file.*;
import java.util.UUID;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slavicmyths.karachun.*;
import org.slavicmyths.morozko.*;

@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class WinterHudProbe {
 private static int phase,ticks,age;
 private static final Path OUT=Path.of("frames");
 private static net.minecraft.client.player.LocalPlayer original;
 private static final UUID SOURCE=UUID.randomUUID();

 // Minecraft NativeImage uses ABGR. Count the three opaque bars in the left HUD only.
 static int[] capture(Minecraft mc,String name)throws Exception{
  int[] n=new int[3];
  try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
   image.writeToFile(OUT.resolve(name+".png"));
   for(int y=image.getHeight()/2;y<image.getHeight();y++)for(int x=0;x<image.getWidth()/3;x++){
    switch(image.getPixelRGBA(x,y)&0xffffff){
     case 0xffedc0 -> n[0]++;
     case 0xb5918c -> n[1]++;
     case 0xdc6698 -> n[2]++;
    }
   }
  }
  System.out.println("WINTER_FRAME "+name+" cold/waning/fear="+java.util.Arrays.toString(n));
  return n;
 }
 @SubscribeEvent public static void tick(ClientTickEvent.Post event)throws Exception{
  if(phase==5)return;
  var mc=Minecraft.getInstance();
  if(++age>5000)throw new AssertionError("Winter HUD timeout phase="+phase);
  if(phase==0){
   if(mc.screen!=null&&mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen"))mc.setScreen(new TitleScreen());
   if(!(mc.screen instanceof TitleScreen))return;
   phase=1;Files.createDirectories(OUT);
   mc.options.pauseOnLostFocus=false;mc.options.renderDistance().set(3);mc.options.simulationDistance().set(5);
   mc.options.guiScale().set(2);mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;
   mc.createWorldOpenFlows().createFreshLevel("WinterQA-"+System.currentTimeMillis(),
    new LevelSettings("Winter QA",GameType.SURVIVAL,false,Difficulty.PEACEFUL,true,new GameRules(),WorldDataConfiguration.DEFAULT),
    new WorldOptions(2582026L,false,false),r->r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),mc.screen);
   return;
  }
  var server=mc.getSingleplayerServer();
  if(server==null||mc.level==null||mc.player==null)return;
  if(phase==3){
   if(mc.screen instanceof DeathScreen){mc.player.respawn();mc.setScreen(null);phase=4;ticks=0;}
   return;
  }
  if(mc.screen!=null||mc.getOverlay()!=null||!mc.player.isAlive())return;
  var id=mc.player.getUUID();
  if(phase==1&&++ticks>=40){
   original=mc.player;phase=2;ticks=0;
   server.execute(()->{
    var p=server.getPlayerList().getPlayer(id);
    FrostCold.add(p,75);NightStatus.add(p,SOURCE,75,75,true);
    FrostNetwork.send(p);NightNetwork.send(p);
   });
  }else if(phase==2&&++ticks>=12&&ticks%6==0){
   var bars=capture(mc,"active");
   if(java.util.Arrays.stream(bars).anyMatch(n->n<40)){
    if(ticks>90)throw new AssertionError("Missing active HUD");
    return;
   }
   phase=3;
   server.execute(()->server.getPlayerList().getPlayer(id).kill());
  }else if(phase==4&&mc.player!=original){
   ticks++;
   if(ticks==6||ticks==45){
    var bars=capture(mc,"respawn-"+ticks);
    if(java.util.Arrays.stream(bars).anyMatch(n->n>=10))throw new AssertionError("Stale HUD");
    if(ticks==45){phase=5;Files.writeString(OUT.resolve("passed.txt"),"Winter HUD cleared");mc.stop();}
   }
  }
 }
}
