package org.slavicmyths.badlands;
import org.slavicmyths.entity.boss.badlands.geometry.BasiliskPose;
import static org.slavicmyths.entity.boss.badlands.rules.BasiliskRules.*;
public final class BasiliskContractTest {
    private static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);}
    public static void main(String[] args){
        check(healthForPlayers(1)==1400&&healthForPlayers(2)==1640&&healthForPlayers(6)==2600&&healthForPlayers(100)==2600,"health");
        check(phase(701,1400)==1&&phase(700,1400)==2&&phase(820,1640)==2,"phase");
        check(Attack.values().length==12&&!Attack.ULTIMATE.allowed(1)&&Attack.ULTIMATE.allowed(2),"attacks");
        check(Attack.CLAWS.contact(14)&&Attack.CLAWS.contact(30)&&!Attack.CLAWS.contact(15),"separate hits");
        check(gazeActive(Attack.ULTIMATE,40)&&!gazeActive(Attack.ULTIMATE,160),"ultimate timing");
        Stone a=Stone.empty(),b=Stone.empty();
        for(int i=0;i<100;i++)a=a.expose(1,i);
        check(a.frozen(100)&&b.amount()==0,"per-player statue");
        a=a.advance(179);check(a.amount()==30&&a.immune(180),"automatic rescue");
        check(a.expose(50,200).amount()==30,"immunity");
        a=a.expose(50,340);check(a.amount()==80,"immunity expires");
        check(a.advance(399).amount()==80&&a.advance(400).amount()==79.75,"decay");
        check(a.antidote(400).amount()==30,"antidote");
        check(speedFactor(75)==.4&&!canJump(75),"movement penalties");
        var first=BasiliskPose.death(0,2);var end=BasiliskPose.death(80,2);
        check(first.collapse()==0&&end.collapse()==1&&end.roll()==0&&end.lift()==-24,"belly death");
        check(BasiliskPose.blend(first,end,0).equals(first)&&BasiliskPose.blend(first,end,1).equals(end),"blend endpoints");
        for(Attack attack:Attack.values()){
            var p=BasiliskPose.attack(attack,0,1);var q=BasiliskPose.attack(attack,attack.duration,1);
            check(p.lift()==0&&q.lift()==0&&p.neck()==0&&q.neck()==0,"pose endpoints "+attack);
        }
        System.out.println("Basilisk contract checks passed");
    }
}
