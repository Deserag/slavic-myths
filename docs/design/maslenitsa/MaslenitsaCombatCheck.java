package org.slavicmyths.maslenitsa;
import java.util.*;
public final class MaslenitsaCombatCheck{
 static void req(boolean x,String m){if(!x)throw new AssertionError(m);}
 public static void main(String[] args){
  req(MaslenitsaRules.MAX_HP==1500,"HP");
  req(MaslenitsaRules.phase(1500)==1&&MaslenitsaRules.phase(901)==1&&MaslenitsaRules.phase(900)==2&&MaslenitsaRules.phase(401)==2&&MaslenitsaRules.phase(400)==3,"phase boundaries");
  Set<String> patterns=new HashSet<>();int n=0;
  for(var s:MaslenitsaRules.Skill.values())if(s!=MaslenitsaRules.Skill.NONE){
   req(s.impact>0&&s.duration>s.impact&&s.damage>0&&s.reach>0,"invalid timing");
   req(s.allowed(1)!=s.musical(),"weapon phase");
   if(s.musical()){var cue=MaslenitsaScore.cue(s);req(cue.length>0&&cue[0].tick()==0,"no starting cue");for(var note:cue){req(note.tick()<s.impact,"cue after impact");float pitch=MaslenitsaScore.pitch(note.midi(),64);req(pitch>=.5&&pitch<=2.001,"pitch out of bounds");}req(patterns.add(Arrays.toString(cue)),"duplicate cue");n++;}
  }
  req(n==6,"six distinct cues");req(!MaslenitsaRules.Skill.FINALE.allowed(2)&&MaslenitsaRules.Skill.FINALE.allowed(3),"finale phase");
  req(!MaslenitsaRules.retreat(1,2)&&MaslenitsaRules.retreat(2,8.99)&&!MaslenitsaRules.retreat(2,9),"retreat thresholds");
  for(int p=1;p<=3;p++)for(int i=0;i<32;i++)req(MaslenitsaScore.pitch(MaslenitsaScore.melody(p,i),64)>=.5&&MaslenitsaScore.pitch(MaslenitsaScore.melody(p,i),64)<=2.001,"melody pitch");
  System.out.println("PASS: 1500 HP, phase boundaries, 9 skill timings, 6 distinct pre-impact motifs, retreat and 96 melody notes.");
 }
}
