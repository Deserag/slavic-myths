package org.slavicmyths.content.runes.earth;
import org.slavicmyths.earth.EarthContent;
import org.slavicmyths.earth.EarthRules;
import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.slavicmyths.content.runes.Runes;
import static org.slavicmyths.content.runes.earth.EarthRune.ID;
import static org.slavicmyths.content.runes.earth.EarthRune.count;
import static org.slavicmyths.content.runes.earth.EarthRune.damage;
import static org.slavicmyths.content.runes.earth.EarthRune.dimension;
import static org.slavicmyths.content.runes.earth.EarthRune.equip;
import static org.slavicmyths.content.runes.earth.EarthRune.join;
import static org.slavicmyths.content.runes.earth.EarthRune.login;
import static org.slavicmyths.content.runes.earth.EarthRune.refresh;
import static org.slavicmyths.content.runes.earth.EarthRune.respawn;

/** Family-owned execution/presentation; the original facade preserves bootstrap and event/API entry points. */
final class EarthRuneEffects {
    public static int count(LivingEntity e){int n=0;for(var slot:List.of(EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET)){ItemStack s=e.getItemBySlot(slot);if(Runes.armor(s)&&Runes.compatible(s,ID)&&Runes.has(s,ID))n++;}return n;}

    public static void refresh(LivingEntity e){if(e.level().isClientSide)return;int n=count(e);apply(e,Attributes.MAX_HEALTH,"earth_rune_health",n*EarthRules.RUNE_HP);apply(e,Attributes.KNOCKBACK_RESISTANCE,"earth_rune_knockback",n*EarthRules.RUNE_KB);if(e.getHealth()>e.getMaxHealth())e.setHealth(e.getMaxHealth());}

    private static void apply(LivingEntity e,net.minecraft.core.Holder<Attribute> attr,String key,double value){var a=e.getAttribute(attr);if(a==null)return;var id=EarthContent.id(key);a.removeModifier(id);if(value>0)a.addTransientModifier(new AttributeModifier(id,value,AttributeModifier.Operation.ADD_VALUE));}

    public static void equip(LivingEquipmentChangeEvent e){refresh(e.getEntity());}

    public static void join(EntityJoinLevelEvent e){if(e.getEntity() instanceof LivingEntity l)refresh(l);}

    public static void login(PlayerEvent.PlayerLoggedInEvent e){refresh(e.getEntity());}

    public static void respawn(PlayerEvent.PlayerRespawnEvent e){refresh(e.getEntity());}

    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){refresh(e.getEntity());}

    public static void damage(LivingDamageEvent.Pre e){if(e.getEntity().level().isClientSide||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)||e.getNewDamage()<=0)return;e.setNewDamage((float)(e.getNewDamage()*EarthRules.runeDamage(count(e.getEntity()))));}
    private EarthRuneEffects() {}
}
