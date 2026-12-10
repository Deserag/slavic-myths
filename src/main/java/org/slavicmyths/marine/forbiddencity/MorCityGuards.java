package org.slavicmyths.marine.forbiddencity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Fixed population, no global spawn entries and no repeated mob farm. */
public final class MorCityGuards {
    private static final int[][] POSTS={
        {0,1,96},{0,1,80},{0,1,60},{0,1,25},{0,1,0},{0,1,-25},{0,1,-61},
        {-30,1,-46},{-53,1,-46},{-78,1,-46},{30,1,-46},{53,1,-46},{78,1,-46},
        {-30,1,46},{-53,1,46},{-78,1,46},{30,1,46},{53,1,46},{78,1,46},
        {-103,1,-64},{103,1,-64},{-103,1,64},{103,1,64},
        {-8,1,-89},{8,1,-89},{-9,1,-106},{9,1,-106},{-17,1,-96},{17,1,-96},
        {-17,8,-96},{17,8,-96},{-17,15,-96},{17,15,-96}
    };
    public static void equip(Mob mob,Item weapon){
        mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(weapon));
        mob.setDropChance(EquipmentSlot.MAINHAND,0F);mob.setCanPickUpLoot(false);
    }
    public static int populate(ServerLevelAccessor world,BlockPos origin,BoundingBox clip){
        if(world.getDifficulty()==Difficulty.PEACEFUL)return 0;
        int count=0;
        for(int i=0;i<POSTS.length;i++){
            int[] post=POSTS[i];BlockPos pos=origin.offset(post[0],post[1],post[2]);
            if(!clip.isInside(pos)||!clip.isInside(pos.above()))continue;
            if(!world.getFluidState(pos).is(FluidTags.WATER)||!world.getFluidState(pos.above()).is(FluidTags.WATER))continue;
            if(!world.getBlockState(pos).getCollisionShape(world,pos).isEmpty()||!world.getBlockState(pos.above()).getCollisionShape(world,pos.above()).isEmpty())continue;
            Mob mob=i%3==0?MorCityContent.SKELETON.get().create(world.getLevel()):MorCityContent.DROWNED.get().create(world.getLevel());
            if(mob==null)continue;
            mob.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);
            mob.setPersistenceRequired();mob.setHealth(mob.getMaxHealth());
            equip(mob,i%2==0?Items.TRIDENT:Items.IRON_SWORD);
            mob.setUUID(java.util.UUID.nameUUIDFromBytes(("slavicmyths:forbidden_city:"+origin.asLong()+":"+i).getBytes(java.nio.charset.StandardCharsets.UTF_8)));
            if(world.addFreshEntity(mob))count++;
        }
        return count;
    }
    private MorCityGuards(){}
}
