package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.content.accessories.TradeDiscountSession;
import org.slavicmyths.content.accessories.*;

import java.util.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.inventory.MerchantMenu;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.event.village.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.combat.CreatureProperties;

@EventBusSubscriber(modid="slavicmyths")
public final class PeacefulAccessories {
    public record Spec(String id,String slot,Rarity rarity) {}
    public static final List<Spec> SPECS=AccessoryDefinitions.PEACEFULACCESSORIES.stream()
        .map(d -> new Spec(d.id(),d.slot(),Rarity.valueOf(d.rarity().name()))).toList();
    public static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();


    static final Set<String> MATERIALS=Set.of("goat_hide","jackal_hide","jackal_fang","black_hyena_hide","black_hyena_fang","veteran_hyena_hide","veteran_hyena_fang","griffon_trophy_feather","salamander_hide","crab_claw","tsar_pike_fang","tsar_pike_meat","wolverine_frost_fang");

    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean wears(Player p,String id){return p.isAlive()&&!p.isSpectator()&&!FolkAccessoryItem.equipped(p,item(id)).isEmpty();}

    public static boolean workingTool(ItemStack stack){return PeacefulAccessoryEffects.workingTool(stack);}
    @SubscribeEvent public static void xp(PlayerXpEvent.XpChange e){PeacefulAccessoryEffects.xp(e);}
    @SubscribeEvent public static void speed(PlayerEvent.BreakSpeed e){PeacefulAccessoryEffects.speed(e);}
    public static boolean savesTool(ServerPlayer p){return PeacefulAccessoryEffects.savesTool(p);}
    /** Ask vanilla for reach with only this accessory removed, preserving other modifiers. */

    @SubscribeEvent(priority=EventPriority.LOWEST) public static void placementOnly(PlayerInteractEvent.RightClickBlock e){PeacefulAccessoryEffects.placementOnly(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void noRemoteDig(PlayerInteractEvent.LeftClickBlock e){PeacefulAccessoryEffects.noRemoteDig(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void noRemoteBreak(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent e){PeacefulAccessoryEffects.noRemoteBreak(e);}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){PeacefulAccessoryEffects.tick(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void breed(BabyEntitySpawnEvent e){PeacefulAccessoryEffects.breed(e);}
    @SubscribeEvent public static void animalTick(EntityTickEvent.Post e){PeacefulAccessoryEffects.animalTick(e);}
    public static boolean animal(LivingEntity e){return PeacefulAccessoryEffects.animal(e);}
    public static void markCarcass(ServerPlayer p,LivingEntity animal,org.slavicmyths.textile.Carcass carcass){PeacefulAccessoryEffects.markCarcass(p,animal,carcass);}
    public static boolean loot(ItemStack stack){return PeacefulAccessoryEffects.loot(stack);}
    /** Native environmental damage can retain a recent player's right to loot; another mob's kill cannot. */
    public static ServerPlayer lootOwner(LivingEntity victim,net.minecraft.world.damagesource.DamageSource source,boolean recentlyHit){return PeacefulAccessoryEffects.lootOwner(victim,source,recentlyHit);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){PeacefulAccessoryEffects.drops(e);}
    public static void cooked(Player player,ItemStack s,int portions){PeacefulAccessoryEffects.cooked(player,s,portions);}
    public static int discount(ServerPlayer p){return PeacefulAccessoryEffects.discount(p);}
    public static boolean currency(ItemStack stack){return PeacefulAccessoryEffects.currency(stack);}
    public static int discounted(int price,int percent){return PeacefulAccessoryEffects.discounted(price,percent);}
    public static void raidVictory(ServerPlayer p){PeacefulAccessoryEffects.raidVictory(p);}

    @SubscribeEvent public static void trades(VillagerTradesEvent e){PeacefulAccessoryEffects.trades(e);}
    @SubscribeEvent public static void wandering(WandererTradesEvent e){PeacefulAccessoryEffects.wandering(e);}
    private PeacefulAccessories(){}
}
