package org.slavicmyths.content.runes;

import java.util.List;
import java.util.Arrays;

/** Pure admission policy; the mutable legacy ID adapter is supplied by the facade. */
public final class RuneSocketRules {
public static String installationReason(int count,int capacity,int sockets,List<String> installed,String id,boolean compatible,String[] acceptedIds){
  if(count!=1||capacity<=0)return "unsupported";
  if(!Arrays.asList(acceptedIds).contains(id))return "need_rune";if(!compatible)return "incompatible_rune";
  if(org.slavicmyths.content.runes.end.EndRuneRules.conflict(installed,id))return "v_occupied";
  if(org.slavicmyths.content.runes.tools.ToolRuneIdentityRules.conflict(installed,id))return "tool_family_occupied";
  if(RuneIdentityRules.iv(id)&&installed.stream().anyMatch(RuneIdentityRules::iv))return "iv_occupied";
  if(org.slavicmyths.content.runes.burningislands.MagmaRuneRules.conflict(installed,id))return "duplicate_rune";
  if(installed.contains(id)&&!RuneBalance.modern(id))return "duplicate_rune";
  return installed.size()>=Math.max(0,Math.min(sockets,capacity))?"socket_full":"";
 }
    private RuneSocketRules() {}
}
