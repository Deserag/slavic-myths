package org.slavicmyths.content.runes;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.rpg.*;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.combat.CombatTargeting;

@EventBusSubscriber(modid="slavicmyths")
public final class RitualRunes {
    public static final List<String> IDS=org.slavicmyths.content.runes.RuneFamilyDefinitions.RITUALRUNES_IDS;
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    private static final Set<String> MELEE=org.slavicmyths.content.runes.RuneFamilyDefinitions.RITUALRUNES_MELEE;

    public static void init(){for(String id:IDS)ITEMS.put(id,ModItems.ITEMS.register("rune_"+id,()->new Item(new Item.Properties().rarity(Rarity.EPIC))));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean rune(String id){return IDS.contains(id);}
    public static boolean supports(ItemStack s,String id){return id.equals("unyielding")?s.getItem() instanceof ArmorItem a&&a.getType()==ArmorItem.Type.CHESTPLATE:rune(id)&&MELEE.contains(Runes.category(s));}

    @SubscribeEvent(priority=EventPriority.LOWEST) public static void before(LivingDamageEvent.Pre e){RitualRuneEffects.before(e);}
    @SubscribeEvent public static void after(LivingDamageEvent.Post e){RitualRuneEffects.after(e);}

    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){RitualRuneEffects.tick(e);}
    private RitualRunes(){}
}
