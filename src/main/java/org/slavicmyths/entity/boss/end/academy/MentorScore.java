package org.slavicmyths.entity.boss.end.academy;

/** Original martial 32-step theme, four escalating arrangements. MIDI pitch values. */
public final class MentorScore {
    private static final int[] THEME={50,50,53,57,55,53,50,48,50,53,57,60,58,57,53,49,46,46,50,53,55,53,50,48,45,49,52,55,57,53,49,50};
    private static final int[] ROOTS={38,38,38,41,34,36,33,38};
    public static final int LENGTH=32;
    public static int step(int phase){return phase==1?8:phase==2?6:phase>=3?5:4;}
    public static int melody(int phase,int i){int n=THEME[Math.floorMod(i,LENGTH)];return phase==3?(i%4==0?n-12:n==60?59:n):n;}
    public static int root(int i){return ROOTS[Math.floorMod(i,LENGTH)/4];}
    public static float pitch(int note,int root){return (float)Math.clamp(Math.pow(2,(note-root)/12D),.5,2);}
    private MentorScore(){}
}
