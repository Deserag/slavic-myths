package org.slavicmyths.item;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import java.util.UUID;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;

import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import org.slavicmyths.registry.ModItems;
@net.neoforged.fml.common.EventBusSubscriber(modid="slavicmyths")
public final class FolkEquipmentEffects {

 public static boolean wears(LivingEntity p,net.minecraft.world.item.Item item){return !FolkAccessoryItem.equipped(p,item).isEmpty();}
 @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){org.slavicmyths.content.armor.travel.SevenLeagueBootsEffects.tick(event);}
 @SubscribeEvent public static void hurt(LivingIncomingDamageEvent event){org.slavicmyths.content.accessories.LegacyAccessoryEffects.hurt(event);}
 @SubscribeEvent public static void death(LivingDeathEvent event){org.slavicmyths.content.accessories.LegacyAccessoryEffects.death(event);}
 private static boolean isHuntAnimal(LivingEntity victim){return org.slavicmyths.content.accessories.LegacyAccessoryEffects.isHuntAnimal(victim);}
 private FolkEquipmentEffects(){}
}
