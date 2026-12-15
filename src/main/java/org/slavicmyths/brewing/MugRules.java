package org.slavicmyths.brewing;
import java.util.List;

/** Shared material and serving rules, independent of Minecraft registries. */
public final class MugRules {
 public static final List<String> MUGS=List.of("wooden_mug","birch_mug","dark_oak_mug","acacia_mug","spruce_mug","cherry_mug","oak_mug");
 public static String vessel(String id,String kind){
  return switch(kind){
   case "BEER"->"wooden_mug";
   case "MEAD"->"birch_mug";
   case "WINE"->"dark_oak_mug";
   case "CIDER"->"acacia_mug";
   case "KVASS"->"spruce_mug";
   case "SOFT"->id.endsWith("_mors")?"cherry_mug":"oak_mug";
   default->switch(id){case "mead"->"birch_mug";case "apple_cider","apple_juice"->"acacia_mug";case "kvass"->"spruce_mug";case "berry_mors"->"cherry_mug";default->"wooden_mug";};
  };
 }
 public static boolean accepts(String beverage,String kind,String container){
  String expected=vessel(beverage,kind);
  return expected.equals(container)||container.equals("dark_bottle")&&expected.equals("birch_mug")||beverage.equals("spoiled_brew")&&MUGS.contains(container);
 }
 public static int pourCount(String beverage,String kind,String container,boolean pitcherAllowed,int servings){
  return servings<=0?0:container.equals("ceramic_pitcher")&&pitcherAllowed?Math.min(4,servings):accepts(beverage,kind,container)?1:0;
 }
 private MugRules(){}
}
