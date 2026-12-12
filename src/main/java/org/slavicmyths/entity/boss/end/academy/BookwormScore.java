package org.slavicmyths.entity.boss.end.academy;

/** Original archive theme: irregular arpeggios and low pulses, four arrangements. MIDI pitch values. */
public final class BookwormScore {
    private static final int[] THEME={55,62,58,65,57,63,60,66,55,62,58,67,65,60,57,54,51,58,55,62,53,60,57,63,50,57,54,61,62,58,54,55};
    private static final int[] ROOTS={43,45,43,42,39,41,38,43};
    public static final int LENGTH=32;
    public static int step(int phase){return phase==1?11:phase==2?8:phase==3?6:4;}
    public static int melody(int phase,int i){int n=THEME[Math.floorMod(i,LENGTH)];return phase==3?(i%4==0?n-12:n==60?59:n):n;}
    public static int root(int i){return ROOTS[Math.floorMod(i,LENGTH)/4];}
    public static float pitch(int note,int root){return (float)Math.clamp(Math.pow(2,(note-root)/12D),.5,2);}
    private BookwormScore(){}
}
