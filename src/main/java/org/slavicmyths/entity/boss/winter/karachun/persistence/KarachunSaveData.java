package org.slavicmyths.entity.boss.winter.karachun.persistence;

import java.util.UUID;
import java.util.function.DoubleSupplier;
import net.minecraft.nbt.CompoundTag;

/** Native NightMax compatibility migration; configuration is read lazily only for old saves. */
public final class KarachunSaveData {
    private KarachunSaveData(){}
    public record Loaded(CompoundTag tag,float maximum){}
    public static Loaded prepare(CompoundTag n,DoubleSupplier configuredHealth){
        float oldMax=n.contains("NightMax")?n.getFloat("NightMax"):1200;
  if(!Float.isFinite(oldMax)||oldMax<=0)oldMax=1200;
  float newMax=oldMax==1600F?1200F:oldMax;
  if(n.getInt(org.slavicmyths.combat.CreatureHealthBalance.KEY)<1||oldMax==1600F){
   if(oldMax==1200F&&n.getInt(org.slavicmyths.combat.CreatureHealthBalance.KEY)<1)newMax=(float)Math.max(100,configuredHealth.getAsDouble());
   var migrated=n.copy();if(n.contains("Health"))migrated.putFloat("Health",org.slavicmyths.combat.CreatureHealthBalance.proportional(n.getFloat("Health"),oldMax,newMax));
   org.slavicmyths.combat.CreatureHealthBalance.mark(migrated);n=migrated;
  }
        return new Loaded(n,newMax);
    }
    public static void write(CompoundTag n,float maximum,UUID session){n.putFloat("NightMax",maximum);if(session!=null)n.putUUID("NightSession",session);}
    public static boolean hasSession(CompoundTag n){return n.hasUUID("NightSession");}
    public static UUID session(CompoundTag n){return n.getUUID("NightSession");}
}
