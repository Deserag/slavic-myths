package org.slavicmyths.entity.boss.seasonal.kupala.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.kupala.KupalaRules;
import static org.slavicmyths.kupala.KupalaRules.*;

/** Ordered skill selection; native phase counters and random source remain on the boss. */
public final class KupalaAttackSelection {
    private KupalaAttackSelection() {}
    private static final Skill[] THIRD={Skill.WHIRLWIND,Skill.SIX_BLADES,Skill.DUAL_FALL,Skill.UNITY};
    public static Skill choose(Monster owner,Player p,IntSupplier form,int lastSkill,int parryCooldown,Predicate<Player> rangedRecently,Supplier<Float> randomFloat,IntSupplier nextThird,IntUnaryOperator randomIndex) {
  double dist=owner.distanceTo(p);boolean air=airTarget(p.getY()-owner.getY(),p.isFallFlying()||p.getAbilities().flying);
  if(air&&dist<=TARGET_RANGE)return form.getAsInt()==3?Skill.SKY_PURSUIT:Skill.SKY_CUT;
  if(!air&&rangedRecently.test(p)&&dist>=8&&dist<=20&&parryCooldown==0&&randomFloat.get()<.24F)return Skill.PARRY;
  if(!air&&rangedRecently.test(p)&&dist>6&&dist<=22)return Skill.HUNT;
  if(dist>5.5){
   if(!air&&dist<=12)return form.getAsInt()>=2&&lastSkill!=Skill.DOUBLE_DASH.id?Skill.DOUBLE_DASH:Skill.LUNGE;
   return Skill.NONE;
  }
  if(form.getAsInt()==3)return THIRD[Math.floorMod(nextThird.getAsInt(),THIRD.length)];
  List<Skill> choices=new ArrayList<>(List.of(Skill.FIRE_SWEEP,Skill.WATER_LOW,Skill.CROSS,Skill.LUNGE));
  if(form.getAsInt()==2){choices.add(Skill.DANCE);choices.add(Skill.FIRE_WHEEL);if(parryCooldown==0)choices.add(Skill.WATER_COUNTER);choices.add(Skill.DOUBLE_DASH);}
  choices.removeIf(s->s.id==lastSkill);return choices.get(randomIndex.applyAsInt(choices.size()));
    }
}
