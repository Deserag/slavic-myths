package org.slavicmyths.entity.boss.badlands.ai;

import java.util.function.Predicate;
import static org.slavicmyths.entity.boss.badlands.rules.BasiliskRules.*;

 /** Pure attack selection; the native entity owns execution and encounter state. */
public final class BasiliskAttackAI {
    private BasiliskAttackAI() {}
    public record Choice(Attack attack, int advance) {}
    public static Choice choose(int sequence, Predicate<Attack> ready) {
  for(int i=0;i<12;i++){Attack a=Attack.values()[Math.floorMod(sequence+i,12)];if(ready.test(a)){return new Choice(a,i+1);}}
        return null;
    }
}
