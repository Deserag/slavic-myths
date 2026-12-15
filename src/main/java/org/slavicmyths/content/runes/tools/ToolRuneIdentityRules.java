package org.slavicmyths.content.runes.tools;
import java.util.List;

/** Pure family/tier identity and admission; spatial geometry keeps its existing adapter. */
public final class ToolRuneIdentityRules {
 private static final List<String> IDS=org.slavicmyths.content.runes.RuneFamilyDefinitions.TOOLRUNERULES_IDS;
public static boolean tool(String id){return IDS.contains(id)||org.slavicmyths.content.runes.end.EndRuneRules.tool(id);}
public static String family(String id){return tool(id)?id.substring(0,id.lastIndexOf('_')):"";}
public static int tier(String id){return tool(id)?id.endsWith("_v")?5:id.endsWith("_iv")?4:3:0;}
public static int tier(List<String> ids,String family){return org.slavicmyths.content.runes.end.EndRuneRules.tool(family+"_v")&&ids.contains(family+"_v")?5:ids.contains(family+"_iv")?4:ids.contains(family+"_iii")?3:0;}
public static boolean conflict(List<String> installed,String id){return tool(id)&&installed.stream().anyMatch(old->!old.equals(id)&&family(old).equals(family(id)));}
 private ToolRuneIdentityRules() {}
}
