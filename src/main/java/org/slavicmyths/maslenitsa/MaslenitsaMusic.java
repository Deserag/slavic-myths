package org.slavicmyths.maslenitsa;

import org.slavicmyths.entity.boss.seasonal.maslenitsa.MaslenitsaBoss;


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

/** One encounter soundtrack per listener; separate from spatial server attack cues.
 * Original score, three real OGG instrument samples, two overlapping playheads.
 */
@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT)
public final class MaslenitsaMusic {
 private static MaslenitsaBoss boss;
 private static net.minecraft.client.multiplayer.ClientLevel world;
 private static final List<Track> tracks=new ArrayList<>(3);
 private static int clock;
 private static UUID announced;
 private static float duck=1;
 private static final class Track{
  final int phase;double age,next;int index;float gain;boolean fading;
  Track(int p){phase=p;}
  void tick(Minecraft mc){
   gain=Math.clamp(gain+(fading?-.075F:.075F),0,1);if(gain<=0&&fading)return;
   double step=MaslenitsaScore.step(phase);
   if(age>=next){
    int i=index++%MaslenitsaScore.THEME.length;
    tone(mc,MaslenitsaSounds.PLUCK.get(),MaslenitsaScore.melody(phase,i),64,.82F,this);
    if(i%4==0){int bass=MaslenitsaScore.bass(phase,i);if(bass<36)bass+=12;tone(mc,MaslenitsaSounds.BASS.get(),bass,48,.67F,this);tone(mc,MaslenitsaSounds.BASS.get(),bass+7,48,.36F,this);tone(mc,MaslenitsaSounds.DRUM.get(),48,48,phase==2?.64F:.40F,this);}
    if(i%4==2){tone(mc,MaslenitsaSounds.BASS.get(),52+i/4%3,48,.40F,this);tone(mc,MaslenitsaSounds.DRUM.get(),48,48,.28F,this);}
    if(phase==1&&i%2==0)tone(mc,MaslenitsaSounds.PLUCK.get(),MaslenitsaScore.melody(phase,i)-5,64,.32F,this);
    if(phase==3){tone(mc,MaslenitsaSounds.BASS.get(),MaslenitsaScore.melody(phase,i)-12,48,.48F,this);if(i%4==3)tone(mc,MaslenitsaSounds.DRUM.get(),43,48,.5F,this);}
    next+=step;
   }
   if(phase==2&&index>0&&age>=next-step*.5-1&&age<next-step*.5){int i=(index-1+MaslenitsaScore.THEME.length)%MaslenitsaScore.THEME.length;tone(mc,MaslenitsaSounds.PLUCK.get(),MaslenitsaScore.melody(phase,i),64,.48F,this);}
   age++;
  }
 }
 private static void tone(Minecraft mc,SoundEvent s,int note,int root,float level,Track t){
  if(t.gain<.01F)return;
  mc.getSoundManager().play(new Tone(s,Math.clamp(MaslenitsaScore.pitch(note,root),.5F,2F),level,t));
 }
 private static final class Tone extends AbstractTickableSoundInstance{
  final Track track;final float base;int elapsed;
  Tone(SoundEvent event,float pitch,float base,Track track){
   super(event,SoundSource.MUSIC,RandomSource.create());this.track=track;this.base=base;this.pitch=pitch;volume=base*track.gain*duck;
   relative=true;attenuation=SoundInstance.Attenuation.NONE;looping=false;delay=0;
  }
  @Override public void tick(){
   volume=base*track.gain*duck;
   if(world!=Minecraft.getInstance().level||track.gain<=0&&track.fading||++elapsed>65)stop();
  }
 }
 @SubscribeEvent public static void tick(ClientTickEvent.Post e){
  Minecraft mc=Minecraft.getInstance();
  if(mc.level!=world||mc.player==null){
   for(Track t:tracks){t.gain=0;t.fading=true;}tracks.clear();boss=null;world=mc.level;clock=0;duck=1;announced=null;
   if(mc.player==null||mc.level==null)return;
  }
  if(mc.isPaused())return;
  if(++clock%8==1||boss==null||!boss.isAlive()||boss.isRemoved()||!boss.active()){
   boss=mc.player.isAlive()&&!mc.player.isSpectator()?mc.level.getEntitiesOfClass(MaslenitsaBoss.class,mc.player.getBoundingBox().inflate(48),b->b.isAlive()&&!b.isRemoved()&&b.active()&&b.distanceToSqr(mc.player)<48*48).stream().min(Comparator.comparingDouble(b->b.distanceToSqr(mc.player))).orElse(null):null;
  }
  if(boss==null){for(Track t:tracks)t.fading=true;announced=null;}
  else{
   // Avoid vanilla background music masking the boss track.
   if(!boss.getUUID().equals(announced)){announced=boss.getUUID();mc.getMusicManager().stopPlaying();if(mc.options.getSoundSourceVolume(SoundSource.MUSIC)<=.001F)mc.player.displayClientMessage(net.minecraft.network.chat.Component.translatableWithFallback("maslenitsa.music.muted","Музыка Масленицы отключена: увеличьте громкость музыки в настройках звука."),true);}
   else if(clock%40==0)mc.getMusicManager().stopPlaying();
   Track live=tracks.stream().filter(t->!t.fading).findFirst().orElse(null);
   if(live==null||live.phase!=boss.form()){
    if(live!=null)live.fading=true;
    tracks.add(new Track(boss.form()));
   }
  }
  boolean warning=boss!=null&&boss.skill().musical()&&boss.age(0)<boss.skill().impact+4;
  duck+=Math.clamp((warning?.57F:1F)-duck,-.30F,.10F);
  for(Iterator<Track> it=tracks.iterator();it.hasNext();){Track t=it.next();t.tick(mc);if(t.fading&&t.gain<=0)it.remove();}
 }
 private MaslenitsaMusic(){}
}
