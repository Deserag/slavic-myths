package org.slavicmyths.content.weapons.end;

import java.util.ArrayList;
import java.util.List;
import org.slavicmyths.combat.definitions.WeaponDefinition;
import org.slavicmyths.combat.WeaponInputHandler.Action;
import org.slavicmyths.content.weapons.WeaponHudSlot;

public enum EndWeaponSpec implements WeaponDefinition {
    KLADENETS("end_kladenets",62F,1.35F,3000,false,new int[]{15,160,300,600}),
    LANTERN("end_watcher_lantern",30F,1F,2200,true,new int[]{16,160,320,500}),
    GRIMOIRE("end_dream_grimoire",26F,1F,2200,true,new int[]{18,140,300,480}),
    BONE("end_primordial_bone",49F,0.95F,2600,false,new int[]{140,320,540}),
    ORGAN("end_whale_resonator",28F,1F,2200,true,new int[]{22,160,260,520}),
    ASTROLABE("end_world_eye",30F,1F,2200,true,new int[]{18,180,300,520}),
    CHAIN("end_oblivion_chain",42F,1.25F,2500,false,new int[]{140,240,480}),
    CHALICE("end_living_star_chalice",0F,1F,0,true,new int[]{200,320,500,700}),
    CHOIR("end_sphere_choir",0F,1F,0,true,new int[]{320,400,300,420}),
    RINGS("end_rift_rings",34F,1F,2400,true,new int[]{18,180,260,480}),
    GAUNTLET("end_void_gauntlet",47F,1.4F,2600,false,new int[]{140,280,500}),
    WING("end_heaven_wing",39F,1.65F,2400,false,new int[]{120,240,480});
    public final String id;
    public final float damage,speed;
    public final int durability;
    public final boolean magic;
    private final int[] cooldown;
    EndWeaponSpec(String id,float damage,float speed,int durability,boolean magic,int[] cooldown){
        this.id=id;this.damage=damage;this.speed=speed;this.durability=durability;this.magic=magic;this.cooldown=cooldown;
    }
    public String id(){return id;}
    public Family family(){return Family.END;}
    public Rarity rarity(){return Rarity.EPIC;}
    public boolean support(){return this==CHALICE||this==CHOIR;}
    public boolean intercepts(Action action){return this==KLADENETS||magic||action!=Action.LEFT_CLICK;}
    public int slot(Action action){return switch(action){case LEFT_CLICK->0;case RIGHT_CLICK->1;case SHIFT_LEFT_CLICK->2;case SHIFT_RIGHT_CLICK->3;};}
    public int cooldown(Action action){return cooldown[slot(action)-(magic||this==KLADENETS?0:1)];}
    public String key(Action action){return "EndWeapon_"+id+"_"+slot(action);}
    public String icon(Action action){return id+"_skill_"+slot(action);}
    public String translation(Action action){return "item.slavicmyths."+id+".skill."+slot(action);}
    public List<WeaponHudSlot> hud(){
        var slots=new ArrayList<WeaponHudSlot>();
        for(var a:Action.values())if(intercepts(a))slots.add(WeaponHudSlot.slot(icon(a),a.spec().label,WeaponHudSlot.Kind.KEY,key(a)));
        return List.copyOf(slots);
    }
}
