package org.slavicmyths.content.accessories;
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
    public static final List<Spec> SPECS=List.of(
        new Spec("wisdom_ring","ring",Rarity.UNCOMMON),
        new Spec("worker_ring","ring",Rarity.UNCOMMON),
        new Spec("craftsman_belt","belt",Rarity.UNCOMMON),
        new Spec("builder_belt","belt",Rarity.UNCOMMON),
        new Spec("fisher_necklace","necklace",Rarity.UNCOMMON),
        new Spec("herder_necklace","necklace",Rarity.UNCOMMON),
        new Spec("butcher_amulet","necklace",Rarity.UNCOMMON),
        new Spec("merchant_charm","charm",Rarity.UNCOMMON),
        new Spec("cook_charm","charm",Rarity.UNCOMMON),
        new Spec("defender_amulet","ring",Rarity.RARE),
        new Spec("alchemist_headband","head",Rarity.UNCOMMON),
        new Spec("loyal_companion_belt","belt",Rarity.UNCOMMON),
        new Spec("voivode_belt","belt",Rarity.RARE));
    public static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    private static final ResourceLocation BUILD_RANGE=ResourceLocation.fromNamespaceAndPath("slavicmyths","builder_accessory_range");
    private static final String BRED="PeacefulBreedBonus";
    private static final Set<String> MATERIALS=Set.of("goat_hide","jackal_hide","jackal_fang","black_hyena_hide","black_hyena_fang","veteran_hyena_hide","veteran_hyena_fang","griffon_trophy_feather","salamander_hide","crab_claw","tsar_pike_fang","tsar_pike_meat","wolverine_frost_fang");
    private static final Set<Item> VANILLA_LOOT=Set.of(Items.BEEF,Items.COOKED_BEEF,Items.PORKCHOP,Items.COOKED_PORKCHOP,Items.MUTTON,Items.COOKED_MUTTON,Items.CHICKEN,Items.COOKED_CHICKEN,Items.RABBIT,Items.COOKED_RABBIT,Items.RABBIT_HIDE,Items.RABBIT_FOOT,Items.LEATHER,Items.FEATHER,Items.COD,Items.COOKED_COD,Items.SALMON,Items.COOKED_SALMON,Items.TROPICAL_FISH,Items.PUFFERFISH,Items.INK_SAC,Items.GLOW_INK_SAC,Items.ARMADILLO_SCUTE,Items.TURTLE_SCUTE,Items.WHITE_WOOL,Items.BLACK_WOOL,Items.GRAY_WOOL,Items.LIGHT_GRAY_WOOL,Items.BROWN_WOOL,Items.PINK_WOOL);
    public static void init(){for(var spec:SPECS)ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->new FolkAccessoryItem(new Item.Properties().rarity(spec.rarity()),spec.slot())));}
    public static Item item(String id){return ITEMS.get(id).get();}
    public static boolean wears(Player p,String id){return p.isAlive()&&!p.isSpectator()&&!FolkAccessoryItem.equipped(p,item(id)).isEmpty();}
    private static boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer);}
    public static boolean workingTool(ItemStack stack){return stack.getItem() instanceof PickaxeItem||stack.getItem() instanceof AxeItem||stack.getItem() instanceof ShovelItem||stack.getItem() instanceof HoeItem;}
    @SubscribeEvent public static void xp(PlayerXpEvent.XpChange e){
        if(e.getEntity() instanceof ServerPlayer p&&eligible(p)&&e.getAmount()>0&&wears(p,"wisdom_ring")){
            int base=e.getAmount(),bonus=base/4;
            if(p.getRandom().nextInt(4)<base%4)bonus++;
            e.setAmount((int)Math.min(Integer.MAX_VALUE,(long)base+bonus));
        }
    }
    @SubscribeEvent public static void speed(PlayerEvent.BreakSpeed e){
        var p=e.getEntity();var tool=p.getMainHandItem();
        if(!p.isCreative()&&wears(p,"worker_ring")&&workingTool(tool)&&tool.getDestroySpeed(e.getState())>1F)e.setNewSpeed(e.getNewSpeed()*1.25F);
    }
    public static boolean savesTool(ServerPlayer p){return eligible(p)&&wears(p,"craftsman_belt")&&p.getRandom().nextFloat()<.2F;}
    /** Ask vanilla for reach with only this accessory removed, preserving other modifiers. */
    private static boolean ordinaryReach(Player p,net.minecraft.core.BlockPos pos){
        var attribute=p.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        var bonus=attribute==null?null:attribute.getModifier(BUILD_RANGE);
        if(bonus==null)return true;
        attribute.removeModifier(BUILD_RANGE);
        try{return p.canInteractWithBlock(pos,0);}finally{attribute.addTransientModifier(bonus);}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void placementOnly(PlayerInteractEvent.RightClickBlock e){
        if(ordinaryReach(e.getEntity(),e.getPos()))return;
        // Outside normal reach the additional block ray is exclusively a placement action.
        e.setUseBlock(net.neoforged.neoforge.common.util.TriState.FALSE);
        if(!(e.getItemStack().getItem() instanceof BlockItem))e.setCanceled(true);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void noRemoteDig(PlayerInteractEvent.LeftClickBlock e){
        if(!ordinaryReach(e.getEntity(),e.getPos()))e.setCanceled(true);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void noRemoteBreak(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent e){
        if(!ordinaryReach(e.getPlayer(),e.getPos()))e.setCanceled(true);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var a=p.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        boolean enabled=eligible(p)&&wears(p,"builder_belt")&&(p.getMainHandItem().getItem() instanceof BlockItem||p.getOffhandItem().getItem() instanceof BlockItem);
        if(a!=null){if(enabled&&a.getModifier(BUILD_RANGE)==null)a.addTransientModifier(new AttributeModifier(BUILD_RANGE,1,AttributeModifier.Operation.ADD_VALUE));else if(!enabled)a.removeModifier(BUILD_RANGE);}
        if(p.containerMenu instanceof MerchantMenu m&&(Object)m instanceof TradeDiscountSession s&&s.accessoryDiscount()!=discount(p))p.closeContainer();
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void breed(BabyEntitySpawnEvent e){
        if(e.getChild()!=null&&e.getCausedByPlayer() instanceof ServerPlayer p&&eligible(p)&&wears(p,"herder_necklace")&&e.getParentA() instanceof Animal&&e.getParentB() instanceof Animal){
            long until=p.level().getGameTime()+5;
            for(var parent:List.of(e.getParentA(),e.getParentB())){
                parent.getPersistentData().putLong(BRED,until);
                parent.getPersistentData().putUUID(BRED+"Child",e.getChild().getUUID());
            }
        }
    }
    @SubscribeEvent public static void animalTick(EntityTickEvent.Post e){
        if(e.getEntity() instanceof Animal a&&!a.level().isClientSide&&a.getPersistentData().contains(BRED)){
            var data=a.getPersistentData();
            boolean spawned=data.hasUUID(BRED+"Child")&&((ServerLevel)a.level()).getEntity(data.getUUID(BRED+"Child")) instanceof Animal;
            if(a.getAge()>0&&spawned){a.setAge((int)Math.floor(a.getAge()*.7));data.remove(BRED);data.remove(BRED+"Child");}
            else if(a.level().getGameTime()>data.getLong(BRED)){data.remove(BRED);data.remove(BRED+"Child");}
        }
    }
    public static boolean animal(LivingEntity e){
        if(e instanceof TamableAnimal pet&&pet.isTame()||org.slavicmyths.combat.CombatTargeting.affiliation(e)!=null)return false;
        String id=BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
        return e instanceof org.slavicmyths.husbandry.YardAnimal||CreatureProperties.nature(e)==CreatureProperties.Nature.ANIMAL||e instanceof org.slavicmyths.entity.WildlifeEntity||e instanceof org.slavicmyths.savanna.SavannaAnimal||Set.of("black_hyena","veteran_hyena","steppe_pack_jackal","great_griffon_vulture","tsar_pike","northern_wolverine","mother_bear").contains(id);
    }
    public static void markCarcass(ServerPlayer p,LivingEntity animal,org.slavicmyths.textile.Carcass carcass){
        if(eligible(p)&&wears(p,"butcher_amulet")&&animal(animal))carcass.getPersistentData().putBoolean("ButcherAccessoryBonus",true);
    }
    public static boolean loot(ItemStack stack){
        if(stack.isEmpty())return false;
        var id=BuiltInRegistries.ITEM.getKey(stack.getItem());
        return VANILLA_LOOT.contains(stack.getItem())||id.getNamespace().equals("slavicmyths")&&(MATERIALS.contains(id.getPath())||Set.of("raw_goose","cooked_goose","raw_duck","cooked_duck","raw_goat","cooked_goat").contains(id.getPath()));
    }
    /** Native environmental damage can retain a recent player's right to loot; another mob's kill cannot. */
    public static ServerPlayer lootOwner(LivingEntity victim,net.minecraft.world.damagesource.DamageSource source,boolean recentlyHit){
        if(source.getEntity() instanceof ServerPlayer player)return player;
        return !(source.getEntity() instanceof LivingEntity)&&recentlyHit&&victim.getKillCredit() instanceof ServerPlayer player?player:null;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){
        var p=lootOwner(e.getEntity(),e.getSource(),e.isRecentlyHit());
        if(p==null||!eligible(p)||!wears(p,"butcher_amulet")||!animal(e.getEntity()))return;
        List<ItemEntity> extra=new ArrayList<>();
        for(var drop:e.getDrops())if(loot(drop.getItem())){var s=drop.getItem().copy();extra.add(new ItemEntity(drop.level(),drop.getX(),drop.getY(),drop.getZ(),s));}
        e.getDrops().addAll(extra);
    }
    public static void cooked(Player player,ItemStack s,int portions){
        if(!(player instanceof ServerPlayer p)||!eligible(p)||!wears(p,"cook_charm"))return;
        if(portions<=0||s.isEmpty()||!s.has(DataComponents.FOOD))return;
        int n=0;for(int i=0;i<portions;i++)if(p.getRandom().nextFloat()<.15F)n++;
        if(n>0){var extra=s.copyWithCount(n);if(!p.getInventory().add(extra))p.drop(extra,false);}
    }
    public static int discount(ServerPlayer p){return !eligible(p)?0:wears(p,"defender_amulet")?25:wears(p,"merchant_charm")?10:0;}
    public static boolean currency(ItemStack stack){
        var id=BuiltInRegistries.ITEM.getKey(stack.getItem());
        return stack.is(Items.EMERALD)||id.getNamespace().equals("slavicmyths")&&Set.of("ancient_coin","buyan_coin","silver_coin","gold_coin","copper_coin").contains(id.getPath());
    }
    public static int discounted(int price,int percent){return Math.max(1,price*(100-percent)/100);}
    public static void raidVictory(ServerPlayer p){
        if(!eligible(p))return;var state=org.slavicmyths.military.MilitaryQuests.state(p);
        if(state.getBoolean("DefenderAccessoryGranted"))return;
        state.putBoolean("DefenderAccessoryGranted",true);
        var reward=new ItemStack(item("defender_amulet"));if(!p.getInventory().add(reward))p.drop(reward,false);
    }
    private static VillagerTrades.ItemListing sale(String id,int price){return (entity,random)->new MerchantOffer(new ItemCost(Items.EMERALD,price),new ItemStack(item(id)),1,10,.05F);}
    @SubscribeEvent public static void trades(VillagerTradesEvent e){
        String profession=BuiltInRegistries.VILLAGER_PROFESSION.getKey(e.getType()).toString();
        if(!Set.of("minecraft:librarian","minecraft:toolsmith","minecraft:armorer","minecraft:cleric","minecraft:mason","minecraft:fisherman","minecraft:shepherd","slavicmyths:herder","minecraft:butcher","slavicmyths:cook").contains(profession))return;
        List<VillagerTrades.ItemListing> pool=e.getTrades().computeIfAbsent(3,k->new ArrayList<>());
        switch(profession){
            case "minecraft:librarian" -> pool.add(sale("wisdom_ring",24));
            case "minecraft:toolsmith" -> pool.add(sale("worker_ring",20));
            case "minecraft:armorer" -> pool.add(sale("craftsman_belt",20));
            case "minecraft:cleric" -> pool.add(sale("alchemist_headband",20));
            case "minecraft:mason" -> pool.add(sale("builder_belt",16));
            case "minecraft:fisherman" -> pool.add(sale("fisher_necklace",16));
            case "minecraft:shepherd","slavicmyths:herder" -> pool.add(sale("herder_necklace",16));
            case "minecraft:butcher" -> {pool.add(sale("butcher_amulet",24));pool.add(sale("cook_charm",16));}
            case "slavicmyths:cook" -> pool.add(sale("cook_charm",16));
        }
    }
    @SubscribeEvent public static void wandering(WandererTradesEvent e){e.getRareTrades().add(sale("merchant_charm",20));}
    private PeacefulAccessories(){}
}
