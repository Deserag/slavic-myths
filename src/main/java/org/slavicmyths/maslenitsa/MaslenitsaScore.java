package org.slavicmyths.maslenitsa;

/** Original folk-dance theme and distinct attack motifs; time is in server ticks. */
public final class MaslenitsaScore {
 public static final int[] THEME={69,72,76,74,72,71,69,67,69,72,74,76,77,76,72,71,69,72,76,79,77,76,74,72,71,74,72,71,69,67,68,69};
 public static final int[] ROOTS={45,43,41,43,45,48,43,40};
 public record Note(int tick,int midi,float strength){}
 private static Note n(int t,int pitch,float gain){return new Note(t,pitch,gain);}
 private static final Note[][] CUES={
  {},{},{},{},
  {n(0,76,1),n(3,76,.8F)},
  {n(0,57,1),n(7,55,.9F),n(14,52,1)},
  {n(0,69,1),n(4,72,.8F),n(8,69,.9F),n(12,72,.8F),n(16,69,1)},
  {n(0,60,1),n(0,64,1),n(0,69,1),n(11,64,.85F),n(11,69,1)},
  {n(0,69,1),n(2,72,.7F),n(5,76,.8F),n(8,72,.8F),n(11,69,1),n(13,67,.7F),n(16,69,1),n(20,72,.9F)},
  {n(0,52,1),n(5,57,.9F),n(10,60,.9F),n(15,64,1),n(20,67,1),n(25,68,1),n(29,69,1),n(29,76,.8F)},
  {},
  {n(0,64,.85F),n(4,69,.95F),n(8,72,.85F),n(12,76,1)},
  {n(0,72,1),n(2,70,.85F),n(4,68,.85F),n(6,65,.95F),n(12,76,1),n(14,76,.85F)},
  {n(0,52,1),n(0,64,.8F),n(8,55,.9F),n(8,67,.8F),n(16,57,1),n(16,69,.9F)},
  {n(0,60,1),n(3,67,.9F),n(6,60,.85F),n(9,67,.9F),n(12,64,1),n(15,71,.9F),n(18,64,1),n(21,71,.9F)}
 };
 public static Note[] cue(MaslenitsaRules.Skill s){return CUES[s.id].clone();}
 public static float pitch(int note,int root){return (float)Math.pow(2,(note-root)/12.0);}
 public static double step(int phase){return 600.0/(phase==1?120:phase==2?156:108);}
 public static int melody(int phase,int i){int n=THEME[i];if(n>76)n-=12;if(phase==3){if(i%4==0)n-=12;else if(n==71)n--;}return n;}
 public static int bass(int phase,int i){return ROOTS[i/4]-(phase==3?5:0);}
 private MaslenitsaScore(){}
}
