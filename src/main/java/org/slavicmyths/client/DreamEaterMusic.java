package org.slavicmyths.client;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slavicmyths.entity.boss.end.academy.*;
import org.slavicmyths.registry.ModSounds;
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class DreamEaterMusic {
    private static net.minecraft.client.multiplayer.ClientLevel world;
    private static final List<Theme> tracks=new ArrayList<>(2);
    private static DreamEater boss;private static int clock;
    private static final class Theme extends AbstractTickableSoundInstance{
        final UUID id;final int phase;float gain;boolean fading;
        Theme(DreamEater b){super(b.phase()==1?ModSounds.DREAM_MUSIC_1.get():b.phase()==2?ModSounds.DREAM_MUSIC_2.get():ModSounds.DREAM_MUSIC_3.get(),SoundSource.MUSIC,RandomSource.create());id=b.getUUID();phase=b.phase();volume=.001F;relative=true;attenuation=SoundInstance.Attenuation.NONE;looping=true;delay=0;}
        @Override public void tick(){gain=Math.clamp(gain+(fading?-.035F:.035F),0,1);boolean cue=boss!=null&&boss.skill().attack()&&boss.skillTick()<36;volume=.68F*gain*(cue?.60F:1F);if(world!=Minecraft.getInstance().level||fading&&gain<=0)stop();}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        Minecraft mc=Minecraft.getInstance();if(mc.level!=world||mc.player==null){for(var t:tracks)mc.getSoundManager().stop(t);tracks.clear();world=mc.level;boss=null;clock=0;}
        if(world==null||mc.player==null||mc.isPaused())return;
        if(++clock%8==1||boss==null||!boss.isAlive()||!boss.active())boss=mc.player.isSpectator()?null:world.getEntitiesOfClass(DreamEater.class,mc.player.getBoundingBox().inflate(64),b->b.isAlive()&&b.active()&&b.distanceToSqr(mc.player)<64*64).stream().min(Comparator.comparingDouble(b->b.distanceToSqr(mc.player))).orElse(null);
        tracks.removeIf(t->t.fading&&t.gain<=0);
        Theme live=tracks.stream().filter(t->!t.fading).findFirst().orElse(null);
        if(boss==null){if(live!=null)live.fading=true;return;}
        if(live==null||live.phase!=boss.phase()||!live.id.equals(boss.getUUID())){if(live!=null)live.fading=true;Theme t=new Theme(boss);tracks.add(t);mc.getMusicManager().stopPlaying();mc.getSoundManager().play(t);}
        else if(clock%40==0)mc.getMusicManager().stopPlaying();
    }
    private DreamEaterMusic(){}
}
