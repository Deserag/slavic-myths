import org.slavicmyths.pesigolovtsy.DogheadRules;
import org.slavicmyths.mor.MorRules;
public final class NaturalEncounterCheck {
 public static void main(String[] args) {
  long until=100+DogheadRules.APPROACH_TICKS;
  assert DogheadRules.approachProtected(100,until,16384);
  assert DogheadRules.approachProtected(1299,until,4096);
  assert !DogheadRules.approachProtected(100,until,16385);
  assert !DogheadRules.approachProtected(1300,until,4096);
  assert !DogheadRules.approachProtected(0,0,4096);
  assert !MorRules.natural(true,47999,25601,true,0);
  assert !MorRules.natural(true,48000,25600,true,0);
  assert MorRules.natural(true,48000,25601,true,23);
  assert !MorRules.natural(true,48000,25601,true,24);
  System.out.println("9 checks passed");
 }
}
