package org.slavicmyths.entity.creatures.end;

/** Single gameplay specification for the approved first flight family. */
public enum EndFaunaSpecies {
    SILVERWING("silverwing","Сереброкрыл",.8F,1.05F,.5F,8,.35,0,6,6,70,0xbcc5d5,0x81d8d6),
    VOID_RAY("void_ray","Пустотный скат",4.4F,4.4F,1.1F,32,.24,5,3,4,22,0x32224f,0x59d5ce),
    VOID_TURTLE("void_turtle","Черепаха пустоты",13.5F,13.5F,7.5F,100,.10,0,1,1,5,0x49365f,0x74d9e3),
    AIR_SERPENT("air_serpent","Воздушный змей",8F,3.8F,2.4F,48,.38,8,1,1,10,0x28213c,0xa05bd1),
    VOID_SPIRIT("void_spirit","Дух пустоты",.5F,.5F,.65F,6,.16,0,2,4,30,0x35485c,0xa6f4fa),
    SKY_WHALE("sky_whale","Небесный кит",28F,26F,12F,180,.085,0,1,1,2,0x283654,0x83c9e6),
    STONEWALKER("stonewalker","Камнеход",1.8F,1.3F,1.5F,28,.23,0,2,4,36,0x514e59,0x9a8b7b),
    ROCKTOOTH("rocktooth","Камнезуб",2.5F,2F,1.6F,44,0.28,7,1,2,25,0x38333e,0x9e76bf),
    FORGOTTEN_WANDERER("forgotten_wanderer","Забытый странник",1F,1F,2.8F,36,0.26,6,1,2,22,0x434047,0xadb4c6),
    CELESTIAL_DEER("celestial_deer","Небесный олень",2.2F,1.4F,2.5F,26,0.32,0,3,5,35,0x427b85,0xf5dfaa),
    AZURE_FISH("azure_fish","Лазурная рыба",0.8F,0.6F,0.5F,8,0.19,0,4,6,38,0x285f9a,0x86e7fc),
    CRIMSON_POLLINATOR("crimson_pollinator","Багряный опылитель",1.2F,1.5F,0.8F,12,0.26,0,3,5,40,0x982e51,0xffc475),
    VOID_ANGLER("void_angler","Пустотный удильщик",3.2F,2.2F,1.8F,42,0.22,8,1,2,25,0x252342,0x78e4c9);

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
    /** Chance per eligible specialist cycle, not per tick. */
    public int specialistChance(){return switch(this){
        case ROCKTOOTH -> 45;
        case FORGOTTEN_WANDERER -> 35;
        case CELESTIAL_DEER -> 70;
        case AZURE_FISH -> 80;
        case CRIMSON_POLLINATOR -> 75;
        case VOID_ANGLER -> 30;
        default -> 0;
    };}
    public boolean aquatic(){return this==AZURE_FISH;}
    public String biome(){return switch(this){
        case ROCKTOOTH -> "obsidian_ridges";
        case FORGOTTEN_WANDERER -> "forgotten_lands";
        case CELESTIAL_DEER -> "celestial_grove";
        case AZURE_FISH -> "celestial_lakes";
        case CRIMSON_POLLINATOR -> "crimson_archipelago";
        case VOID_ANGLER -> "deep_islands";
        default -> null;
    };}
    public boolean ground(){return this==STONEWALKER||this==ROCKTOOTH||this==FORGOTTEN_WANDERER||this==CELESTIAL_DEER;}
    public boolean predator(){return this==AIR_SERPENT||this==ROCKTOOTH||this==FORGOTTEN_WANDERER||this==VOID_ANGLER;}
    public boolean flock(){return this==SILVERWING||this==VOID_RAY||this==CRIMSON_POLLINATOR||this==AZURE_FISH;}
    public double roamRadius(){return this==SKY_WHALE?110:this==VOID_TURTLE?90:this==VOID_RAY?64:this==AIR_SERPENT?56:36;}
    public int ambientInterval(){return this==SKY_WHALE?600:this==VOID_TURTLE?360:this==SILVERWING?120:200;}
    public double flightMin(){return this==SKY_WHALE?110:this==VOID_TURTLE?85:55;}
}
