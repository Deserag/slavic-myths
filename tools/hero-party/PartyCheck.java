import java.util.*;
import org.slavicmyths.skim.HeroParty;
/** Run with -ea and the production HeroParty class on the class path. */
public final class PartyCheck {
 public static void main(String[] args) {
 if(!PartyCheck.class.desiredAssertionStatus())throw new IllegalStateException("Enable assertions with -ea");
 var ids=List.of("ilya_muromets","dobrynya_nikitich","alyosha_popovich","finist");
 int cases=0;
 for(int mask=0;mask<16;mask++){
  var group=new ArrayList<String>(); for(int i=0;i<4;i++)if((mask>>i&1)!=0)group.add(ids.get(i));
  for(var who:ids)for(boolean poloz:List.of(false,true)){
   boolean expected=!group.contains(who)&&(group.size()<2||poloz&&group.size()==2&&(mask|(1<<ids.indexOf(who)))==7);
   assert HeroParty.accepts(group,who,poloz)==expected;
   cases++;
  }
  for(var a:ids)for(var b:ids){
   var pair=HeroParty.orderedPair(group,a,b);
   if(group.size()!=2)assert pair.isEmpty();else{
    assert pair.size()==2&&pair.containsAll(group);
    if(!a.equals(b)&&group.containsAll(List.of(a,b)))assert pair.equals(List.of(a,b));else assert pair.equals(group);
   }
   cases++;
  }
 }
 System.out.println(cases+" party tests passed");
 }
}
