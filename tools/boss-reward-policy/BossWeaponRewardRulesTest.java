import org.slavicmyths.rewards.BossWeaponRewardRules;

public final class BossWeaponRewardRulesTest {
    private static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args) {
        for(int chance:new int[]{30,35,40,100}){
            int repeats=0;
            for(int roll=0;roll<100;roll++){
                check(BossWeaponRewardRules.drops(false,chance,roll),"first not guaranteed");
                if(BossWeaponRewardRules.drops(true,chance,roll))repeats++;
            }
            check(repeats==chance,"repeat chance "+chance);
        }
        for(int weight:new int[]{55,60}){
            int first=0,complete=0;
            for(int roll=0;roll<100;roll++){
                int a=BossWeaponRewardRules.chooseTwo(0,weight,roll);
                int mask=BossWeaponRewardRules.record(0,a);
                int b=BossWeaponRewardRules.chooseTwo(mask,weight,roll);
                check(a!=b,"duplicate before collection complete");
                check(BossWeaponRewardRules.record(mask,b)==3,"mask incomplete");
                if(a==0)first++;
                if(BossWeaponRewardRules.chooseTwo(3,weight,roll)==0)complete++;
            }
            check(first==weight&&complete==weight,"weights changed");
        }
        System.out.println("PASS: first guarantee, exact repeat chances, both pool orders and restored weights");
    }
}
