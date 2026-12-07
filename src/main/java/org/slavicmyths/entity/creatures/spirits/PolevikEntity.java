package org.slavicmyths.entity.creatures.spirits;

import org.slavicmyths.entity.ai.AttackTimeline;
import net.minecraft.world.entity.ai.attributes.Attribute;
import java.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.nbt.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.Level;
import org.slavicmyths.registry.ModItems;
public final class PolevikEntity extends LandSpiritEntity {
    private final PolevikOfferings offerings=new PolevikOfferings(this);
    public enum Behavior { FIELD_WANDER, INSPECT, WARNING, DUST_DASH, GRASS_SNARE, RECOVERY }
    private final PolevikCombat combat=new PolevikCombat(this);private Behavior behavior=Behavior.FIELD_WANDER;
    private final SpiritDisturbances disturbances=new SpiritDisturbances();
    public Behavior behavior(){return behavior;}
    void setBehavior(Behavior value){behavior=value;}
    public PolevikEntity(EntityType<? extends PolevikEntity> t,Level w){super(t,w);}
    public static AttributeSupplier.Builder attributes(){return org.slavicmyths.entity.registry.CreatureAttributes.polevik();}
    public void disturb(Player player){if(friendly(player))return;int count=disturbances.record(player.getUUID());voice("angry",.45F);behavior=Behavior.WARNING;if(count>=3)provoke(player);}
    @Override protected boolean meleeReady(){return false;}
    @Override protected AttackTimeline attackTimeline(){return combat.timeline();}
    @Override protected void abilityTick(){combat.tick();}
    @Override protected void think(){
        if(getTarget()!=null){state(3);return;}
        Block b=level().getBlockState(blockPosition()).getBlock();state(b instanceof CropBlock || b==Blocks.TALL_GRASS || b==Blocks.SHORT_GRASS?1:0);
        if(offerings.tick())return;
        wander();
    }
    @Override public void provoke(Player p){offerings.forget(p.getUUID());super.provoke(p);}
    @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);offerings.write(n);}
    @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);offerings.read(n);}
    @Override public int getAmbientSoundInterval(){return 650;}
    @Override protected void playStepSound(net.minecraft.core.BlockPos pos,net.minecraft.world.level.block.state.BlockState block){if(!level().isClientSide)voice("step",.12F);}
}
