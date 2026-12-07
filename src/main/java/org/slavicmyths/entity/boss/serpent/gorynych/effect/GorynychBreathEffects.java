package org.slavicmyths.entity.boss.serpent.gorynych.effect;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.serpent.gorynych.Gorynych;
import org.slavicmyths.gorynych.GorynychContent;

/** Per-root breath projectile/cloud ownership, capacity and cleanup. */
public final class GorynychBreathEffects {
 private final Set<UUID> effects=new HashSet<>();
 public void shot(Gorynych boss,int type,Vec3 aim,Vec3 from){if(effects.size()>24)return;var shot=GorynychContent.SHOT.get().create(boss.level());if(shot==null)return;shot.configure(boss,type,from,aim);if(boss.level().addFreshEntity(shot))effects.add(shot.getUUID());}
 public void cloud(Gorynych boss,int type,Vec3 p,int uses){if(effects.size()>24)return;var w=(ServerLevel)boss.level();BlockPos at=BlockPos.containing(p);for(int i=0;i<16&&w.hasChunkAt(at)&&w.getBlockState(at.below()).isAir();i++)at=at.below();if(!w.hasChunkAt(at))return;var cloud=GorynychContent.CLOUD.get().create(w);if(cloud==null)return;cloud.configure(boss,type,Vec3.atBottomCenterOf(at),uses);if(w.addFreshEntity(cloud))effects.add(cloud.getUUID());}
 public void clear(ServerLevel w){for(UUID id:effects){var e=w.getEntity(id);if(e!=null)e.discard();}effects.clear();}
 public void prune(ServerLevel w){effects.removeIf(id->w.getEntity(id)==null);}
}
