package org.slavicmyths.hunt;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Owner-indexed finite hunts; an unloaded UUID remains ACTIVE, never a respawn trigger. */
public final class HuntRecords extends SavedData {
 public enum Status{ACTIVE,CLEARED,FAILED}
 public static final class Hunt{
  public UUID target;public BlockPos anchor;public boolean oven;public HuntTarget kind;public Status status=Status.ACTIVE;public long ready;
  public Hunt(UUID target,BlockPos anchor,boolean oven,long ready){this.target=target;this.anchor=anchor.immutable();this.oven=oven;this.kind=oven?HuntTarget.OVINNIK:HuntTarget.VOLKOLAK;this.ready=ready;}
  public Hunt(UUID target,BlockPos anchor,HuntTarget kind,long ready){this(target,anchor,kind==HuntTarget.OVINNIK,ready);this.kind=kind;}
 }
 public static final class Boss {
  public String key;public BossKind kind;public BlockPos anchor;public UUID target,owner;public boolean natural,active,safe;public long ready;
  public Boss(String key,BossKind kind,BlockPos p,boolean natural){this.key=key;this.kind=kind;anchor=p.immutable();this.natural=natural;}
 }
 public final Map<String,Boss> bosses=new HashMap<>();public final Set<String> bossRegions=new HashSet<>();public final Map<UUID,String> bossOwners=new HashMap<>();
 public boolean bossActive(UUID owner){Boss b=bosses.get(bossOwners.get(owner));return b!=null&&b.active;}
 public boolean finishBoss(String key,UUID target,long now){Boss b=bosses.get(key);if(b==null||!b.active||!target.equals(b.target))return false;b.active=false;b.ready=b.natural?now+BossRules.RESPAWN:Long.MAX_VALUE;setDirty();return true;}
 private void saveBossData(CompoundTag n){HuntRecordPersistence.saveBossData(n,bosses,bossRegions);}
 private void loadBossData(CompoundTag n){HuntRecordPersistence.loadBossData(n,bosses,bossRegions,bossOwners);}
 public final Map<UUID,Hunt> hunts=new HashMap<>();
 public HuntRecords(){super();}
 public static HuntRecords get(ServerLevel world){return world.getDataStorage().computeIfAbsent(new SavedData.Factory<>(HuntRecords::new,(tag,registries)->{HuntRecords data=new HuntRecords();data.load(tag);return data;}),"slavicmyths_hunts");}
 public boolean active(UUID player){Hunt h=hunts.get(player);return h!=null&&h.status==Status.ACTIVE;}
 public boolean finish(UUID player,UUID mob,Status status){Hunt h=hunts.get(player);if(h==null||!h.target.equals(mob)||h.status!=Status.ACTIVE)return false;h.status=status;setDirty();return true;}
 public CompoundTag save(CompoundTag n){HuntRecordPersistence.saveHunts(n,hunts);saveBossData(n);return n;}
 public void load(CompoundTag n){HuntRecordPersistence.loadHunts(n,hunts);loadBossData(n);}
 @Override public CompoundTag save(CompoundTag tag,net.minecraft.core.HolderLookup.Provider registries){return save(tag);}
}
