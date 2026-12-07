package org.slavicmyths.entity.boss.seasonal.dozhinnik.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.dozhinnik.DozhinnikRules;
import static org.slavicmyths.dozhinnik.DozhinnikRules.*;

/** Ordered skill selection; native phase counters and random source remain on the boss. */
public final class DozhinnikAttackSelection {
    private DozhinnikAttackSelection() {}
    public static Skill choose(Monster owner,Player p,IntSupplier form,int lastSkill,IntSupplier nextPhase,IntUnaryOperator randomIndex) {
  boolean airborne=air(p.getY()-owner.getY(),p.isFallFlying()||p.getAbilities().flying);
  if(airborne&&form.getAsInt()>1){Skill sky=form.getAsInt()==2?Skill.SKY_GRAB:Skill.SKY_HARVEST;return owner.distanceTo(p)<=sky.reach?sky:Skill.NONE;}
  if(form.getAsInt()==1&&airborne)return owner.distanceTo(p)<=Skill.ROOT_TRAP.reach?Skill.ROOT_TRAP:Skill.NONE;
  double d=flat(p.position().subtract(owner.position())).length();
  var options=new ArrayList<Skill>();
  for(Skill s:Skill.values())if(s.available(form.getAsInt())&&!s.aerial()&&s.id!=lastSkill&&d<=s.reach)options.add(s);
  if(options.isEmpty())for(Skill s:Skill.values())if(s.available(form.getAsInt())&&!s.aerial()&&d<=s.reach)options.add(s);
  if(options.isEmpty())return Skill.NONE;
  if(form.getAsInt()==3)return options.get(Math.floorMod(nextPhase.getAsInt(),options.size()));
  return options.get(randomIndex.applyAsInt(options.size()));
    }
    private static Vec3 flat(Vec3 v){return new Vec3(v.x,0,v.z);}
}
