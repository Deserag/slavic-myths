package org.slavicmyths.entity.creatures.end;

public final class EndFaunaRulesCheck {
    private static long checks;
    private static void require(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
    public static void main(String[] args) {
        require(EndFaunaSpecies.values().length==13,"approved wave");
        require(EndFaunaSpecies.VOID_TURTLE.length>=12&&EndFaunaSpecies.VOID_TURTLE.length<=15,"turtle length");
        require(EndFaunaSpecies.SILVERWING.length>=.5&&EndFaunaSpecies.SILVERWING.length<=1,"bird length");
        require(EndFaunaSpecies.VOID_RAY.length>=3&&EndFaunaSpecies.VOID_RAY.length<=5,"ray size");
        require(EndFaunaSpecies.AIR_SERPENT.length>=6&&EndFaunaSpecies.AIR_SERPENT.length<=10,"serpent length");
        require(EndFaunaSpecies.SKY_WHALE.length>=20&&EndFaunaSpecies.SKY_WHALE.length<=35,"whale length");
        require(EndFaunaSpecies.VOID_SPIRIT.length==.5F,"spirit length");
        require(EndFaunaSpecies.STONEWALKER.ground()&&EndFaunaSpecies.STONEWALKER.length>=1.5&&EndFaunaSpecies.STONEWALKER.length<=2,"stonewalker terrestrial size");
        require(!EndFlightRules.outer(0,0)&&!EndFlightRules.outer(768,0)&&EndFlightRules.outer(1024,0),"outer only");
        for(var kind:EndFaunaSpecies.values()){
            require(kind.speed>0&&kind.weight>0&&kind.eggBase!=kind.eggSpots,"species settings");
            for(int local=0;local<30;local++)for(int same=0;same<=local;same++){
                int count=EndFlightRules.available(local,same,kind);
                require(count>=0&&count<=kind.group,"bounded group");
                require(count==0||local+count<=EndFlightRules.LOCAL_CAP,"local cap");
                require(count==0||same+count<=kind.maxLocal,"species cap");
            }
            for(int y=-100;y<=400;y++){
                double height=EndFlightRules.altitude(y,256,kind.height);
                require(height>=24&&height<=200&&height+kind.height<256,"altitude");
            }
            require(!EndFlightRules.canAttack(kind,true,true),"peaceful");
            require(EndFlightRules.canAttack(kind,false,false)==kind.predator(),"no unprovoked passive attack");
            require(EndFlightRules.canAttack(kind,true,false)==(kind.predator()||kind==EndFaunaSpecies.VOID_RAY),"neutral retaliation");
        }
        require(java.util.Arrays.stream(EndFaunaSpecies.values()).filter(k->k.biome()!=null).count()==6,"six biome specialists");
        require(EndFaunaSpecies.AZURE_FISH.aquatic(),"aquatic fish");
        require(EndFaunaSpecies.ROCKTOOTH.ground()&&EndFaunaSpecies.ROCKTOOTH.predator(),"ground predator");
        for(var kind:EndFaunaSpecies.values()){
            String biome=kind.biome()==null?"minecraft:end_highlands":"slavicmyths:"+kind.biome();
            boolean specialist=kind.biome()!=null;
            require(EndFlightRules.eligible(kind,biome,specialist,false,0,0),"eligible native habitat");
            require(!EndFlightRules.eligible(kind,biome,!specialist,false,0,0),"separate pools");
            require(!EndFlightRules.eligible(kind,biome,specialist,false,0,kind.maxLocal),"saturated species");
            require(!EndFlightRules.eligible(kind,biome,specialist,false,EndFlightRules.LOCAL_CAP,0),"saturated area");
            require(EndFlightRules.eligible(kind,biome,specialist,true,0,0)==!kind.predator(),"peaceful spawn");
            if(specialist){
                require(!EndFlightRules.eligible(kind,"minecraft:end_highlands",true,false,0,0),"specialist not in vanilla biome");
                require(kind.specialistChance()>0&&kind.specialistChance()<=100,"specialist roll");
            }
        }
        int strikes=0;for(int remaining=EndFlightRules.ATTACK_WINDUP;remaining>0;remaining--)if(EndFlightRules.strike(remaining))strikes++;
        require(strikes==1,"one strike per windup");
        System.out.printf("PASS checks=%d species=13 strikeEvents=%d%n",checks,strikes);
    }
}
