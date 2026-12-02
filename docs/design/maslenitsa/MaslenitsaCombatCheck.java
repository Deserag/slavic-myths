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
  req(n==10,"ten distinct cues");req(MaslenitsaRules.Skill.values().length-1==14,"fourteen attacks");
  Set<MaslenitsaRules.Skill> finalSkills=new HashSet<>();for(int i=0;i<8;i++){var skill=MaslenitsaRules.thirdSkill(i);req(skill.exclusiveThird()&&skill.allowed(3)&&!skill.allowed(2)&&!skill.allowed(1),"exclusive final cycle");finalSkills.add(skill);}req(finalSkills.size()==4,"four distinct final skills");
  req(MaslenitsaRules.Skill.SKY_RIBBON.allowed(1)&&MaslenitsaRules.Skill.SKY_RIBBON.aerial()&&MaslenitsaRules.Skill.SKY_NOTE.allowed(2)&&MaslenitsaRules.Skill.SKY_NOTE.aerial(),"anti-air per phase");
  req(MaslenitsaRules.airTarget(4,false)&&MaslenitsaRules.airTarget(0,true)&&!MaslenitsaRules.airTarget(1,false),"air detection");req(!MaslenitsaRules.Skill.FINALE.allowed(2)&&MaslenitsaRules.Skill.FINALE.allowed(3),"finale phase");
  req(!MaslenitsaRules.retreat(1,2)&&MaslenitsaRules.retreat(2,8.99)&&!MaslenitsaRules.retreat(2,9),"retreat thresholds");
  for(int p=1;p<=3;p++)for(int i=0;i<32;i++)req(MaslenitsaScore.pitch(MaslenitsaScore.melody(p,i),64)>=.5&&MaslenitsaScore.pitch(MaslenitsaScore.melody(p,i),64)<=2.001,"melody pitch");
  System.out.println("PASS: 1500 HP, phase boundaries, 14 skill timings, 10 distinct pre-impact motifs, 4 exclusive phase III skills, anti-air, retreat and 96 melody notes.");
 }
}
