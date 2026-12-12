package org.slavicmyths.entity.boss.end.academy;

/** Original 32-step minor-key theme, arranged in three different meters. MIDI pitch values. */
public final class MagisterScore {
    private static final int[] THEME={57,60,64,65,64,60,59,56,57,60,67,65,64,62,60,56,53,57,60,64,62,60,57,55,52,56,59,62,64,60,56,57};
    private static final int[] ROOTS={45,45,41,43,41,41,40,45};
    public static final int LENGTH=32;
    public static int step(int phase){return phase==1?10:phase==2?7:5;}
    public static int melody(int phase,int i){int n=THEME[Math.floorMod(i,LENGTH)];return phase==3?(i%4==0?n-12:n==60?59:n):n;}
    public static int root(int i){return ROOTS[Math.floorMod(i,LENGTH)/4];}
    public static float pitch(int note,int root){return (float)Math.clamp(Math.pow(2,(note-root)/12D),.5,2);}
    private MagisterScore(){}
}
