package org.slavicmyths.marine.cursedship.crew;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.level.Level;

public final class CursedDrowned extends Drowned implements CrewMember {
    private final DeckCrewBrain crew=new DeckCrewBrain();
    public CursedDrowned(EntityType<? extends Drowned> type,Level world){super(type,world);}
    @Override public DeckCrewBrain crew(){return crew;}
    @Override public boolean shouldBeSaved(){return !crew.bound()&&super.shouldBeSaved();}
    @Override public void tick(){super.tick();if(!level().isClientSide&&isAlive()&&crew.bound())crew.tick(this);}
    @Override protected boolean isSunSensitive(){return !crew.bound()&&super.isSunSensitive();}
}
