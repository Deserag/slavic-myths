package org.slavicmyths.entity.creatures.end.dragon;

/** The agreed three independent age classes. Length includes the tail; no automatic age transition. */
public enum EndDragonProfile {
    YOUNG(0,5,0,80,8,.29F,1.22F,0,50),
    JUVENILE(1,10,12,180,13,.44F,1.04F,34,35),
    ADULT(2,15,19,350,20,.52F,.82F,52,15);
    public final int id,length,wingSpan,health,damage,flightRadius,weight;
    public final float speed,pitch;
    EndDragonProfile(int id,int length,int wingSpan,int health,int damage,float speed,float pitch,int flightRadius,int weight){
        this.id=id;this.length=length;this.wingSpan=wingSpan;this.health=health;this.damage=damage;
        this.speed=speed;this.pitch=pitch;this.flightRadius=flightRadius;this.weight=weight;
    }
    public boolean winged(){return wingSpan>0;}
    public float scale(){return length/5F;}
    public int radius(){return winged()?flightRadius:18;}
    public static EndDragonProfile byId(int id){return id==2?ADULT:id==1?JUVENILE:YOUNG;}
    public static EndDragonProfile weighted(int roll){return roll<50?YOUNG:roll<85?JUVENILE:ADULT;}
}
