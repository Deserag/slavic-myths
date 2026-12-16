import java.util.*;
import org.slavicmyths.content.weapons.academy.*;
public final class AcademyRewardModeOffline {
 private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[] args){
  check(AcademyRewardMode.values().length==13,"mode count");
  var icons=new HashSet<String>();var keys=new HashSet<String>();var ids=new HashSet<String>();
  for(var spec:AcademyWeaponSpec.values()){
   check(ids.add(spec.id()),"unique weapon");
   check(AcademyRewardMode.initial(spec.id())==spec.initial,"initial");
  }
  check(ids.size()==6,"six weapons");
  for(var mode:AcademyRewardMode.values()){
   check(mode.skills().size()==4,"four actions "+mode);
   for(int i=0;i<4;i++){
    var s=mode.skill(i);var hud=mode.hud().get(i);
    if(AcademyRewardMode.RING_MODES.contains(mode)&&i==1){check(s.icon().equals("ring_switch")&&s.key().equals("AcademyRingSwitch")&&s.damage()==0&&s.cooldownTicks()==300,"shared ring transform");icons.add(s.icon());keys.add(s.key());}else if(AcademyRewardMode.ARMOR_MODES.contains(mode)&&i==3){check(s.icon().equals("armor_switch")&&s.key().equals("AcademyArmorSwitch")&&s.cooldownTicks()==100,"shared armor transform");icons.add(s.icon());keys.add(s.key());}else check(icons.add(s.icon())&&keys.add(s.key()),"unique skill "+s.icon());
    check(s.damage()>=0&&s.cooldownTicks()>0,"valid skill "+s.icon());
    check(hud.icon().equals("academy/"+s.icon())&&hud.label().equals(new String[]{"L","R","S+L","S+R"}[i]),"HUD binding");
    check(hud.cooldown().keys().equals(List.of(s.key())),"HUD cooldown binding");
   }
  }
  check(icons.size()==46,"46 unique skills in 52 action slots");
  for(var from:AcademyRewardMode.RING_MODES){
   var next=new HashSet<AcademyRewardMode>();
   for(int roll=0;roll<5;roll++){var to=AcademyRewardMode.nextRing(from,roll);check(to!=from&&next.add(to),"no repeat, unbiased alternatives");}
   check(next.size()==5,"five alternatives");
  }
  check(AcademyRewardMode.nextArmor(AcademyRewardMode.CREATOR)==AcademyRewardMode.DEVOURER,"devourer");
  check(AcademyRewardMode.nextArmor(AcademyRewardMode.DEVOURER)==AcademyRewardMode.CREATOR,"creator");
  System.out.println("Academy reward metadata PASS: 6 weapons, 13 modes, 46 unique skills, 52 action slots, 30 ring transitions");
 }
}
