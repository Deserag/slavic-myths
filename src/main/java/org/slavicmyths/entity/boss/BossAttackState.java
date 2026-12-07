package org.slavicmyths.entity.boss;


import net.minecraft.world.entity.Mob;
import org.slavicmyths.entity.boss.marine.MarineAttackState;
import org.slavicmyths.entity.boss.sisters.SistersAttackState;
import org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttackState;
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
  var sisters=SistersAttackState.read(b);
  if(sisters!=LegacyAttackStatus.UNHANDLED)return sisters==LegacyAttackStatus.ATTACKING;
  if(b instanceof org.slavicmyths.entity.boss.nether.posad.PosadBoss s)return s.move()!=org.slavicmyths.entity.boss.nether.posad.PosadBoss.Move.IDLE;
  if(b instanceof org.slavicmyths.entity.boss.nether.ritual.NetherSummonBoss s)return s.action()!=0;
  var marine=MarineAttackState.read(b);
  if(marine!=LegacyAttackStatus.UNHANDLED)return marine==LegacyAttackStatus.ATTACKING;
  if(b instanceof org.slavicmyths.entity.boss.winter.morozko.Morozko s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.winter.karachun.Karachun s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.mor.morovoy.MorovoyFireZmey s)return s.action()!=0;
  if(b instanceof org.slavicmyths.entity.boss.bandits.NightingaleEntity s)return s.action()!=0;
  var bogatyr=BogatyrAttackState.read(b);
  if(bogatyr!=LegacyAttackStatus.UNHANDLED)return bogatyr==LegacyAttackStatus.ATTACKING;
  if(b instanceof org.slavicmyths.entity.boss.elemental.EarthSpirit s)return s.action()!=org.slavicmyths.earth.EarthRules.Action.IDLE;
  return false;
 }
 private BossAttackState() {}
}
