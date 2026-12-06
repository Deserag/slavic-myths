package org.slavicmyths.verify;

import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BedBlock;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slavicmyths.ships.*;

/** Connected player's actual death screen and vanilla respawn, on physical moored beds. */
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class ShipRespawnClientProbe {
    private static volatile int stage;
    private static int scene,ticks;
    private static boolean queued,done;
    private static BlockPos bed;
    private static long started;
    private static Path output(){return Path.of(System.getProperty("shipqa.output"));}
    private static void record(String name,String value){try{Files.writeString(output().resolve(name),value,StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception e){throw new IllegalStateException(e);}}
    @SubscribeEvent public static void tick(ClientTickEvent.Post ignored){
        if(!Boolean.getBoolean("shipqa.respawn")||done)return;
        var mc=Minecraft.getInstance();if(mc.player==null||mc.getSingleplayerServer()==null)return;
        try{
            if(!Boolean.getBoolean("shipqa.isolated"))throw new AssertionError("Isolated profile required");
            if(started==0)started=System.nanoTime();if(System.nanoTime()-started>540_000_000_000L)throw new AssertionError("Respawn timeout stage="+stage);
            var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();
            if(stage==0&&!queued){queued=true;server.execute(()->{try{
                var p=server.getPlayerList().getPlayer(uuid);var level=p.serverLevel();var kind=ShipSectionPlan.ShipClass.values()[scene];var config=ShipBuildConfiguration.initial(kind);var anchor=new BlockPos(8192+scene*180,100,8192);ListTag cargo=null;
                for(int y=1;y<24&&cargo==null;y++)for(int x=-config.width()/2;x<=config.width()/2&&cargo==null;x++)for(int z=-config.length()/2;z<=config.length()/2&&cargo==null;z++)cargo=ShipModularBlockHull.withAddedMovingCargo(level,config,new ListTag(),new BlockPos(x,y,z),Blocks.RED_BED.defaultBlockState());
                if(cargo==null)throw new AssertionError("No valid bed cell "+kind);
                int radius=(int)Math.ceil(config.physicalRadius())+8;
                for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++){level.setBlock(anchor.offset(x,-1,z),Blocks.WATER.defaultBlockState(),2);level.setBlock(anchor.offset(x,0,z),Blocks.WATER.defaultBlockState(),2);}
                if(!ShipModularBlockHull.place(level,anchor,0,config,cargo))throw new AssertionError("Physical hull placement rejected "+kind);
                for(int i=0;i<cargo.size();i++){var row=cargo.getCompound(i);var pos=anchor.offset(row.getInt("X"),row.getInt("Y"),row.getInt("Z"));if(level.getBlockState(pos).getBlock() instanceof BedBlock){bed=pos;break;}}
                if(bed==null)throw new AssertionError("No physical bed");level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DO_IMMEDIATE_RESPAWN).set(false,server);p.setGameMode(GameType.SURVIVAL);level.setDayTime(18000);level.updateSkyBrightness();p.connection.teleport(bed.getX()+.5D,bed.getY()+.1D,bed.getZ()+.5D,0,0);
                var slept=p.startSleepInBed(bed);if(!slept.right().isPresent()||!p.isSleeping())throw new AssertionError("Cannot set bed spawn: "+slept);stage=1;
            }catch(Throwable e){record("respawn-result.txt","FAIL "+e);done=true;mc.execute(mc::stop);}});return;}
            if(stage==1&&++ticks>60){stage=2;server.execute(()->{var p=server.getPlayerList().getPlayer(uuid);p.stopSleepInBed(true,true);p.kill();});return;}
            if(stage==2&&mc.screen instanceof DeathScreen){record("respawn-events.txt","class="+ShipSectionPlan.ShipClass.values()[scene]+" actualDeathScreen=true\n");mc.player.respawn();stage=3;ticks=0;return;}
            if(stage==3&&mc.player.isAlive()&&!(mc.screen instanceof DeathScreen)&&++ticks>40){
                if(mc.player.distanceToSqr(bed.getX()+.5D,bed.getY(),bed.getZ()+.5D)>64D)throw new AssertionError("Respawn missed bed "+scene+" "+mc.player.position());
                record("respawn-events.txt","class="+ShipSectionPlan.ShipClass.values()[scene]+" actualRespawn=true pos="+mc.player.position()+"\n");
                if(++scene<4){stage=0;queued=false;ticks=0;bed=null;}else{stage=4;ticks=0;}return;
            }
            if(stage==4&&++ticks>200){done=true;server.execute(()->{server.saveEverything(true,false,true);record("respawn-result.txt","PASS four actual deaths and connected-client bed respawns I-IV\n");mc.execute(mc::stop);});}
        }catch(Throwable e){done=true;record("respawn-result.txt","FAIL "+e);mc.stop();}
    }
}
