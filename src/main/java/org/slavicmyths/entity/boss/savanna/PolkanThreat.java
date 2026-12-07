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

/** Per-instance transient hostility deadlines and deterministic target ordering. */
final class PolkanThreat {
    private final Polkan owner;
    private final Predicate<LivingEntity> valid;
    private final Map<UUID,Long> threats=new HashMap<>();
    PolkanThreat(Polkan owner,Predicate<LivingEntity> valid){this.owner=owner;this.valid=valid;}
    void provoke(LivingEntity x){if(valid.test(x)){threats.put(x.getUUID(),owner.level().getGameTime()+600);if(owner.getTarget()==null)owner.setTarget(x);}}
    boolean hostileTo(LivingEntity x){return valid.test(x)&&threats.getOrDefault(x.getUUID(),-1L)>=owner.level().getGameTime();}
    List<LivingEntity> candidates(ServerLevel w){
        threats.entrySet().removeIf(e->e.getValue()<w.getGameTime());List<LivingEntity> xs=new ArrayList<>();
        for(UUID id:threats.keySet())if(w.getEntity(id) instanceof LivingEntity x&&valid.test(x)&&owner.distanceToSqr(x)<=64*64)xs.add(x);
        xs.sort(Comparator.comparingDouble((LivingEntity x)->owner.distanceToSqr(x)).thenComparing(Entity::getUUID));return xs;
    }

}
