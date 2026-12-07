package org.slavicmyths.entity.creatures.water;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.*;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.progression.Knowledge;

/** Native bounded water-spirit reputation, gifts and pressure cooldowns. */
final class VodyanoyRelations {
 private final VodyanoyEntity spirit;
 private CompoundTag relations=new CompoundTag();
 VodyanoyRelations(VodyanoyEntity spirit){this.spirit=spirit;}
 void write(CompoundTag n){n.put("WaterRelations",relations);}
 void read(CompoundTag n){relations=n.getCompound("WaterRelations");}
 public int reputation(Player p){return relations.getCompound(p.getStringUUID()).getInt("Rep");}
 public void pressure(Player p,int loss){if(p==null)return;String key=p.getStringUUID();if(!relations.contains(key)&&relations.getAllKeys().size()>=64)return;CompoundTag n=relations.getCompound(key);long now=spirit.level().getGameTime();if(now<n.getLong("PressureReady"))return;n.putLong("PressureReady",now+200);n.putInt("Rep",Math.max(-100,n.getInt("Rep")-loss));relations.put(key,n);if(n.getInt("Rep")<=-20)spirit.provoke(p);else spirit.voice("angry",.35F);}
 InteractionResult interact(Player p,InteractionHand h){if(spirit.level().isClientSide)return InteractionResult.SUCCESS;Knowledge.award(p,"meet_vodyanoy");ItemStack s=p.getItemInHand(h);Item i=s.getItem();if(i!=Items.BREAD&&i!=ModItems.KARAVAI.get()&&i!=ModItems.PEARL_FRAGMENT.get())return InteractionResult.PASS;String key=p.getStringUUID();if(!relations.contains(key)&&relations.getAllKeys().size()>=64)return InteractionResult.FAIL;CompoundTag n=relations.getCompound(key);long now=spirit.level().getGameTime();if(now<n.getLong("GiftReady"))return InteractionResult.FAIL;n.putInt("Rep",Math.min(100,n.getInt("Rep")+10));n.putLong("GiftReady",now+1200);relations.put(key,n);if(!p.isCreative())s.shrink(1);spirit.acceptFriend(p,now);if(n.getInt("Rep")>=40&&!n.getBoolean("DepthClue")){n.putBoolean("DepthClue",true);relations.put(key,n);spirit.spawnAtLocation(ModItems.ANCIENT_WATER_SIGN.get());Knowledge.award(p,"depth_clue");}if(n.getInt("Rep")>=20){p.addEffect(new MobEffectInstance(MobEffects.LUCK,1800,0));if(spirit.getRandom().nextInt(4)==0)spirit.spawnAtLocation(ModItems.PEARL_FRAGMENT.get());}spirit.voice("ambient",.5F);return InteractionResult.CONSUME;}
}
