package org.slavicmyths.entity.boss.badlands.persistence;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/** Native subordinate-entity save schemas; no entity instance or world required. */
public final class BadlandsMinionPersistence {
    private BadlandsMinionPersistence() {}

    public record GuardState(UUID owner,int life,int attack) {}
    public record ClayState(UUID owner,int life) {}
    public record CopperState(UUID owner,long expires) {}
    public record FlockState(UUID bossOwner,UUID flock,UUID aggressor,long angerUntil,
                             BlockPos home,int pendingFlock,boolean dungeonFlock) {}

    public static void saveBasiliskGuard(CompoundTag n, UUID owner, int life, int attack){if(owner!=null)n.putUUID("BasiliskOwner",owner);n.putInt("Life",life);n.putInt("Attack",attack);}

    public static GuardState readBasiliskGuard(CompoundTag n, UUID owner){int life,attack;if(n.hasUUID("BasiliskOwner"))owner=n.getUUID("BasiliskOwner");life=Math.clamp(n.getInt("Life"),1,600);attack=Math.clamp(n.getInt("Attack"),0,25);return new GuardState(owner,life,attack);}

    public static void saveClayGolemMinion(CompoundTag n, UUID owner, int life){if(owner!=null)n.putUUID("ClayOwner",owner);n.putInt("ClayLife",life);}

    public static ClayState readClayGolemMinion(CompoundTag n, UUID owner){int life;if(n.hasUUID("ClayOwner"))owner=n.getUUID("ClayOwner");life=Math.clamp(n.getInt("ClayLife"),1,600);return new ClayState(owner,life);}

    public static void saveCopperTrialGolem(CompoundTag n, UUID owner, long expires){if(owner!=null)n.putUUID("CopperOwner",owner);n.putLong("CopperExpires",expires);}

    public static CopperState readCopperTrialGolem(CompoundTag n){UUID owner;long expires;owner=n.hasUUID("CopperOwner")?n.getUUID("CopperOwner"):null;expires=n.getLong("CopperExpires");return new CopperState(owner,expires);}

    public static void saveGriffonVulture(CompoundTag n, UUID bossOwner, UUID flock, UUID aggressor, long angerUntil, BlockPos home, int pendingFlock, boolean dungeonFlock){if(bossOwner!=null)n.putUUID("BossOwner",bossOwner);if(flock!=null)n.putUUID("Flock",flock);if(aggressor!=null)n.putUUID("Aggressor",aggressor);n.putLong("AngerUntil",angerUntil);if(home!=null)n.putLong("FlockHome",home.asLong());n.putInt("PendingFlock",pendingFlock);n.putBoolean("DungeonFlock",dungeonFlock);}

    public static FlockState readGriffonVulture(CompoundTag n, UUID bossOwner, UUID flock, UUID aggressor, BlockPos home){boolean dungeonFlock;long angerUntil;int pendingFlock;dungeonFlock=n.getBoolean("DungeonFlock");if(n.hasUUID("BossOwner"))bossOwner=n.getUUID("BossOwner");if(n.hasUUID("Flock"))flock=n.getUUID("Flock");if(n.hasUUID("Aggressor"))aggressor=n.getUUID("Aggressor");angerUntil=n.getLong("AngerUntil");if(n.contains("FlockHome"))home=BlockPos.of(n.getLong("FlockHome"));pendingFlock=Math.max(0,Math.min(6,n.getInt("PendingFlock")));return new FlockState(bossOwner,flock,aggressor,angerUntil,home,pendingFlock,dungeonFlock);}
}
