package org.slavicmyths.brewing;

public final class MugRulesCheck {
 public static void main(String[] args) {
  String[][] drinks={{"light_beer","","wooden_mug"},{"bogatyr_beer","BEER","wooden_mug"},{"mead","","birch_mug"},{"firebird_mead","MEAD","birch_mug"},{"berry_wine","WINE","dark_oak_mug"},{"cranberry_liqueur","WINE","dark_oak_mug"},{"apple_juice","","acacia_mug"},{"apple_cider","","acacia_mug"},{"fire_cider","CIDER","acacia_mug"},{"kvass","","spruce_mug"},{"honey_kvass","KVASS","spruce_mug"},{"berry_mors","","cherry_mug"},{"raspberry_mors","SOFT","cherry_mug"},{"sbiten","SOFT","oak_mug"},{"herbal_tea","SOFT","oak_mug"}};
  int count=0;
  for(var d:drinks){
   if(!MugRules.vessel(d[0],d[1]).equals(d[2]))throw new AssertionError(d[0]);
   count++;
   for(String m:MugRules.MUGS)for(int remaining=0;remaining<=8;remaining++){
    int expected=m.equals(d[2])&&remaining>0?1:0;
    if(MugRules.pourCount(d[0],d[1],m,true,remaining)!=expected)throw new AssertionError(d[0]+" "+m);
    count++;
   }
   for(int remaining=0;remaining<=8;remaining++){
    if(MugRules.pourCount(d[0],d[1],"ceramic_pitcher",true,remaining)!=Math.min(4,remaining))throw new AssertionError("pitcher");
    if(MugRules.pourCount(d[0],d[1],"ceramic_pitcher",false,remaining)!=0)throw new AssertionError("locked pitcher");
    if(MugRules.pourCount(d[0],d[1],"dark_bottle",false,remaining)!=(d[2].equals("birch_mug")&&remaining>0?1:0))throw new AssertionError("legacy");
    count+=3;
   }
  }
  for(String m:MugRules.MUGS){if(!MugRules.accepts("spoiled_brew","",m))throw new AssertionError("spoiled");count++;}
  System.out.println("MugRules: "+count+" assertions passed");
 }
}
