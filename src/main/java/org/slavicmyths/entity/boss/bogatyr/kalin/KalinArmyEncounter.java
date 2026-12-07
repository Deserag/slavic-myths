package org.slavicmyths.entity.boss.bogatyr.kalin;

import java.util.ArrayList;
import net.minecraft.server.level.ServerLevel;
import org.slavicmyths.kalin.KalinContent;
import org.slavicmyths.finist.KartausEncounter;

/** Original army reservation, placement, membership pruning and cleanup. The native public list remains authoritative. */
final class KalinArmyEncounter {
    private final KalinEntity boss;
    KalinArmyEncounter(KalinEntity boss){this.boss=boss;}
    void prune(ServerLevel w){boss.soldiers.removeIf(id->!(w.getEntity(id) instanceof KalinSoldier s)||!s.isAlive());}
    void clear(ServerLevel w){for(var id:new ArrayList<>(boss.soldiers)){var e=w.getEntity(id);if(e!=null)e.discard();}boss.soldiers.clear();}
 void summon(int mode){if(!(boss.level() instanceof ServerLevel w)||boss.surrendered())return;prune(w);int elites=mode==0?2+boss.getRandom().nextInt(2):mode==2?2:0;int commons=mode==1?6+boss.getRandom().nextInt(5):mode==2?6:0;
 int[][] points={{-26,-8},{26,-8},{-26,8},{26,8},{-8,26},{8,26}};for(int n=0;n<elites+commons&&boss.soldiers.size()<14;n++){boolean elite=n<elites;for(int attempt=0;attempt<12;attempt++){int index=elite?4+attempt%2:(n+attempt)%4;var q=points[index];var proposed=boss.origin().add(q[0]+(attempt/6)*2,0,q[1]+n%3*2);var at=KartausEncounter.ground(w,proposed,.85,2.3);if(at==null||boss.targets().stream().anyMatch(t->t.position().distanceToSqr(at)<25)||w.getEntitiesOfClass(KalinSoldier.class,new net.minecraft.world.phys.AABB(at.add(-1,0,-1),at.add(1,3,1))).size()>0)continue;var role=elite?KalinContent.ELITE:switch((n-elites)%5){case 1->KalinContent.ARCHER;case 2->KalinContent.SPEARMAN;case 3->KalinContent.SHIELD_BEARER;default->KalinContent.COMMON;};var s=role.get().create(w);if(s==null)continue;s.commander=boss.getUUID();s.moveTo(at);s.setTarget(boss.getTarget());if(w.addFreshEntity(s)){boss.soldiers.add(s.getUUID());s.playSound(KalinContent.sound(elite?"soldier_spawn_elite":"soldier_spawn_common"),.6F,1);}break;}}
 }
}
