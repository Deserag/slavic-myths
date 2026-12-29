package org.slavicmyths.verify;

import java.nio.file.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Fresh normal seed, genuine Russian client localisation and first-playable timing. */
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class StartupClientAudit {
    private static boolean opened,finished,capture;private static volatile boolean buyanReady;private static int ticks;private static long start;
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();if(finished)return;
        if(mc.screen!=null&&mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")){mc.setScreen(new TitleScreen());return;}
        if(!opened&&mc.screen instanceof TitleScreen){
            opened=true;mc.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(.1D);mc.options.getSoundSourceOptionInstance(SoundSource.MUSIC).set(0D);
            mc.options.pauseOnLostFocus=false;mc.options.renderDistance().set(4);mc.options.simulationDistance().set(5);mc.options.enableVsync().set(false);mc.options.framerateLimit().set(60);mc.options.save();
            var rules=new GameRules();rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false,null);rules.getRule(GameRules.RULE_SPAWN_RADIUS).set(0,null);
            start=System.currentTimeMillis();System.out.println("STARTUP_CLIENT_CREATE_BEGIN seed=20261227 millis="+start);
            mc.createWorldOpenFlows().createFreshLevel("Startup-QA-"+start,
                new LevelSettings("Startup isolated QA",GameType.CREATIVE,false,Difficulty.NORMAL,true,rules,WorldDataConfiguration.DEFAULT),
                new WorldOptions(20261227L,true,false),r->r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(),mc.screen);
            return;
        }
        if(mc.level==null||mc.player==null||mc.getSingleplayerServer()==null)return;
        if(mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen)mc.setScreen(null);
        if(mc.screen!=null)return;
        if(ticks++==0){
            System.out.println("STARTUP_CLIENT_PLAYABLE elapsedMs="+(System.currentTimeMillis()-start)+" language="+mc.getLanguageManager().getSelected());
            if(!mc.getLanguageManager().getSelected().equals("ru_ru"))throw new AssertionError("Audit client must use Russian");
            int count=0;
            for(var type:BuiltInRegistries.ENTITY_TYPE){
                if(!BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals("slavicmyths"))continue;
                var name=type.getDescription().getString();if(name.equals(type.getDescriptionId()))throw new AssertionError("Untranslated entity "+name);count++;
            }
            for(String id:java.util.List.of("ship_captain","polkan")){
                var type=BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths",id));
                var boss=(net.minecraft.world.entity.LivingEntity)type.create(mc.level);
                var death=mc.player.damageSources().mobAttack(boss).getLocalizedDeathMessage(mc.player).getString();
                if(death.contains("entity.slavicmyths."))throw new AssertionError("Raw death name "+death);
                mc.gui.getChat().addMessage(net.minecraft.network.chat.Component.literal(death));System.out.println("STARTUP_CLIENT_RU_DEATH "+id+" "+death);
            }
            System.out.println("STARTUP_CLIENT_RU_NAMES_PASS entities="+count);
        }
        if(ticks==100)capture=true;
        if(ticks%20==0)mc.getSingleplayerServer().execute(()->{
            var state=org.slavicmyths.buyan.BuyanState.get(mc.getSingleplayerServer().overworld());
            if(!buyanReady&&(state.active||!state.completedSites().isEmpty())){buyanReady=true;System.out.println("STARTUP_CLIENT_BUYAN_READY elapsedMs="+(System.currentTimeMillis()-start)+" rawHeights="+org.slavicmyths.worldgen.StructureCoverageService.rawHeightStats());}
        });
        if(ticks>=160&&buyanReady){finished=true;System.out.println("STARTUP_CLIENT_PASS freshNormalWorld=true playable=true ruNames=true buyanPreflight=true");mc.stop();}
        if(ticks>=2400){finished=true;System.out.println("STARTUP_CLIENT_FAIL Buyan preflight did not finish within two minutes after login");mc.stop();}
    }
    @SubscribeEvent public static void render(RenderFrameEvent.Post event){
        var mc=Minecraft.getInstance();if(!capture||mc.screen!=null)return;capture=false;
        try{var dir=Path.of("qa/output/startup-client").toAbsolutePath();Files.createDirectories(dir);
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(dir.resolve("russian-death-chat.png"));}
        }catch(java.io.IOException e){throw new RuntimeException(e);}
    }
}
