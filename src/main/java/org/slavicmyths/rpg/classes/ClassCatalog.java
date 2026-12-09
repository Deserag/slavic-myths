package org.slavicmyths.rpg.classes;

import java.util.*;
import net.minecraft.nbt.CompoundTag;

/** Shared read-only class-tree model; skill and class IDs remain those of their own catalogs. */
public final class ClassCatalog {
    public record Node(String id,String parent,int stage,int level,int hp,List<String> skills,String properties,int damage,int armor,int toughness,int attackSpeed,int movement,int extra) {}
    public static List<Node> nodes(String base){
        return switch(base){
            case "druzhinnik" -> DruzhinnikClasses.ALL.values().stream().map(n->new Node(n.id(),n.parent(),n.stage(),n.level(),n.hp(),n.skills(),n.properties(),n.damage(),n.armor(),n.toughness(),n.attackSpeed(),n.movement(),n.knockback())).toList();
            case "okhotnik","razboinik" -> HunterClasses.ALL.values().stream().map(n->new Node(n.id(),n.parent(),n.stage(),n.level(),n.hp(),n.skills().stream().map(HunterClasses.Skill::id).toList(),"",n.damage(),n.armor(),n.toughness(),n.attackSpeed(),n.movement(),n.jump())).toList();
            case "mage" -> MageClasses.ALL.values().stream().map(n->new Node(n.id(),n.parent(),n.stage(),n.level(),n.health(),n.skills().stream().map(MageClasses.Skill::id).toList(),"",0,0,0,0,0,0)).toList();
            default -> List.of();
        };
    }
    public static Node node(CompoundTag d,String id){return nodes(d.getString("Base")).stream().filter(n->n.id().equals(id)).findFirst().orElse(null);}
    public static Node current(CompoundTag d){String base=d.getString("Base");String id=switch(base){case "druzhinnik"->d.getString(DruzhinnikClasses.CURRENT);case "okhotnik","razboinik"->d.getString("HunterClass");case "mage"->d.getString(MageClasses.KEY);default->"";};var n=node(d,id);return n!=null?n:node(d,base.equals("razboinik")?"okhotnik":base);}
    public static boolean canAdvance(CompoundTag d,String id,boolean creative){var a=current(d);var b=node(d,id);return a!=null&&b!=null&&!a.id().equals(b.id())&&(creative||b.parent().equals(a.id())&&d.getInt("Level")>=b.level());}
    public static List<Node> next(CompoundTag d){var n=current(d);return n==null?List.of():nodes(d.getString("Base")).stream().filter(v->v.parent().equals(n.id())).toList();}
    public static boolean onPath(CompoundTag d,String id){for(var n=current(d);n!=null;n=node(d,n.parent()))if(n.id().equals(id))return true;return false;}
    private ClassCatalog(){}
}
