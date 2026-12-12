package org.slavicmyths.entity.boss.end.academy;
public final class ArchalchemistScore {
    private static final int[] THEME={62,69,65,68,60,67,63,66,59,65,62,68,57,64,61,65,62,69,65,70,60,66,63,69,58,65,61,67,57,63,60,62};
    private static final int[] ROOTS={50,48,47,45,50,48,46,45};
    public static final int LENGTH=32;
    public static int step(int phase){return phase==1?12:phase==2?9:6;}
    public static int melody(int phase,int i){int n=THEME[Math.floorMod(i,LENGTH)];return phase==3?n-12:phase==2&&i%4==3?n-1:n;}
    public static int root(int i){return ROOTS[Math.floorMod(i,LENGTH)/4];}
    public static float pitch(int note,int root){return (float)Math.clamp(Math.pow(2,(note-root)/12D),.5,2);}
    private ArchalchemistScore(){}
}
