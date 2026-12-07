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
  if(b instanceof org.slavicmyths.entity.boss.winter.icequeen.IceQueen q)return q.action()!=org.slavicmyths.entity.boss.winter.icequeen.IceQueen.IDLE;
  if(b instanceof org.slavicmyths.entity.creatures.spirits.LandSpiritEntity s&&s.morState()!=0)return s.morSkill()!=0;
  if(b instanceof org.slavicmyths.entity.boss.sisters.SisterBoss s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.sisters.LomeyaBoss s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.sisters.NeveyaBoss s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.sisters.ViyBoss s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.sisters.AgneyaBoss s)return s.attackPoseTicks(0)>=0;
  if(b instanceof org.slavicmyths.entity.boss.sisters.LedeyaBoss s)return s.attackTicks(0)>=0;
  if(b instanceof org.slavicmyths.entity.boss.nether.posad.PosadBoss s)return s.move()!=org.slavicmyths.entity.boss.nether.posad.PosadBoss.Move.IDLE;
  if(b instanceof org.slavicmyths.entity.boss.nether.ritual.NetherSummonBoss s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.marine.StratimBirdEntity s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.marine.OceanZmeyEntity s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.marine.DeepSeaSerpentEntity s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.marine.TsarPikeEntity s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.marine.PharaohkaEntity s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.marine.ZhelvaEntity s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.winter.morozko.Morozko s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.winter.karachun.Karachun s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.mor.morovoy.MorovoyFireZmey s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.bandits.NightingaleEntity s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.bogatyr.skim.SkimBeastEntity s)return s.action()!=org.slavicmyths.skim.SkimAction.IDLE;
  if(b instanceof org.slavicmyths.entity.boss.bogatyr.marinka.MarinkaEntity s)return s.action()!=org.slavicmyths.marinka.WitchAction.IDLE;
  if(b instanceof org.slavicmyths.entity.boss.bogatyr.finist.KartausEntity s)return s.action()!=org.slavicmyths.finist.FalconAction.IDLE;
  if(b instanceof org.slavicmyths.entity.boss.elemental.EarthSpirit s)return s.action()!=org.slavicmyths.earth.EarthRules.Action.IDLE;
  return false;
 }
 private BossAttackState() {}
}
