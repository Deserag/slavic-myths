package org.slavicmyths.verify;
import java.nio.file.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class WeaponArchitectureVisual {
 static boolean opened,done,audited;static volatile String failure;static int ticks,index;
 static final String[] ITEMS={"ice_captain_axes","snow_wanderer_hammers","absolute_silence_sword","silence_blades","northern_beast_claws","ice_sword","ice_axe","ice_mace","ice_halberd","ice_scythe","winter_hunt_bow","ice_crossbow","ice_queen_spear_staff","trophy_kalin_sabre","abyss_staff","storm_anchor","storm_harpoon","navya_ostroga","ashen_greatsword","shadow_throwing_knife","volcanic_heart_flail","infernal_bow","empowered_infernal_bow","polkan_spear","mirage_bow"};
 @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(done)return;var mc=Minecraft.getInstance();try{
 if(failure!=null)throw new IllegalStateException(failure);
 mc.options.getSoundSourceOptionInstance(net.minecraft.sounds.SoundSource.MASTER).set(0.1D);
 if(mc.screen!=null&&mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")){mc.setScreen(new TitleScreen());return;}
 if(!opened&&mc.screen instanceof TitleScreen&&mc.getOverlay()==null){opened=true;mc.options.pauseOnLostFocus=false;mc.options.renderDistance().set(3);mc.options.simulationDistance().set(5);mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.options.framerateLimit().set(60);
 mc.createWorldOpenFlows().createFreshLevel("WeaponHud-Isolated-"+System.currentTimeMillis(),new LevelSettings("Weapon HUD test",GameType.CREATIVE,false,net.minecraft.world.Difficulty.PEACEFUL,true,new GameRules(),WorldDataConfiguration.DEFAULT),new WorldOptions(22112026L,false,false),r->r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),mc.screen);return;}
 if(mc.player==null||mc.getSingleplayerServer()==null||mc.screen!=null)return;
 if(!audited){audited=true;var rows=new java.util.ArrayList<java.util.Map<String,Object>>();
 for(String id:org.slavicmyths.registry.CreativeCatalog.entries().entrySet().stream().filter(entry->entry.getValue().tab().equals("weapons")).map(java.util.Map.Entry::getKey).toList()){
 var key=ResourceLocation.fromNamespaceAndPath("slavicmyths",id);
 if(!BuiltInRegistries.ITEM.containsKey(key))throw new IllegalStateException("Missing weapon "+id);
 var item=BuiltInRegistries.ITEM.get(key);var stack=new ItemStack(item);var row=new java.util.LinkedHashMap<String,Object>();
 row.put("id",id);row.put("class",item.getClass().getName());row.put("name",stack.getHoverName().getString());
 row.put("tooltip",stack.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level),mc.player,net.minecraft.world.item.TooltipFlag.NORMAL).stream().map(net.minecraft.network.chat.Component::getString).toList());
 row.put("useOwner",item.getClass().getMethod("use",net.minecraft.world.level.Level.class,net.minecraft.world.entity.player.Player.class,net.minecraft.world.InteractionHand.class).getDeclaringClass().getName());rows.add(row);
 }Path out=mc.gameDirectory.toPath().resolve("evidence");Files.createDirectories(out);Files.writeString(out.resolve("all-weapons-runtime-audit.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(rows));System.out.println("WEAPON_ARCHITECTURE_REGISTERED_TOOLTIPS_PASS");}
 ticks++;
 if(ticks%40==1){int step=index;mc.options.guiScale().set(1+step/ITEMS.length);mc.resizeDisplay();String id=ITEMS[step%ITEMS.length];mc.getSingleplayerServer().execute(()->{var p=mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id))));});}
 if(ticks%40==20&&ITEMS[index%ITEMS.length].equals("abyss_staff"))mc.getSingleplayerServer().execute(()->org.slavicmyths.marine.MarineWeaponAbilities.bubble(mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst()));
 if(ticks%40==35){Path out=mc.gameDirectory.toPath().resolve("evidence");Files.createDirectories(out);String name="scale-"+(1+index/ITEMS.length)+"-"+ITEMS[index%ITEMS.length];try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(out.resolve(name+".png"));}System.out.println("WEAPON_HUD_FRAME "+name);if(++index==ITEMS.length*3){Files.writeString(out.resolve("result.txt"),"Captured 25 weapons at GUI scales 1, 2, 3; visual inspection required.");done=true;mc.stop();}}
 }catch(Throwable failure){failure.printStackTrace();try{var out=mc.gameDirectory.toPath().resolve("evidence");Files.createDirectories(out);Files.writeString(out.resolve("failure.txt"),failure.toString());}catch(Exception ignored){}done=true;mc.stop();}}

}
