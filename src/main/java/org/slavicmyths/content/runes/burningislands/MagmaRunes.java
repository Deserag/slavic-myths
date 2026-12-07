package org.slavicmyths.content.runes.burningislands;
import org.slavicmyths.content.runes.burningislands.MagmaRuneRules;
import org.slavicmyths.burningislands.*;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.slavicmyths.content.runes.Runes;

/** Post-damage only; native forge components. No terrain writes without durable provenance. */
@EventBusSubscriber(modid="slavicmyths")
public final class MagmaRunes {

 public static boolean rune(String id){return MagmaRuneRules.rune(id);}
 public static boolean supports(ItemStack s){return s.getItem() instanceof ArmorItem a&&a.getType()==ArmorItem.Type.CHESTPLATE;}
 public static boolean conflict(java.util.List<String> ids,String id){return MagmaRuneRules.conflict(ids,id);}
 @SubscribeEvent public static void damage(LivingDamageEvent.Post e){MagmaRuneEffects.damage(e);}
 private MagmaRunes(){}
}
