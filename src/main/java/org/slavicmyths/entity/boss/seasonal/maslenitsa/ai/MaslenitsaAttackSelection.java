package org.slavicmyths.entity.boss.seasonal.maslenitsa.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.maslenitsa.MaslenitsaRules;
import static org.slavicmyths.maslenitsa.MaslenitsaRules.*;

/** Ordered skill selection; native phase counters and random source remain on the boss. */
public final class MaslenitsaAttackSelection {
    private MaslenitsaAttackSelection() {}
    public static Skill choose(Monster owner,Player target,IntSupplier form,int lastSkill,IntSupplier nextThird,IntUnaryOperator randomIndex) {
  double distance=horizontal(owner.position(),target.position()),vertical=target.getY()-owner.getY(),range=owner.position().add(0,3.8,0).distanceTo(target.getBoundingBox().getCenter());
  boolean air=MaslenitsaRules.airTarget(vertical,target.isFallFlying()||target.getAbilities().flying);
  if(form.getAsInt()==3&&range<=48){
   // Deterministic exclusive cycle: phase III cannot silently repeat phase II.
   for(int k=0;k<4;k++){Skill s=MaslenitsaRules.thirdSkill(nextThird.getAsInt());if(range<=s.reach)return s;}
  }
  if(air){Skill s=form.getAsInt()==1?Skill.SKY_RIBBON:Skill.SKY_NOTE;return range<=s.reach?s:Skill.NONE;}
  List<Skill> choices=new ArrayList<>();
  for(Skill s:Skill.values())if(s.allowed(form.getAsInt())&&!s.aerial()&&distance<=s.reach&&s.id!=lastSkill){
   if(s==Skill.CHORD&&distance>10||s==Skill.RING&&distance>16)continue;
   choices.add(s);
  }
  if(choices.isEmpty())for(Skill s:Skill.values())if(s.allowed(form.getAsInt())&&!s.aerial()&&distance<=s.reach)choices.add(s);
  if(choices.isEmpty()&&range<=48&&form.getAsInt()>1)return Skill.SKY_NOTE;
  return choices.isEmpty()?Skill.NONE:choices.get(randomIndex.applyAsInt(choices.size()));
    }
    private static double horizontal(Vec3 a,Vec3 b){return Math.hypot(a.x-b.x,a.z-b.z);}
}
