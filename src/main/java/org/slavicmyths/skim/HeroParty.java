package org.slavicmyths.skim;

import java.util.List;
import java.util.Set;

/** Admission is scoped to the requesting owner. The extra slot is for the epic trio only. */
public final class HeroParty {
    private static final Set<String> TRIO=Set.of("ilya_muromets","dobrynya_nikitich","alyosha_popovich");

    public static boolean accepts(List<String> party,String next,boolean poloz){
        if(party.contains(next))return false;
        if(party.size()<2)return true;
        return poloz&&party.size()==2&&TRIO.contains(next)&&TRIO.containsAll(party);
    }

    /** A saved selection can order the current pair, never prevent a new pair from starting. */
    public static List<String> orderedPair(List<String> party,String first,String second){
        if(party.size()!=2||party.get(0).equals(party.get(1)))return List.of();
        if(!first.equals(second)&&party.contains(first)&&party.contains(second))return List.of(first,second);
        return List.copyOf(party);
    }

    private HeroParty(){}
}
