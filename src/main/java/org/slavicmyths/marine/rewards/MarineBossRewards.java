package org.slavicmyths.marine.rewards;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
import org.slavicmyths.marine.cursedship.boss.*;
import org.slavicmyths.entity.boss.marine.abyss.AbyssLord;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Non-weapon rewards only. First-weapon entitlement deliberately not consumed here. */
@EventBusSubscriber(modid="slavicmyths")
public final class MarineBossRewards {
    public record Reward(String id,String slot,Rarity rarity,int boss,int chance,int min,int max,boolean head){}
    private static final Map<String,Reward> DEFINITIONS=new LinkedHashMap<>();
    private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    private static final Map<String,DeferredHolder<Block,Block>> HEADS=new LinkedHashMap<>();
    static {
        add(new Reward("captain_signet", "ring", Rarity.RARE, 0, 20, 1, 1, false));
        add(new Reward("boarding_belt", "belt", Rarity.RARE, 0, 25, 1, 1, false));
        add(new Reward("fallen_crew_medallion", "charm", Rarity.EPIC, 0, 8, 1, 1, false));
        add(new Reward("lost_souls_necklace", "necklace", Rarity.RARE, 1, 20, 1, 1, false));
        add(new Reward("dead_sea_earrings", "charm", Rarity.RARE, 1, 25, 1, 1, false));
        add(new Reward("navigator_compass", "charm", Rarity.EPIC, 1, 10, 1, 1, false));
        add(new Reward("kindred_souls_amulet", "necklace", Rarity.EPIC, 3, 12, 1, 1, false));
        add(new Reward("mor_depths_heart", "charm", Rarity.EPIC, 2, 8, 1, 1, false));
        add(new Reward("drowned_king_crown", "head", Rarity.EPIC, 2, 8, 1, 1, false));
        add(new Reward("bottomless_pool_ring", "ring", Rarity.RARE, 2, 20, 1, 1, false));
        add(new Reward("sunken_kingdom_eye", "head", Rarity.RARE, 2, 25, 1, 1, false));
        add(new Reward("depth_pressure_ward", "charm", Rarity.RARE, 2, 25, 1, 1, false));
        add(new Reward("rune_boarding_iii", "", Rarity.RARE, 0, 25, 1, 1, false));
        add(new Reward("rune_captain_resolve_iii", "", Rarity.RARE, 0, 20, 1, 1, false));
        add(new Reward("rune_last_order_iv", "", Rarity.EPIC, 0, 8, 1, 1, false));
        add(new Reward("rune_drowned_iii", "", Rarity.RARE, 1, 25, 1, 1, false));
        add(new Reward("rune_ghost_trail_iii", "", Rarity.RARE, 1, 20, 1, 1, false));
        add(new Reward("rune_wandering_soul_iv", "", Rarity.EPIC, 1, 8, 1, 1, false));
        add(new Reward("rune_infected_waters_iii", "", Rarity.RARE, 2, 30, 1, 1, false));
        add(new Reward("rune_depth_pressure_iv", "", Rarity.EPIC, 2, 15, 1, 1, false));
        add(new Reward("rune_abyss_absorption_iv", "", Rarity.EPIC, 2, 8, 1, 1, false));
        add(new Reward("rune_sunken_kingdom_iv", "", Rarity.EPIC, 2, 10, 1, 1, false));
        add(new Reward("rune_abyss_shell_iv", "", Rarity.EPIC, 2, 10, 1, 1, false));
        add(new Reward("fallen_captain_soul", "", Rarity.RARE, 0, 100, 1, 1, false));
        add(new Reward("fallen_navigator_soul", "", Rarity.RARE, 1, 100, 1, 1, false));
        add(new Reward("cursed_steel", "", Rarity.UNCOMMON, 0, 100, 8, 14, false));
        add(new Reward("ghost_chain_link", "", Rarity.UNCOMMON, 0, 100, 4, 8, false));
        add(new Reward("ghost_pearl", "", Rarity.UNCOMMON, 1, 100, 6, 10, false));
        add(new Reward("dead_sea_shard", "", Rarity.UNCOMMON, 1, 100, 8, 12, false));
        add(new Reward("captain_seal", "", Rarity.UNCOMMON, 0, 100, 1, 1, false));
        add(new Reward("navigator_seal", "", Rarity.UNCOMMON, 1, 100, 1, 1, false));
        add(new Reward("mor_abyss_core", "", Rarity.RARE, 2, 100, 1, 1, false));
        add(new Reward("infected_tentacle", "", Rarity.UNCOMMON, 2, 100, 6, 12, false));
        add(new Reward("mor_abyss_scale", "", Rarity.UNCOMMON, 2, 100, 12, 20, false));
        add(new Reward("depth_pressure_crystal", "", Rarity.UNCOMMON, 2, 100, 4, 8, false));
        add(new Reward("infected_prismarine", "", Rarity.UNCOMMON, 2, 100, 16, 32, false));
        add(new Reward("sunken_kingdom_seal", "", Rarity.UNCOMMON, 2, 100, 1, 1, false));
        add(new Reward("cursed_captain_head", "", Rarity.EPIC, 0, 15, 1, 1, true));
        add(new Reward("cursed_navigator_head", "", Rarity.EPIC, 1, 15, 1, 1, true));
        add(new Reward("mor_abyss_lord_head", "", Rarity.EPIC, 2, 15, 1, 1, true));
    }
    private static void add(Reward def){
        DEFINITIONS.put(def.id(),def);
        if(def.head()){
            var block=ModBlocks.BLOCKS.register(def.id(),()->new MarineTrophyBlock(BlockBehaviour.Properties.of().strength(3F).noOcclusion()));
            HEADS.put(def.id(),block);
            ITEMS.put(def.id(),ModItems.ITEMS.register(def.id(),()->new BlockItem(block.get(),new Item.Properties().rarity(def.rarity()))));
        }else ITEMS.put(def.id(),ModItems.ITEMS.register(def.id(),()->def.slot().isEmpty()?new RewardItem(def):new Accessory(def)));
    }
    public static void init(){}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean wears(LivingEntity e,String id){
        var def=DEFINITIONS.get(id);
        if(def==null||def.slot().isEmpty())return false;
        return CuriosApi.getCuriosInventory(e).map(inv->inv.findCurios(s->s.is(item(id))).stream()
            .anyMatch(found->found.slotContext().identifier().equals(def.slot()))).orElse(false);
    }
    private static class RewardItem extends Item{
        final Reward def;
        RewardItem(Reward d){super(new Properties().rarity(d.rarity()).stacksTo(d.slot().isEmpty()?64:1));def=d;}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            super.appendHoverText(s,c,lines,f);
            if(!def.slot().isEmpty()||def.id().startsWith("rune_"))
                lines.add(Component.translatable(s.getDescriptionId()+".desc").withStyle(ChatFormatting.AQUA));
            if(def.id().startsWith("rune_"))
                lines.add(Component.translatable(s.getDescriptionId()+".compatible").withStyle(ChatFormatting.GRAY));
        }
    }
    private static final class Accessory extends RewardItem implements ICurioItem{
        Accessory(Reward d){super(d);}
        @Override public boolean canEquip(SlotContext c,ItemStack s){return c.identifier().equals(def.slot());}
        @Override public InteractionResultHolder<ItemStack> use(Level world,net.minecraft.world.entity.player.Player player,InteractionHand hand){
            if(!def.id().equals("navigator_compass"))return super.use(world,player,hand);
            var stack=player.getItemInHand(hand);
            if(world.isClientSide)return InteractionResultHolder.success(stack);
            return player instanceof ServerPlayer p&&MarineRewardEffects.blink(p)?InteractionResultHolder.success(stack):InteractionResultHolder.fail(stack);
        }
    }
    @SubscribeEvent public static void drops(LivingDropsEvent e){
        LivingEntity mob=e.getEntity();
        if(mob.level().isClientSide||e.getSource().getEntity()==null)return;
        var source=e.getSource().getEntity();
        ServerPlayer killer=source instanceof ServerPlayer p?p:source instanceof LivingEntity l?
            MarineRewardEffects.owner(l):null;
        if(killer==null||killer.isCreative()||killer.isSpectator())return;
        int boss=mob instanceof Helmsman h?(h.navigator()?1:0):mob instanceof AbyssLord?2:-1;
        if(boss<0)return;
        // A killed mob is the authoritative source; no drops on discard or despawn.
        for(Reward d:DEFINITIONS.values())if(d.boss()==boss)roll(e,d);
        if(mob instanceof Helmsman h&&h.ship()!=null&&HelmsmenEncounter.claimPairReward(h.ship()))
            roll(e,DEFINITIONS.get("kindred_souls_amulet"));
    }
    private static void roll(LivingDropsEvent e,Reward d){
        LivingEntity mob=e.getEntity();var random=mob.getRandom();
        if(d.chance()<100&&random.nextInt(100)>=d.chance())return;
        int count=d.min()+random.nextInt(d.max()-d.min()+1);
        // Only ordinary variable-quantity materials are increased by Looting.
        if(d.max()>d.min()&&e.getSource().getEntity() instanceof LivingEntity killer){
            var enchantments=mob.level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
            var looting=enchantments.getHolder(net.minecraft.world.item.enchantment.Enchantments.LOOTING);
            if(looting.isPresent()){
                int level=net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(looting.get(),killer.getMainHandItem());
                count=Math.min(64,count+random.nextInt(level+1));
            }
        }
        var drop=new ItemEntity(mob.level(),mob.getX(),mob.getY()+.25,mob.getZ(),new ItemStack(item(d.id()),count));
        drop.setDefaultPickUpDelay();e.getDrops().add(drop);
    }
    private MarineBossRewards(){}
}
