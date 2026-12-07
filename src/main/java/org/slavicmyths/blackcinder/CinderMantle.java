package org.slavicmyths.blackcinder;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
/** Reusable active defensive trophy rune; expiry is absolute saved game time. */
@EventBusSubscriber(modid="slavicmyths")
public final class CinderMantle extends Item {
 public CinderMantle(){super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));}
 @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){return org.slavicmyths.content.runes.blackcinder.CinderRuneEffects.use(this, level, player, hand);}
 @SubscribeEvent public static void damage(LivingIncomingDamageEvent event){org.slavicmyths.content.runes.blackcinder.CinderRuneEffects.damage(event);}
 @Override public void appendHoverText(ItemStack stack,TooltipContext context,java.util.List<net.minecraft.network.chat.Component> lines,TooltipFlag flag){lines.add(net.minecraft.network.chat.Component.translatable("cinder.mantle.desc"));}
}
