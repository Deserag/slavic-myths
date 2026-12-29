package org.slavicmyths.entity.boss.shared;
import org.slavicmyths.entity.boss.BossHealthDisplay;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.LivingEntity;
/** Shared numeric health label; existing phase text and special encounter health remain intact. */
public final class CreatureBossBar extends ServerBossEvent {
 public static final int MAX_DISTANCE=120;
 private final LivingEntity owner;
 private Component label;
 private final Set<ServerPlayer> tracking=new HashSet<>();
 public CreatureBossBar(LivingEntity owner,Component name,BossEvent.BossBarColor color,BossEvent.BossBarOverlay overlay){
  super(name,color,overlay);this.owner=owner;this.label=name;
 }
 @Override public void setName(Component name){label=name;refresh();}
 @Override public void addPlayer(ServerPlayer player){
  tracking.add(player);
  if(visibleTo(player))super.addPlayer(player);
 }
 /** Replace an encounter's proximity viewers, including entries temporarily hidden by visibility rules. */
 public void replaceViewers(Set<ServerPlayer> viewers){
  for(var old:Set.copyOf(tracking))if(!viewers.contains(old))removePlayer(old);
  for(var player:viewers)addPlayer(player);
 }
 @Override public void removePlayer(ServerPlayer player){tracking.remove(player);super.removePlayer(player);}
 @Override public void removeAllPlayers(){tracking.clear();super.removeAllPlayers();}
 @Override public void setVisible(boolean visible){
  super.setVisible(org.slavicmyths.dungeon.DungeonGuardians.guardian(owner)?owner.isAlive():visible);
 }
 @Override public void setProgress(float progress){
  super.setProgress(progress);refresh();
  for(ServerPlayer player:tracking){
   if(visibleTo(player))super.addPlayer(player);
   else super.removePlayer(player);
  }
 }
 private boolean visibleTo(ServerPlayer player){
  return owner.isAlive()&&player.isAlive()&&!player.isSpectator()&&owner.level()==player.level()
    &&owner.distanceToSqr(player)<=MAX_DISTANCE*MAX_DISTANCE
    &&org.slavicmyths.dungeon.DungeonGuardians.barVisible(owner,player);
 }
 @Override public void setColor(BossEvent.BossBarColor color){super.setColor(owner==null?color:BossBarPalette.colorFor(owner.getType(),color));}
 /** Shared formatter for group encounters with their own saved health ledger. */
 public static Component healthLabel(Component name,double current,double maximum){
  return name.copy().append(BossHealthDisplay.direct(current, maximum));
 }
 private void refresh(){
  if(label==null)return;
  if(owner==null){super.setName(label);return;}
  double maximum=owner.getMaxHealth();
  if(owner instanceof org.slavicmyths.entity.boss.mor.ninemor.NineMorSerpent)maximum=org.slavicmyths.entity.boss.mor.ninemor.NineMorSerpent.EFFECTIVE_MAX_HEALTH;
  if(owner instanceof org.slavicmyths.entity.boss.mor.morovoy.MorovoyFireZmey)maximum=org.slavicmyths.entity.boss.mor.morovoy.MorovoyFireZmey.EFFECTIVE_HP;
  if(org.slavicmyths.dungeon.DungeonGuardians.guardian(owner))maximum=org.slavicmyths.dungeon.DungeonGuardians.logicalHealth(owner);
  // These legacy labels already contain their own logical health display.
  if(!org.slavicmyths.dungeon.DungeonGuardians.guardian(owner)&&label.getString().matches(".*[0-9]\\s*/\\s*[0-9].*")){super.setName(label);return;}
  var name=org.slavicmyths.dungeon.DungeonGuardians.guardian(owner)?owner.getDisplayName().copy():label.copy();if(org.slavicmyths.dungeon.DungeonGuardians.guardian(owner))name.append(" • ").append(Component.translatableWithFallback("effect.slavicmyths.dungeon_guardian","Хранитель подземелий"));
  super.setName(name.append(BossHealthDisplay.progress(getProgress(), maximum)));
 }
}
