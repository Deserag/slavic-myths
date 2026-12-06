package org.slavicmyths.entity.boss.badlands.kingdom;
import org.slavicmyths.entity.boss.badlands.ai.MalachiteMineGoal;
import org.slavicmyths.entity.registry.BadlandsEntityRegistry;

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
        BadlandsEntityRegistry.malachiteGuard(ModEntities.ENTITIES);
    public MalachiteGuard(EntityType<? extends IronGolem> type,Level world){super(type,world);setPlayerCreated(true);}
    public static void init(IEventBus bus){
        bus.addListener((EntityAttributeCreationEvent e)->BadlandsEntityRegistry.malachiteGuardAttributes(e,TYPE));
    }
    @Override protected void registerGoals(){
        super.registerGoals();goalSelector.addGoal(3,new MalachiteMineGoal(this));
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

}
