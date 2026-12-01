package org.slavicmyths.dungeon;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.badlands.BadlandsBlocks;
@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class RegionalTrialDungeonGameTests {
    @GameTest(template="empty")
    public static void paletteAndCommonFixtures(GameTestHelper h){
        var box=new DungeonPlan.Box(0,0,0,20,10,20,DungeonPlan.Kind.HALL,0);
        h.assertTrue(BadlandsBlocks.ALL.size()==34,"regional block count");
        h.assertTrue(DungeonBuild.sample(box,0,0,2,4,false).is(Blocks.SANDSTONE),"original desert wall");
        h.assertTrue(DungeonBuild.sample(box,0,0,2,4,true).is(BadlandsBlocks.get("terracotta_bricks")),"Badlands wall");
        h.assertTrue(DungeonBuild.sample(box,0,2,0,2,false).is(Blocks.SMOOTH_SANDSTONE),"original desert floor");
        h.assertTrue(DungeonBuild.sample(box,0,2,0,2,true).is(BadlandsBlocks.get("polished_terracotta")),"Badlands floor");
        h.assertTrue(DungeonBuild.sample(box,0,3,0,3,true).is(BadlandsBlocks.get("terracotta_mosaic")),"mosaic floor");
        for(boolean region:new boolean[]{false,true}){
            h.assertTrue(DungeonBuild.sample(box,1,2,2,2,region).isAir(),"interior must stay air");
            h.assertTrue(DungeonBuild.sample(box,2,3,2,3,region).is(region?org.slavicmyths.badlands.light.BadlandsLights.FIRE_TORCH.get():Blocks.SOUL_LANTERN),"regional or desert fixture");
        }
        var coal=org.slavicmyths.badlands.light.BadlandsLights.GLOWING_COAL.get();
        var sun=org.slavicmyths.badlands.light.BadlandsLights.SUN_HEART.get();
        h.assertTrue(DungeonBuild.sample(box,0,7,0,7,true).is(coal),"room floor light");
        h.assertTrue(DungeonBuild.sample(box,0,7,0,7,false).is(Blocks.SMOOTH_SANDSTONE),"desert light unchanged");
        var arena=new DungeonPlan.Box(0,0,0,40,18,40,DungeonPlan.Kind.BOSS,0);
        h.assertTrue(DungeonBuild.sample(arena,0,19,0,19,true).is(sun),"arena interior light");
        var corridor=new DungeonPlan.Box(0,0,0,20,6,4,DungeonPlan.Kind.CORRIDOR,0);
        h.assertTrue(DungeonBuild.sample(corridor,0,6,0,2,true).is(coal),"corridor floor light");
        h.assertTrue(DungeonStructure.TYPE.get()!=DungeonStructure.BADLANDS_TYPE.get(),"separate registry IDs");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void regionalNaturalRegistration(GameTestHelper h){
        var registry=h.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        var badlands=registry.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","badlands_trial_dungeon"));
        var desert=registry.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","desert_trial_dungeon"));
        h.assertTrue(badlands!=null&&desert!=null,"both natural structure IDs must load");
        h.assertTrue(badlands.type()==DungeonStructure.BADLANDS_TYPE.get(),"Badlands codec");
        h.assertTrue(desert.type()==DungeonStructure.TYPE.get(),"desert codec");
        var biomes=badlands.biomes();
        h.assertTrue(biomes.size()==3,"exactly three Badlands biomes");
        h.assertTrue(biomes.stream().anyMatch(b->b.is(Biomes.BADLANDS)),"ordinary Badlands");
        h.assertTrue(biomes.stream().anyMatch(b->b.is(Biomes.WOODED_BADLANDS)),"wooded Badlands");
        h.assertTrue(biomes.stream().anyMatch(b->b.is(Biomes.ERODED_BADLANDS)),"eroded Badlands");
        h.assertTrue(desert.biomes().stream().anyMatch(b->b.is(Biomes.DESERT)),"existing desert biome");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void sharedGatesAndRegionPersistence(GameTestHelper h){
        var plan=DungeonPlan.create(12345L,4);
        var stair=plan.boxes.stream().filter(b->b.kind()==DungeonPlan.Kind.STAIR_DESCENT).findFirst().orElseThrow();
        int steps=0,gates=0,lights=0;
        for(int x=stair.x0();x<=stair.x1();x++)for(int z=stair.z0();z<=stair.z1();z++){
            int u=DungeonPlan.stairU(stair,x,z),v=DungeonPlan.stairV(stair,x,z);
            int y=DungeonPlan.stairY(stair,u);
            if(u>=1&&u<=DungeonPlan.PITCH&&Math.abs(v)<2){
                h.assertTrue(DungeonBuild.sample(stair,6,x,y,z,true).is(BadlandsBlocks.get("polished_terracotta_stairs")),"regional stairs");
                h.assertTrue(DungeonBuild.sample(stair,6,x,y,z,false).is(Blocks.SMOOTH_SANDSTONE_STAIRS),"desert stairs");
                steps++;
            }
            if(Math.abs(v)==2&&Math.floorMod(u,4)==2){
                h.assertTrue(DungeonBuild.sample(stair,6,x,y+1,z,true).is(org.slavicmyths.badlands.light.BadlandsLights.GLOWING_COAL.get()),"stair wall light");
                h.assertTrue(DungeonBuild.sample(stair,6,x,y+1,z,false).is(Blocks.SANDSTONE),"desert stair wall unchanged");
                lights++;
            }
            for(int gy=y+1;gy<=y+3;gy++)if(DungeonPlan.stairGate(stair,x,gy,z)){
                h.assertTrue(DungeonBuild.sample(stair,6,x,gy,z,true).equals(DungeonBuild.sample(stair,6,x,gy,z,false)),"same gate geometry");
                h.assertTrue(DungeonBuild.sample(stair,6,x,gy,z,true).is(Blocks.IRON_BARS),"common gate");
                gates++;
            }
        }
        h.assertTrue(steps>0&&gates>0&&lights>0,"test covered stairs and gates");
        for(boolean region:new boolean[]{false,true}){
            var regionalPlan=DungeonPlan.create(plan.seed,4,region);
            var piece=new DungeonPiece(regionalPlan,BlockPos.ZERO,plan.top()+4,region);
            var tag=new CompoundTag();
            piece.addAdditionalSaveData(null,tag);
            h.assertTrue(tag.getBoolean("BadlandsPalette")==region,"region saved");
            h.assertTrue(tag.getBoolean("BadlandsRoster")==region,"boss roster saved");
            h.assertTrue(tag.getLong("Seed")==plan.seed&&tag.getInt("Floors")==4&&tag.getInt("PlanVersion")==plan.version,"shared plan saved");
        }
        h.succeed();
    }
    @GameTest(template="empty")
    public static void regionalBossesOnly(GameTestHelper h){
        boolean single=false,doubled=false;
        for(int count=3;count<=5;count++)for(long seed=0;seed<32;seed++){
            var desert=DungeonPlan.create(seed,count);
            var badlands=DungeonPlan.create(seed,count,true);
            h.assertTrue(desert.boxes.equals(badlands.boxes),"same geometry");
            h.assertTrue(desert.doubled==badlands.doubled,"same double arena chance");
            for(int i=0;i<count;i++){
                var d=desert.floors.get(i);var b=badlands.floors.get(i);
                h.assertTrue(d.rooms().equals(b.rooms())&&d.edges().equals(b.edges()),"same room graph");
                h.assertTrue(desert.encounters(d).equals(badlands.encounters(b)),"ordinary encounters unchanged");
                h.assertTrue(DungeonPlan.BADLANDS_BOSSES.containsAll(b.bosses()),"only regional floor bosses");
                for(String id:b.bosses())h.assertTrue(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("slavicmyths",id)),"registered regional boss "+id);
            }
            var last=badlands.floors.getLast().bosses();
            if(badlands.doubled){doubled=true;h.assertTrue(last.equals(java.util.List.of("basilisk","clay_ivanushka")),"paired final");}
            else{single=true;h.assertTrue(last.equals(java.util.List.of("clay_ivanushka")),"single final");}
            h.assertTrue(DungeonPlan.create(seed,count,badlands.version,true).floors.equals(badlands.floors),"deterministic reload");
        }
        h.assertTrue(single&&doubled,"covered both final variants");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void undergroundKnockdownRegistered(GameTestHelper h){
        var holder=org.slavicmyths.underground.UndergroundMobs.KNOCKDOWN;
        var id=ResourceLocation.fromNamespaceAndPath("slavicmyths","underground_knockdown");
        h.assertTrue(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.get(id)==holder.value(),"knockdown effect is bound to the registry");
        var effect=new net.minecraft.world.effect.MobEffectInstance(holder,20,0,false,false,true);
        h.assertTrue(effect.getDuration()==20,"original knockdown duration");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void everyTrialBossCanBeConstructed(GameTestHelper h){
        var ids=new java.util.LinkedHashSet<String>();
        for(boolean region:new boolean[]{false,true})for(int count=3;count<=5;count++)for(long seed=0;seed<32;seed++){
            var plan=DungeonPlan.create(seed,count,region);
            for(var floor:plan.floors){
                ids.addAll(floor.bosses());
                for(var encounter:plan.encounters(floor))ids.addAll(encounter.bosses());
            }
        }
        h.assertTrue(ids.size()==14,"all 14 common and regional trial opponents covered: "+ids);
        var registry=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE;
        for(String id:ids){
            var key=ResourceLocation.fromNamespaceAndPath("slavicmyths",id);
            h.assertTrue(registry.containsKey(key),"missing entity registration: "+id);
            var entity=registry.get(key).create(h.getLevel());
            h.assertTrue(entity instanceof net.minecraft.world.entity.Mob,"cannot construct boss "+id);
            var mob=(net.minecraft.world.entity.Mob)entity;
            h.assertTrue(mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH)!=null,"missing health attribute: "+id);
            h.assertTrue(mob.getMaxHealth()>0&&Float.isFinite(mob.getMaxHealth()),"invalid health: "+id);
            mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(org.slavicmyths.registry.ModEffects.DUNGEON_GUARDIAN,-1,0,false,true,true));
            h.assertTrue(mob.hasEffect(org.slavicmyths.registry.ModEffects.DUNGEON_GUARDIAN),"guardian effect not applied: "+id);
        }
        for(var effect:java.util.List.of(org.slavicmyths.registry.ModEffects.BASILISK_STONE,org.slavicmyths.registry.ModEffects.SOLAR_BURN,org.slavicmyths.underground.UndergroundMobs.KNOCKDOWN))
            h.assertTrue(effect.value()!=null,"combat effect must be bound");
        for(var entry:java.util.Map.of("kladovik",java.util.List.of("idle","hurt","death","impact","rage","burrow","stone","coins"),"large_podzemnik",java.util.List.of("idle","hurt","death","warning","impact","rage","charge"),"podzemnik",java.util.List.of("idle","hurt","death")).entrySet())
            for(String action:entry.getValue())h.assertTrue(org.slavicmyths.underground.UndergroundSounds.sound(entry.getKey(),action)!=null,"registered underground combat sound "+entry.getKey()+"/"+action);
        h.succeed();
    }
    @GameTest(template="empty")
    public static void mountainMineContainsEveryChamber(GameTestHelper h){
        for(long seed=0;seed<12;seed++){
            var plan=new org.slavicmyths.badlands.mine.MountainMinePlan(seed);
            var zones=java.util.EnumSet.noneOf(org.slavicmyths.badlands.mine.MountainMinePlan.Zone.class);
            var reached=new java.util.HashSet<org.slavicmyths.badlands.mine.MountainMinePlan.Room>();
            reached.add(plan.entry);
            for(int i=0;i<plan.rooms.size();i++)for(var p:plan.passages){
                if(reached.contains(p.a()))reached.add(p.b());
                if(reached.contains(p.b()))reached.add(p.a());
            }
            for(var room:plan.rooms){
                zones.add(room.zone());
                h.assertTrue(reached.contains(room),"unconnected chamber "+room.zone());
                h.assertTrue(plan.column(room.x(),room.z(),0)!=null,"empty chamber "+room.zone());
                h.assertTrue(Math.abs(room.x())+room.rx()+2<=org.slavicmyths.badlands.mine.MountainMinePlan.RADIUS
                    &&Math.abs(room.z())+room.rz()+2<=org.slavicmyths.badlands.mine.MountainMinePlan.RADIUS,"chamber outside piece bounds");
            }
            h.assertTrue(plan.rooms.size()==9&&zones.size()==9,"all nine chamber types in one complex");
            var reload=new org.slavicmyths.badlands.mine.MountainMinePlan(seed,plan.version);
            h.assertTrue(reload.rooms.equals(plan.rooms)&&reload.passages.equals(plan.passages),"deterministic geometry");
            h.assertTrue(new org.slavicmyths.badlands.mine.MountainMinePlan(seed,1).rooms.size()==5,"legacy plan geometry retained");
        }
        h.succeed();
    }
}
