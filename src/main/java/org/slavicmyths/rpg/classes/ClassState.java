package org.slavicmyths.rpg.classes;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.rpg.*;

/** Class 2.0 extends the existing persisted SlavicPaths compound; no second player store. */
public final class ClassState {
    public static final String KEY="Class2";
    public static final ResourceLocation HEALTH=id("class_health"),RESIST=id("class_resist"),SPEED=id("class_speed"),FLURRY=id("class_flurry");
    private static final Map<String,String> LEGACY=Map.ofEntries(Map.entry("drill","steadfast"),Map.entry("heavy_hand","lunge"),Map.entry("riposte","riposte"),Map.entry("shield_bash","shield_ram"),Map.entry("stance","temper"),Map.entry("sweep","flurry"),Map.entry("herbs","herbalism"),Map.entry("spirit_sense","spirit_sense"),Map.entry("charm_power","ward_power"),Map.entry("offering","binding_sign"),Map.entry("healing_brew","cleanse"),Map.entry("quiet_step","smoke"),Map.entry("light_step","light_step"),Map.entry("ambush","dirty_strike"),Map.entry("aim","steady_aim"),Map.entry("dodge","dash"),Map.entry("hunter","cold_blood"),Map.entry("precision","hunters_fervor"),Map.entry("sign_sense","spirit_sense"),Map.entry("rune_knowledge","herbalism"),Map.entry("spark","binding_sign"),Map.entry("staff_power","ward_power"),Map.entry("resonance","ward"),Map.entry("storm_sign","hex"));
    public static ResourceLocation id(String s){return ResourceLocation.fromNamespaceAndPath("slavicmyths",s);}
    public static long now(Player p){return p.getServer()==null?p.level().getGameTime():p.getServer().overworld().getGameTime();}
    public static CompoundTag data(Player p){var old=PathData.data(p);if(!old.contains(KEY,10))old.put(KEY,migrate(old,now(p)));var d=old.getCompound(KEY);if(d.getInt("Version")<3)d.putInt("Version",3);initialize(d);return d;}
    public static CompoundTag migrate(CompoundTag old,long now){
        var d=new CompoundTag();d.putInt("Version",2);d.putInt("Level",1);d.putInt("Points",1);d.putBoolean("Hud",true);d.put("Ranks",new CompoundTag());d.put("Cooldowns",new CompoundTag());d.put("LegacyPaths",old.copy());
        String original=old.getString("Main"),base=original.equals("koldun")?"vedun":original.equals("razboinik")?"okhotnik":original;if(ClassDefinitions.BASES.contains(base))d.putString("Base",base);
        if(original.equals("koldun")){d.putString("First","koldun");d.putInt("Level",ClassDefinitions.FIRST_LEVEL);d.putInt("Points",ClassDefinitions.FIRST_LEVEL);}
        int needed=1;var ranks=d.getCompound("Ranks");for(var e:LEGACY.entrySet())if(old.getCompound("Skills").getInt(e.getKey())>0){ranks.putInt(e.getValue(),1);var def=ClassDefinitions.SKILLS.get(e.getValue());if(def!=null&&def.base().equals(base))needed=Math.max(needed,def.level());}
        if(needed>d.getInt("Level")){d.putInt("Points",d.getInt("Points")+needed-d.getInt("Level"));d.putInt("Level",needed);}
        var active=new ArrayList<String>();for(String key:ClassDefinitions.SKILLS.keySet()){var def=ClassDefinitions.SKILLS.get(key);if(def.base().equals(base)&&ranks.getInt(key)>0){if(def.kind()==ClassDefinitions.Kind.ACTIVE&&active.size()<3)active.add(key);else if(def.kind()==ClassDefinitions.Kind.PASSIVE&&d.getString("Passive").isEmpty())d.putString("Passive",key);}}
        int selected=old.getInt("Active")-1;if(selected>=0&&selected<PathData.SKILLS.length){String mapped=LEGACY.get(PathData.SKILLS[selected]);if(mapped!=null&&ClassDefinitions.SKILLS.containsKey(mapped)&&ClassDefinitions.SKILLS.get(mapped).kind()==ClassDefinitions.Kind.ACTIVE&&ClassDefinitions.SKILLS.get(mapped).base().equals(base)){active.remove(mapped);active.add(0,mapped);}}
        for(int i=0;i<Math.min(3,active.size());i++)d.putString("Active"+i,active.get(i));
        for(var e:LEGACY.entrySet()){long until=old.getLong("CD_ability_"+e.getKey());if(until>now)d.getCompound("Cooldowns").putLong(e.getValue(),Math.max(until,d.getCompound("Cooldowns").getLong(e.getValue())));}
        int spent=0;for(var skill:ClassDefinitions.SKILLS.values())if(skill.base().equals(base))spent+=ranks.getInt(skill.id());d.putInt("Points",Math.max(0,d.getInt("Level")-spent));
        return d;
    }
    public static int rank(Player p,String id){var def=ClassDefinitions.SKILLS.get(id);var d=data(p);return def!=null&&def.base().equals(d.getString("Base"))&&available(d,id)?Math.max(0,Math.min(def.maxRank(),d.getCompound("Ranks").getInt(id))):0;}
    public static boolean trained(Player p,String id){return rank(p,id)>0;}
    public static boolean fixedSlots(CompoundTag d){return MageClasses.owns(d)||DruzhinnikClasses.owns(d)||HunterClasses.owns(d);}
    public static boolean secondPassive(CompoundTag d){if(fixedSlots(d))return true;var b=ClassDefinitions.BRANCHES.get(d.getString("Second"));return d.getInt("Level")>=25&&b!=null&&b.level()==25&&b.base().equals(d.getString("Base"))&&b.parent().equals(d.getString("First"));}
    public static int passiveRank(CompoundTag d,String id){var s=ClassDefinitions.SKILLS.get(id);return s!=null&&s.kind()==ClassDefinitions.Kind.PASSIVE&&s.base().equals(d.getString("Base"))&&available(d,id)&&(d.getString("Passive").equals(id)||secondPassive(d)&&d.getString("Passive2").equals(id))?Math.clamp(d.getCompound("Ranks").getInt(id),0,s.maxRank()):0;}
    public static int passive(Player p,String id){return passiveRank(data(p),id);}
    public static long remaining(Player p,String id){return Math.max(0,data(p).getCompound("Cooldowns").getLong(id)-now(p));}
    public static void cooldown(Player p,String id,int ticks){int duration=ClassEquipmentPolicy.cooldownDuration(p,id,ticks);if(p.getPersistentData().getLong("AcademyRewriteUntil")>now(p))duration=(int)Math.min(Integer.MAX_VALUE,Math.ceil(duration*1.25));data(p).getCompound("Cooldowns").putLong(id,now(p)+duration);}
    public static double branchMultiplier(Player p,String skill){return ClassBalance.branch(data(p),skill);}
    public static boolean branch(Player p,String id){var d=data(p);return fixedSlots(d)?ClassCatalog.onPath(d,id):d.getString("First").equals(id)||d.getString("Second").equals(id);}
    public static String blocker(CompoundTag d,String id){
        return blocker(d,id,false);
    }
    public static String blocker(CompoundTag d,String id,boolean creative){
        if(fixedSlots(d)){
            var skill=ClassDefinitions.SKILLS.get(id);
            if(skill==null||!skill.base().equals(d.getString("Base")))return "wrong_class";
            if(!available(d,id))return "branch_required";
            if(d.getCompound("Ranks").getInt(id)>=skill.maxRank())return "max_rank";
            if(!creative&&d.getInt("Level")<skill.level())return "level_required";
            return creative||d.getInt("Points")>0?"":"no_points";
        }
        var s=ClassDefinitions.SKILLS.get(id);return ClassLearningRules.blocker(d.getString("Base"),s,d.getCompound("Ranks").getInt(id),d.getInt("Level"),s==null?0:d.getCompound("Ranks").getInt(s.prerequisite()),s!=null&&(s.branch().isEmpty()||s.branch().equals(d.getString("First"))||s.branch().equals(d.getString("Second"))),d.getInt("Points"),creative);
    }
    public static boolean choose(ServerPlayer p,String base){
        var d=data(p);if(base.equals("razboinik"))base="okhotnik";String previous=d.getString("Base");
        if(!ClassDefinitions.BASES.contains(base)||!p.isAlive()||p.isSpectator()||previous.equals(base))return false;
        if(!previous.isEmpty()){
            if(!p.isCreative()||!ClassDefinitions.SELECTABLE_BASES.contains(base))return false;
            switchCreativePath(p,d,previous,base);
        }else {d.putString("Base",base);initialize(d);org.slavicmyths.progression.Knowledge.award(p,"own_path");}
        restore(p);sync(p);return true;
    }
    private static final List<String> PATH_FIELDS=List.of("Level","Xp","Points","First","Second","Third","Fourth","Ultimate",MageClasses.KEY,DruzhinnikClasses.CURRENT,DruzhinnikClasses.SCHEMA,"HunterClass","HunterSchema","Ranks","Cooldowns","Active0","Active1","Active2","Passive","Passive2","Trials");
    private static void switchCreativePath(ServerPlayer p,CompoundTag d,String previous,String next){
        MageCombat.clear(p);HunterCombat.clear(p);d.remove("WarriorCombat");d.remove("HunterCombat");ClassUltimateRuntime.clear(p);
        p.getAttribute(Attributes.ATTACK_SPEED).removeModifier(FLURRY);
        for(String key:Set.copyOf(p.getPersistentData().getAllKeys()))if(key.startsWith("Class")&&!key.equals("ClassRequestUntil"))p.getPersistentData().remove(key);
        if(!d.contains("CreativePaths",10))d.put("CreativePaths",new CompoundTag());
        var paths=d.getCompound("CreativePaths");if(paths.contains("razboinik",10)&&!paths.contains("okhotnik",10)){paths.put("okhotnik",paths.getCompound("razboinik").copy());paths.remove("razboinik");}var snapshot=new CompoundTag();
        for(String key:PATH_FIELDS){if(d.contains(key))snapshot.put(key,d.get(key).copy());d.remove(key);}
        paths.put(previous,snapshot);
        if(paths.contains(next,10)){var saved=paths.getCompound(next);for(String key:PATH_FIELDS)if(saved.contains(key))d.put(key,saved.get(key).copy());paths.remove(next);}
        else {d.putInt("Level",1);d.putLong("Xp",0);d.putInt("Points",1);d.put("Ranks",new CompoundTag());d.put("Cooldowns",new CompoundTag());}
        d.putString("Base",next);initialize(d);
    }
    public static boolean learn(ServerPlayer p,String id){if(!p.isAlive()||p.isSpectator())return false;var d=data(p);if(!blocker(d,id,p.isCreative()).isEmpty())return false;d.getCompound("Ranks").putInt(id,d.getCompound("Ranks").getInt(id)+1);d.putInt("Points",ClassLearningRules.pointsAfterLearning(d.getInt("Points"),p.isCreative()));restore(p);org.slavicmyths.progression.ClassAchievementHooks.learned(p,id);sync(p);return true;}
    public static boolean equip(ServerPlayer p,String id,int slot){
        if(!p.isAlive()||p.isSpectator())return false;var d=data(p);if(slot<0||slot>4||fixedSlots(d)&&slot==2||slot==4&&!secondPassive(d))return false;
        String key=slot==4?"Passive2":slot==3?"Passive":"Active"+slot;
        if(id.isEmpty()){d.remove(key);restore(p);sync(p);return true;}
        var def=ClassDefinitions.SKILLS.get(id);
        if(def==null||rank(p,id)==0||(slot>=3?def.kind()!=ClassDefinitions.Kind.PASSIVE:def.kind()!=ClassDefinitions.Kind.ACTIVE))return false;
        if(slot>=3&&d.getString(slot==3?"Passive2":"Passive").equals(id)){if(!fixedSlots(d))return false;d.remove(slot==3?"Passive2":"Passive");}
        if(slot<3)for(int i=0;i<3;i++)if(d.getString("Active"+i).equals(id))d.remove("Active"+i);
        d.putString(key,id);restore(p);org.slavicmyths.progression.ClassAchievementHooks.equipped(p);sync(p);return true;
    }
    public static boolean advance(ServerPlayer p,String id){
        var mageData=data(p);if(DruzhinnikClasses.owns(mageData)||HunterClasses.owns(mageData)){if(!p.isAlive()||p.isSpectator()||!ClassCatalog.canAdvance(mageData,id,p.isCreative()))return false;var target=ClassCatalog.node(mageData,id);HunterCombat.clear(p);ClassUltimateRuntime.clear(p);if(p.isCreative())creativeLevel(mageData,target.level());if(DruzhinnikClasses.owns(mageData))DruzhinnikClasses.select(mageData,DruzhinnikClasses.ALL.get(id));else HunterClasses.select(mageData,HunterClasses.ALL.get(id));restore(p);if(target.stage()==4)org.slavicmyths.progression.AdvancementMilestones.award(p,"class_iv");org.slavicmyths.progression.ClassAchievementHooks.promoted(p,target.stage());sync(p);return true;}if(MageClasses.owns(mageData)){if(!p.isAlive()||p.isSpectator()||!MageClasses.canAdvance(mageData,id,p.isCreative()))return false;var next=MageClasses.ALL.get(id);MageCombat.clear(p);if(p.isCreative())creativeLevel(mageData,next.level());MageClasses.select(mageData,next);restore(p);if(next.stage()==4)org.slavicmyths.progression.AdvancementMilestones.award(p,"class_iv");org.slavicmyths.progression.ClassAchievementHooks.promoted(p,next.stage());sync(p);return true;}
        var ultimate=ClassUltimates.ALL.get(id);if(ultimate!=null){var d=data(p);if(!p.isAlive()||p.isSpectator()||!d.getString("Third").isEmpty()||ClassUltimates.next(d)!=ultimate||(!p.isCreative()&&(d.getInt("Level")<ClassDefinitions.ULTIMATE_LEVEL||!ClassTrialService.completed(d,ultimate.parent()))))return false;if(p.isCreative())creativeLevel(d,ClassDefinitions.ULTIMATE_LEVEL);d.putString("Third",id);d.putString("Ultimate",ultimate.skill());org.slavicmyths.progression.AdvancementMilestones.award(p,"class_iv");sync(p);return true;}
        var b=ClassDefinitions.BRANCHES.get(id);var d=data(p);if(b==null||!b.base().equals(d.getString("Base"))||!p.isCreative()&&d.getInt("Level")<b.level())return false;
        String key=b.level()==ClassDefinitions.FIRST_LEVEL?"First":"Second",parent=b.level()==ClassDefinitions.FIRST_LEVEL?d.getString("Base"):d.getString("First");if(!d.getString(key).isEmpty()||!b.parent().equals(parent))return false;if(p.isCreative())creativeLevel(d,b.level());d.putString(key,id);restore(p);sync(p);return true;}
    /** Creative promotion raises the level floor without consuming XP or granting survival trial credit. */
    private static void creativeLevel(CompoundTag d,int minimum){if(d.getInt("Level")<minimum)d.putInt("Level",minimum);}
    public static void awardXp(ServerPlayer p,int amount){if(amount<=0||amount>ClassDefinitions.MAX_XP_GRANT||data(p).getString("Base").isEmpty())return;var d=data(p);long xp=d.getLong("Xp")+amount;int level=d.getInt("Level");while(level<ClassDefinitions.MAX_LEVEL&&xp>=ClassDefinitions.xpForLevel(level)){xp-=ClassDefinitions.xpForLevel(level++);d.putInt("Points",Math.min(10_000,d.getInt("Points")+1));}d.putInt("Level",level);d.putLong("Xp",Math.min(xp,ClassDefinitions.xpForLevel(level)));sync(p);}
    public static void restore(ServerPlayer p){
        modifier(p,Attributes.MAX_HEALTH,HEALTH,passive(p,"temper")==0?0:ClassDefinitions.SKILLS.get("temper").power(passive(p,"temper")),AttributeModifier.Operation.ADD_VALUE);
        modifier(p,Attributes.KNOCKBACK_RESISTANCE,RESIST,passive(p,"steadfast")==0?0:ClassDefinitions.SKILLS.get("steadfast").power(passive(p,"steadfast")),AttributeModifier.Operation.ADD_VALUE);
        modifier(p,Attributes.MOVEMENT_SPEED,SPEED,passive(p,"light_step")==0?0:ClassDefinitions.SKILLS.get("light_step").power(passive(p,"light_step")),AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        MageCombat.restore(p);DruzhinnikCombat.restore(p);HunterCombat.restore(p);ClassPassiveEvents.tick(p);p.setHealth(Math.min(p.getHealth(),p.getMaxHealth()));
    }
    private static void modifier(ServerPlayer p,net.minecraft.core.Holder<Attribute> attr,ResourceLocation id,double amount,AttributeModifier.Operation op){var instance=p.getAttribute(attr);if(instance==null)return;instance.removeModifier(id);if(amount>0)instance.addPermanentModifier(new AttributeModifier(id,amount,op));}
    public static void sync(ServerPlayer p){RpgNetwork.sync(p);}
    private static void initialize(CompoundTag d){
        boolean warrior=DruzhinnikClasses.owns(d)&&d.getInt(DruzhinnikClasses.SCHEMA)!=DruzhinnikClasses.VERSION;
        boolean hunter=(HunterClasses.owns(d)||d.getString("Base").equals("razboinik"))&&d.getInt("HunterSchema")!=1;
        if((warrior||hunter)&&!d.contains("LegacyClassBackup",10)){var snapshot=new CompoundTag();snapshot.putString("Base",d.getString("Base"));for(String key:PATH_FIELDS)if(d.contains(key))snapshot.put(key,d.get(key).copy());d.put("LegacyClassBackup",snapshot);}
        DruzhinnikClasses.initialize(d);HunterClasses.initialize(d);MageClasses.initialize(d);
    }
    public static boolean available(CompoundTag d,String id){if(fixedSlots(d)){var s=ClassDefinitions.SKILLS.get(id);var n=s==null?null:ClassCatalog.node(d,s.branch());return n!=null&&s.base().equals(d.getString("Base"))&&n.skills().contains(id)&&ClassCatalog.onPath(d,s.branch());}return !id.startsWith("druzhinnik_")&&!id.startsWith("hunter_")&&!id.startsWith("mage_skill_");}
    /** Only abilities of the chosen lineage can be used, even if a Creative switch retains old ranks. */
    public static void reconcileSlots(CompoundTag d){
        for(String key:List.of("Active0","Active1","Passive","Passive2")){
            String id=d.getString(key);if(!id.isEmpty()&&(!available(d,id)||d.getCompound("Ranks").getInt(id)<=0))d.remove(key);
        }
        d.remove("Active2");
    }
    public static String currentCombatClass(ServerPlayer p){var n=ClassCatalog.current(data(p));return n==null?"":n.id();}
    private ClassState(){}
}
