package org.slavicmyths.entity.boss.savanna;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.registry.ModEntities;
import java.util.function.Predicate;

/** Per-instance hostility deadlines and deterministic target ordering. */
final class PolkanThreat {
    private final Polkan owner;
    private final Predicate<LivingEntity> valid;
    private final Map<UUID,Long> threats=new HashMap<>();
    private final Map<UUID,Long> playerThreats=new HashMap<>();
    PolkanThreat(Polkan owner,Predicate<LivingEntity> valid){this.owner=owner;this.valid=valid;}
    void clear(){threats.clear();playerThreats.clear();}
    void provoke(LivingEntity x){
        if(!valid.test(x))return;
        long deadline=owner.level().getGameTime()+(x instanceof Player?6000:600);
        threats.put(x.getUUID(),deadline);
        if(x instanceof Player){
            if(playerThreats.size()>=32&&!playerThreats.containsKey(x.getUUID())){
                var oldest=Collections.min(playerThreats.entrySet(),Map.Entry.comparingByValue()).getKey();
                playerThreats.remove(oldest);
                threats.remove(oldest);
            }
            playerThreats.put(x.getUUID(),deadline);
        }
        if(owner.getTarget()==null)owner.setTarget(x);
    }
    void save(CompoundTag tag){
        var rows=new net.minecraft.nbt.ListTag();
        playerThreats.forEach((id,deadline)->{
            if(deadline<owner.level().getGameTime())return;
            var row=new CompoundTag();row.putUUID("Player",id);row.putLong("Until",deadline);rows.add(row);
        });
        tag.put("PolkanPlayerThreats",rows);
    }
    void load(CompoundTag tag){
        threats.clear();playerThreats.clear();
        long now=owner.level().getGameTime();
        for(var item:tag.getList("PolkanPlayerThreats",10)){
            var row=(CompoundTag)item;
            if(playerThreats.size()>=32)break;
            if(!row.hasUUID("Player")||row.getLong("Until")<now)continue;
            var id=row.getUUID("Player");long deadline=Math.min(row.getLong("Until"),now+6000);
            playerThreats.put(id,deadline);threats.put(id,deadline);
        }
    }
    boolean hostileTo(LivingEntity x){return valid.test(x)&&threats.getOrDefault(x.getUUID(),-1L)>=owner.level().getGameTime();}
    List<LivingEntity> candidates(ServerLevel w){
        threats.entrySet().removeIf(e->e.getValue()<w.getGameTime());playerThreats.keySet().retainAll(threats.keySet());List<LivingEntity> xs=new ArrayList<>();
        for(UUID id:threats.keySet())if(w.getEntity(id) instanceof LivingEntity x&&valid.test(x)&&owner.distanceToSqr(x)<=64*64)xs.add(x);
        xs.sort(Comparator.comparingDouble((LivingEntity x)->owner.distanceToSqr(x)).thenComparing(Entity::getUUID));return xs;
    }

}
