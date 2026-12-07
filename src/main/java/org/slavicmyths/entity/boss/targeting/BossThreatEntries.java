package org.slavicmyths.entity.boss.targeting;
import org.slavicmyths.entity.boss.targeting.BossThreatLedger.Threat;

/** Mutates the existing per-target score using its native game clock. */
final class BossThreatEntries {
 private BossThreatEntries(){}
 static void decay(Threat t,long now){t.score=BossThreatScoring.decay(t.score,now,t.last);t.last=now;}
}
