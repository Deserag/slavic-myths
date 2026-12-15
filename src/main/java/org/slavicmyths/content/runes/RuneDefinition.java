package org.slavicmyths.content.runes;
import org.slavicmyths.content.runes.AdvancedRuneRules;
import org.slavicmyths.content.runes.AdvancedRunes;
import org.slavicmyths.content.runes.RareRuneRules;
import org.slavicmyths.content.runes.RareRunes;
import org.slavicmyths.content.runes.RitualRunes;
import org.slavicmyths.content.runes.RuneBalance;
import org.slavicmyths.content.runes.RuneRework;
import org.slavicmyths.content.runes.TrialRunes;
import org.slavicmyths.rpg.*;
import java.util.*;
import net.minecraft.network.chat.Component;
/** Existing rune parameters shared by gameplay, anvil and rune-item tooltips. */
public record RuneDefinition(String id,Map<String,Double> parameters,Set<String> categories) {
 public static final Map<String,RuneDefinition> ALL=new LinkedHashMap<>();
 static {RuneDefinitionBootstrap.populate0(ALL);}
 static {RuneDefinitionBootstrap.populate1(ALL);}
 static {RuneDefinitionBootstrap.populate2(ALL);}
 static {RuneDefinitionBootstrap.populate3(ALL);}
 static {RuneDefinitionBootstrap.populate4(ALL);}
 public static double n(String id,String key){return ALL.get(id).parameters.get(key);}
 public static int i(String id,String key){return (int)n(id,key);}
 public static float f(String id,String key){return (float)n(id,key);}

 public Component name(){return RunePresentation.name(this);}

 static {RuneDefinitionBootstrap.populate5(ALL);}
 public Component legacyEffect(){return RunePresentation.legacyEffect(this);}
 static {RuneDefinitionBootstrap.populate6(ALL);}
 public Component effect(){return RunePresentation.effect(this);}
 public List<Component> tooltip(){return RunePresentation.tooltip(this);}
 public Component compatible(){return RunePresentation.compatible(this);}
 static {for(String id:org.slavicmyths.content.runes.end.EndRuneRules.IDS)ALL.put(id,new RuneDefinition(id,Map.of(),Set.of()));}
 static {RuneDefinitionBootstrap.populate7(ALL);}
 static {RuneDefinitionBootstrap.populate8(ALL);}
 static {RuneDefinitionBootstrap.populate9(ALL);}
 static {RuneDefinitionBootstrap.populate10(ALL);}
 static {RuneDefinitionBootstrap.populate11(ALL);}
 static {RuneDefinitionBootstrap.populate12(ALL);}
 static {RuneDefinitionBootstrap.populate13(ALL);}
 static {RuneDefinitionBootstrap.populate14(ALL);for(String id:org.slavicmyths.marine.rewards.MarineRewardRunes.IDS)ALL.put(id,new RuneDefinition(id,Map.of(),Set.of()));}
}
