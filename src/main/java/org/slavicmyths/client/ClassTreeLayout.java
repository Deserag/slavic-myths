package org.slavicmyths.client;

import java.util.*;
import org.slavicmyths.rpg.classes.ClassDefinitions;

/** Tidy prerequisite tree: leaf intervals reserve space, parents sit over their children. */
public final class ClassTreeLayout {
    public record Node(String id,int x,int y,String parent) { }
    public record Tree(List<Node> nodes,int width,int height) { }
    public static final int SIZE=44,STEP_X=58,STEP_Y=74;
    public static Tree create(String base){return create(base,base);}
    public static Tree create(String base,String current) {
        if(base.equals("okhotnik")){var n=org.slavicmyths.rpg.classes.HunterClasses.ALL.getOrDefault(current,org.slavicmyths.rpg.classes.HunterClasses.ALL.get(base));var nodes=new ArrayList<Node>();nodes.add(new Node(n.id(),STEP_X*3/2,0,""));for(int i=0;i<4;i++)nodes.add(new Node(n.skills().get(i).id(),i*STEP_X,STEP_Y,n.id()));return new Tree(List.copyOf(nodes),STEP_X*4,STEP_Y+SIZE);}if(base.equals("druzhinnik")){var n=org.slavicmyths.rpg.classes.DruzhinnikClasses.ALL.getOrDefault(current,org.slavicmyths.rpg.classes.DruzhinnikClasses.ALL.get(base));var nodes=new ArrayList<Node>();nodes.add(new Node(n.id(),STEP_X*3/2,0,""));for(int i=0;i<4;i++)nodes.add(new Node(n.skills().get(i),i*STEP_X,STEP_Y,n.id()));return new Tree(List.copyOf(nodes),STEP_X*4,STEP_Y+SIZE);}
        var children=new LinkedHashMap<String,List<String>>();children.put(base,new ArrayList<>());
        for(var s:ClassDefinitions.SKILLS.values())if(s.base().equals(base)){children.computeIfAbsent(s.prerequisite().isEmpty()?base:s.prerequisite(),k->new ArrayList<>()).add(s.id());children.computeIfAbsent(s.id(),k->new ArrayList<>());}
        var nodes=new ArrayList<Node>();int[] leaf={0};place(base,"",0,children,nodes,leaf);
        int depth=nodes.stream().mapToInt(Node::y).max().orElse(0);
        return new Tree(List.copyOf(nodes),Math.max(SIZE,leaf[0]*STEP_X),depth+SIZE);
    }
    private static int place(String id,String parent,int depth,Map<String,List<String>> children,List<Node> nodes,int[] leaf) {
        var list=children.getOrDefault(id,List.of());int x;
        if(list.isEmpty())x=leaf[0]++*STEP_X;
        else {int first=0,last=0;for(int i=0;i<list.size();i++){int child=place(list.get(i),id,depth+1,children,nodes,leaf);if(i==0)first=child;last=child;}x=(first+last)/2;}
        nodes.add(new Node(id,x,depth*STEP_Y,parent));return x;
    }
    private ClassTreeLayout() { }
}
