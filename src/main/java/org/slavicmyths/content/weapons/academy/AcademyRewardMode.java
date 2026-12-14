package org.slavicmyths.content.weapons.academy;

import java.util.List;
import java.util.Arrays;

/** Shared immutable reward definitions. Time is measured in server ticks; damage is per impact. */
public enum AcademyRewardMode {
    DREAM("academy_dream_grimoire", new String[]{"dream_moon_bolt","dream_mirror","dream_lullaby","dream_nightmare"}, new int[]{22,12,16,40}, new int[]{16,400,320,500}),
    REALITY("academy_reality_tome", new String[]{"reality_rune_bolt","reality_rune_ring","reality_elements","reality_rift"}, new int[]{26,32,22,65}, new int[]{18,240,360,560}),
    MENTOR("academy_mentor_bracers", new String[]{"mentor_fist","mentor_shock","mentor_counter","mentor_rage"}, new int[]{34,40,55,0}, new int[]{13,180,280,700}),
    ARCHIVE("academy_archive_quill", new String[]{"archive_quill","archive_books","archive_cage","archive_pages"}, new int[]{24,10,30,9}, new int[]{15,500,280,500}),
    ALCHEMY("academy_alchemist_gauntlet", new String[]{"alchemy_flask","alchemy_cloud","alchemy_acid","alchemy_mix"}, new int[]{20,5,8,35}, new int[]{16,240,300,560}),
    DAGGER("academy_arsenal_ring", new String[]{"ring_dagger_daggers","ring_dagger_dagger_combo","ring_dagger_backstab","ring_dagger_dagger_throw"}, new int[]{14,8,45,12}, new int[]{12,160,240,280}),
    SWORD("academy_arsenal_ring", new String[]{"ring_sword_sword","ring_sword_sword_sweep","ring_sword_sword_wave","ring_sword_parry"}, new int[]{32,38,42,50}, new int[]{18,160,240,360}),
    HAMMER("academy_arsenal_ring", new String[]{"ring_hammer_hammer","ring_hammer_hammer_lift","ring_hammer_hammer_crush","ring_hammer_hammer_wave"}, new int[]{44,35,65,40}, new int[]{28,200,320,280}),
    AXE("academy_arsenal_ring", new String[]{"ring_axe_axe","ring_axe_axe_spin","ring_axe_axe_break","ring_axe_axe_throw"}, new int[]{38,15,48,28}, new int[]{22,200,280,240}),
    SPEAR("academy_arsenal_ring", new String[]{"ring_spear_spear","ring_spear_spear_rush","ring_spear_spear_thrust","ring_spear_spear_throw"}, new int[]{30,38,18,45}, new int[]{16,160,200,280}),
    STAFF("academy_arsenal_ring", new String[]{"ring_staff_staff","ring_staff_staff_beam","ring_staff_staff_rift","ring_staff_staff_trap"}, new int[]{24,9,42,12}, new int[]{16,240,280,360}),
    CREATOR("academy_primordial_set", new String[]{"armor_creator_orb","armor_creator_summon","armor_creator_breath","armor_switch"}, new int[]{24,12,8,0}, new int[]{14,500,280,100}),
    DEVOURER("academy_primordial_set", new String[]{"armor_devourer_claws","armor_devourer_tentacles","armor_devourer_maw","armor_switch"}, new int[]{34,30,48,0}, new int[]{18,180,320,100});
    public static final int ARMOR_SWITCH_TICKS=100, RING_SWITCH_TICKS=300;
    public static final List<AcademyRewardMode> RING_MODES=List.of(DAGGER,SWORD,HAMMER,AXE,SPEAR,STAFF);
    public static final List<AcademyRewardMode> ARMOR_MODES=List.of(CREATOR,DEVOURER);
    public record Skill(String icon,int damage,int cooldownTicks) {
        public String key(){return icon.equals("armor_switch")?"AcademyArmorSwitch":"AcademyReward_"+icon;}
    }
    private final String itemId;
    private final List<Skill> skills;
    AcademyRewardMode(String itemId,String[] icons,int[] damage,int[] cooldown){
        this.itemId=itemId;
        if(icons.length!=4||damage.length!=4||cooldown.length!=4)throw new IllegalArgumentException(itemId);
        var result=new java.util.ArrayList<Skill>(4);
        for(int i=0;i<4;i++)result.add(new Skill(icons[i],damage[i],cooldown[i]));
        this.skills=List.copyOf(result);
    }
    public String itemId(){return itemId;}
    public List<Skill> skills(){return skills;}
    public Skill skill(int slot){return skills.get(slot);}
    public List<org.slavicmyths.content.weapons.WeaponHudSlot> hud(){
        var out=new java.util.ArrayList<org.slavicmyths.content.weapons.WeaponHudSlot>(4);String[] labels={"L","R","S+L","S+R"};
        for(int i=0;i<4;i++){var skill=skill(i);out.add(org.slavicmyths.content.weapons.WeaponHudSlot.slot("academy/"+skill.icon(),labels[i],org.slavicmyths.content.weapons.WeaponHudSlot.Kind.KEY,skill.key()));}
        return List.copyOf(out);
    }
    public static AcademyRewardMode initial(String id){
        return Arrays.stream(values()).filter(m->m.itemId.equals(id)).findFirst().orElse(null);
    }
    public static AcademyRewardMode nextRing(AcademyRewardMode current,int roll){
        int index=RING_MODES.indexOf(current);
        if(index<0)return RING_MODES.get(Math.floorMod(roll,6));
        return RING_MODES.get((index+1+Math.floorMod(roll,5))%6);
    }
    public static AcademyRewardMode nextArmor(AcademyRewardMode current){return current==DEVOURER?CREATOR:DEVOURER;}
}
