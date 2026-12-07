package org.slavicmyths.entity.creatures.spirits;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.*;
import org.slavicmyths.registry.ModItems;

/** Authoritative field gift ledger, cooldown and existing reward admission. */
final class PolevikOfferings {
    private final PolevikEntity spirit;
    private final Map<UUID,Integer> gifts=new LinkedHashMap<>();
    private final Map<UUID,Long> until=new HashMap<>();
    private long nextGift;
    PolevikOfferings(PolevikEntity spirit){this.spirit=spirit;}
    void forget(UUID id){gifts.remove(id);until.remove(id);}
    void write(CompoundTag n){ListTag list=new ListTag();gifts.forEach((id,score)->{CompoundTag e=new CompoundTag();e.putUUID("Player",id);e.putInt("Gifts",score);e.putLong("Until",until.getOrDefault(id,0L));list.add(e);});n.put("FieldFriends",list);n.putLong("NextGift",nextGift);}
    void read(CompoundTag n){gifts.clear();until.clear();ListTag list=n.getList("FieldFriends",10);for(int i=0;i<Math.min(16,list.size());i++){CompoundTag e=list.getCompound(i);if(e.hasUUID("Player")){UUID id=e.getUUID("Player");gifts.put(id,Math.min(5,e.getInt("Gifts")));until.put(id,e.getLong("Until"));}}nextGift=n.getLong("NextGift");}
    boolean tick(){
        if(spirit.level().getGameTime()>nextGift){
            for(ItemEntity drop:spirit.level().getEntitiesOfClass(ItemEntity.class,spirit.getBoundingBox().inflate(6),i->i.isAlive() && i.getOwner() instanceof Player && (i.getItem().getItem()==Items.BREAD || i.getItem().getItem()==Items.WHEAT || i.getItem().getItem()==ModItems.HONEY_BREAD.get()))){
                Player p=drop.getOwner() instanceof Player player?player:null;if(p==null || p.isSpectator())continue;UUID id=p.getUUID();
                if(spirit.distanceToSqr(drop)>2){spirit.getNavigation().moveTo(drop,.7);return true;}
                drop.getItem().shrink(1);if(drop.getItem().isEmpty())drop.discard();
                if(!gifts.containsKey(id) && gifts.size()>=16){UUID oldest=gifts.keySet().iterator().next();gifts.remove(oldest);until.remove(oldest);}
                int score=(until.getOrDefault(id,0L)<spirit.level().getGameTime()?0:gifts.getOrDefault(id,0))+1;
                gifts.put(id,Math.min(5,score));until.put(id,spirit.level().getGameTime()+(org.slavicmyths.rpg.PathData.has(p,"offering")?13800:12000));nextGift=spirit.level().getGameTime()+600;spirit.state(2);spirit.particles(ParticleTypes.HAPPY_VILLAGER,8);
                if(score>=3){p.addEffect(new MobEffectInstance(MobEffects.LUCK,1200));if(spirit.getRandom().nextInt(12)==0)spirit.spawnAtLocation(ModItems.FIELD_BUNDLE.get());}
                return true;
            }
        }
        return false;
    }
}
