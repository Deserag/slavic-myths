import org.slavicmyths.entity.boss.badlands.rules.GriffonBossRules;
import org.slavicmyths.entity.boss.badlands.geometry.GriffonBossPose;
import static org.slavicmyths.entity.boss.badlands.rules.GriffonBossRules.*;
public class GriffonBossRulesTest {
  private static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
  public static void main(String[] args){
    check(HP==1000&&LEVEL==6,"approved stats");
    check(phase(1000)==1&&phase(501)==1&&phase(500)==2&&phase(0)==2,"phase threshold");
    for(int a:new int[]{DIVE,GRAB,CALL})check(allowed(a,1)&&!allowed(a,2),"air only");
    for(int a:new int[]{DUST,CHARGE})check(!allowed(a,1)&&allowed(a,2),"ground only");
    for(int a:new int[]{WING,PECK})check(allowed(a,1)&&allowed(a,2),"shared");
    for(int a=DIVE;a<=CHARGE;a++){check(contact(a)>0&&contact(a)<duration(a),"contact frame");check(cooldown(a,2)==cooldown(a,1)*4/5,"phase2 cooldown");}
    check(damage(DIVE,1)==36&&damage(PECK,2)==30&&damage(CHARGE,2)==37.5F,"damage");
    check(partMultiplier(0)==1.35F&&partMultiplier(1)==.85F&&partMultiplier(6)==.75F,"hit sections");
    check(GriffonBossPose.sample(REST,2,0,false,0).damage()==1,"damaged pose");
    check(GriffonBossPose.sample(TRANSITION,2,48,false,0).damage()==1,"transition");
    for(int a=REST;a<=DEATH;a++)for(int t=0;t<=duration(a);t++){var p=GriffonBossPose.sample(a,1,t,true,0);check(Double.isFinite(p.wingY(1))&&Double.isFinite(p.tipZ(-1)),"finite animation");}
    System.out.println("GriffonBossRulesTest OK");
  }
}
