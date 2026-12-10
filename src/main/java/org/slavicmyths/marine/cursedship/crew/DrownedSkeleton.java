package org.slavicmyths.marine.cursedship.crew;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.level.Level;

public final class DrownedSkeleton extends Skeleton implements CrewMember {
    private final DeckCrewBrain crew=new DeckCrewBrain();
    public DrownedSkeleton(EntityType<? extends Skeleton> type,Level world){super(type,world);}
    @Override public DeckCrewBrain crew(){return crew;}
    @Override public boolean shouldBeSaved(){return !crew.bound()&&super.shouldBeSaved();}
    @Override protected int decreaseAirSupply(int air){return getMaxAirSupply();}
    @Override protected boolean isSunBurnTick(){return !crew.bound()&&super.isSunBurnTick();}
    @Override protected void doFreezeConversion(){setFreezeConverting(false);}
    @Override public void tick(){super.tick();if(!level().isClientSide&&isAlive()&&crew.bound())crew.tick(this);}
}
