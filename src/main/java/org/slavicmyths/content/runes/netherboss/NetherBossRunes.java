package org.slavicmyths.content.runes.netherboss;
import org.slavicmyths.content.accessories.netherboss.NetherTrophies;
import org.slavicmyths.netherboss.*;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.effect.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.content.runes.Runes;

@EventBusSubscriber(modid="slavicmyths")
public final class NetherBossRunes {
 public static boolean rune(String id){return id.equals("morova_lingering")||id.equals("trizna_ember_ward");}
 public static boolean supports(ItemStack stack,String id){return id.equals("trizna_ember_ward")?stack.getItem() instanceof ArmorItem a&&a.getType()==ArmorItem.Type.CHESTPLATE:
  id.equals("morova_lingering")&&java.util.Set.of("sword","dagger","spear","heavy","staff","whip").contains(Runes.category(stack));}
 @SubscribeEvent public static void hit(LivingDamageEvent.Post e){NetherBossRuneEffects.hit(e);}
 @SubscribeEvent public static void aura(PlayerTickEvent.Post e){NetherBossRuneEffects.aura(e);}
 private NetherBossRunes(){}
}
