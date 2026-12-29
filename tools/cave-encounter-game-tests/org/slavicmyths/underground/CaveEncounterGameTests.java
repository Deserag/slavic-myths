package org.slavicmyths.underground;

import com.mojang.authlib.GameProfile;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import org.slavicmyths.entity.boss.underground.EncounterMob;
import org.slavicmyths.entity.boss.underground.RoomBoss;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("slavicmyths_accessories278") @PrefixGameTestTemplate(false)
public final class CaveEncounterGameTests {
    private static final class ProbeConnection extends Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        ProbeConnection(){super(PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class ProbeListener extends ServerGamePacketListenerImpl {
        ProbeListener(ServerPlayer p){super(p.getServer(),new ProbeConnection(),p,CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(Packet<?> p){}
        @Override public void send(Packet<?> p,PacketSendListener listener){}
    }
    private record Fixture(BlockPos at,ServerPlayer player,boolean previousRule,java.util.List<net.minecraft.world.level.ChunkPos> forced){}
    private static Fixture room(GameTestHelper h,String kind,int marker){
        var w=h.getLevel();var origin=h.absolutePos(BlockPos.ZERO);BlockPos at=null;
        for(int i=0;i<1000;i++){
            var candidate=new BlockPos((Math.floorDiv(origin.getX(),64)+marker+i)*64+32,-24,(Math.floorDiv(origin.getZ(),64)+marker)*64+32);
            if(CaveEncounterRules.pick(CaveEncounterRules.seed(w.getSeed(),candidate.getX(),candidate.getY(),candidate.getZ())).equals(kind)){at=candidate;break;}
        }
        if(at==null)throw new AssertionError("No deterministic fixture cell");
        // Explicit fixture-only chunk preparation; production code uses getChunkNow exclusively.
        // The timer fixture fills this cell so random survey rays cannot consume a
        // different neighbouring profile or miss a tiny room for the whole test.
        int radius=marker==1408?30:12;
        var forced=new java.util.ArrayList<net.minecraft.world.level.ChunkPos>();
        for(int x=(at.getX()-radius-28)>>4;x<=(at.getX()+radius+2)>>4;x++)for(int z=(at.getZ()-radius-2)>>4;z<=(at.getZ()+radius+2)>>4;z++){
            var chunk=new net.minecraft.world.level.ChunkPos(x,z);
            if(!w.getForcedChunks().contains(chunk.toLong())){w.setChunkForced(x,z,true);forced.add(chunk);}w.getChunk(x,z);
        }
        for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++)for(int y=-2;y<=6;y++){
            boolean shell=x==-radius||x==radius||z==-radius||z==radius||y<0||y>=5;
            w.setBlock(at.offset(x,y,z),(shell?Blocks.STONE:Blocks.AIR).defaultBlockState(),2);
        }
        var p=new ServerPlayer(w.getServer(),w,new GameProfile(UUID.randomUUID(),"CaveProbe"),ClientInformation.createDefault());
        p.connection=new ProbeListener(p);p.setGameMode(GameType.SURVIVAL);p.setNoGravity(true);p.moveTo(at.getX()-(marker==1408?35:30)+.5,at.getY(),at.getZ()+.5);w.addNewPlayer(p);
        // These immediate attack fixtures represent an established player, after vanilla's
        // 60-tick login protection. Keep the actual mob/player hurt and effect pipeline.
        try{var grace=ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");grace.setAccessible(true);grace.setInt(p,0);}catch(ReflectiveOperationException e){throw new AssertionError(e);}
        // Manual placement tests enable spawning only for their synchronous assertions.
        // Otherwise the real exploration timer can legitimately plan the cell first.
        boolean old=w.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,w.getServer());
        return new Fixture(at,p,old,forced);
    }
    private static void process(GameTestHelper h){
        try{var method=EncounterPopulation.class.getDeclaredMethod("process",net.minecraft.server.level.ServerLevel.class);method.setAccessible(true);method.invoke(EncounterPopulation.data(h.getLevel()),h.getLevel());}
        catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
    private static void ready(GameTestHelper h,Runnable body,Fixture... fixtures){
        h.startSequence().thenWaitUntil(()->{
            for(var f:fixtures){
                for(var chunk:f.forced())h.assertTrue(h.getLevel().areEntitiesLoaded(chunk.toLong()),"Fixture entity storage still loading: "+chunk);
                h.assertTrue(h.getLevel().isPositionEntityTicking(f.at()),"Fixture chunk is not entity-ticking yet");
                h.assertTrue(h.getLevel().getEntitiesOfClass(ServerPlayer.class,f.player().getBoundingBox().inflate(1)).contains(f.player()),"Fixture player is not query-visible yet");
            }
        }).thenExecute(body);
    }
    private static void cleanup(GameTestHelper h,Fixture f){
        for(var mob:h.getLevel().getEntitiesOfClass(EncounterMob.class,new AABB(f.at()).inflate(64)))mob.discard();
        f.player().discard();h.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(f.previousRule(),h.getLevel().getServer());
        for(var chunk:f.forced())h.getLevel().setChunkForced(chunk.x,chunk.z,false);
    }
    @GameTest(batch="cave01",template="empty",timeoutTicks=1200)
    public static void naturalCaveRespectsLightRulesAndOneShotPopulation(GameTestHelper h){
        var f=room(h,"podzemnik",128);var w=h.getLevel();
        ready(h,()->{
            w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,w.getServer());
            h.assertTrue(!CaveEncounterSpawner.tryPlan(w,f.at()),"doMobSpawning ignored");
            w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true,w.getServer());
            w.setBlock(f.at().east(),Blocks.TORCH.defaultBlockState(),3);
            w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,w.getServer());
            h.runAfterDelay(10,()->{
                w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true,w.getServer());
                h.assertTrue(!CaveEncounterSpawner.tryPlan(w,f.at()),"Lit cave admitted an encounter");
                w.setBlock(f.at().east(),Blocks.AIR.defaultBlockState(),3);
                w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,w.getServer());
                h.runAfterDelay(10,()->{
                    try{
                        w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true,w.getServer());
                        h.assertTrue(CaveEncounterSpawner.tryPlan(w,f.at()),"Dark cave did not plan an encounter");
                        String root=CaveEncounterRules.cell(w.dimension().location().toString(),f.at().getX(),f.at().getY(),f.at().getZ());
                        var id=UUID.nameUUIDFromBytes((root+":0").getBytes(StandardCharsets.UTF_8));
                        for(int i=0;i<10;i++)process(h);
                        h.assertTrue(w.getEntity(id) instanceof EncounterMob,"No actual native cave spawn");
                        h.assertTrue(EncounterPopulation.data(w).ownsSpawn(root+":0",id),"Spawn ownership proof missing");
                        h.assertTrue(!CaveEncounterSpawner.tryPlan(w,f.at()),"Second visit rerolled the same cell");
                        h.assertTrue(w.getEntitiesOfClass(EncounterMob.class,new AABB(f.at()).inflate(16)).size()<=3,"Repeated processing duplicated the group");
                        h.assertTrue(w.getBlockState(f.at().below()).is(Blocks.STONE),"Population edited the floor");
                        h.succeed();
                    }finally{cleanup(h,f);}
                });
            });
        },f);
    }
    @GameTest(batch="cave02",template="empty",timeoutTicks=1200)
    public static void largeBossRequiresArenaAndIsNotDuplicated(GameTestHelper h){
        var f=room(h,"large_podzemnik",256);var w=h.getLevel();
        for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++)w.setBlock(f.at().offset(x,3,z),Blocks.STONE.defaultBlockState(),2);
        ready(h,()->{
            w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true,w.getServer());
            h.assertTrue(!CaveEncounterSpawner.tryPlan(w,f.at()),"Large boss admitted below a low ceiling");
            w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,w.getServer());
            for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++)w.setBlock(f.at().offset(x,3,z),Blocks.AIR.defaultBlockState(),2);
            h.runAfterDelay(10,()->{
                try{
                    w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true,w.getServer());
                    h.assertTrue(CaveEncounterSpawner.tryPlan(w,f.at()),"Large suitable cave did not plan boss");
                    for(int i=0;i<10;i++)process(h);
                    var bosses=w.getEntitiesOfClass(RoomBoss.class,new AABB(f.at()).inflate(16));
                    h.assertTrue(bosses.size()==1&&bosses.get(0).getMaxHealth()==300,"Missing, duplicated or rebalanced boss");
                    h.assertTrue(!CaveEncounterSpawner.tryPlan(w,f.at()),"Existing boss cell requeued");
                    h.succeed();
                }finally{cleanup(h,f);}
            });
        },f);
    }

    private static EncounterMob mob(GameTestHelper h,Fixture f,String kind){
        var mob=UndergroundMobs.encounter(kind).create(h.getLevel());
        if(mob==null)throw new AssertionError("Missing native factory: "+kind);
        mob.moveTo(f.at().getX()+.5,f.at().getY(),f.at().getZ()+.5);
        mob.bind(f.at(),"");mob.setNoAi(true);mob.setNoGravity(true);h.getLevel().addFreshEntity(mob);
        return mob;
    }
    private static void impact(EncounterMob mob,EncounterMob.Action action,int elapsed){
        try{
            var begin=EncounterMob.class.getDeclaredMethod("begin",EncounterMob.Action.class,int.class);begin.setAccessible(true);begin.invoke(mob,action,100);
            var clock=EncounterMob.class.getDeclaredField("elapsed");clock.setAccessible(true);clock.setInt(mob,elapsed);
            var step=mob.getClass().getDeclaredMethod("step");step.setAccessible(true);step.invoke(mob);
        }catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
    @GameTest(batch="cave03",template="empty",timeoutTicks=1200)
    public static void allThreeUseRealCaveSlotsAndOreGate(GameTestHelper h){
        var sh=room(h,"shubin",384);var zl=room(h,"zlyden",512);var sk=room(h,"skarbnik",640);
        ready(h,()->{
            try{
                h.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true,h.getLevel().getServer());
                // Remove all nearby fixture ores so the first rejection proves the habitat gate.
                for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)for(int y=-3;y<=3;y++){
                    var p=sk.at().offset(x,y,z);
                    if(h.getLevel().getBlockState(p).is(net.neoforged.neoforge.common.Tags.Blocks.ORES))h.getLevel().setBlock(p,Blocks.STONE.defaultBlockState(),2);
                }
                h.assertTrue(!CaveEncounterSpawner.tryPlan(h.getLevel(),sk.at()),"Skarbnik spawned without ore");
                h.getLevel().setBlock(sk.at().below(),Blocks.IRON_ORE.defaultBlockState(),2);
                String[] kinds={"shubin","zlyden","skarbnik"};Fixture[] fixtures={sh,zl,sk};
                for(int i=0;i<3;i++){
                    var f=fixtures[i];String kind=kinds[i];
                    h.assertTrue(CaveEncounterSpawner.tryPlan(h.getLevel(),f.at()),"Cannot plan "+kind);
                    for(int n=0;n<12;n++)process(h);
                    var found=h.getLevel().getEntitiesOfClass(EncounterMob.class,new AABB(f.at()).inflate(16),m->m.getType()==UndergroundMobs.encounter(kind));
                    h.assertTrue(kind.equals("zlyden")?found.size()>=2&&found.size()<=3:found.size()==1,"Wrong cave group for "+kind);
                    h.assertTrue(!CaveEncounterSpawner.tryPlan(h.getLevel(),f.at()),"Duplicate cell: "+kind);
                }
                h.succeed();
            }finally{cleanup(h,sk);cleanup(h,zl);cleanup(h,sh);}
        },sh,zl,sk);
    }
    @GameTest(batch="cave04",template="empty",timeoutTicks=1200)
    public static void shubinStoneLineCanBeDodged(GameTestHelper h){
        var f=room(h,"shubin",768);
        ready(h,()->{
        try{
            var mob=mob(h,f,"shubin");var p=f.player();p.moveTo(mob.getX()+6,mob.getY(),mob.getZ());mob.setTarget(p);
            impact(mob,EncounterMob.Action.THROW,20);
            h.assertTrue(p.getHealth()<p.getMaxHealth()&&p.hasEffect(net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN),"Stone line did not hit/apply fatigue");
            p.removeAllEffects();p.invulnerableTime=0;float hp=p.getHealth();
            // Preserve the locked aim while moving the victim off the line.
            try{
                var begin=EncounterMob.class.getDeclaredMethod("begin",EncounterMob.Action.class,int.class);begin.setAccessible(true);begin.invoke(mob,EncounterMob.Action.THROW,38);
                p.moveTo(p.getX(),p.getY(),p.getZ()+3);
                var clock=EncounterMob.class.getDeclaredField("elapsed");clock.setAccessible(true);clock.setInt(mob,20);
                var step=mob.getClass().getDeclaredMethod("step");step.setAccessible(true);step.invoke(mob);
            }catch(ReflectiveOperationException e){throw new AssertionError(e);}
            h.assertTrue(p.getHealth()==hp&&!p.hasEffect(net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN),"Dodging the locked line failed");h.succeed();
        }finally{cleanup(h,f);}
        },f);
    }
    @GameTest(batch="cave05",template="empty",timeoutTicks=1200)
    public static void zlydenPackSharesCurseCooldown(GameTestHelper h){
        var f=room(h,"zlyden",896);
        ready(h,()->{
        try{
            var first=mob(h,f,"zlyden");var second=mob(h,f,"zlyden");var p=f.player();p.moveTo(first.getX()+1,first.getY(),first.getZ());first.setTarget(p);second.setTarget(p);
            impact(first,EncounterMob.Action.LUNGE,14);
            h.assertTrue(p.hasEffect(net.minecraft.world.effect.MobEffects.HUNGER)&&p.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),"Missing initial curse");
            p.removeAllEffects();p.invulnerableTime=0;impact(second,EncounterMob.Action.LUNGE,14);
            h.assertTrue(!p.hasEffect(net.minecraft.world.effect.MobEffects.HUNGER)&&!p.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),"Pack bypassed shared curse cooldown");h.succeed();
        }finally{cleanup(h,f);}
        },f);
    }
    @GameTest(batch="cave06",template="empty",timeoutTicks=1200)
    public static void skarbnikWarningAndOpenShellSurviveSave(GameTestHelper h){
        var f=room(h,"skarbnik",1024);
        ready(h,()->{
        try{
            h.getLevel().setBlock(f.at().below(),Blocks.IRON_ORE.defaultBlockState(),2);
            var guardian=(org.slavicmyths.entity.creatures.underground.Skarbnik)mob(h,f,"skarbnik");var p=f.player();p.moveTo(guardian.getX()+1,guardian.getY(),guardian.getZ());
            guardian.mined(p,f.at().below());h.assertTrue(guardian.getTarget()==null,"First mining ignored warning grace");
            var tag=new net.minecraft.nbt.CompoundTag();guardian.addAdditionalSaveData(tag);
            h.assertTrue(tag.getLong("SkarbnikVein")==f.at().below().asLong(),"Lost guarded vein");
            var warning=tag.getList("SkarbnikWarnings",10).getCompound(0);h.assertTrue(warning.getLong("Ready")==h.getLevel().getGameTime()+60,"Warning grace differs from three seconds");
            warning.putLong("Ready",h.getLevel().getGameTime()-1);guardian.readAdditionalSaveData(tag);guardian.mined(p,f.at().below());
            h.assertTrue(guardian.getTarget()==p,"Continued mining after restored warning did not provoke guardian");
            impact(guardian,EncounterMob.Action.HEAVY,18);h.assertTrue(guardian.exposed(),"Heavy attack did not expose core");
            var saved=new net.minecraft.nbt.CompoundTag();guardian.addAdditionalSaveData(saved);h.assertTrue(saved.getInt("SkarbnikExposed")==80,"Exposure differs from four seconds");
            guardian.readAdditionalSaveData(saved);h.assertTrue(guardian.exposed(),"Reload closed exposed shell early");h.succeed();
        }finally{cleanup(h,f);}
        },f);
    }

    @GameTest(batch="cave07",template="empty",timeoutTicks=1200)
    public static void skarbnikClosedShellActuallyReducesDamage(GameTestHelper h){
        var f=room(h,"skarbnik",1152);
        ready(h,()->{
        try{
            var mob=(org.slavicmyths.entity.creatures.underground.Skarbnik)mob(h,f,"skarbnik");
            mob.hurt(mob.damageSources().playerAttack(f.player()),10);float closed=48-mob.getHealth();
            mob.setHealth(48);mob.invulnerableTime=0;mob.setTarget(f.player());f.player().moveTo(mob.getX()+1,mob.getY(),mob.getZ());
            impact(mob,EncounterMob.Action.HEAVY,18);mob.hurt(mob.damageSources().playerAttack(f.player()),10);float open=48-mob.getHealth();
            h.assertTrue(closed>0&&open>closed,"Open shell did not increase actual incoming damage: "+closed+" / "+open);h.succeed();
        }finally{cleanup(h,f);}
        },f);
    }
    @GameTest(batch="cave08",template="empty",timeoutTicks=1200)
    public static void nativeLootTablesAndRealDeathsDropDistinctLoot(GameTestHelper h){
        var f=room(h,"shubin",1280);
        ready(h,()->{
        try{
            String[] kinds={"shubin","zlyden","skarbnik"};String[] common={"minecraft:coal","minecraft:string","minecraft:raw_iron"};
            for(int i=0;i<kinds.length;i++){
                var mob=mob(h,f,kinds[i]);var p=f.player();
                var params=new net.minecraft.world.level.storage.loot.LootParams.Builder(h.getLevel())
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY,mob)
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN,mob.position())
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE,mob.damageSources().playerAttack(p))
                    .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.LAST_DAMAGE_PLAYER,p)
                    .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ATTACKING_ENTITY,p)
                    .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DIRECT_ATTACKING_ENTITY,p)
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY);
                var key=net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","entities/"+kinds[i]));
                var table=h.getLevel().getServer().reloadableRegistries().getLootTable(key);
                var seen=new java.util.HashSet<String>();
                for(int seed=1;seed<=256;seed++){
                    var drops=table.getRandomItems(params,seed*70331L);boolean primary=false;
                    for(var stack:drops){String id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();seen.add(id);if(id.equals(common[i]))primary=true;h.assertTrue(stack.getCount()>0&&stack.getCount()<=5,"Illegal loot count "+kinds[i]);}
                    h.assertTrue(primary,"Missing guaranteed primary loot: "+kinds[i]);
                }
                h.assertTrue(seen.size()==(i==0?3:i==1?3:4),"Missing rare loot in deterministic samples: "+kinds[i]+seen);
                for(var drop:h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(f.at()).inflate(10)))drop.discard();
                mob.hurt(mob.damageSources().playerAttack(p),1000);
                final String expected=common[i];
                h.assertTrue(!mob.isAlive(),"Native death did not occur: "+kinds[i]);
                h.assertTrue(h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(f.at()).inflate(10)).stream().anyMatch(e->net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getItem().getItem()).toString().equals(expected)),"Native death lost loot: "+kinds[i]);
                mob.discard();
            }
            h.succeed();
        }finally{cleanup(h,f);}
        },f);
    }

    @GameTest(batch="cave09",template="empty",timeoutTicks=1200)
    public static void explorationTimerDiscoversAndSpawnsPackWithoutManualPlanning(GameTestHelper h){
        var f=room(h,"zlyden",1408);var w=h.getLevel();
        String root=CaveEncounterRules.cell(w.dimension().location().toString(),f.at().getX(),f.at().getY(),f.at().getZ());
        var id=UUID.nameUUIDFromBytes((root+":0").getBytes(StandardCharsets.UTF_8));
        // Do not call survey, tryPlan, process, or addFreshEntity. Production level ticks
        // must discover the dark habitat and drain the native population queue themselves.
        ready(h,()->{
        w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true,w.getServer());
        h.succeedWhen(()->{
            // Keep this admission fixture uncrowded while doMobSpawning is enabled.
            // Vanilla mobs spawned inside the dark fixture must not fill the separate
            // 48-monster safety cap before the encounter timer gets its first turn.
            for(var mob:w.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class,new AABB(f.at()).inflate(128),m->!(m instanceof EncounterMob)))mob.discard();
            h.assertTrue(w.getEntity(id) instanceof org.slavicmyths.entity.creatures.underground.Zlyden,"Exploration timer has not discovered the pack yet");
            h.assertTrue(EncounterPopulation.data(w).ownsSpawn(root+":0",id),"Automatic spawn has no native ownership");
            int count=0;for(int i=0;i<3;i++)if(w.getEntity(UUID.nameUUIDFromBytes((root+":"+i).getBytes(StandardCharsets.UTF_8))) instanceof org.slavicmyths.entity.creatures.underground.Zlyden)count++;
            h.assertTrue(count>=2,"Automatic pack has not completed placement");
            cleanup(h,f);
        });
        },f);
    }

    @GameTest(batch="cave10",template="empty",timeoutTicks=1200)
    public static void packSearchesSafeFloorWhenSideOffsetsCrossNaturalHoles(GameTestHelper h){
        var f=room(h,"zlyden",1536);var w=h.getLevel();
        w.setBlock(f.at().offset(-2,-1,2),Blocks.AIR.defaultBlockState(),2);
        w.setBlock(f.at().offset(2,-1,2),Blocks.AIR.defaultBlockState(),2);
        ready(h,()->{
            try{
                long seed=CaveEncounterRules.seed(w.getSeed(),f.at().getX(),f.at().getY(),f.at().getZ());
                int expected=CaveEncounterRules.group("zlyden",seed);
                w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true,w.getServer());
                h.assertTrue(CaveEncounterSpawner.tryPlan(w,f.at()),"Valid central floor rejected");
                for(int n=0;n<50;n++)process(h);
                int count=w.getEntitiesOfClass(org.slavicmyths.entity.creatures.underground.Zlyden.class,new AABB(f.at()).inflate(20)).size();
                h.assertTrue(count==expected,"Pack abandoned safe fallback positions beside holes: "+count+" / "+expected);h.succeed();
            }finally{cleanup(h,f);}
        },f);
    }
}
