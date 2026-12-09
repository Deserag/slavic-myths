package org.slavicmyths.progression;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.*;

/** Action-only hooks; survival learning facts are separate from creative class snapshots. */
public final class ClassAchievementHooks {
    private static final String KEY="AchievementLearnedSkills";
    public static void promoted(ServerPlayer p,int stage){
        if(!AdvancementMilestones.eligible(p))return;
        if(stage==2)AdvancementMilestones.award(p,"class_ii");
        else if(stage==3)AdvancementMilestones.award(p,"class_iii");
        else if(stage==5){
            AdvancementMilestones.award(p,"class_v");
            switch(ClassState.data(p).getString("Base")){
                case "druzhinnik"->AdvancementMilestones.award(p,"class_v_warrior");
                case "mage"->AdvancementMilestones.award(p,"class_v_mage");
                case "okhotnik"->AdvancementMilestones.award(p,"class_v_hunter");
            }
        }
    }
    public static void learned(ServerPlayer p,String id){
        if(!AdvancementMilestones.eligible(p)||!ClassState.fixedSlots(ClassState.data(p))||ClassState.rank(p,id)==0)return;
        var root=PathData.data(p);var facts=root.getCompound(KEY);facts.putBoolean(id,true);root.put(KEY,facts);
        AdvancementMilestones.award(p,"learn_first_skill");
        var data=ClassState.data(p);int count=0,total=0;
        for(var node=ClassCatalog.current(data);node!=null;node=ClassCatalog.node(data,node.parent())){
            for(String skill:node.skills()){total++;if(facts.getBoolean(skill)&&ClassState.rank(p,skill)>0)count++;}
        }
        if(count>=10)AdvancementMilestones.award(p,"learn_ten_skills");
        if(total==20&&count==20)AdvancementMilestones.award(p,"learn_twenty_skills");
    }
    public static void equipped(ServerPlayer p){
        if(!AdvancementMilestones.eligible(p))return;CompoundTag d=ClassState.data(p);
        if(!ClassState.fixedSlots(d))return;var facts=PathData.data(p).getCompound(KEY);var stages=new HashSet<Integer>();var ids=new HashSet<String>();
        for(String slot:List.of("Active0","Active1","Passive","Passive2")){
            String id=d.getString(slot);if(id.isEmpty()||!ids.add(id)||!facts.getBoolean(id)||ClassState.rank(p,id)==0)return;
            var def=ClassDefinitions.SKILLS.get(id);var node=def==null?null:ClassCatalog.node(d,def.branch());if(node==null)return;stages.add(node.stage());
        }
        AdvancementMilestones.award(p,"equip_four_skills");if(stages.size()>=3)AdvancementMilestones.award(p,"equip_mixed_skills");
    }
    private ClassAchievementHooks(){}
}
