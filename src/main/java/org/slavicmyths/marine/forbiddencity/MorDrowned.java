package org.slavicmyths.marine.forbiddencity;

import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;

public final class MorDrowned extends Drowned {
    public MorDrowned(EntityType<? extends Drowned> type,Level world){super(type,world);}
    @Override protected boolean isSunSensitive(){return false;}
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor world,DifficultyInstance difficulty,MobSpawnType reason,SpawnGroupData data){
        var result=super.finalizeSpawn(world,difficulty,reason,data);
        MorCityGuards.equip(this,getRandom().nextInt(3)==0?Items.TRIDENT:Items.IRON_SWORD);
        setHealth(getMaxHealth());return result;
    }
}
