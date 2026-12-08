package org.slavicmyths.entity.creatures.end;

/** Single gameplay specification for the approved first flight family. */
public enum EndFaunaSpecies {
    SILVERWING("silverwing","Сереброкрыл",.8F,1.05F,.5F,8,.35,0,6,6,70,0xbcc5d5,0x81d8d6),
    VOID_RAY("void_ray","Пустотный скат",4.4F,4.4F,1.1F,32,.24,5,3,4,22,0x32224f,0x59d5ce),
    VOID_TURTLE("void_turtle","Черепаха пустоты",13.5F,13.5F,7.5F,100,.10,0,1,1,5,0x49365f,0x74d9e3),
    AIR_SERPENT("air_serpent","Воздушный змей",8F,3.8F,2.4F,48,.38,8,1,1,10,0x28213c,0xa05bd1),
    VOID_SPIRIT("void_spirit","Дух пустоты",.5F,.5F,.65F,6,.16,0,2,4,30,0x35485c,0xa6f4fa),
    SKY_WHALE("sky_whale","Небесный кит",28F,26F,12F,180,.085,0,1,1,2,0x283654,0x83c9e6),
    STONEWALKER("stonewalker","Камнеход",1.8F,1.3F,1.5F,28,.23,0,2,4,36,0x514e59,0x9a8b7b);

    public final String id,ru;
    public final float length,width,height;
    public final double health,speed,damage;
    public final int group,maxLocal,weight,eggBase,eggSpots;
    EndFaunaSpecies(String id,String ru,float length,float width,float height,double health,double speed,double damage,
                    int group,int maxLocal,int weight,int eggBase,int eggSpots) {
        this.id=id;this.ru=ru;this.length=length;this.width=width;this.height=height;this.health=health;
        this.speed=speed;this.damage=damage;this.group=group;this.maxLocal=maxLocal;this.weight=weight;
        this.eggBase=eggBase;this.eggSpots=eggSpots;
    }
    public boolean ground(){return this==STONEWALKER;}
    public boolean predator(){return this==AIR_SERPENT;}
    public boolean flock(){return this==SILVERWING||this==VOID_RAY;}
    public double roamRadius(){return this==SKY_WHALE?110:this==VOID_TURTLE?90:this==VOID_RAY?64:this==AIR_SERPENT?56:36;}
    public int ambientInterval(){return this==SKY_WHALE?600:this==VOID_TURTLE?360:this==SILVERWING?120:200;}
    public double flightMin(){return this==SKY_WHALE?110:this==VOID_TURTLE?85:55;}
}
