package org.slavicmyths.refactoring;
import java.util.List;
import org.slavicmyths.content.weapons.nether.NetherWeaponSpec;
import org.slavicmyths.content.weapons.nether.NetherWeaponRules;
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
        String[] attacks={"navya_ostroga","ashen_greatsword","volcanic_heart_flail","unknown","shadow_throwing_knife","infernal_bow",""};
        double[][] profiles={{30,4.25,1,0,4},{44,3.5,3,.6F,5},{40,3.25,4,1.2F,4},
                {44,3.5,3,.6F,4},{44,3.5,3,.6F,4},{44,3.5,3,.6F,4},{44,3.5,3,.6F,4}};
        for(int i=0;i<attacks.length;i++) {
            var p=NetherWeaponSpec.chargedAttack(attacks[i]);
            double[] actual={p.damage(),p.range(),p.targets(),p.knockback(),p.wear()};
            for(int j=0;j<actual.length;j++){if(actual[j]!=profiles[i][j])throw new AssertionError(attacks[i]+" skill "+j);checks++;}
        }
        float[][] bows={{16,24,34,2.8F},{14,30,42,3.2F}};
        for(int i=0;i<2;i++) {
            var p=NetherWeaponSpec.bowShot(i==1);float[] actual={p.drawTicks(),p.damage(),p.specialDamage(),p.quickSpeed()};
            for(int j=0;j<actual.length;j++){if(actual[j]!=bows[i][j])throw new AssertionError("bow "+i+":"+j);checks++;}
        }
        if(NetherWeaponSpec.knifeProjectileDamage(false)!=22||NetherWeaponSpec.knifeProjectileDamage(true)!=32)throw new AssertionError("Knife projectile damage");
        checks+=2;
        var e=NetherWeaponSpec.Effects.class;
        String[] names={"OSTROGA_PROC_CHANCE","KNIFE_PROC_CHANCE","PROC_COOLDOWN","OSTROGA_SLOW_TICKS","KNIFE_WEAKNESS_TICKS","KNIFE_SKILL_WEAKNESS_TICKS","KNIFE_ARMOR_TICKS","KNIFE_ARMOR_REDUCTION","GREATSWORD_ONE_HAND_PENALTY","GREATSWORD_KNOCKBACK","FLAIL_FIRE_TICKS","BOW_FIRE_SECONDS","BOW_FIRE_TICKS","BOW_SKILL_FIRE_TICKS","BOW_SLOW_TICKS","BOW_CHAIN_RADIUS","BOW_CHAIN_MAX_DAMAGE","BOW_CHAIN_FACTOR"};
        double[] effects={.2,.2F,80,40,40,60,60,-2,-6,.35,160,6,100,160,60,2.5,6F,.55F};
        for(int i=0;i<names.length;i++)try{if(((Number)e.getField(names[i]).get(null)).doubleValue()!=effects[i])throw new AssertionError(names[i]);checks++;}catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
        System.out.println("Nether weapon contract PASS: "+checks+" value assertions; ID order and saved keys");
    }
}
