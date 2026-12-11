package org.slavicmyths.hellqa;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.world.dimensions.end.*;
import org.slavicmyths.worldgen.StructureCandidates;

/** Disposable native runtime QA. Neither this class nor its test data enter the production jar. */
@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class LighthouseQaTests {
    private static void check(boolean yes,String message){if(!yes)throw new GameTestAssertException(message);}

    private static final class MotherCombatConnection extends net.minecraft.network.Connection{
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        MotherCombatConnection(){super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class MotherCombatListener extends net.minecraft.server.network.ServerGamePacketListenerImpl{
        MotherCombatListener(net.minecraft.server.level.ServerPlayer p){super(p.getServer(),new MotherCombatConnection(),p,net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet){}
        @Override public void send(net.minecraft.network.protocol.Packet<?> packet,net.minecraft.network.PacketSendListener listener){}
    }
    /** Actual native casts against a connected-to-level survival fixture, armor and apple buffs. */
    private static void motherCombatPressure(net.minecraft.server.level.ServerLevel w,org.slavicmyths.entity.boss.end.dragonmother.MotherDragon mother){
        var p=new net.minecraft.server.level.ServerPlayer(w.getServer(),w,new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"MotherCombatQA"),net.minecraft.server.level.ClientInformation.createDefault());
        p.connection=new MotherCombatListener(p);
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        p.setNoGravity(true);
        p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(200);
        p.setHealth(200);
        p.moveTo(mother.getX(),mother.getY(),mother.getZ()+2.8,180,0);
        w.addNewPlayer(p);
        try{
            for(int i=0;i<65;i++){p.tick();p.doTick();}
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(Items.DIAMOND_HELMET));
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST,new ItemStack(Items.DIAMOND_CHESTPLATE));
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS,new ItemStack(Items.DIAMOND_LEGGINGS));
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET,new ItemStack(Items.DIAMOND_BOOTS));
            // Equipment modifiers are refreshed by a real entity tick, not by setItemSlot alone.
            p.tick();p.doTick();
            check(p.getArmorValue()>=20,"diamond armor attributes active: "+p.getArmorValue());
            var resistance=net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE;
            var absorption=net.minecraft.world.effect.MobEffects.ABSORPTION;
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(resistance,1200,0));
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(absorption,1200,3));
            p.setAbsorptionAmount(16);
            p.setHealth(200);
            var begin=mother.getClass().getDeclaredMethod("begin",net.minecraft.server.level.ServerLevel.class,org.slavicmyths.entity.boss.end.dragonmother.MotherDragonRules.Skill.class,net.minecraft.server.level.ServerPlayer.class);begin.setAccessible(true);
            var cast=mother.getClass().getDeclaredMethod("cast",net.minecraft.server.level.ServerLevel.class);cast.setAccessible(true);
            var field=mother.getClass().getDeclaredField("AGE");field.setAccessible(true);
            @SuppressWarnings("unchecked") var age=(net.minecraft.network.syncher.EntityDataAccessor<Integer>)field.get(null);
            float total=0;
            for(var skill:new org.slavicmyths.entity.boss.end.dragonmother.MotherDragonRules.Skill[]{
                org.slavicmyths.entity.boss.end.dragonmother.MotherDragonRules.Skill.AXE,
                org.slavicmyths.entity.boss.end.dragonmother.MotherDragonRules.Skill.HAMMER,
                org.slavicmyths.entity.boss.end.dragonmother.MotherDragonRules.Skill.LIGHT,
                org.slavicmyths.entity.boss.end.dragonmother.MotherDragonRules.Skill.DARK}){
                p.moveTo(mother.getX(),mother.getY(),mother.getZ()+2.8,180,0);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);p.invulnerableTime=0;
                float before=p.getHealth()+p.getAbsorptionAmount();
                begin.invoke(mother,w,skill,p);
                for(int tick=1;tick<=skill.duration;tick++){
                    mother.getEntityData().set(age,tick);
                    if(p.invulnerableTime>0)p.invulnerableTime--;
                    cast.invoke(mother,w);
                    if(tick<12)check(p.getHealth()+p.getAbsorptionAmount()==before,"damage before windup "+skill);
                }
                float loss=before-p.getHealth()-p.getAbsorptionAmount();
                check(loss>0,"armored survival player received no damage from "+skill);
                total+=loss;
                System.out.println("MOTHER_DRAGON_NATIVE_HIT "+skill+" effectiveLoss="+loss+" health="+p.getHealth()+" absorption="+p.getAbsorptionAmount());
            }
            check(total>16&&p.getHealth()<200,"attacks must exhaust enchanted apple absorption and affect health: "+total);
            check(p.isAlive(),"fixture must remain alive for autonomous selection");
            var ready=mother.getClass().getDeclaredField("ready");ready.setAccessible(true);java.util.Arrays.fill((long[])ready.get(mother),0);
            var rest=mother.getClass().getDeclaredField("rest");rest.setAccessible(true);rest.setInt(mother,0);
            p.moveTo(mother.getX(),mother.getY(),mother.getZ()+3,180,0);
            mother.aiStep();
            check(mother.skill()!=org.slavicmyths.entity.boss.end.dragonmother.MotherDragonRules.Skill.IDLE,"autonomous attack selection");
            System.out.println("MOTHER_DRAGON_COMBAT_PASS armored survival, apple absorption, physical/magic hits, autonomous selection, total="+total);
        }catch(ReflectiveOperationException ex){throw new GameTestAssertException("Mother combat fixture: "+ex);}
        finally{w.removePlayerImmediately(p,net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);}
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void sirinGuardBlockedPatrol(GameTestHelper t){
        var w=t.getLevel();
        var cell=t.absolutePos(new BlockPos(2,2,2));
        var wall=cell.east();
        var blocks=java.util.List.of(cell,cell.above(),wall,wall.above(),cell.above(2));
        var previous=blocks.stream().map(w::getBlockState).toList();
        try{
            w.setBlock(cell,Blocks.AIR.defaultBlockState(),3);
            w.setBlock(cell.above(),Blocks.AIR.defaultBlockState(),3);
            for(var pos:java.util.List.of(wall,wall.above(),cell.above(2)))w.setBlock(pos,Blocks.STONE.defaultBlockState(),3);
            for(var profile:org.slavicmyths.entity.creatures.end.sirin.SirinGuardProfile.values()){
                var guard=org.slavicmyths.entity.creatures.end.sirin.SirinGuardContent.TYPE.get().create(w);
                check(guard!=null,"guard creation");
                try{
                    guard.moveTo(cell.getX()+.66,cell.getY()+.01,cell.getZ()+.5,0,0);
                    guard.configure(profile,cell);
                    check(w.noCollision(guard,guard.getBoundingBox()),"fixture starts in free space");
                    var destination=guard.getClass().getDeclaredField("destination");destination.setAccessible(true);
                    var retry=guard.getClass().getDeclaredField("retry");retry.setAccessible(true);
                    destination.set(guard,guard.position().add(4,0,0));retry.setInt(guard,100);
                    guard.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
                    // Reproduce the actual crash: wall blocks forward motion, ceiling blocks ascent.
                    // aiStep must survive steer() invalidating destination in the same tick.
                    guard.aiStep();
                    check(destination.get(guard)==null,"blocked flight did not invalidate patrol for "+profile);
                    check(guard.getDeltaMovement().lengthSqr()<1e-8,"blocked guard did not stop");
                    guard.aiStep();
                    check(guard.isAlive(),"guard survived next patrol tick");
                }finally{guard.discard();}
            }
        }catch(ReflectiveOperationException e){throw new GameTestAssertException("Sirin patrol fixture: "+e);}
        finally{for(int i=0;i<blocks.size();i++)w.setBlock(blocks.get(i),previous.get(i),3);}
        System.out.println("SIRIN_GUARD_BLOCKED_PATROL_PASS all three profiles, invalidated destination, next tick");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void manualGenerationPolicy(GameTestHelper t){
        var w=t.getLevel();
        var src=w.getServer().createCommandSourceStack().withLevel(w).withPermission(2);
        var dispatcher=w.getServer().getCommands().getDispatcher();
        for(String command:new String[]{"slavicmyths dev generate great_lighthouse","slavicmyths dev generate great_lighthouse 5000 180 5000","slavicmyths dev generate great_lighthouse force","slavicmyths dev generate great_lighthouse force 5000 180 5000"}){
            var parsed=dispatcher.parse(command,src);
            check(!parsed.getReader().canRead()&&parsed.getContext().getCommand()!=null,"manual command not registered: "+command);
        }
        check(org.slavicmyths.worldgen.LighthouseGenerationJobs.defaultOrigin(src).getY()==180,"Overworld default height");
        var end=w.getServer().getLevel(Level.END);
        check(end!=null&&org.slavicmyths.worldgen.LighthouseGenerationJobs.defaultOrigin(src.withLevel(end)).getY()==112,"End default height");
        var piece=new GreatLighthousePiece(new BlockPos(0,180,0),570L);
        check(piece.manualAffects(piece.manualColumn(0,0),180),"floor planned");
        check(piece.manualAffects(piece.manualColumn(0,0),220)&&piece.manualState(piece.manualColumn(0,0),220).isAir(),"hollow shaft clearance");
        check(!piece.manualAffects(piece.manualColumn(99,99),220),"outside actual footprint ignored");
        check(piece.manualState(piece.manualColumn(0,0),292).is(LighthouseBlocks.CORE.get()),"manual heart");
        check(piece.manualState(piece.manualColumn(2,0),292).getValue(LighthouseCoreBlock.SATELLITE),"manual auxiliary heart");
        check(org.slavicmyths.worldgen.LighthouseGenerationJobs.replaceable(Blocks.END_STONE.defaultBlockState(),false),"natural End terrain");
        check(org.slavicmyths.worldgen.LighthouseGenerationJobs.replaceable(ObsidianRidgeBlocks.CRYSTAL_STONE.get().defaultBlockState(),false),"mod End terrain");
        check(org.slavicmyths.worldgen.LighthouseGenerationJobs.replaceable(Blocks.DIRT.defaultBlockState(),false),"Overworld terrain");
        check(!org.slavicmyths.worldgen.LighthouseGenerationJobs.replaceable(Blocks.DIAMOND_BLOCK.defaultBlockState(),false),"ordinary construction protected");
        check(org.slavicmyths.worldgen.LighthouseGenerationJobs.replaceable(Blocks.DIAMOND_BLOCK.defaultBlockState(),true),"explicit force");
        check(!org.slavicmyths.worldgen.LighthouseGenerationJobs.replaceable(Blocks.CHEST.defaultBlockState(),true),"container protection");
        check(!org.slavicmyths.worldgen.LighthouseGenerationJobs.replaceable(Blocks.BEDROCK.defaultBlockState(),true),"bedrock protection");
        System.out.println("LIGHTHOUSE_MANUAL_QA_PASS command registration, dimension defaults, footprint, natural terrain and force protections");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void manualResidentWithoutSurvivalPlayer(GameTestHelper t){
        var w=t.getLevel();
        var arena=t.absolutePos(new BlockPos(2,2,2));
        var heart=arena.above(111);
        var floor=arena.below();
        var oldFloor=w.getBlockState(floor);var oldHeart=w.getBlockState(heart);var oldAux=w.getBlockState(heart.east(2));
        var box=new net.minecraft.world.phys.AABB(arena).inflate(5);
        var before=w.getEntitiesOfClass(org.slavicmyths.entity.boss.end.lighthouse.LighthouseGuardian.class,box).stream().map(e->e.getUUID()).collect(java.util.stream.Collectors.toSet());
        try{
            w.setBlock(floor,Blocks.END_STONE_BRICKS.defaultBlockState(),3);
            w.setBlock(heart,LighthouseBlocks.CORE.get().defaultBlockState().setValue(LighthouseCoreBlock.MONUMENT,true),3);
            w.setBlock(heart.east(2),LighthouseBlocks.CORE.get().defaultBlockState().setValue(LighthouseCoreBlock.SATELLITE,true),3);
            var auxiliary=(LighthouseCoreBlock.Tile)w.getBlockEntity(heart.east(2));
            check(!auxiliary.spawnGuardianForCommand(w),"satellite cannot spawn guardian");
            var tile=(LighthouseCoreBlock.Tile)w.getBlockEntity(heart);
            check(tile.spawnGuardianForCommand(w),"manual owner creates guardian without survival player");
            check(tile.spawnGuardianForCommand(w),"repeat command spawn idempotent");
            var residents=w.getEntitiesOfClass(org.slavicmyths.entity.boss.end.lighthouse.LighthouseGuardian.class,box).stream().filter(e->!before.contains(e.getUUID())).toList();
            check(residents.size()==1&&residents.getFirst().bound()&&residents.getFirst().getHealth()==2700&&residents.getFirst().getMaxHealth()==2700,"one bound manual guardian");
            check(residents.getFirst().home().equals(arena),"manual guardian home");
            System.out.println("LIGHTHOUSE_MANUAL_RESIDENT_PASS Overworld central heart creates exactly one neutral guardian independently of survival players");
        }finally{
            for(var e:w.getEntitiesOfClass(org.slavicmyths.entity.boss.end.lighthouse.LighthouseGuardian.class,box))if(!before.contains(e.getUUID()))e.discard();
            w.setBlock(heart,oldHeart,3);w.setBlock(heart.east(2),oldAux,3);w.setBlock(floor,oldFloor,3);
        }
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void realCrystalLootAndHeart(GameTestHelper t){
        var world=t.getLevel();
        var pos=t.absolutePos(new BlockPos(2,2,2));
        var lookup=world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var fortune=lookup.getOrThrow(Enchantments.FORTUNE);
        var silk=lookup.getOrThrow(Enchantments.SILK_TOUCH);
        var block=LighthouseBlocks.CRYSTALS.get();
        var state=block.defaultBlockState();
        world.setBlock(pos.below(),Blocks.END_STONE.defaultBlockState(),3);
        world.setBlock(pos.above(),Blocks.END_STONE.defaultBlockState(),3);
        for(var tip:new Direction[]{Direction.UP,Direction.DOWN}){
            var oriented=state.setValue(SilentStoneGrowthBlock.TIP,tip);
            check(oriented.canSurvive(world,pos),"crystal missing "+tip+" support");
            check(!oriented.getShape(world,pos).isEmpty(),"empty cluster model collision");
        }
        var pick=new ItemStack(Items.DIAMOND_PICKAXE);
        for(int level=0;level<=3;level++){
            var tool=pick.copy();
            if(level>0)tool.enchant(fortune,level);
            int min=99,max=0;
            for(int trial=0;trial<128;trial++){
                var loot=Block.getDrops(state,world,pos,null,null,tool);
                int shards=loot.stream().filter(s->s.is(LighthouseBlocks.SHARD.get())).mapToInt(ItemStack::getCount).sum();
                check(loot.stream().allMatch(s->s.is(LighthouseBlocks.SHARD.get())),"unexpected Fortune loot");
                check(shards>=1&&shards<=level+1,"Fortune range "+level+": "+shards);
                min=Math.min(min,shards);max=Math.max(max,shards);
            }
            check(max==level+1&&min==1,"native Fortune distribution level "+level+" range "+min+".."+max);
        }
        var silkTool=pick.copy();silkTool.enchant(silk,1);
        var silkDrops=Block.getDrops(state,world,pos,null,null,silkTool);
        check(silkDrops.size()==1&&silkDrops.getFirst().is(block.asItem())&&silkDrops.getFirst().getCount()==1,"Silk Touch must preserve one cluster");
        check(pick.isCorrectToolForDrops(state),"diamond harvest tier");
        check(!new ItemStack(Items.IRON_PICKAXE).isCorrectToolForDrops(state),"iron must not harvest");
        world.setBlock(pos,LighthouseBlocks.CORE.get().defaultBlockState(),3);
        check(world.getBlockEntity(pos) instanceof LighthouseCoreBlock.Tile,"crafted heart BlockEntity missing");
        check(!world.getBlockState(pos).getValue(LighthouseCoreBlock.MONUMENT),"crafted heart must not spawn great rings");
        System.out.println("LIGHTHOUSE_QA_PASS native loot 512 rolls, Fortune 0..3, Silk Touch, mining tier, both orientations and crafted heart");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void growingCrystalFormation(GameTestHelper t){
        var world=t.getLevel();
        var root=t.absolutePos(new BlockPos(2,2,2));
        var block=(GrowingEndCrystalBlock)LighthouseBlocks.CRYSTALS.get();
        var pick=new ItemStack(Items.DIAMOND_PICKAXE);
        for(var direction:Direction.values()){
            var old=new java.util.LinkedHashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
            var support=root.relative(direction.getOpposite());
            old.put(support,world.getBlockState(support));
            for(int i=0;i<18;i++){
                var p=root.offset(EndCrystalGeometry.offset(i,direction));
                old.putIfAbsent(p,world.getBlockState(p));
            }
            try{
                for(var p:old.keySet())world.setBlock(p,Blocks.AIR.defaultBlockState(),3);
                world.setBlock(support,Blocks.END_STONE.defaultBlockState(),3);
                var state=block.defaultBlockState().setValue(GrowingEndCrystalBlock.TIP,direction==Direction.DOWN?Direction.DOWN:Direction.UP)
                    .setValue(GrowingEndCrystalBlock.MOUNT,direction.getAxis().isHorizontal()?direction:Direction.UP);
                check(state.canSurvive(world,root),"support "+direction);
                world.setBlock(root,state,3);
                check(block.growTo(world,root,2,null),"stage 2 "+direction);
                var obstacle=root.offset(EndCrystalGeometry.offset(1,direction));
                world.setBlock(obstacle,Blocks.DIAMOND_BLOCK.defaultBlockState(),3);
                check(!block.growTo(world,root,3,null),"obstruction must reject growth");
                check(world.getBlockState(root).getValue(GrowingEndCrystalBlock.STAGE)==2&&world.getBlockState(obstacle).is(Blocks.DIAMOND_BLOCK),"failed growth is atomic");
                world.removeBlock(obstacle,false);
                for(int stage=3;stage<=5;stage++){
                    check(block.growTo(world,root,stage,null),"growth "+direction+" "+stage);
                    var core=world.getBlockState(root);
                    var drops=Block.getDrops(core,world,root,null,null,pick);
                    check(drops.size()==1&&drops.getFirst().is(block.asItem())&&drops.getFirst().getCount()==stage,"single anchor loot "+stage);
                    var unique=new java.util.HashSet<BlockPos>();
                    for(int i=0;i<EndCrystalGeometry.count(stage);i++){
                        var at=root.offset(EndCrystalGeometry.offset(i,direction));
                        check(unique.add(at),"duplicate cell");
                        var cell=world.getBlockState(at);
                        check(cell.is(block)&&cell.getValue(GrowingEndCrystalBlock.PART)==i&&cell.getValue(GrowingEndCrystalBlock.STAGE)==stage,"cell state "+direction+" "+i);
                        check(cell.getLightEmission()==EndCrystalGeometry.light(stage)&&!cell.getShape(world,at).isEmpty(),"cell light/shape "+i);
                        if(i!=0)check(Block.getDrops(cell,world,at,null,null,pick).isEmpty(),"satellite must not drop");
                    }
                }
                check(!block.growTo(world,root,6,null),"growth cap");
                world.removeBlock(root,false);
                for(int i=0;i<18;i++)check(!world.getBlockState(root.offset(EndCrystalGeometry.offset(i,direction))).is(block),"anchor removal orphan "+i);
                world.setBlock(root,state,3);
                check(block.growTo(world,root,5,null),"server generator growth");
                world.removeBlock(root.offset(EndCrystalGeometry.offset(17,direction)),false);
                for(int i=0;i<18;i++)check(!world.getBlockState(root.offset(EndCrystalGeometry.offset(i,direction))).is(block),"satellite removal orphan "+i);
                if(direction==Direction.UP||direction==Direction.DOWN){
                    check(DragonMotherIslandPiece.placeCrystal(world,new DragonMotherIslandPiece.CrystalPlacement(root,5,direction)),
                        "manual island crystal pass "+direction);
                }else{
                    world.setBlock(root,state,3);
                    check(block.growTo(world,root,5,null),"support removal fixture");
                }
                world.removeBlock(support,false);
                for(int i=0;i<18;i++)check(!world.getBlockState(root.offset(EndCrystalGeometry.offset(i,direction))).is(block),"support removal orphan "+i);
            }finally{
                if(world.getBlockState(root).is(block))world.removeBlock(root,false);
                for(var e:old.entrySet())world.setBlock(e.getKey(),e.getValue(),3);
            }
        }
        System.out.println("END_CRYSTAL_GROWTH_PASS all six mounts, stage/size/light, obstruction, single loot, anchor/support cleanup");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void endDragonFamilyProfiles(GameTestHelper t){
        var w=t.getLevel();var root=t.absolutePos(new BlockPos(2,2,2));
        var type=org.slavicmyths.entity.creatures.end.dragon.EndDragonContent.TYPE.get();
        var counts=new int[3];
        for(int roll=0;roll<100;roll++)counts[org.slavicmyths.entity.creatures.end.dragon.EndDragonProfile.weighted(roll).id]++;
        check(java.util.Arrays.equals(counts,new int[]{50,35,15}),"spawn egg probability contract");
        var seen=new java.util.HashSet<Integer>();
        for(int i=0;i<120;i++){
            var mob=type.create(w);check(mob!=null,"dragon entity registry");
            mob.moveTo(root.getX()+.5,root.getY(),root.getZ()+.5,0,0);
            mob.getRandom().setSeed(i*341873128712L+568);
            mob.finalizeSpawn(w,w.getCurrentDifficultyAt(root),net.minecraft.world.entity.MobSpawnType.SPAWN_EGG,null);
            seen.add(mob.profile().id);
            check(mob.getHealth()==mob.profile().health&&mob.getMaxHealth()==mob.profile().health,"profile spawn HP");
            mob.discard();
        }
        check(seen.size()==3,"all three profiles from egg spawn initialization");
        for(var profile:org.slavicmyths.entity.creatures.end.dragon.EndDragonProfile.values()){
            var mob=type.create(w);check(mob!=null,"dragon create");
            mob.moveTo(root.getX()+.5,root.getY(),root.getZ()+.5,0,0);mob.configure(profile,root);
            check(mob.getParts().length==6&&mob.isMultipartEntity(),"multipart parts");
            check(Math.abs(mob.getBbWidth()-1.7F*profile.scale())<.01,"scaled collision");
            check(mob.getParts()[4].isPickable()==profile.winged(),"wing hitbox on winged only");
            check(!mob.flying()&&!mob.isNoGravity(),"initial ground state");
            if(!profile.winged())check(!mob.tryTakeOff(w),"wingless cannot take off");
            mob.setHealth(profile.health-13);
            var saved=mob.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            var loaded=type.create(w);loaded.load(saved);
            check(loaded.profile()==profile&&loaded.home().equals(root),"profile/home saved");
            check(loaded.getHealth()==profile.health-13&&loaded.getMaxHealth()==profile.health,"health persisted");
            check(!loaded.hurt(w.damageSources().mobAttack(mob),10),"family immunity");
            mob.discard();loaded.discard();
        }
        System.out.println("END_DRAGON_FAMILY_PASS three egg profiles, 50/35/15, HP/size, multipart, no young flight, saved home/health, family immunity");
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=200)
    public static void chernorizetsCombat(GameTestHelper t){
        var world=t.getLevel();var boss=org.slavicmyths.entity.boss.end.chernorizets.ChernorizetsContent.TYPE.get().create(world);
        check(boss!=null,"registered Chernorizets");
        var at=t.absolutePos(new BlockPos(2,2,2));boss.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,0,0);boss.bind(at);
        try{
            check(boss.getMaxHealth()==3200&&boss.getHealth()==3200,"3200 uncapped HP");
            boss.setHealth(2080);boss.aiStep();check(boss.phase()==2,"phase II");
            boss.setHealth(960);boss.aiStep();check(boss.phase()==3,"phase III");
            var tag=boss.saveWithoutId(new net.minecraft.nbt.CompoundTag());var restored=org.slavicmyths.entity.boss.end.chernorizets.ChernorizetsContent.TYPE.get().create(world);
            check(restored!=null,"reload boss");
            try{restored.load(tag);check(restored.phase()==3&&restored.getHealth()==960&&restored.home().equals(at),"saved phase and home");}finally{restored.discard();}
            var attacker=net.neoforged.neoforge.common.util.FakePlayerFactory.get(world,new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"ChernorizetsQA"));
            attacker.moveTo(at.getX()+.5,at.getY(),at.getZ()+3,0,0);attacker.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            check(boss.hurt(world.damageSources().playerAttack(attacker),20),"creative can hit boss");
            check(!boss.eligible(attacker),"creative not a target");
        }finally{boss.discard();}
        System.out.println("CHERNORIZETS_BOSS_NATIVE_PASS 3200 HP, phases, NBT and creative damage");t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=2400)
    public static void manualChernorizetsOverworld(GameTestHelper t){
        var world=t.getLevel();
        check(world.dimension().equals(Level.OVERWORLD),"manual fixture is Overworld");
        // A fixed clear superflat site from the previously successful seed-20261024 test.
        var test=new BlockPos(5271650,0,11739691);
        world.getChunk(test.getX()>>4,test.getZ()>>4);
        int y=world.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,test.getX(),test.getZ())-1;
        var origin=test.atY(y);
        var source=world.getServer().createCommandSourceStack().withLevel(world).withPermission(2)
            .withPosition(net.minecraft.world.phys.Vec3.atBottomCenterOf(origin.above()));
        check(org.slavicmyths.worldgen.LighthouseGenerationJobs.templeOrigin(source).equals(origin),"surface-based manual origin");
        check(org.slavicmyths.worldgen.LighthouseGenerationJobs.startTemple(source,origin,false)==1,"start Overworld temple");
        t.succeedWhen(()->{
            check(!org.slavicmyths.worldgen.LighthouseGenerationJobs.busy(world),"manual temple still constructing");
            var structure=world.registryAccess().registryOrThrow(Registries.STRUCTURE)
                .get(ResourceLocation.fromNamespaceAndPath("slavicmyths","chernorizets_temple"));
            var start=world.getChunk(origin.getX()>>4,origin.getZ()>>4).getStartForStructure(structure);
            check(start!=null&&start.isValid(),"completed manual start in Overworld");
            var bench=origin.offset(14,1,3);world.getChunk(bench.getX()>>4,bench.getZ()>>4);
            check(world.getBlockState(bench).is(Blocks.DARK_OAK_STAIRS),"manual seating");
            var altar=origin.offset(0,4,-18);world.getChunk(altar.getX()>>4,altar.getZ()>>4);
            check(world.getBlockState(altar).is(LighthouseBlocks.CRYSTALS.get())&&world.getBlockState(altar).canSurvive(world,altar),"manual altar");
            check(world.getBlockState(origin.atY(world.getMinBuildHeight())).is(Blocks.BEDROCK),"bedrock preserved");
            check(org.slavicmyths.worldgen.ManualStructureRecords.get(world).entries().stream().anyMatch(e->
                e.family().equals("site/chernorizets_temple")&&e.arrival().equals(origin.offset(0,1,35))),"manual structure saved record");
            System.out.println("CHERNORIZETS_TEMPLE_OVERWORLD_PASS origin="+origin);
        });
    }

    /** Generate fresh real End chunks, checking the biome source and placed terrain independently. */
    @GameTest(template="empty",timeoutTicks=2400)
    public static void nativeEightEndBiomes(GameTestHelper t){
        var world=t.getLevel().getServer().getLevel(Level.END);
        check(world!=null,"missing End dimension");
        var generator=world.getChunkSource().getGenerator();
        check(generator.getBiomeSource() instanceof EndGenerationContext.Access,"native End biome source hook");
        var context=((EndGenerationContext.Access)generator.getBiomeSource()).slavicmyths$endContext();
        check(context!=null&&context.biomes().size()==8,"all eight biome holders bound");
        check(generator.getBiomeSource().possibleBiomes().containsAll(context.biomes()),"biomes visible to native feature sorter");
        check(context.planAt(0,0).isEmpty()&&context.biomeAt(0,0).isEmpty(),"central island preserved");
        var counts=new java.util.EnumMap<EndRegionLayout.Kind,Integer>(EndRegionLayout.Kind.class);
        var randomState=world.getChunkSource().randomState();
        for(int slot=0;slot<EndRegionLayout.ENTRY_SLOTS;slot++){
            var region=EndRegionLayout.entryRegion(world.getSeed(),slot);
            var expected=EndBiomeCatalog.ACTIVE.get(region.kind());
            int samples=0;
            // Small grid within the interior avoids biome interpolation at the footprint boundary.
            for(int dx:new int[]{0,-16,16,-32,32})for(int dz:new int[]{0,-16,16,-32,32}){
                if(samples>=2)continue;
                int x=(region.centerX()+dx)&~3,z=(region.centerZ()+dz)&~3;
                var plan=context.planAt(x,z).orElse(null);
                if(plan==null||!region.equals(plan.region()))continue;
                var column=plan.columnAt(x,z).orElse(null);
                if(column==null)continue;
                boolean interior=true;
                for(int ox:new int[]{-8,8})for(int oz:new int[]{-8,8})
                    if(context.biomeAt(x+ox,z+oz).filter(b->b.is(expected)).isEmpty())interior=false;
                if(!interior)continue;
                var chunk=world.getChunk(x>>4,z>>4);
                if(org.slavicmyths.world.structures.WorldgenStructureGuard.hasReferences(chunk))continue;
                int y=column.topY()-3;
                while(y>column.bottomY()&&!column.solid(y))y--;
                if(!column.solid(y))continue;
                var at=new BlockPos(x,y,z);
                check(world.getBiome(at).is(expected),"actual biome "+region.kind()+" at "+at+" got "+world.getBiome(at).unwrapKey());
                var predicted=generator.getBaseColumn(x,z,world,randomState).getBlock(y);
                check(!predicted.isAir()&&world.getBlockState(at).is(predicted.getBlock()),
                    "actual terrain "+region.kind()+" at "+at+" expected "+predicted+" got "+world.getBlockState(at));
                samples++;
                System.out.println("END_BIOME_NATIVE_SAMPLE "+region.kind()+" slot="+slot+" at="+at+" block="+predicted);
            }
            if(samples>0)counts.merge(region.kind(),samples,Integer::sum);
        }
        check(counts.size()==8&&counts.values().stream().allMatch(n->n>=2),"native terrain samples for all eight "+counts);
        System.out.println("END_BIOMES_NATIVE_PASS seed="+world.getSeed()+" samples="+counts);
        t.succeed();
    }

    @GameTest(template="empty",timeoutTicks=2400)
    public static void nativeChernorizetsTemple(GameTestHelper t){
        var world=t.getLevel().getServer().getLevel(Level.END);
        check(world!=null,"missing End dimension");
        var registered=world.registryAccess().registryOrThrow(Registries.STRUCTURE)
            .get(ResourceLocation.fromNamespaceAndPath("slavicmyths","chernorizets_temple"));
        check(registered instanceof ChernorizetsTempleStructure,"temple registry");
        var source=world.getServer().createCommandSourceStack().withLevel(world).withPermission(2);
        var dispatcher=world.getServer().getCommands().getDispatcher();
        for(String command:new String[]{"slavicmyths dev generate chernorizets_temple",
            "slavicmyths dev generate chernorizets_temple 5000 95 5000",
            "slavicmyths dev generate chernorizets_temple force 5000 95 5000"}){
            var parsed=dispatcher.parse(command,source);
            check(!parsed.getReader().canRead()&&parsed.getContext().getCommand()!=null,"temple command "+command);
        }
        var overworld=world.getServer().getLevel(Level.OVERWORLD);
        check(overworld!=null,"missing Overworld");
        var overworldSource=source.withLevel(overworld);
        var parsedOverworld=dispatcher.parse("slavicmyths dev generate chernorizets_temple",overworldSource);
        check(!parsedOverworld.getReader().canRead()&&parsedOverworld.getContext().getCommand()!=null,"overworld temple command");
        var low=new ChernorizetsTemplePiece(new BlockPos(0,overworld.getMinBuildHeight()+4,0),576,overworld.getMinBuildHeight()+1);
        check(low.getBoundingBox().minY()==overworld.getMinBuildHeight()+1,"flat world foundation clips above bedrock");
        for(var material:ObsidianRidgeRules.Material.values())
            check(ChernorizetsTemplePiece.canReplaceNativeTerrain(ObsidianRidgeMaterials.state(material)), "temple ridge palette "+material);
        for(var block:new Block[]{Blocks.BEDROCK,Blocks.END_PORTAL,Blocks.END_GATEWAY,Blocks.BARRIER,Blocks.CHEST,Blocks.STONE_BRICKS})
            check(!ChernorizetsTemplePiece.canReplaceNativeTerrain(block.defaultBlockState()),"temple protected block "+block);
        var structure=(ChernorizetsTempleStructure)registered;
        var placement=StructureCandidates.placement(world,structure);check(placement!=null,"temple random spread");
        var generator=world.getChunkSource().getGenerator();
        int sampled=0;
        for(int ring=0;ring<=32;ring++)for(int gx=-ring;gx<=ring;gx++)for(int gz=-ring;gz<=ring;gz++){
            if(Math.max(Math.abs(gx),Math.abs(gz))!=ring)continue;
            var cp=placement.getPotentialStructureChunk(world.getSeed(),gx*placement.spacing(),gz*placement.spacing());
            if(!placement.applyAdditionalChunkRestrictions(cp.x,cp.z,world.getSeed()))continue;
            sampled++;
            var ctx=new Structure.GenerationContext(world.registryAccess(),generator,generator.getBiomeSource(),
                world.getChunkSource().randomState(),world.getStructureManager(),world.getSeed(),cp,world,structure.biomes()::contains);
            if(structure.findGenerationPoint(ctx).isEmpty())continue;
            var chunk=world.getChunk(cp.x,cp.z);var start=chunk.getStartForStructure(structure);
            check(start!=null&&start.isValid(),"accepted temple start");
            var piece=(ChernorizetsTemplePiece)start.getPieces().getFirst();var at=piece.origin();
            for(var p:new BlockPos[]{at,at.offset(0,0,35),at.offset(40,0,0),at.offset(-29,0,12)}){
                world.getChunk(p.getX()>>4,p.getZ()>>4);
                check(!world.isEmptyBlock(p),"temple floor "+p);
            }
            for(var p:new BlockPos[]{at.above(8),at.offset(0,4,22),at.offset(0,4,42),at.offset(0,4,35)}){
                world.getChunk(p.getX()>>4,p.getZ()>>4);
                check(world.isEmptyBlock(p),"temple clear entry "+p+" relative="+p.subtract(at)+" actual="+world.getBlockState(p));
            }
            var roof=at.above(32);check(!world.isEmptyBlock(roof),"central roof");
            var crystal=at.offset(17,2,0);world.getChunk(crystal.getX()>>4,crystal.getZ()>>4);
            var state=world.getBlockState(crystal);
            check(state.is(LighthouseBlocks.CRYSTALS.get())&&state.canSurvive(world,crystal)&&state.getLightEmission()>0,"existing lit crystal");
            var bench=at.offset(14,1,3);world.getChunk(bench.getX()>>4,bench.getZ()>>4);
            check(world.getBlockState(bench).is(Blocks.DARK_OAK_STAIRS),"native seating");
            var altar=at.offset(0,4,-18);world.getChunk(altar.getX()>>4,altar.getZ()>>4);
            check(world.getBlockState(altar).is(LighthouseBlocks.CRYSTALS.get())&&world.getBlockState(altar).canSurvive(world,altar),"native altar");
            System.out.println("CHERNORIZETS_TEMPLE_NATIVE_PASS seed="+world.getSeed()+" sampled="+sampled+" origin="+at);
            t.succeed();return;
        }
        throw new GameTestAssertException("No accepted temple in bounded candidate search seed="+world.getSeed()+" sampled="+sampled);
    }

    @GameTest(template="empty",timeoutTicks=2400)
    public static void nativeDragonMotherIsland(GameTestHelper t){
        var world=t.getLevel().getServer().getLevel(Level.END);
        check(world!=null,"missing End dimension");
        var registered=world.registryAccess().registryOrThrow(Registries.STRUCTURE)
            .get(ResourceLocation.fromNamespaceAndPath("slavicmyths","dragon_mother_island"));
        check(registered instanceof DragonMotherIslandStructure,"dragon island registry");
        var src=world.getServer().createCommandSourceStack().withLevel(world).withPermission(2);
        var dispatcher=world.getServer().getCommands().getDispatcher();
        for(String command:new String[]{"slavicmyths dev generate dragon_mother_island","slavicmyths dev generate dragon_mother_island 5000 145 5000","slavicmyths dev generate dragon_mother_island force 5000 145 5000"}){
            var parsed=dispatcher.parse(command,src);
            check(!parsed.getReader().canRead()&&parsed.getContext().getCommand()!=null,"manual command "+command);
        }
        var structure=(DragonMotherIslandStructure)registered;
        var placement=StructureCandidates.placement(world,structure);check(placement!=null,"native random spread");
        var generator=world.getChunkSource().getGenerator();
        int sampled=0;
        for(int ring=0;ring<=12;ring++)for(int gx=-ring;gx<=ring;gx++)for(int gz=-ring;gz<=ring;gz++){
            if(Math.max(Math.abs(gx),Math.abs(gz))!=ring)continue;
            var cp=placement.getPotentialStructureChunk(world.getSeed(),gx*placement.spacing(),gz*placement.spacing());
            if(!placement.applyAdditionalChunkRestrictions(cp.x,cp.z,world.getSeed()))continue;
            sampled++;
            var c=new Structure.GenerationContext(world.registryAccess(),generator,generator.getBiomeSource(),
                world.getChunkSource().randomState(),world.getStructureManager(),world.getSeed(),cp,world,structure.biomes()::contains);
            if(structure.findGenerationPoint(c).isEmpty())continue;
            var chunk=world.getChunk(cp.x,cp.z);var start=chunk.getStartForStructure(structure);
            check(start!=null&&start.isValid(),"accepted native start missing "+cp);
            var piece=(DragonMotherIslandPiece)start.getPieces().getFirst();
            var origin=piece.origin();
            check(piece.formationCount()>=20,"planned crystal formations "+piece.formationCount());
            var floor=new BlockPos[]{origin,origin.offset(-30,0,0),origin.offset(0,0,30),origin.offset(44,57,0),
                origin.offset(-70,0,-24),origin.offset(-108,9,-32),origin.offset(-48,-18,-8)};
            for(var at:floor){
                world.getChunk(at.getX()>>4,at.getZ()>>4);
                check(!world.getBlockState(at).isAir(),"missing physical island floor "+at);
            }
            for(var at:new BlockPos[]{origin.above(20),origin.offset(0,6,30),origin.offset(44,64,0),origin.offset(-48,-12,-8)}){
                world.getChunk(at.getX()>>4,at.getZ()>>4);
                check(world.isEmptyBlock(at),"blocked cavity "+at);
            }
            var crystal=origin.offset(17,1,-11);
            world.getChunk(crystal.getX()>>4,crystal.getZ()>>4);
            var state=world.getBlockState(crystal);
            check(state.is(LighthouseBlocks.CRYSTALS.get())&&state.getValue(GrowingEndCrystalBlock.STAGE)==5,"missing generated giant crystal");
            for(int i=0;i<18;i++){
                var at=crystal.offset(EndCrystalGeometry.offset(i,Direction.UP));var cell=world.getBlockState(at);
                check(cell.is(LighthouseBlocks.CRYSTALS.get())&&cell.getValue(GrowingEndCrystalBlock.PART)==i&&cell.getLightEmission()==15,"incomplete native crystal "+i);
            }
            var ceilingCrystal=origin.offset(-12,42,4);
            world.getChunk(ceilingCrystal.getX()>>4,ceilingCrystal.getZ()>>4);
            var ceilingState=world.getBlockState(ceilingCrystal);
            check(ceilingState.is(LighthouseBlocks.CRYSTALS.get())&&ceilingState.getValue(GrowingEndCrystalBlock.STAGE)==5
                &&ceilingState.getValue(GrowingEndCrystalBlock.TIP)==Direction.DOWN,"native hanging giant crystal");
            check(ceilingState.canSurvive(world,ceilingCrystal),"native hanging crystal support");
            for(int i=0;i<18;i++){
                var at=ceilingCrystal.offset(EndCrystalGeometry.offset(i,Direction.DOWN));var cell=world.getBlockState(at);
                check(cell.is(LighthouseBlocks.CRYSTALS.get())&&cell.getValue(GrowingEndCrystalBlock.PART)==i&&cell.getLightEmission()==15,"incomplete hanging crystal "+i);
            }
            var roof=origin.offset(16,41,34);
            world.getChunk(roof.getX()>>4,roof.getZ()>>4);
            check(!world.isEmptyBlock(roof),"continuous natural roof");
            int[] residents=new int[3];int total=0;
            for(var post:org.slavicmyths.entity.creatures.end.dragon.EndDragonPopulation.POSTS){
                var at=origin.offset(post.x(),post.y(),post.z());
                for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)
                    world.getChunk((at.getX()>>4)+dx,(at.getZ()>>4)+dz);
                var resident=org.slavicmyths.entity.creatures.end.dragon.EndDragonPopulation.createResident(world,origin,post);
                if(resident!=null){
                    check(resident.profile()==post.profile()&&resident.spawnSpaceClear(world),"resident profile/clearance "+post.id());
                    residents[resident.profile().id]++;total++;
                    if(resident.profile().winged()&&post.id()==13){
                        check(resident.tryTakeOff(world),"adult takeoff in actual chamber");
                        check(resident.flying()&&resident.isNoGravity(),"flight state");
                    }
                    resident.discard();
                }
            }
            // Exercise full-sized flight above the actual nest. A block intersecting only
            // the extended wing must prevent pure vertical movement (the body itself is clear).
            var air=origin.offset(44,80,0);
            for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)
                world.getChunk((air.getX()>>4)+dx,(air.getZ()>>4)+dz);
            var adult=org.slavicmyths.entity.creatures.end.dragon.EndDragonContent.TYPE.get().create(world);
            check(adult!=null,"adult flight fixture");
            var obstruction=air.offset(8,5,0);
            var oldObstruction=world.getBlockState(obstruction);
            try{
                check(oldObstruction.isAir(),"flight fixture starts clear");
                adult.moveTo(air.getX()+.5,air.getY(),air.getZ()+.5,0,0);
                adult.configure(org.slavicmyths.entity.creatures.end.dragon.EndDragonProfile.ADULT,air);
                check(adult.tryTakeOff(world),"open-air wing clearance");
                world.setBlock(obstruction,Blocks.END_STONE.defaultBlockState(),3);
                double before=adult.getY();
                adult.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(0,1,0));
                check(Math.abs(adult.getY()-before)<.001,"vertical motion must not cross wing-only obstruction");
                world.removeBlock(obstruction,false);
                adult.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(0,1,0));
                check(adult.getY()>before+.9,"clear vertical flight");
                var nbt=adult.saveWithoutId(new net.minecraft.nbt.CompoundTag());
                var restored=org.slavicmyths.entity.creatures.end.dragon.EndDragonContent.TYPE.get().create(world);
                check(restored!=null,"restore flying dragon");
                try{
                    restored.load(nbt);
                    check(restored.flying()&&restored.isNoGravity()&&restored.home().equals(air),"saved flight and anchor");
                }finally{restored.discard();}
            }finally{
                adult.discard();world.setBlock(obstruction,oldObstruction,3);
            }
            System.out.println("END_DRAGON_FLIGHT_PASS vertical wing collision, clear flight, saved flight state");
            check(total>=12&&residents[0]>=6&&residents[1]>=3&&residents[2]>=2,
                "resident post clearance "+java.util.Arrays.toString(residents));
            System.out.println("END_DRAGON_POSTS_PASS actual island clear resident positions "+java.util.Arrays.toString(residents));
            // Exercise the nonlethal boss on the real island, including the actual phase-II rig state.
            var motherType=org.slavicmyths.entity.boss.end.dragonmother.MotherDragonContent.TYPE.get();
            var mother=motherType.create(world);check(mother!=null,"mother entity registered");
            var bossHome=origin.offset(68,58,0);
            for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)world.getChunk((bossHome.getX()>>4)+dx,(bossHome.getZ()>>4)+dz);
            mother.moveTo(bossHome.getX()+.5,bossHome.getY(),bossHome.getZ()+.5,0,0);mother.setHome(bossHome);
            try{
                check(mother.getHealth()==3600&&mother.getMaxHealth()==3600,"uncapped 3600 HP");
                check(mother.phase()==1&&!mother.dragon()&&Math.abs(mother.getBbHeight()-3.5F)<.01,"human rig");
                check(mother.getParts().length==12&&!mother.getParts()[0].isPickable(),"human does not expose dragon parts");
                var attacker=net.neoforged.neoforge.common.util.FakePlayerFactory.get(world,new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"MotherDragonQA"));
                attacker.moveTo(bossHome.getX()+.5,bossHome.getY(),bossHome.getZ()+4.5,0,0);
                attacker.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                check(world.addFreshEntity(mother),"boss fixture add");
                attacker.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                check(mother.hurt(world.damageSources().playerAttack(attacker),10)&&mother.getHealth()<3600&&!mother.fighting(),"creative damage accepted, no combat target");
                mother.invulnerableTime=0;
                attacker.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                check(mother.hurt(world.damageSources().playerAttack(attacker),10)&&mother.fighting(),"player attack activates neutral mother");
                var bone=org.slavicmyths.entity.boss.end.dragonmother.MotherBoneConstruct.spawn(mother,world,attacker.position(),
                    org.slavicmyths.entity.boss.end.dragonmother.MotherBoneConstruct.HANDS,45);
                check(bone!=null&&bone.isPickable(),"destructible bone hands registered");
                check(bone.hurt(world.damageSources().playerAttack(attacker),25)&&!bone.isRemoved(),"phase one bone durability");
                check(bone.hurt(world.damageSources().playerAttack(attacker),1)&&bone.isRemoved(),"bone breaks at 26 HP");
                motherCombatPressure(world,mother);
                mother.setHealth(2700);
                for(int i=0;i<70;i++)mother.aiStep();
                check(mother.phase()==2&&mother.dragon()&&mother.getParts()[0].isPickable(),"phase two transition");
                mother.setHealth(1800);mother.aiStep();check(mother.phase()==3,"phase three");
                mother.setHealth(900);mother.aiStep();check(mother.phase()==4,"phase four");
                attacker.moveTo(mother.getX()+4,mother.getY(),mother.getZ(),0,0);
                mother.invulnerableTime=0;
                check(mother.hurt(world.damageSources().playerAttack(attacker),10000),"lethal-sized survival attack accepted");
                for(int i=0;i<70;i++)mother.aiStep();
                check(mother.getHealth()==150&&mother.passed()&&!mother.dragon()&&!mother.flying()&&!mother.fighting(),"nonlethal return");
                check(!mother.hurt(world.damageSources().generic(),1000),"post-victory invulnerability");
                var nbt=mother.saveWithoutId(new net.minecraft.nbt.CompoundTag());
                var restored=motherType.create(world);check(restored!=null,"mother reload fixture");
                try{restored.load(nbt);check(restored.passed()&&restored.getHealth()==150&&!restored.dragon()&&restored.home().equals(bossHome),"victory persisted");}
                finally{restored.discard();}
            }finally{mother.discard();}
            System.out.println("MOTHER_DRAGON_PASS HP 3600/150, 4 phases, forms, multipart, player damage, destructible bones, nonlethal yield and saved victory");
            check(start.getBoundingBox().maxY()<world.getMaxBuildHeight(),"island outside world");
            System.out.println("DRAGON_MOTHER_NATIVE_PASS seed="+world.getSeed()+" sampled="+sampled+" origin="+origin+" formations="+piece.formationCount());
            t.succeed();return;
        }
        throw new GameTestAssertException("No accepted dragon island in bounded 25x25 grid seed="+world.getSeed()+" sampled="+sampled);
    }

    @GameTest(template="empty",timeoutTicks=2400)
    public static void nativeEndLighthouse(GameTestHelper t){
        var world=t.getLevel().getServer().getLevel(Level.END);
        check(world!=null,"missing End dimension");
        var registered=world.registryAccess().registryOrThrow(Registries.STRUCTURE)
            .get(ResourceLocation.fromNamespaceAndPath("slavicmyths","great_lighthouse"));
        check(registered instanceof GreatLighthouseStructure,"native lighthouse structure registry");
        var structure=(GreatLighthouseStructure)registered;
        var placement=StructureCandidates.placement(world,structure);
        check(placement!=null,"native random-spread set");
        var generator=world.getChunkSource().getGenerator();
        int sampled=0;
        for(int ring=0;ring<=8;ring++)for(int gx=-ring;gx<=ring;gx++)for(int gz=-ring;gz<=ring;gz++){
            if(Math.max(Math.abs(gx),Math.abs(gz))!=ring)continue;
            ChunkPos cp=placement.getPotentialStructureChunk(world.getSeed(),gx*placement.spacing(),gz*placement.spacing());
            if(!placement.applyAdditionalChunkRestrictions(cp.x,cp.z,world.getSeed()))continue;
            sampled++;
            var c=new Structure.GenerationContext(world.registryAccess(),generator,generator.getBiomeSource(),
                world.getChunkSource().randomState(),world.getStructureManager(),world.getSeed(),cp,world,structure.biomes()::contains);
            if(structure.findGenerationPoint(c).isEmpty())continue;
            var chunk=world.getChunk(cp.x,cp.z);
            var start=chunk.getAllStarts().get(structure);
            check(start!=null&&start.isValid(),"accepted candidate missing actual native start "+cp);
            var piece=start.getPieces().stream().filter(GreatLighthousePiece.class::isInstance)
                .findFirst().orElseThrow();
            var origin=new BlockPos(cp.getMiddleBlockX(),LighthousePlan.FLOOR_Y,cp.getMiddleBlockZ());
            // Sample physical generation in several distinct chunks, not just the abstract plan.
            for(var p:new BlockPos[]{origin,origin.offset(20,45,0),origin.offset(43,0,0),origin.offset(-84,81,0),origin.offset(-64,81,0)}){
                world.getChunk(p.getX()>>4,p.getZ()>>4);
                check(!world.getBlockState(p).isAir(),"missing physical lighthouse block "+p);
            }
            check(world.isEmptyBlock(origin.offset(20,5,0)),"ground entrance blocked");
            check(world.isEmptyBlock(origin.offset(-20,85,0)),"upper entrance blocked");
            check(world.isEmptyBlock(origin.offset(0,40,0)),"tower shaft not hollow");
            // Exercise the new physical connector and emitted light, not only plan math.
            BlockPos previous=origin.offset(0,94,-11);
            for(int x=0;x<=9;x++){
                var tread=x==0?previous:origin.offset(x,LighthousePlan.crownRampFloor(x),-11);
                world.getChunk(tread.getX()>>4,tread.getZ()>>4);
                check(world.getBlockState(tread).isFaceSturdy(world,tread,Direction.UP),"missing crown tread "+tread);
                check(world.isEmptyBlock(tread.above())&&world.isEmptyBlock(tread.above(2)),"blocked crown tread "+tread);
                if(tread.getY()>previous.getY())check(world.isEmptyBlock(previous.above(3)),"blocked step headroom "+previous);
                previous=tread;
            }
            for(var lightPos:new BlockPos[]{origin,origin.offset(7,0,7),origin.offset(7,100,7),origin.offset(5,LighthousePlan.crownRampFloor(5),-12)}){
                world.getChunk(lightPos.getX()>>4,lightPos.getZ()>>4);
                check(world.getBlockState(lightPos).getLightEmission()>=12,"missing permanent light "+lightPos);
            }
            var core=origin.above(112);
            check(world.getBlockState(core).is(LighthouseBlocks.CORE.get()),"generated heart absent "+core);
            check(world.getBlockEntity(core) instanceof LighthouseCoreBlock.Tile tile&&tile.monument(),"generated optical crown missing");
            for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)if(LighthousePlan.satellite(x,z)){
                var sat=core.offset(x,0,z);world.getChunk(sat.getX()>>4,sat.getZ()>>4);
                check(world.getBlockEntity(sat) instanceof LighthouseCoreBlock.Tile auxiliary&&auxiliary.satellite()&&!auxiliary.monument(),"auxiliary heart");
            }
            check(piece.getBoundingBox().maxY()<world.getMaxBuildHeight(),"crown exceeds world height");
            check(world.isEmptyBlock(origin.offset(25,125,25)),"animated ring must not have physical collision");
            System.out.println("LIGHTHOUSE_QA_PASS physical native End structure seed="+world.getSeed()+" chunk="+cp+" origin="+origin+" sampled="+sampled+" core="+core+" bbox="+piece.getBoundingBox());
            GuardianNativeQA.run(world,origin, (LighthouseCoreBlock.Tile)world.getBlockEntity(core));
            t.succeed();return;
        }
        throw new GameTestAssertException("No accepted lighthouse in bounded 17x17 placement grid seed="+world.getSeed()+" sampled="+sampled);
    }
}
