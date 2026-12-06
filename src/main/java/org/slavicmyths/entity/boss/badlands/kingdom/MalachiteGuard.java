package org.slavicmyths.entity.boss.badlands.kingdom;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.badlands.mine.MountainMineBlocks;
import org.slavicmyths.registry.ModEntities;

/** Small, fast settlement assistant: defends villagers and mines designated ore faces. */
public final class MalachiteGuard extends IronGolem {
    public static final float HEIGHT=1.48F,WIDTH=.77F;
    public static final double SPEED=.36,DAMAGE=5;
    public static final DeferredHolder<EntityType<?>,EntityType<MalachiteGuard>> TYPE=
        ModEntities.ENTITIES.register("malachite_guard",()->EntityType.Builder.of(MalachiteGuard::new,MobCategory.MISC).sized(WIDTH,HEIGHT).clientTrackingRange(10).build("slavicmyths:malachite_guard"));
    public MalachiteGuard(EntityType<? extends IronGolem> type,Level world){super(type,world);setPlayerCreated(true);}
    public static void init(IEventBus bus){
        bus.addListener((EntityAttributeCreationEvent e)->e.put(TYPE.get(),IronGolem.createAttributes()
            .add(Attributes.MOVEMENT_SPEED,SPEED).add(Attributes.ATTACK_DAMAGE,DAMAGE).build()));
    }
    @Override protected void registerGoals(){
        super.registerGoals();goalSelector.addGoal(3,new MineGoal());
    }
    @Override public void readAdditionalSaveData(CompoundTag n){
        super.readAdditionalSaveData(n);
        if(!n.getBoolean("MalachiteMinerV1")){
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(SPEED);
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(DAMAGE);
            var name=getCustomName();
            if(name!=null&&((name.getContents() instanceof TranslatableContents t&&t.getKey().equals("entity.slavicmyths.malachite_guard"))
                ||name.getString().equals("Малахитовый страж")))setCustomName(null);
            setCustomNameVisible(false);
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putBoolean("MalachiteMinerV1",true);}
    private boolean mineable(ServerLevel w,BlockPos p){
        if(!w.hasChunkAt(p))return false;
        var s=w.getBlockState(p);
        return s.is(MountainMineBlocks.get("malachite_ore"))||s.is(MountainMineBlocks.get("jasper_ore"))||s.is(MountainMineBlocks.get("agate_ore"));
    }
    private final class MineGoal extends Goal {
        BlockPos ore,stand;int elapsed;long next;
        MineGoal(){setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
        private boolean permitted(ServerLevel w){return getTarget()==null&&getPersistentData().contains("SlavicMalachiteOrigin")
            &&w.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);}
        @Override public boolean canUse(){
            if(!(level() instanceof ServerLevel w)||w.getGameTime()<next||!permitted(w))return false;
            next=w.getGameTime()+80;ore=null;stand=null;
            BlockPos o=BlockPos.of(getPersistentData().getLong("SlavicMalachiteOrigin"));
            double best=12*12;
            // Only authored mineral faces in the two kingdom mines; never strip arbitrary player terrain.
            for(int cx:new int[]{50,132})for(int sign:new int[]{-1,1})for(int z=65;z<=75;z+=2)for(int y=2;y<=4;y++){
                BlockPos candidate=o.offset(cx+sign*11,y,z),feet=o.offset(cx+sign*10,1,z);
                double d=distanceToSqr(feet.getX()+.5,feet.getY(),feet.getZ()+.5);
                if(d>=best||!mineable(w,candidate)||!w.hasChunkAt(feet)||!org.slavicmyths.badlands.StructureBossSpawn.air(w,feet)
                    ||!org.slavicmyths.badlands.StructureBossSpawn.air(w,feet.above()))continue;
                best=d;ore=candidate;stand=feet;
            }
            return ore!=null;
        }
        @Override public void start(){elapsed=0;getNavigation().moveTo(stand.getX()+.5,stand.getY(),stand.getZ()+.5,1.05);}
        @Override public boolean canContinueToUse(){return level() instanceof ServerLevel w&&permitted(w)&&ore!=null&&elapsed<200&&mineable(w,ore);}
        @Override public void tick(){
            if(!(level() instanceof ServerLevel w)||ore==null)return;
            elapsed++;
            if(distanceToSqr(stand.getX()+.5,stand.getY(),stand.getZ()+.5)>1.5){
                if(elapsed%20==0)getNavigation().moveTo(stand.getX()+.5,stand.getY(),stand.getZ()+.5,1.05);
                return;
            }
            getNavigation().stop();getLookControl().setLookAt(ore.getX()+.5,ore.getY()+.5,ore.getZ()+.5);
            if(elapsed%15==0)swing(InteractionHand.MAIN_HAND);
            if(elapsed>=60&&mineable(w,ore)&&permitted(w)){
                w.destroyBlock(ore,true,MalachiteGuard.this);ore=null;next=w.getGameTime()+600;
            }
        }
        @Override public void stop(){getNavigation().stop();ore=null;stand=null;}
    }
}
