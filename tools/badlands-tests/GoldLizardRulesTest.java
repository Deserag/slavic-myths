import static org.slavicmyths.entity.boss.badlands.rules.GoldLizardRules.*;
public class GoldLizardRulesTest {
 private static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){check(HP==1200&&LEVEL==6);check(phase(841)==1&&phase(840)==2&&phase(421)==2&&phase(420)==3);check(protection(1)==.35F&&protection(2)==.20F&&protection(3)==.10F);for(int a=BITE;a<=RIFT;a++){check(allowed(a,2)&&allowed(a,3));check(contact(a)>0&&contact(a)<duration(a));check(cooldown(a,3)<cooldown(a,1));check(damage(a,3)==damage(a,1)*1.25F);}check(!allowed(BURROW,1)&&!allowed(SCALES,1)&&!allowed(RIFT,1));check(duration(STUN)==80);}
}
