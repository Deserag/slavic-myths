package org.slavicmyths.verify;

import java.nio.file.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.core.BlockPos;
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
    private static volatile boolean arenaReady;
    private static boolean deathRequested,respawned,barsRecovered;
    private static final long SEED=Long.getLong("slavicmyths.auditSeed",20261227L);
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        var mc=Minecraft.getInstance();if(finished)return;
        if(mc.screen!=null&&mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")){mc.setScreen(new TitleScreen());return;}
        if(!opened&&mc.screen instanceof TitleScreen){
            opened=true;mc.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(.1D);mc.options.getSoundSourceOptionInstance(SoundSource.MUSIC).set(0D);
            mc.options.pauseOnLostFocus=false;mc.options.renderDistance().set(10);mc.options.simulationDistance().set(5);mc.options.enableVsync().set(false);mc.options.framerateLimit().set(60);mc.options.save();
            var rules=new GameRules();rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false,null);rules.getRule(GameRules.RULE_SPAWN_RADIUS).set(0,null);
            start=System.currentTimeMillis();System.out.println("STARTUP_CLIENT_CREATE_BEGIN seed="+SEED+" millis="+start);
            mc.createWorldOpenFlows().createFreshLevel("Startup-QA-"+start,
                new LevelSettings("Startup isolated QA",GameType.CREATIVE,false,Difficulty.NORMAL,true,rules,WorldDataConfiguration.DEFAULT),
                new WorldOptions(SEED,true,false),r->r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(),mc.screen);
            return;
        }
        if(mc.level==null||mc.player==null||mc.getSingleplayerServer()==null)return;
        if(deathRequested&&!respawned&&mc.screen instanceof DeathScreen){
            mc.player.respawn();mc.setScreen(null);respawned=true;return;
        }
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
        if(ticks==120)mc.getSingleplayerServer().execute(()->prepareArena(mc));
        if(arenaReady&&!deathRequested&&hasBothBars(mc)){
            deathRequested=true;
            mc.getSingleplayerServer().execute(()->mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst().kill());
        }
        if(respawned&&mc.player.isAlive()&&hasBothBars(mc)&&!barsRecovered){
            barsRecovered=true;capture=true;System.out.println("CLIENT_BOSS_BARS_PASS captain=true polkan=true survivalRespawn=true numericHealth=true");
        }
        if(ticks%20==0)mc.getSingleplayerServer().execute(()->{
            var state=org.slavicmyths.buyan.BuyanState.get(mc.getSingleplayerServer().overworld());
            if(!buyanReady&&(state.active||!state.completedSites().isEmpty())){buyanReady=true;System.out.println("STARTUP_CLIENT_BUYAN_READY elapsedMs="+(System.currentTimeMillis()-start)+" rawHeights="+org.slavicmyths.worldgen.StructureCoverageService.rawHeightStats());}
        });
        if(ticks>=160&&buyanReady&&barsRecovered&&!capture){finished=true;System.out.println("STARTUP_CLIENT_PASS seed="+SEED+" buyanPreflight=true survivalBossBars=true");mc.stop();}
        if(ticks>=3000){finished=true;System.out.println("STARTUP_CLIENT_FAIL seed="+SEED+" buyan="+buyanReady+" arena="+arenaReady+" death="+deathRequested+" respawn="+respawned+" barsRecovered="+barsRecovered);mc.stop();}
    }
    private static void prepareArena(Minecraft mc){
        var p=mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();var w=p.serverLevel();
        var at=p.blockPosition().atY(230);
        for(int x=-24;x<=24;x++)for(int z=-24;z<=24;z++)w.setBlock(at.offset(x,-1,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),2);
        p.teleportTo(w,at.getX()+.5,at.getY(),at.getZ()+.5,0,0);
        p.setRespawnPosition(w.dimension(),at,0,true,false);
        p.setGameMode(GameType.SURVIVAL);
        for(String id:java.util.List.of("ship_captain","polkan")){
            var type=BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths",id));
            var boss=(net.minecraft.world.entity.Mob)type.create(w);boss.setNoAi(true);boss.setNoGravity(true);
            boss.moveTo(at.getX()+.5+(id.equals("polkan")?5:-5),at.getY(),at.getZ()+8.5,180,0);
            if(boss instanceof org.slavicmyths.entity.boss.savanna.Polkan polkan&&!polkan.spawnHerd(w,p))throw new AssertionError("Polkan fixture could not spawn the herd");
            boss.setHealth(boss.getMaxHealth()/2);w.addFreshEntity(boss);
        }
        arenaReady=true;
    }
    private static boolean hasBothBars(Minecraft mc){
        try{
            var overlay=mc.gui.getBossOverlay();var field=overlay.getClass().getDeclaredField("events");field.setAccessible(true);
            var events=(java.util.Map<?,?>)field.get(overlay);
            var names=events.values().stream().map(event->((net.minecraft.world.BossEvent)event).getName().getString()).toList();
            return names.stream().anyMatch(n->n.contains("Капитан корабля")&&n.endsWith(" HP"))
                &&names.stream().anyMatch(n->n.contains("Полкан")&&n.endsWith(" HP"));
        }catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
    @SubscribeEvent public static void render(RenderFrameEvent.Post event){
        var mc=Minecraft.getInstance();if(!capture||mc.screen!=null)return;capture=false;
        try{var dir=Path.of("qa/output/startup-client").toAbsolutePath();Files.createDirectories(dir);
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(dir.resolve(barsRecovered?"boss-bars-after-respawn-"+SEED+".png":"russian-death-chat.png"));}
        }catch(java.io.IOException e){throw new RuntimeException(e);}
    }
}
