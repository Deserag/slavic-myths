package org.slavicmyths.hellqa;

import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.entity.creatures.spirits.*;
import org.slavicmyths.entity.creatures.water.*;
import org.slavicmyths.entity.creatures.wildlife.*;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.world.WildlifeSpawns;
import org.slavicmyths.water.WaterSpawns;
import org.slavicmyths.water.RusalkaActions;
import org.slavicmyths.entity.spawn.WildlifeFamilyPlan;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class CreatureContractsQA {
    private static ServerPlayer player(GameTestHelper t){
        var p=FakePlayerFactory.get(t.getLevel(),new GameProfile(UUID.randomUUID(),"CreatureQA"));
        p.getInventory().clearContent();p.getAbilities().instabuild=false;
        var pos=t.absolutePos(new BlockPos(1,2,1));p.setPos(pos.getX()+.5,pos.getY(),pos.getZ()+.5);
        return p;
    }
    private static void held(ServerPlayer p,Item item,int count){p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item,count));}
    private static void at(Mob mob,BlockPos pos){mob.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);}
    @GameTest(template="empty")
    public static void registryOrdinaryCreatureMatrix(GameTestHelper t){
        String[] names={"domovoy","leshy","kikimora","poludnitsa","polevik","bannik","igosha","nochnitsa","bolotnik","vodyanoy","rusalka","brown_bear","bear_cub","forest_wolf","boar","stag","doe","pike","carp","crayfish"};
        for(String name:names){
            var id=ResourceLocation.fromNamespaceAndPath("slavicmyths",name);
            t.assertTrue(BuiltInRegistries.ENTITY_TYPE.containsKey(id),"Missing registry "+name);
            var type=BuiltInRegistries.ENTITY_TYPE.get(id);var entity=type.create(t.getLevel());
            t.assertTrue(entity instanceof Mob,"Factory did not create mob "+name);
            var mob=(Mob)entity;
            try{
                t.assertTrue(mob.getType()==type&&mob.isAlive(),"Wrong type or dead "+name);
                t.assertTrue(Float.isFinite(mob.getMaxHealth())&&mob.getMaxHealth()>0&&mob.getHealth()>0&&mob.getHealth()<=mob.getMaxHealth(),"Invalid health "+name);
                t.assertTrue(mob.getBbWidth()>0&&mob.getBbHeight()>0&&mob.getNavigation()!=null,"Invalid hitbox/navigation "+name);
                t.assertTrue(Double.isFinite(mob.getAttributeValue(Attributes.MOVEMENT_SPEED))&&mob.getAttributeValue(Attributes.MOVEMENT_SPEED)>0,"Invalid movement attribute "+name);
                var tag=new CompoundTag();mob.saveWithoutId(tag);var copy=(Mob)type.create(t.getLevel());
                try{copy.load(tag);t.assertTrue(copy.getUUID().equals(mob.getUUID())&&copy.getType()==type&&Math.abs(copy.getHealth()-mob.getHealth())<.01,"Entity round-trip "+name);}
                finally{copy.discard();}
            }finally{mob.discard();}
        }
        System.out.println("CREATURE_QA registry_and_nbt species="+names.length);t.succeed();
    }
    @GameTest(template="empty")
    public static void domovoyGiftCooldownAndPlayerIsolation(GameTestHelper t){
        var a=player(t);var b=player(t);var mob=ModEntities.DOMOVOY.get().create(t.getLevel());
        var copy=ModEntities.DOMOVOY.get().create(t.getLevel());
        try{
            held(a,Items.BREAD,2);mob.interact(a,InteractionHand.MAIN_HAND);
            t.assertTrue(mob.reputation(a)==10&&mob.reputation(b)==0&&a.getMainHandItem().getCount()==1,"Gift did not isolate player or consume exactly once");
            mob.interact(a,InteractionHand.MAIN_HAND);
            t.assertTrue(mob.reputation(a)==10&&a.getMainHandItem().getCount()==1,"Gift cooldown bypass");
            held(b,Items.HONEY_BOTTLE,1);mob.interact(b,InteractionHand.MAIN_HAND);
            t.assertTrue(mob.reputation(b)==10&&b.getInventory().countItem(Items.GLASS_BOTTLE)==1&&b.getInventory().countItem(Items.HONEY_BOTTLE)==0,"Independent gift or container return failed");
            var tag=new CompoundTag();mob.saveWithoutId(tag);copy.load(tag);
            copy.interact(a,InteractionHand.MAIN_HAND);
            t.assertTrue(copy.reputation(a)==10&&copy.reputation(b)==10&&a.getMainHandItem().getCount()==1,"Gift cooldown/reputation lost after load");
        }finally{mob.discard();copy.discard();a.getInventory().clearContent();b.getInventory().clearContent();}
        t.succeed();
    }
    @GameTest(template="empty")
    public static void domovoyHomeOwnershipAndLegacyNbt(GameTestHelper t){
        var a=player(t);var b=player(t);var mob=ModEntities.DOMOVOY.get().create(t.getLevel());var copy=ModEntities.DOMOVOY.get().create(t.getLevel());
        try{
            var home=t.absolutePos(new BlockPos(1,1,1));
            t.assertTrue(!mob.canBind(a)&&mob.removeWhenFarAway(10000),"Neutral unbound spirit");
            mob.bind(a,home);t.assertTrue(mob.removeWhenFarAway(10000),"Neutral spirit bound without reputation");
            var tag=new CompoundTag();mob.saveWithoutId(tag);var list=new ListTag();
            for(var p:List.of(a,b)){var entry=new CompoundTag();entry.putUUID("Player",p.getUUID());entry.putInt("Reputation",80);list.add(entry);}
            tag.put("Relations",list);mob.load(tag);
            t.assertTrue(mob.canBind(a)&&mob.canBind(b),"Friendly fixture not loaded");
            mob.bind(a,home);t.assertTrue(mob.canBind(a)&&!mob.canBind(b)&&!mob.removeWhenFarAway(10000),"Owner lock or despawn policy failed");
            var saved=new CompoundTag();mob.saveWithoutId(saved);copy.load(saved);
            t.assertTrue(copy.canBind(a)&&!copy.canBind(b)&&!copy.removeWhenFarAway(10000)&&copy.reputation(b)==80,"Home owner/reputation lost");
            var after=new CompoundTag();copy.saveWithoutId(after);
            t.assertTrue(after.hasUUID("Owner")&&after.getUUID("Owner").equals(a.getUUID())&&after.getLong("Home")==home.asLong(),"Legacy home data changed");
        }finally{mob.discard();copy.discard();}
        t.succeed();
    }
    @GameTest(template="empty")
    public static void leshyAndPolevikSeparateWarningThresholds(GameTestHelper t){
        var a=player(t);var b=player(t);
        var leshy=ModEntities.LESHY.get().create(t.getLevel());var pole=ModEntities.POLEVIK.get().create(t.getLevel());
        try{
            for(int i=0;i<3;i++){leshy.disturb(a);t.assertTrue(leshy.getTarget()==null,"Leshy attacked before fourth disturbance");}
            leshy.disturb(b);t.assertTrue(leshy.getTarget()==null,"Leshy shared disturbance counters");
            leshy.disturb(a);t.assertTrue(leshy.getTarget()==a&&leshy.state()==3,"Leshy did not provoke fourth disturbance");
            for(int i=0;i<2;i++){pole.disturb(b);t.assertTrue(pole.getTarget()==null,"Polevik attacked before third disturbance");}
            pole.disturb(a);t.assertTrue(pole.getTarget()==null,"Polevik shared disturbance counters");
            pole.disturb(b);t.assertTrue(pole.getTarget()==b&&pole.state()==3,"Polevik did not provoke third disturbance");
            var tag=new CompoundTag();leshy.saveWithoutId(tag);var reloaded=ModEntities.LESHY.get().create(t.getLevel());
            try{reloaded.load(tag);t.assertTrue(reloaded.getTarget()==null&&reloaded.state()<3,"Transient attack persisted after reload");}
            finally{reloaded.discard();}
        }finally{leshy.discard();pole.discard();}
        t.succeed();
    }
    @GameTest(template="empty")
    public static void vodyanoyPressureGiftCooldownAndReload(GameTestHelper t){
        var a=player(t);var b=player(t);var mob=ModEntities.VODYANOY.get().create(t.getLevel());var copy=ModEntities.VODYANOY.get().create(t.getLevel());
        try{
            mob.pressure(a,20);mob.pressure(a,20);
            t.assertTrue(mob.reputation(a)==-20&&mob.reputation(b)==0&&mob.getTarget()==a,"Water pressure cooldown or player isolation");
            held(a,Items.BREAD,2);mob.interact(a,InteractionHand.MAIN_HAND);mob.interact(a,InteractionHand.MAIN_HAND);
            t.assertTrue(mob.reputation(a)==-10&&a.getMainHandItem().getCount()==1&&mob.getTarget()==null&&mob.permits(a),"Gift did not clear hostility or applied twice");
            var tag=new CompoundTag();mob.saveWithoutId(tag);copy.load(tag);
            copy.pressure(a,20);copy.interact(a,InteractionHand.MAIN_HAND);
            t.assertTrue(copy.reputation(a)==-10&&copy.reputation(b)==0&&a.getMainHandItem().getCount()==1&&copy.permits(a),"Water memory/cooldowns lost");
        }finally{mob.discard();copy.discard();a.getInventory().clearContent();}
        t.succeed();
    }
    @GameTest(template="empty")
    public static void rusalkaReloadBoundsAndAttackReset(GameTestHelper t){
        var mob=ModEntities.RUSALKA.get().create(t.getLevel());var copy=ModEntities.RUSALKA.get().create(t.getLevel());
        try{
            var tag=new CompoundTag();mob.saveWithoutId(tag);long now=t.getLevel().getGameTime();
            RusalkaActions.writeMemory(tag,now+99999,now+99999,999);
            copy.load(tag);var saved=new CompoundTag();copy.saveWithoutId(saved);
            t.assertTrue(saved.getLong("RusalkaSilentUntil")==now+120&&saved.getLong("RusalkaNextDive")==now+160&&saved.getInt("RusalkaWatching")==100,"Rusalka persisted bounds");
            t.assertTrue(copy.getTarget()==null&&copy.visualAction()==RusalkaActions.IDLE&&!copy.singing(),"Rusalka stale active state");
        }finally{mob.discard();copy.discard();}
        t.succeed();
    }
    @GameTest(template="empty",batch="creature_family")
    public static void wildlifeFamilyPlacementAndNoDuplicate(GameTestHelper t){
        var w=t.getLevel();var center=t.absolutePos(new BlockPos(1,2,1));
        for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++){
            w.setBlock(center.offset(x,-1,z),Blocks.DIRT.defaultBlockState(),3);
            for(int y=0;y<3;y++)w.setBlock(center.offset(x,y,z),Blocks.AIR.defaultBlockState(),3);
        }
        var bear=ModEntities.BROWN_BEAR.get().create(w);at(bear,center);
        try{
            t.assertTrue(w.addFreshEntity(bear),"Parent spawn failed");
            t.assertTrue(!bear.family(0)&&!bear.family(3),"Invalid family size accepted");
            t.assertTrue(bear.family(2)&&bear.isMother(),"Valid bear family failed");
            var children=w.getEntitiesOfClass(WildlifeEntity.class,new AABB(center).inflate(6),c->bear.getUUID().equals(c.parentId()));
            t.assertTrue(children.size()==2&&children.stream().allMatch(c->c.kind()==WildlifeEntity.Kind.CUB&&c.isBaby()),"Wrong child count or parent");
            t.assertTrue(!bear.family(1),"Second family spawned");
            var tag=new CompoundTag();bear.saveWithoutId(tag);var copy=ModEntities.BROWN_BEAR.get().create(w);
            try{copy.load(tag);t.assertTrue(copy.isMother()&&!copy.family(2)&&copy.getMaxHealth()==bear.getMaxHealth(),"Mother state not persisted");}
            finally{copy.discard();}
            children.forEach(Entity::discard);
        }finally{bear.discard();w.getEntitiesOfClass(WildlifeEntity.class,new AABB(center).inflate(6),c->bear.getUUID().equals(c.parentId())).forEach(Entity::discard);}
        t.succeed();
    }
    @GameTest(template="empty")
    public static void deerFawnIdentityAndStatsRoundTrip(GameTestHelper t){
        var a=ModEntities.DOE.get().create(t.getLevel());var b=ModEntities.DOE.get().create(t.getLevel());var parent=UUID.randomUUID();
        try{
            float adultWidth=a.getBbWidth();a.fawn(parent);
            t.assertTrue(a.isFawn()&&a.isBaby()&&a.parentId().equals(parent)&&a.getBbWidth()<adultWidth&&a.getMaxHealth()==12&&a.getAttributeValue(Attributes.ATTACK_DAMAGE)==0,"Incorrect fawn stats");
            var tag=new CompoundTag();a.saveWithoutId(tag);b.load(tag);
            t.assertTrue(b.isFawn()&&b.isBaby()&&parent.equals(b.parentId())&&Math.abs(b.getBbWidth()-a.getBbWidth())<.001&&b.getMaxHealth()==12,"Fawn identity/stats lost");
            t.assertTrue(!b.family(1),"Fawn allowed to become parent");
        }finally{a.discard();b.discard();}
        t.succeed();
    }
    @GameTest(template="empty")
    public static void wildlifeSpawnPlanSeededDistribution(GameTestHelper t){
        int n=10000, bears=0, deer=0;var r=RandomSource.create(20261217);
        for(int i=0;i<n;i++){
            var b=WildlifeFamilyPlan.bear(r,true);var d=WildlifeFamilyPlan.deer(r);
            t.assertTrue(b.babies()>=0&&b.babies()<=2&&d.babies()>=0&&d.babies()<=2,"Invalid family count");
            t.assertTrue((b.babies()>0)==(b.adult()==WildlifeFamilyPlan.Adult.MOTHER_BEAR),"Bear plan inconsistent");
            t.assertTrue(d.babies()==0||d.adult()==WildlifeFamilyPlan.Adult.DOE,"Fawn without doe");
            if(b.babies()>0)bears++;if(d.babies()>0)deer++;
        }
        t.assertTrue(bears>=450&&bears<=750&&deer>=800&&deer<=1200,"Seeded family plan outside broad expected band");
        System.out.println("CREATURE_QA family_plan samples="+n+" bears="+bears+" deer="+deer);t.succeed();
    }
    @GameTest(template="empty",batch="creature_spawn_rules")
    public static void riverAndLandSpawnRuleNegativeCases(GameTestHelper t){
        var w=t.getLevel();var p=t.absolutePos(new BlockPos(1,2,1));var r=RandomSource.create(42);
        w.setBlock(p.below(),Blocks.STONE.defaultBlockState(),3);w.setBlock(p,Blocks.AIR.defaultBlockState(),3);w.setBlock(p.above(),Blocks.AIR.defaultBlockState(),3);
        t.assertTrue(!WildlifeSpawns.canSpawn(ModEntities.BROWN_BEAR.get(),w,MobSpawnType.NATURAL,p,r),"Bear accepted stone floor");
        for(var type:List.of(ModEntities.PIKE.get(),ModEntities.CARP.get(),ModEntities.CRAYFISH.get()))
            t.assertTrue(!WaterSpawns.riverAnimal(type,w,MobSpawnType.NATURAL,p,r),"Dry aquatic spawn");
        w.setBlock(p,Blocks.WATER.defaultBlockState(),3);w.setBlock(p.above(),Blocks.WATER.defaultBlockState(),3);
        t.assertTrue(!WildlifeSpawns.canSpawn(ModEntities.BROWN_BEAR.get(),w,MobSpawnType.NATURAL,p,r),"Land animal accepted water");
        t.assertTrue(WaterSpawns.riverAnimal(ModEntities.CRAYFISH.get(),w,MobSpawnType.NATURAL,p,r)&&!WaterSpawns.riverAnimal(ModEntities.PIKE.get(),w,MobSpawnType.NATURAL,p,r),"Crayfish and pike bottom rules");
        w.setBlock(p.below(),Blocks.WATER.defaultBlockState(),3);
        t.assertTrue(WaterSpawns.riverAnimal(ModEntities.PIKE.get(),w,MobSpawnType.NATURAL,p,r)&&WaterSpawns.riverAnimal(ModEntities.CARP.get(),w,MobSpawnType.NATURAL,p,r)&&!WaterSpawns.riverAnimal(ModEntities.CRAYFISH.get(),w,MobSpawnType.NATURAL,p,r),"Deep water species rules");
        w.setBlock(p,Blocks.AIR.defaultBlockState(),3);w.setBlock(p.above(),Blocks.AIR.defaultBlockState(),3);w.setBlock(p.below(),Blocks.STONE.defaultBlockState(),3);
        t.succeed();
    }
}
