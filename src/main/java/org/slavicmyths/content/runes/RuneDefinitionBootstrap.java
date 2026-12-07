package org.slavicmyths.content.runes;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Ordered compatibility registry population; original class-initializer positions remain authoritative. */
final class RuneDefinitionBootstrap {
static void populate0(Map<String,RuneDefinition> entries) {for(var d:LegacyRuneDefinitions.DEFINITIONS.stream().map(d->new RuneDefinition(d.id(),d.parameters(),d.categories())).toList())entries.put(d.id(),d);}
static void populate1(Map<String,RuneDefinition> entries) {for(String id:AdvancedRuneRules.IDS)entries.put(id,new RuneDefinition(id,Map.of(),Set.of()));}
static void populate2(Map<String,RuneDefinition> entries) {entries.put(RuneIds.EARTH_LORD_IV,new RuneDefinition(RuneIds.EARTH_LORD_IV,Map.of(),Set.of("sword","dagger","spear","heavy","whip")));}
static void populate3(Map<String,RuneDefinition> entries) {entries.put(RuneIds.WANING,new RuneDefinition(RuneIds.WANING,Map.of(),Set.of("sword","dagger","spear","heavy","staff","bow","whip")));entries.put(RuneIds.FROST_RESISTANCE,new RuneDefinition(RuneIds.FROST_RESISTANCE,Map.of(),Set.of()));entries.put(RuneIds.FROST,new RuneDefinition(RuneIds.FROST,Map.of(),Set.of("sword","dagger","spear","heavy","staff","bow","whip")));}
static void populate4(Map<String,RuneDefinition> entries) {for(String id:List.of(RuneIds.MOROVA_LINGERING,RuneIds.TRIZNA_EMBER_WARD,RuneIds.NAVYA_ROOTS,RuneIds.UNPAID_DEBT,RuneIds.BEAST_HUNGER,RuneIds.CRUSHING_PRESSURE,RuneIds.ICY_FEVER,RuneIds.FIERY_RETRIBUTION,RuneIds.SILENCE,RuneIds.FRACTURE,RuneIds.DEADLY_HARVEST,RuneIds.CURSED_GAZE,RuneIds.ETERNAL_FLAME,RuneIds.ELEMENTAL_UNION,RuneIds.UNYIELDING,RuneIds.TRIAL_HEALTH,RuneIds.TRIAL_GUARD,RuneIds.TRIAL_MIGHT,RuneIds.TRIAL_RECOVERY,RuneIds.TRIAL_TEMPERING,RuneIds.TRIAL_VITALITY,RuneIds.TRIAL_BLOOD,RuneIds.TRIAL_FIRE,RuneIds.TRIAL_ICE,RuneIds.TRIAL_TOXIN,RuneIds.TRIAL_MOR,RuneIds.TRIAL_FOCUS,RuneIds.TRIAL_LACERATION,RuneIds.TRIAL_FROSTBITE,RuneIds.TRIAL_POISON,RuneIds.TRIAL_STAGGER,RuneIds.TRIAL_THUNDER,RuneIds.TRIAL_IGNITION,RuneIds.TRIAL_MASTERY,RuneIds.TRIAL_FORTRESS,RuneIds.TRIAL_STEEL,RuneIds.TRIAL_ECHO,RuneIds.TRIAL_TITAN,RuneIds.TRIAL_BASTION,RuneIds.TRIAL_ELEMENTS,RuneIds.TRIAL_TIME,RuneIds.TRIAL_DOOM,RuneIds.TRIAL_IMMORTAL))entries.put(id,new RuneDefinition(id,Map.of(),Set.of()));}
static void populate5(Map<String,RuneDefinition> entries) {entries.put(RuneIds.MOR_BREATH,new RuneDefinition(RuneIds.MOR_BREATH,Map.of(),Set.of("sword","dagger","spear","heavy","staff","whip")));entries.put(RuneIds.DRAGON_FLAME,new RuneDefinition(RuneIds.DRAGON_FLAME,Map.of(),Set.of("sword","dagger","spear","heavy","whip")));entries.put(RuneIds.STORM_STRIKE,new RuneDefinition(RuneIds.STORM_STRIKE,Map.of(),Set.of("bow")));}
static void populate6(Map<String,RuneDefinition> entries) {for(String id:org.slavicmyths.content.runes.tools.ToolRuneRules.IDS)entries.put(id,new RuneDefinition(id,Map.of(),Set.of()));}
static void populate7(Map<String,RuneDefinition> entries) {for(var d:RuneBalance.DEFINITIONS)if(!entries.containsKey(d.id()))entries.put(d.id(),new RuneDefinition(d.id(),Map.of(),Set.of()));}
static void populate8(Map<String,RuneDefinition> entries) {for(String id:RareRuneRules.IDS)entries.put(id,new RuneDefinition(id,Map.of(),Set.of()));}
static void populate9(Map<String,RuneDefinition> entries) {for(String id:List.of(RuneIds.STOMP,RuneIds.DISPELLING,RuneIds.PURSUIT,RuneIds.SUPPRESSION,RuneIds.BATTLE_LINE))entries.put(id,new RuneDefinition(id,Map.of(),Set.of()));}
static void populate10(Map<String,RuneDefinition> entries) {entries.put(RuneIds.SHADOW_FACE,new RuneDefinition(RuneIds.SHADOW_FACE,Map.of(),Set.of("armor")));}
static void populate11(Map<String,RuneDefinition> entries) {entries.put(RuneIds.ASH_MANTLE,new RuneDefinition(RuneIds.ASH_MANTLE,Map.of(),Set.of("armor")));}
static void populate12(Map<String,RuneDefinition> entries) {for(String id:List.of(RuneIds.MAGMA_1,RuneIds.MAGMA_2))entries.put(id,new RuneDefinition(id,Map.of(),Set.of("armor")));}
static void populate13(Map<String,RuneDefinition> entries) {entries.put(RuneIds.TREMOR_III,new RuneDefinition(RuneIds.TREMOR_III,Map.of(),Set.of("sword","dagger","spear","heavy","staff","bow","whip")));}
static void populate14(Map<String,RuneDefinition> entries) {for(String id:org.slavicmyths.content.runes.marine.MarineRuneDefinition.IDS)entries.put(id,new RuneDefinition(id,Map.of(),org.slavicmyths.content.runes.marine.MarineRuneDefinition.LEGACY_CATEGORIES));}
 private RuneDefinitionBootstrap() {}
}
