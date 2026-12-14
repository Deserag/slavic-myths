import org.slavicmyths.content.armor.end.EndArmorDefinition;
public final class EndArmorDefinitionOffline {
    private static void check(boolean value,String what){if(!value)throw new AssertionError(what);}
    public static void main(String[] args){
        int[] armor={28,32,34},hp={22,28,30};int i=0;
        for(var def:EndArmorDefinition.values()){
            check(def.defense.size()==4&&def.health.size()==4,"four pieces");
            check(def.defense.stream().mapToInt(Integer::intValue).sum()==armor[i],"armor "+def);
            check(def.health.stream().mapToInt(Integer::intValue).sum()==hp[i],"hp "+def);i++;
        }
        check(EndArmorDefinition.VOID_RESCUE_TICKS==72000,"hour");
        check(EndArmorDefinition.LORD_STEP_TICKS==1200&&EndArmorDefinition.STEP_RANGE==10,"step");
        check(EndArmorDefinition.SHIELD_MAX==12&&EndArmorDefinition.SHIELD_DELAY==160&&EndArmorDefinition.SHIELD_REGEN==2&&EndArmorDefinition.SHIELD_INTERVAL==20,"shield");
        check(EndArmorDefinition.LORD_CHARGES==10&&EndArmorDefinition.BURST_DAMAGE==12&&EndArmorDefinition.BURST_RADIUS==3,"burst");
        System.out.println("End armor immutable definitions PASS");
    }
}
