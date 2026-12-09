package org.slavicmyths.rpg.classes;

import java.util.*;
import net.minecraft.nbt.CompoundTag;

/** Five-stage, binary mage path; current class grants two active and two passive skills.
 * The design names still requiring source-chat reconciliation are documented in the catalog.
 */
public final class MageClasses {
    public static final String BASE="mage", KEY="MageClass";
    public record Skill(String id,String mechanic,boolean active,int cooldown,int duration,double range,double power,double chance,int count) {}
    public record Node(String id,String parent,int stage,int level,int health,List<Skill> skills) {
        public Node { skills=List.copyOf(skills); }
    }
    public static final Map<String,Node> ALL;
    public static final Map<String,Skill> SKILLS;
    static {
        var m=new LinkedHashMap<String,Node>();
        add(m,"mage","",1,1,0,new Skill("mage_skill_mage_a","fire",true,160,80,18D,5D,0D,1),new Skill("mage_skill_mage_b","rune_slow",true,320,100,12D,2D,0D,1),new Skill("mage_skill_mage_p","cooldown",false,0,0,0D,0.06D,1D,0),new Skill("mage_skill_mage_q","spell_power",false,0,0,0D,0.08D,1D,0));
        add(m,"mage_spellcaster","mage",2,10,2,new Skill("mage_skill_spellcaster_a","rune_stone",true,400,100,14D,3D,0D,1),new Skill("mage_skill_spellcaster_b","ice",true,180,80,20D,7D,0D,1),new Skill("mage_skill_spellcaster_p","rune_duration",false,0,0,0D,0.12D,1D,0),new Skill("mage_skill_spellcaster_q","spell_power",false,0,0,0D,0.12D,1D,0));
        add(m,"mage_enchanter","mage",2,10,2,new Skill("mage_skill_enchanter_a","animal",true,640,400,12D,4D,0D,1),new Skill("mage_skill_enchanter_b","enchant",true,480,200,0D,0.15D,0D,1),new Skill("mage_skill_enchanter_p","defense",false,0,0,0D,0.08D,1D,0),new Skill("mage_skill_enchanter_q","summon_power",false,0,0,0D,0.12D,1D,0));
        add(m,"mage_hexer","mage_spellcaster",3,25,2,new Skill("mage_skill_hexer_a","rune_mor",true,480,140,15D,4D,0D,1),new Skill("mage_skill_hexer_b","rune_field",true,680,160,16D,4D,0D,7),new Skill("mage_skill_hexer_p","mor_hit",false,0,120,0D,1D,0.22D,0),new Skill("mage_skill_hexer_q","rune_duration",false,0,0,0D,0.2D,1D,0));
        add(m,"mage_elementalist","mage_spellcaster",3,25,2,new Skill("mage_skill_elementalist_a","water",true,200,60,20D,9D,0D,1),new Skill("mage_skill_elementalist_b","chain",true,440,0,18D,10D,0D,3),new Skill("mage_skill_elementalist_p","spell_power",false,0,0,0D,0.16D,1D,0),new Skill("mage_skill_elementalist_q","extra_strike",false,0,0,0D,0.25D,0.16D,0));
        add(m,"mage_summoner","mage_enchanter",3,25,4,new Skill("mage_skill_summoner_a","monster",true,760,480,14D,6D,0D,1),new Skill("mage_skill_summoner_b","animal",true,840,480,14D,5D,0D,2),new Skill("mage_skill_summoner_p","summon_power",false,0,0,0D,0.2D,1D,0),new Skill("mage_skill_summoner_q","summon_duration",false,0,0,0D,0.2D,1D,0));
        add(m,"mage_magic_guard","mage_enchanter",3,25,4,new Skill("mage_skill_magic_guard_a","blade",true,160,0,18D,9D,0D,1),new Skill("mage_skill_magic_guard_b","armor",true,560,240,0D,0.2D,0D,1),new Skill("mage_skill_magic_guard_p","extra_strike",false,0,0,0D,0.35D,0.2D,0),new Skill("mage_skill_magic_guard_q","attack_speed",false,0,0,0D,0.08D,1D,0));
        add(m,"mage_curse_master","mage_hexer",4,40,4,new Skill("mage_skill_curse_master_a","rune_weak",true,600,200,18D,5D,0D,2),new Skill("mage_skill_curse_master_b","rune_mor",true,760,200,18D,5D,0D,3),new Skill("mage_skill_curse_master_p","mor_hit",false,0,160,0D,1D,0.32D,0),new Skill("mage_skill_curse_master_q","spell_power",false,0,0,0D,0.22D,1D,0));
        add(m,"mage_mirage","mage_hexer",4,40,4,new Skill("mage_skill_mirage_a","clone",true,900,320,16D,7D,0D,1),new Skill("mage_skill_mirage_b","veil",true,640,160,0D,0.25D,0D,1),new Skill("mage_skill_mirage_p","dodge",false,0,0,0D,1D,0.12D,0),new Skill("mage_skill_mirage_q","extra_strike",false,0,0,0D,0.45D,0.22D,0));
        add(m,"mage_storm","mage_elementalist",4,40,4,new Skill("mage_skill_storm_a","chain",true,560,0,24D,13D,0D,4),new Skill("mage_skill_storm_b","storm",true,1100,320,18D,10D,0D,4),new Skill("mage_skill_storm_p","lightning_hit",false,0,0,0D,6D,0.25D,0),new Skill("mage_skill_storm_q","spell_power",false,0,0,0D,0.22D,1D,0));
        add(m,"mage_death_mage","mage_elementalist",4,40,4,new Skill("mage_skill_death_mage_a","meteor",true,1200,40,24D,24D,0D,1),new Skill("mage_skill_death_mage_b","drain",true,560,0,18D,15D,0D,1),new Skill("mage_skill_death_mage_p","spell_power",false,0,0,0D,0.24D,1D,0),new Skill("mage_skill_death_mage_q","leech",false,0,0,0D,0.08D,1D,0));
        add(m,"mage_necromancer","mage_summoner",4,40,4,new Skill("mage_skill_necromancer_a","dead",true,840,560,16D,8D,0D,2),new Skill("mage_skill_necromancer_b","mor_summon",true,1080,560,16D,10D,0D,1),new Skill("mage_skill_necromancer_p","summon_power",false,0,0,0D,0.3D,1D,0),new Skill("mage_skill_necromancer_q","summon_duration",false,0,0,0D,0.25D,1D,0));
        add(m,"mage_beastmaster","mage_summoner",4,40,6,new Skill("mage_skill_beastmaster_a","animal",true,880,600,16D,8D,0D,3),new Skill("mage_skill_beastmaster_b","spirit",true,920,500,16D,10D,0D,2),new Skill("mage_skill_beastmaster_p","summon_health",false,0,0,0D,0.3D,1D,0),new Skill("mage_skill_beastmaster_q","summon_power",false,0,0,0D,0.25D,1D,0));
        add(m,"mage_runekeeper","mage_magic_guard",4,40,6,new Skill("mage_skill_runekeeper_a","blade",true,600,0,22D,10D,0D,3),new Skill("mage_skill_runekeeper_b","ward",true,760,280,6D,8D,0D,1),new Skill("mage_skill_runekeeper_p","rune_duration",false,0,0,0D,0.25D,1D,0),new Skill("mage_skill_runekeeper_q","cooldown",false,0,0,0D,0.15D,1D,0));
        add(m,"mage_warder","mage_magic_guard",4,40,6,new Skill("mage_skill_warder_a","ward",true,840,320,8D,10D,0D,1),new Skill("mage_skill_warder_b","aura",true,800,320,8D,0.18D,0D,1),new Skill("mage_skill_warder_p","defense",false,0,0,0D,0.13D,1D,0),new Skill("mage_skill_warder_q","healing",false,0,0,0D,0.2D,1D,0));
        add(m,"mage_warlock","mage_curse_master",5,50,4,new Skill("mage_skill_warlock_a","rune_mor",true,900,240,20D,8D,0D,4),new Skill("mage_skill_warlock_b","rune_weak",true,800,240,20D,8D,0D,4),new Skill("mage_skill_warlock_p","mor_hit",false,0,200,0D,1D,0.45D,0),new Skill("mage_skill_warlock_q","rune_duration",false,0,0,0D,0.35D,1D,0));
        add(m,"mage_punisher","mage_curse_master",5,50,4,new Skill("mage_skill_punisher_a","death_wave",true,720,0,20D,22D,0D,4),new Skill("mage_skill_punisher_b","rune_stone",true,880,200,20D,7D,0D,4),new Skill("mage_skill_punisher_p","vulnerability",false,0,0,0D,0.28D,1D,0),new Skill("mage_skill_punisher_q","spell_power",false,0,0,0D,0.26D,1D,0));
        add(m,"mage_illusionist","mage_mirage",5,50,4,new Skill("mage_skill_illusionist_a","clone",true,2400,480,18D,9D,0D,3),new Skill("mage_skill_illusionist_b","rune_slow",true,760,200,18D,6D,0D,4),new Skill("mage_skill_illusionist_p","dodge",false,0,0,0D,1D,0.18D,0),new Skill("mage_skill_illusionist_q","summon_duration",false,0,0,0D,0.35D,1D,0));
        add(m,"mage_puppeteer","mage_mirage",5,50,4,new Skill("mage_skill_puppeteer_a","puppet",true,800,200,20D,10D,0D,1),new Skill("mage_skill_puppeteer_b","puppet",true,1100,240,20D,8D,0D,4),new Skill("mage_skill_puppeteer_p","rune_duration",false,0,0,0D,0.32D,1D,0),new Skill("mage_skill_puppeteer_q","extra_strike",false,0,0,0D,0.45D,0.3D,0));
        add(m,"mage_thunderer","mage_storm",5,50,4,new Skill("mage_skill_thunderer_a","chain",true,600,0,28D,19D,0D,5),new Skill("mage_skill_thunderer_b","storm",true,3600,300,24D,14D,0D,25),new Skill("mage_skill_thunderer_p","lightning_hit",false,0,0,0D,8D,0.20D,0),new Skill("mage_skill_thunderer_q","cooldown",false,0,0,0D,0.2D,1D,0));
        add(m,"mage_elemental_master","mage_storm",5,50,4,new Skill("mage_skill_elemental_master_a","elements",true,840,140,26D,22D,0D,3),new Skill("mage_skill_elemental_master_b","rune_field",true,920,240,22D,9D,0D,4),new Skill("mage_skill_elemental_master_p","spell_power",false,0,0,0D,0.3D,1D,0),new Skill("mage_skill_elemental_master_q","defense",false,0,0,0D,0.16D,1D,0));
        add(m,"mage_destroyer","mage_death_mage",5,50,4,new Skill("mage_skill_destroyer_a","meteor",true,1200,60,28D,36D,0D,1),new Skill("mage_skill_destroyer_b","death_wave",true,720,0,20D,24D,0D,6),new Skill("mage_skill_destroyer_p","spell_power",false,0,0,0D,0.35D,1D,0),new Skill("mage_skill_destroyer_q","cooldown",false,0,0,0D,0.15D,1D,0));
        add(m,"mage_soul_reaper","mage_death_mage",5,50,4,new Skill("mage_skill_soul_reaper_a","drain",true,760,0,22D,24D,0D,4),new Skill("mage_skill_soul_reaper_b","death_wave",true,880,0,24D,28D,0D,5),new Skill("mage_skill_soul_reaper_p","leech",false,0,0,0D,0.15D,1D,0),new Skill("mage_skill_soul_reaper_q","vulnerability",false,0,0,0D,0.28D,1D,0));
        add(m,"mage_nav_lord","mage_necromancer",5,50,6,new Skill("mage_skill_nav_lord_a","nav",true,1240,720,18D,14D,0D,2),new Skill("mage_skill_nav_lord_b","mor_summon",true,1280,720,18D,13D,0D,3),new Skill("mage_skill_nav_lord_p","summon_power",false,0,0,0D,0.4D,1D,0),new Skill("mage_skill_nav_lord_q","summon_duration",false,0,0,0D,0.35D,1D,0));
        add(m,"mage_lord_of_dead","mage_necromancer",5,50,6,new Skill("mage_skill_lord_of_dead_a","dead",true,1200,720,18D,12D,0D,4),new Skill("mage_skill_lord_of_dead_b","mor_summon",true,1200,640,18D,15D,0D,2),new Skill("mage_skill_lord_of_dead_p","summon_health",false,0,0,0D,0.4D,1D,0),new Skill("mage_skill_lord_of_dead_q","summon_power",false,0,0,0D,0.35D,1D,0));
        add(m,"mage_spirit_master","mage_beastmaster",5,50,6,new Skill("mage_skill_spirit_master_a","spirit",true,1100,640,18D,14D,0D,4),new Skill("mage_skill_spirit_master_b","heal",true,760,0,10D,12D,0D,1),new Skill("mage_skill_spirit_master_p","summon_power",false,0,0,0D,0.35D,1D,0),new Skill("mage_skill_spirit_master_q","healing",false,0,0,0D,0.3D,1D,0));
        add(m,"mage_monster_lord","mage_beastmaster",5,50,6,new Skill("mage_skill_monster_lord_a","monster",true,1200,720,20D,13D,0D,5),new Skill("mage_skill_monster_lord_b","mor_summon",true,1280,640,20D,18D,0D,1),new Skill("mage_skill_monster_lord_p","summon_power",false,0,0,0D,0.4D,1D,0),new Skill("mage_skill_monster_lord_q","summon_health",false,0,0,0D,0.35D,1D,0));
        add(m,"mage_rune_master","mage_runekeeper",5,50,6,new Skill("mage_skill_rune_master_a","rune_field",true,1200,280,24D,10D,0D,9),new Skill("mage_skill_rune_master_b","ward",true,920,360,10D,14D,0D,1),new Skill("mage_skill_rune_master_p","spell_power",false,0,0,0D,0.3D,1D,0),new Skill("mage_skill_rune_master_q","rune_duration",false,0,0,0D,0.4D,1D,0));
        add(m,"mage_battle_mage","mage_runekeeper",5,50,6,new Skill("mage_skill_battle_mage_a","blade",true,680,0,24D,14D,0D,5),new Skill("mage_skill_battle_mage_b","clone",true,1000,480,20D,13D,0D,2),new Skill("mage_skill_battle_mage_p","melee_power",false,0,0,0D,0.25D,1D,0),new Skill("mage_skill_battle_mage_q","extra_strike",false,0,0,0D,0.55D,0.3D,0));
        add(m,"mage_yav_guardian","mage_warder",5,50,8,new Skill("mage_skill_yav_guardian_a","ward",true,960,400,12D,16D,0D,1),new Skill("mage_skill_yav_guardian_b","cleanse",true,880,0,12D,10D,0D,1),new Skill("mage_skill_yav_guardian_p","defense",false,0,0,0D,0.2D,1D,0),new Skill("mage_skill_yav_guardian_q","healing",false,0,0,0D,0.3D,1D,0));
        add(m,"mage_high_priest","mage_warder",5,50,6,new Skill("mage_skill_high_priest_a","aura",true,1000,440,12D,0.25D,0D,1),new Skill("mage_skill_high_priest_b","heal",true,840,0,12D,16D,0D,1),new Skill("mage_skill_high_priest_p","cooldown",false,0,0,0D,0.25D,1D,0),new Skill("mage_skill_high_priest_q","healing",false,0,0,0D,0.35D,1D,0));
        var s=new LinkedHashMap<String,Skill>();
        for(var n:m.values()){
            if(n.stage()<1||n.stage()>5||n.skills().size()!=4||n.skills().stream().filter(Skill::active).count()!=2)throw new IllegalStateException("Invalid mage node "+n.id());
            if(n.stage()>1){var parent=m.get(n.parent());if(parent==null||parent.stage()+1!=n.stage())throw new IllegalStateException("Invalid mage parent "+n.id());}
            long children=m.values().stream().filter(v->v.parent().equals(n.id())).count();
            if(children!=(n.stage()==5?0:2))throw new IllegalStateException("Invalid mage children "+n.id());
            for(var skill:n.skills())if(s.putIfAbsent(skill.id(),skill)!=null)throw new IllegalStateException("Duplicate mage skill "+skill.id());
        }
        if(m.size()!=31||s.size()!=124)throw new IllegalStateException("Invalid mage catalog size");
        ALL=Collections.unmodifiableMap(m);SKILLS=Collections.unmodifiableMap(s);
    }
    private static void add(Map<String,Node> m,String id,String parent,int stage,int level,int health,Skill... skills){
        if(m.putIfAbsent(id,new Node(id,parent,stage,level,health,List.of(skills)))!=null)throw new IllegalStateException("Duplicate mage class "+id);
    }
    public static boolean owns(CompoundTag d){return BASE.equals(d.getString("Base"));}
    public static Node current(CompoundTag d){return owns(d)?ALL.getOrDefault(d.getString(KEY),ALL.get(BASE)):null;}
    public static List<Node> next(CompoundTag d){var n=current(d);return n==null?List.of():ALL.values().stream().filter(v->v.parent().equals(n.id())).toList();}
    public static boolean available(CompoundTag d,String id){var n=current(d);return SKILLS.containsKey(id)?n!=null&&n.skills().stream().anyMatch(s->s.id().equals(id)):n==null;}
    public static boolean canAdvance(CompoundTag d,String id,boolean creative){var n=current(d);var target=ALL.get(id);return n!=null&&target!=null&&!n.id().equals(target.id())&&(creative||target.parent().equals(n.id())&&d.getInt("Level")>=target.level());}
    public static void initialize(CompoundTag d){if(owns(d)&&!ALL.containsKey(d.getString(KEY)))select(d,ALL.get(BASE));}
    public static void select(CompoundTag d,Node n){
        if(!owns(d)||ALL.get(n.id())!=n)throw new IllegalArgumentException("Invalid mage selection");
        d.putString(KEY,n.id());d.remove("First");d.remove("Second");d.remove("Third");d.remove("Fourth");d.remove("Ultimate");d.remove("Active2");
        if(!d.contains("Ranks",10))d.put("Ranks",new CompoundTag());
        if(!d.contains("Cooldowns",10))d.put("Cooldowns",new CompoundTag());
        var ranks=d.getCompound("Ranks");for(String id:SKILLS.keySet())ranks.remove(id);
        String[] slots={"Active0","Active1","Passive","Passive2"};
        for(int i=0;i<4;i++){var skill=n.skills().get(i);ranks.putInt(skill.id(),1);d.putString(slots[i],skill.id());}
    }
    public static void registerSkills(Map<String,ClassDefinitions.Skill> m){
        for(var n:ALL.values())for(var s:n.skills()){
            int c=s.cooldown(),d=s.duration();double r=s.range(),p=s.power();
            m.put(s.id(),new ClassDefinitions.Skill(s.id(),BASE,s.active()?ClassDefinitions.Kind.ACTIVE:ClassDefinitions.Kind.PASSIVE,n.level(),"",0,n.id(),new int[]{c,c,c},new int[]{d,d,d},new double[]{r,r,r},new double[]{p,p,p}));
        }
    }
    public static void registerBranches(Map<String,ClassDefinitions.Branch> m){
        for(var n:ALL.values())if(n.stage()>1)m.put(n.id(),new ClassDefinitions.Branch(n.id(),n.parent(),BASE,n.level(),n.skills().getFirst().id(),1));
    }
    public static double passive(CompoundTag d,String mechanic){
        var n=current(d);if(n==null)return 0;
        return n.skills().stream().filter(s->!s.active()&&s.mechanic().equals(mechanic)&&ClassState.passiveRank(d,s.id())>0).mapToDouble(Skill::power).sum();
    }
    public static int classIconIndex(String id){int i=0;for(var n:ALL.values()){if(n.id().equals(id))return i;i++;}return -1;}
    public static int skillIconIndex(String id){int i=0;for(var s:SKILLS.values()){if(s.id().equals(id))return i;i++;}return -1;}
    /** Ranges recovered from the original design discussion. */
    public static double summonHealth(int stage,boolean mor,double bonus){
        int[] min={15,25,40,65,100},max={25,40,65,100,150};
        int i=Math.clamp(stage,1,5)-1;
        double low=mor?Math.max(100,min[i]):min[i],high=mor?150:max[i];
        return Math.clamp((low+high)*.5*(1+Math.max(0,bonus)),low,high);
    }
    private MageClasses(){}
}
