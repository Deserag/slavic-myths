package org.slavicmyths.underground;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Real SavedData roundtrip plus deterministic exploration rules; never starts Minecraft. */
public final class CaveEncounterChecks {
    private static int checks;
    private static void check(boolean value, String message) {checks++;if(!value)throw new AssertionError(message);}
    public static void main(String[] args) throws Exception {
        int ordinary=0,kladovik=0,large=0,shubin=0,zlyden=0,skarbnik=0,empty=0;
        for(int roll=0;roll<100;roll++)switch(CaveEncounterRules.kind(roll)){
            case "podzemnik" -> ordinary++;
            case "kladovik" -> kladovik++;
            case "large_podzemnik" -> large++;
            case "shubin" -> shubin++;
            case "zlyden" -> zlyden++;
            case "skarbnik" -> skarbnik++;
            case "none" -> empty++;
            default -> throw new AssertionError("Unknown profile");
        }
        check(ordinary==18&&kladovik==6&&large==2&&shubin==18&&zlyden==16&&skarbnik==10&&empty==30,"Published expanded roster probabilities changed");
        for(int seed=0;seed<1000;seed++){
            int pack=CaveEncounterRules.group("zlyden",seed);
            check(pack>=2&&pack<=3,"Zlydni pack must contain two or three spirits");
            check(CaveEncounterRules.group("shubin",seed)==1&&CaveEncounterRules.group("skarbnik",seed)==1,"Solitary spirits became packs");
        }
        check(CaveEncounterRules.eligibleDepth(-60,-64),"Bottom safe depth rejected");
        check(!CaveEncounterRules.eligibleDepth(-61,-64),"Unsafe world-bottom floor admitted");
        check(CaveEncounterRules.eligibleDepth(32,-64)&&!CaveEncounterRules.eligibleDepth(33,-64),"Surface cutoff changed");
        check(!CaveEncounterRules.playerDistance(575)&&CaveEncounterRules.playerDistance(576),"Spawn too close to player");
        check(CaveEncounterRules.playerDistance(4096)&&!CaveEncounterRules.playerDistance(4097),"Spawn too far from player");
        for(int x=-256;x<256;x++)for(int z=-128;z<128;z++){
            var root=CaveEncounterRules.cell("minecraft:overworld",x,-24,z);
            long seed=CaveEncounterRules.seed(912345L,x,-24,z);
            int baseX=Math.floorDiv(x,64)*64,baseZ=Math.floorDiv(z,64)*64;
            check(root.equals(CaveEncounterRules.cell("minecraft:overworld",baseX,-32,baseZ)),"Cell boundary/negative coordinate error");
            check(seed==CaveEncounterRules.seed(912345L,baseX,-32,baseZ),"Reroll within one exploration cell");
            check(CaveEncounterRules.pick(seed).equals(CaveEncounterRules.pick(seed)),"Nondeterministic encounter");
        }
        check(!CaveEncounterRules.cell("minecraft:overworld",0,-1,0).equals(CaveEncounterRules.cell("minecraft:overworld",0,0,0)),"Vertical layers collide");
        var data=new EncounterPopulation();
        String root=CaveEncounterRules.cell("minecraft:overworld",-80,-24,160);
        var at=new BlockPos(-80,-24,160);var box=new BoundingBox(-90,-26,150,-70,-18,170);
        check(data.planCave(root,"large_podzemnik",List.of(at),box,7391),"First exploration plan rejected");
        check(!data.planCave(root,"large_podzemnik",List.of(at),box,9999),"Same cell rerolled after a second player arrived");
        var original=data.save(new CompoundTag(),null);
        var loader=EncounterPopulation.class.getDeclaredMethod("load",CompoundTag.class,net.minecraft.core.HolderLookup.Provider.class);loader.setAccessible(true);
        var copy=(EncounterPopulation)loader.invoke(null,original.copy(),null);
        check(copy.cavePlanned(root)&&original.equals(copy.save(new CompoundTag(),null)),"Pending spawn/cell/bounds did not survive NBT");
        String slot=root+":0";
        var spawned=copy.save(new CompoundTag(),null);spawned.getCompound("Consumed").putString(slot,"SPAWNED");
        copy=(EncounterPopulation)loader.invoke(null,spawned,null);
        var id=UUID.nameUUIDFromBytes(slot.getBytes(StandardCharsets.UTF_8));
        check(copy.ownsSpawn(slot,id)&&!copy.ownsSpawn(slot,UUID.randomUUID()),"Native victory ownership proof incorrect");
        check(!copy.planCave(root,"large_podzemnik",List.of(at),box,7391),"Reload duplicated an existing boss");
        copy.defeat(slot);copy=(EncounterPopulation)loader.invoke(null,copy.save(new CompoundTag(),null),null);
        check(!copy.ownsSpawn(slot,id)&&copy.cavePlanned(root)&&copy.status().contains("defeated=1"),"Defeated slot respawned after reload");
        var emptyRoot=CaveEncounterRules.cell("minecraft:overworld",400,-24,400);
        check(copy.planCave(emptyRoot,"none",List.of(),new BoundingBox(at),0),"Empty roll was not recorded");
        var emptyCopy=(EncounterPopulation)loader.invoke(null,copy.save(new CompoundTag(),null),null);
        check(emptyCopy.cavePlanned(emptyRoot)&&!emptyCopy.planCave(emptyRoot,"podzemnik",List.of(at),box,2),"Empty roll was rerolled by reload");
        for(String kind:List.of("shubin","zlyden","skarbnik")){
            String next="minecraft:overworld:cave:v1:"+kind;
            check(copy.planCave(next,kind,kind.equals("zlyden")?List.of(at,at.east(2)):List.of(at),box,9),"New spirit missing from saved slot admission");
            var restored=(EncounterPopulation)loader.invoke(null,copy.save(new CompoundTag(),null),null);
            check(restored.cavePlanned(next)&&!restored.planCave(next,kind,List.of(at),box,10),"New spirit rerolled after NBT reload");
        }
        System.out.println("PASS cave encounters: "+checks+" rules and actual SavedData assertions; no Minecraft launch");
    }
}
