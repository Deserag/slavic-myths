package org.slavicmyths.client;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slavicmyths.entity.boss.end.academy.*;

/** Original alchemy theme, destabilization and chimera pulse; no external tracks. */
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class ArchalchemistMusic {
    private static SoundEvent instrument(String id){return SoundEvent.createVariableRangeEvent(ResourceLocation.withDefaultNamespace("block.note_block."+id));}
    private static final SoundEvent HARP=instrument("harp"),BELL=instrument("bell"),BASS=instrument("bass"),CHIME=instrument("chime"),DRUM=instrument("basedrum"),DIDGERIDOO=instrument("didgeridoo");
    private static net.minecraft.client.multiplayer.ClientLevel world;
    private static final List<Track> tracks=new ArrayList<>(2);
    private static Archalchemist boss;private static int clock;private static float duck=1;
    private static final class Track{
        final UUID id;final int phase;int age,index;float gain;boolean fading;
        Track(Archalchemist b){id=b.getUUID();phase=b.form();}
        void tick(Minecraft mc){
            gain=Math.clamp(gain+(fading?-.055F:.055F),0,1);
            if(fading&&gain<=0)return;
            int step=ArchalchemistScore.step(phase);
            if(age++%step!=0||fading)return;
            int i=index++%ArchalchemistScore.LENGTH,n=ArchalchemistScore.melody(phase,i),root=ArchalchemistScore.root(i);
            tone(mc,phase==1?BELL:phase==2?CHIME:DIDGERIDOO,n,60,.46F,this);
            if(i%4==0){tone(mc,BASS,root,45,.55F,this);tone(mc,phase>=3?BASS:HARP,root+12,60,.32F,this);}
            if(i%4==2)tone(mc,BASS,root+7,45,.34F,this);
            if(i%2==0)tone(mc,DRUM,48,48,phase>=3?.47F:.30F,this);
            if(phase==3&&i%2==1)tone(mc,DRUM,48,48,.46F,this);
            if(phase>=3){tone(mc,CHIME,n+7,64,.28F,this);if(i%4==3)tone(mc,DIDGERIDOO,root-5,45,.35F,this);}
            if(phase==1&&i%4==1)tone(mc,BELL,n+12,72,.25F,this);
        }
    }
    private static void tone(Minecraft mc,SoundEvent sound,int note,int root,float level,Track t){if(t.gain>.01F)mc.getSoundManager().play(new Tone(sound,ArchalchemistScore.pitch(note,root),level,t));}
    private static final class Tone extends AbstractTickableSoundInstance {
        final Track track;final float base;int elapsed;
        Tone(SoundEvent event,float p,float gain,Track t){super(event,SoundSource.MUSIC,RandomSource.create());track=t;base=gain;pitch=p;volume=base*t.gain*duck;relative=true;attenuation=SoundInstance.Attenuation.NONE;looping=false;delay=0;}
        @Override public void tick(){volume=base*track.gain*duck;if(world!=Minecraft.getInstance().level||track.fading&&track.gain<=0||++elapsed>80)stop();}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        Minecraft mc=Minecraft.getInstance();
        if(mc.level!=world||mc.player==null){for(var t:tracks){t.gain=0;t.fading=true;}tracks.clear();world=mc.level;boss=null;clock=0;duck=1;}
        if(mc.player==null||world==null||mc.isPaused())return;
        if(++clock%8==1||boss==null||!boss.isAlive()||!boss.active()){
            boss=mc.player.isSpectator()?null:world.getEntitiesOfClass(Archalchemist.class,mc.player.getBoundingBox().inflate(90),b->b.isAlive()&&b.active()&&b.distanceToSqr(mc.player)<90*90).stream().min(Comparator.comparingDouble(b->b.distanceToSqr(mc.player))).orElse(null);
        }
        var live=tracks.stream().filter(t->!t.fading).findFirst().orElse(null);
        if(boss==null){if(live!=null)live.fading=true;}
        else if(live==null||!live.id.equals(boss.getUUID())||live.phase!=boss.form()){
            if(live!=null)live.fading=true;tracks.add(new Track(boss));mc.getMusicManager().stopPlaying();
        }else if(clock%40==0)mc.getMusicManager().stopPlaying();
        boolean windup=boss!=null&&boss.skill()!=ArchalchemistSkill.IDLE&&boss.skill()!=ArchalchemistSkill.DEATH&&boss.skillTick()<=boss.skill().duration*.35F;
        duck+=Math.clamp((windup?.65F:1F)-duck,-.16F,.08F);
        for(var it=tracks.iterator();it.hasNext();){var t=it.next();t.tick(mc);if(t.fading&&t.gain<=0)it.remove();}
    }
    private ArchalchemistMusic(){}
}
