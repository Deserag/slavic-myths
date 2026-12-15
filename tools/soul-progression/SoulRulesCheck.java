import org.slavicmyths.content.runes.SoulRules;

public final class SoulRulesCheck {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        String[] normal={"leshy","poludnitsa","kikimora","fire_serpent","likho_one_eyed","ovinnik"};
        String[] infected={"mor_leshy","mor_poludnitsa","mor_kikimora","mor_fire_serpent","mor_likho","mor_ovinnik"};
        int[] tiers={2,2,2,3,3,3};
        for(int i=0;i<normal.length;i++){
            check(SoulRules.rewardId(normal[i],i+1,false).equals(normal[i]),"Normal entity "+normal[i]);
            String id=SoulRules.rewardId(normal[i],i+1,true);
            check(id.equals(infected[i]),"Mor mapping "+normal[i]);
            int boss=SoulRules.bossTier(id),mob=SoulRules.creatureTier(id);
            check((i>=4?boss:mob)==tiers[i]&&(i>=4?mob:boss)==0,"Mor rank or category "+id);
        }
        check(SoulRules.rewardId("upyr",0,true).equals("upyr"),"Unknown Mor kind fallback");
        check(SoulRules.ambientNoReward("navya_wisp")&&SoulRules.ambientNoReward("sparkling")&&!SoulRules.ambientNoReward("rootling"),"Ambient exclusions");
        for(int i=1;i<=5;i++)check(SoulRules.isSoul(SoulRules.soul(i))&&SoulRules.isSoul(SoulRules.fragment(i))&&SoulRules.cost(i)>0,"Tier "+i);
        System.out.println("PASS: six Mor form mappings, higher Mor boss ranks, ambient exclusions and five soul families");
    }
}
