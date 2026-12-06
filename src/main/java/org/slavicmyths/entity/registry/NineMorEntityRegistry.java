package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slavicmyths.entity.boss.mor.ninemor.NineMorSerpent;

/** Boss-only factory. NineMorShot and NineMorSkillEffect are shared with rewards. */
public final class NineMorEntityRegistry {
 private NineMorEntityRegistry(){}
 public static EntityType<NineMorSerpent> boss(){
  return EntityType.Builder.of(NineMorSerpent::new, MobCategory.MONSTER)
                .sized(18.0F, 13.8F).eyeHeight(11.8F).fireImmune()
                .clientTrackingRange(32).updateInterval(2).build("slavicmyths:nine_mor_serpent");
 }
}
