package org.slavicmyths.refactoring;

import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.entity.boss.mor.ninemor.persistence.NineMorSaveData;

public final class NineMorPersistenceOffline {
    private static int checks;
    private static void check(boolean ok) {
        checks++;
        if (!ok) throw new AssertionError("Nine Mor NBT check " + checks);
    }
    public static void main(String[] args) {
        for (int n : new int[]{Integer.MIN_VALUE,-100,-10,-1,0,1,4,5,8,9,24,25,99,100,450,Integer.MAX_VALUE}) {
            for (boolean ritual : new boolean[]{false,true}) {
                CompoundTag tag = new CompoundTag();
                tag.putString("ExternalData", "keep");
                NineMorSaveData.write(tag,n,ritual,n,n,i->n^i,i->n^i,i->n^i);
                check(tag.getInt("RitualAge")==n && tag.contains("RitualAge",3));
                check(NineMorSaveData.ritualAge(tag)==n && NineMorSaveData.ritual(tag)==ritual && tag.contains("Ritual",1));
                check(NineMorSaveData.nextFlight(tag)==Math.max(100,n));
                check(NineMorSaveData.nextHead(tag)==Math.floorMod(n,9));
                for (int i=0;i<9;i++) {
                    check(tag.getInt("Head"+i)==(n^i) && tag.contains("Head"+i,3));
                    check(tag.getInt("HeadCooldown"+i)==(n^i));
                    check(NineMorSaveData.headCooldown(tag,i)==Math.max(5,n^i));
                }
                for (int i=0;i<3;i++) {
                    check(tag.getInt("TailCooldown"+i)==(n^i));
                    check(NineMorSaveData.tailCooldown(tag,i)==Math.max(25,n^i));
                }
                check(tag.getString("ExternalData").equals("keep"));
                check(tag.getAllKeys().size()==26);
            }
        }
        CompoundTag empty=new CompoundTag();
        check(NineMorSaveData.ritualAge(empty)==0 && !NineMorSaveData.ritual(empty));
        check(NineMorSaveData.nextFlight(empty)==100 && NineMorSaveData.nextHead(empty)==0);
        for(int i=0;i<9;i++)check(NineMorSaveData.headCooldown(empty,i)==5);
        for(int i=0;i<3;i++)check(NineMorSaveData.tailCooldown(empty,i)==25);
        var owner=java.util.UUID.fromString("12345678-1234-5678-90ab-1234567890ab");
        for (int value : new int[]{Integer.MIN_VALUE,-1,0,1,2,3,4,179,180,181,Integer.MAX_VALUE}) {
            for (java.util.UUID id : new java.util.UUID[]{null,owner}) {
                CompoundTag zone=new CompoundTag();
                zone.putString("ExternalData","keep");
                org.slavicmyths.entity.boss.mor.higher.persistence.HigherZoneSaveData.write(zone,value,value,id);
                check(zone.getInt("Style")==value && zone.contains("Style",3));
                check(zone.getInt("Age")==value && zone.contains("Age",3));
                check(org.slavicmyths.entity.boss.mor.higher.persistence.HigherZoneSaveData.style(zone)==Math.clamp(value,0,3));
                check(org.slavicmyths.entity.boss.mor.higher.persistence.HigherZoneSaveData.age(zone)==Math.clamp(value,0,180));
                check(java.util.Objects.equals(org.slavicmyths.entity.boss.mor.higher.persistence.HigherZoneSaveData.owner(zone),id));
                check(zone.hasUUID("Owner")== (id!=null) && zone.getAllKeys().size()==(id==null?3:4));
                check(zone.getString("ExternalData").equals("keep"));
            }
        }
        check(org.slavicmyths.entity.boss.mor.higher.persistence.HigherZoneSaveData.style(empty)==0);
        check(org.slavicmyths.entity.boss.mor.higher.persistence.HigherZoneSaveData.age(empty)==0);
        check(org.slavicmyths.entity.boss.mor.higher.persistence.HigherZoneSaveData.owner(empty)==null);
        System.out.println("PASS "+checks+" Nine Mor and higher-zone native NBT schema and legacy clamp assertions");
    }
}
