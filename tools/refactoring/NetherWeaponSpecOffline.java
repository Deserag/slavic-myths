package org.slavicmyths.refactoring;
import java.util.List;
import org.slavicmyths.nethersmithing.NetherWeaponSpec;
import org.slavicmyths.nethersmithing.NetherWeaponRules;
public final class NetherWeaponSpecOffline {
    public static void main(String[] args) {
        var ids = List.of("navya_ostroga", "ashen_greatsword", "shadow_throwing_knife", "volcanic_heart_flail", "infernal_bow", "empowered_infernal_bow", "unknown", "");
        float[][] old = {{24,1.15F,1800,240,10},{32,.9F,1950,360,16},{18,2,1650,240,24},
                {29,.9F,1800,360,18},{0,1,1200,200,24},{0,1,1600,260,24},{0,1,1200,240,24},{0,1,1200,240,24}};
        int checks = 0;
        if (!NetherWeaponRules.IDS.equals(ids.subList(0,6))) throw new AssertionError("ID order");
        for (int i=0;i<ids.size();i++) {
            String id=ids.get(i);
            float[] now={NetherWeaponRules.raw(id),NetherWeaponRules.speed(id),NetherWeaponRules.durability(id),NetherWeaponRules.cooldown(id),NetherWeaponRules.charge(id)};
            for(int j=0;j<now.length;j++){if(now[j]!=old[i][j])throw new AssertionError(id+":"+j);checks++;}
            if(!NetherWeaponSpec.stackDeadlineKey(id).equals("slavicmyths_skill_"+id))throw new AssertionError("saved key");
        }
        if(!NetherWeaponSpec.stackDeadlineKey(null).equals("slavicmyths_skill_null"))throw new AssertionError("null key fallback");
        for (var getter : List.<java.util.function.Function<String,Number>>of(NetherWeaponRules::raw,NetherWeaponRules::speed,NetherWeaponRules::durability,NetherWeaponRules::cooldown,NetherWeaponRules::charge)) {
            try {getter.apply(null);throw new AssertionError("null accepted");}catch(NullPointerException expected){checks++;}
        }
        System.out.println("Nether weapon contract PASS: "+checks+" value assertions; ID order and saved keys");
    }
}
