package org.slavicmyths.maslenitsa;

/** Original folk-dance theme and distinct attack motifs; time is in server ticks. */
public final class MaslenitsaScore {
 public static final int[] THEME={69,72,76,74,72,71,69,67,69,72,74,76,77,76,72,71,69,72,76,79,77,76,74,72,71,74,72,71,69,67,68,69};
 public static final int[] ROOTS={45,43,41,43,45,48,43,40};
 public record Note(int tick,int midi,float strength){}
 private static final Note[][] CUES={
  {},{},{},{},
  {new Note(0,76,1)},
  {new Note(0,57,.95F),new Note(6,55,.85F),new Note(12,52,1)},
  {new Note(0,69,.85F),new Note(4,69,.8F),new Note(8,72,.9F),new Note(12,69,1)},
  {new Note(0,64,1),new Note(0,69,.9F),new Note(0,73,.8F)},
  {new Note(0,69,.8F),new Note(3,72,.8F),new Note(6,76,.8F),new Note(9,79,.9F),new Note(12,76,.8F),new Note(15,72,.8F)},
  {new Note(0,52,.95F),new Note(5,57,.9F),new Note(10,60,.9F),new Note(15,64,1),new Note(20,67,1),new Note(25,68,1),new Note(29,69,1)}
 };
 public static Note[] cue(MaslenitsaRules.Skill s){return CUES[s.id].clone();}
 public static float pitch(int note,int root){return (float)Math.pow(2,(note-root)/12.0);}
 public static double step(int phase){return 600.0/(phase==1?120:phase==2?156:108);}
 public static int melody(int phase,int i){int n=THEME[i];if(phase==2&&n>76)n-=12;if(phase==3){if(i%4==0)n-=12;else if(n==71)n--;}return n;}
 public static int bass(int phase,int i){return ROOTS[i/4]-(phase==3?5:0);}
 private MaslenitsaScore(){}
}
