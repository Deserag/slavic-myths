package org.slavicmyths.entity.boss;

import org.slavicmyths.entity.boss.marine.DeepSeaSerpentEntity;
import org.slavicmyths.entity.boss.marine.OceanZmeyEntity;
import org.slavicmyths.entity.boss.marine.PharaohkaEntity;
import org.slavicmyths.entity.boss.marine.StratimBirdEntity;
import org.slavicmyths.entity.boss.marine.TsarPikeEntity;
import org.slavicmyths.entity.boss.marine.ZhelvaEntity;

import net.minecraft.world.entity.Mob;
import org.slavicmyths.entity.boss.targeting.LivingThreatBoss;

/** Compatibility adapters for bosses that do not yet implement the common threat contract.
 * Order matters: the explicit contract takes precedence over swing and legacy action state.
 */
public final class BossAttackState {
 public static boolean attacking(Mob b){
  if(b instanceof LivingThreatBoss s)return s.threatAttackLocked();
  if(b.swinging)return true;
  if(b instanceof org.slavicmyths.icequeen.IceQueen q)return q.action()!=org.slavicmyths.icequeen.IceQueen.IDLE;
  if(b instanceof org.slavicmyths.entity.creatures.spirits.LandSpiritEntity s&&s.morState()!=0)return s.morSkill()!=0;
  if(b instanceof org.slavicmyths.sisters.SisterBoss s)return s.action()!=0;
  if(b instanceof org.slavicmyths.sisters.LomeyaBoss s)return s.action()!=0;
  if(b instanceof org.slavicmyths.sisters.NeveyaBoss s)return s.action()!=0;
  if(b instanceof org.slavicmyths.sisters.ViyBoss s)return s.action()!=0;
  if(b instanceof org.slavicmyths.sisters.AgneyaBoss s)return s.attackPoseTicks(0)>=0;
  if(b instanceof org.slavicmyths.sisters.LedeyaBoss s)return s.attackTicks(0)>=0;
  if(b instanceof org.slavicmyths.posad.boss.PosadBoss s)return s.move()!=org.slavicmyths.posad.boss.PosadBoss.Move.IDLE;
  if(b instanceof org.slavicmyths.netherboss.NetherSummonBoss s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.marine.StratimBirdEntity s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.marine.OceanZmeyEntity s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.marine.DeepSeaSerpentEntity s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.marine.TsarPikeEntity s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.marine.PharaohkaEntity s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.marine.ZhelvaEntity s)return s.action()!=0;
  if(b instanceof org.slavicmyths.morozko.Morozko s)return s.action()!=0;
  if(b instanceof org.slavicmyths.karachun.Karachun s)return s.action()!=0;
  if(b instanceof org.slavicmyths.morovoy.MorovoyFireZmey s)return s.action()!=0;
  if(b instanceof org.slavicmyths.bandit.NightingaleEntity s)return s.action()!=0;
  if(b instanceof org.slavicmyths.skim.SkimBeastEntity s)return s.action()!=org.slavicmyths.skim.SkimAction.IDLE;
  if(b instanceof org.slavicmyths.marinka.MarinkaEntity s)return s.action()!=org.slavicmyths.marinka.WitchAction.IDLE;
  if(b instanceof org.slavicmyths.finist.KartausEntity s)return s.action()!=org.slavicmyths.finist.FalconAction.IDLE;
  if(b instanceof org.slavicmyths.earth.EarthSpirit s)return s.action()!=org.slavicmyths.earth.EarthRules.Action.IDLE;
  return false;
 }
 private BossAttackState() {}
}
