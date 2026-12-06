package org.slavicmyths.refactoring;
import java.util.*;
import org.slavicmyths.content.runes.RuneBalance;
/** Frozen pre-refactor policy; deliberately separate from the replacement to detect changed branch ordering. */
final class RuneLegacyAdmissionReference {
 static final List<String> TOOL=List.of("miner_iii","excavator_iii","farmer_iii","lumberjack_iii","miner_iv","excavator_iv","farmer_iv","lumberjack_iv");
 static String oldFamily(String id) { return TOOL.contains(id)?id.substring(0,id.lastIndexOf('_')):""; }
 static boolean oldTool(List<String> installed,String id) { return TOOL.contains(id)&&installed.stream().anyMatch(old->!old.equals(id)&&oldFamily(old).equals(oldFamily(id))); }
 static boolean oldIv(String id) { return id.equals("earth_lord_iv")||id.equals("veles_oath_iv"); }
 static boolean oldMagma(List<String> installed,String next) {
  return ("magma_1".equals(next)||"magma_2".equals(next))&&installed.stream().anyMatch(x->"magma_1".equals(x)||"magma_2".equals(x));
 }
 static String reason(int count,int capacity,int sockets,List<String> installed,String id,boolean compatible,String[] accepted) {
  if(count!=1||capacity<=0)return "unsupported";
  if(!Arrays.asList(accepted).contains(id))return "need_rune";if(!compatible)return "incompatible_rune";
  if(oldTool(installed,id))return "tool_family_occupied";
  if(oldIv(id)&&installed.stream().anyMatch(RuneLegacyAdmissionReference::oldIv))return "iv_occupied";
  if(oldMagma(installed,id))return "duplicate_rune";
  if(installed.contains(id)&&!RuneBalance.modern(id))return "duplicate_rune";
  return installed.size()>=Math.max(0,Math.min(sockets,capacity))?"socket_full":"";
 }
}
