package org.slavicmyths.content.runes.underground;
import java.util.ArrayList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.underground.EncounterRules;
import org.slavicmyths.entity.boss.underground.RoomBoss;
import static org.slavicmyths.underground.OminousAura.IMMUNE;
import static org.slavicmyths.underground.OminousAura.active;
import static org.slavicmyths.underground.OminousAura.ignores;
import static org.slavicmyths.underground.OminousAura.provoke;
import static org.slavicmyths.underground.OminousAura.target;

/** Owned rune behavior behind unchanged encounter/equipment callback adapters. */
public final class OminousRuneEffects {
public static int active(Player p){int n=0;for(ItemStack s:p.getArmorSlots())if(Runes.has(s,"ominous_aura"))n++;if(Runes.has(p.getMainHandItem(),"ominous_aura"))n++;if(Runes.has(p.getOffhandItem(),"ominous_aura"))n++;return n;}
public static boolean ignores(Mob mob,Player p){if(!(mob instanceof net.minecraft.world.entity.monster.Enemy)||mob instanceof RoomBoss||mob instanceof org.slavicmyths.industry.ChudPerson||mob.getType().is(IMMUNE)||mob.getMaxHealth()>50||active(p)<2)return false;var prov=mob.getPersistentData().getCompound("OminousProvocation");String id=p.getUUID().toString();boolean provoked=prov.contains(id)&&(mob.level().getGameTime()-prov.getLong(id)<=1800||mob.getTarget()==p);return EncounterRules.protectedByRunes(mob.getMaxHealth(),active(p),false,provoked);}
public static void target(LivingChangeTargetEvent e){if(e.getEntity() instanceof Mob m&&e.getNewAboutToBeSetTarget() instanceof Player p&&ignores(m,p))e.setNewAboutToBeSetTarget(null);}
public static void provoke(LivingDamageEvent.Post e){if(e.getNewDamage()<=0||!(e.getEntity() instanceof Mob m)||m.level().isClientSide)return;Entity source=e.getSource().getEntity();Player p=source instanceof Player a?a:source instanceof TamableAnimal t&&t.getOwner() instanceof Player a?a:null;if(p==null)return;var root=m.getPersistentData();var c=root.getCompound("OminousProvocation");long now=m.level().getGameTime();for(String id:new ArrayList<>(c.getAllKeys()))if(now-c.getLong(id)>1800)c.remove(id);c.putLong(p.getUUID().toString(),now);root.put("OminousProvocation",c);}
 private OminousRuneEffects() {}
}
