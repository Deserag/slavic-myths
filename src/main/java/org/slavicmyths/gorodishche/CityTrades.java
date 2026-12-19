package org.slavicmyths.gorodishche;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.village.VillageRoles;
import org.slavicmyths.worldgen.ManualStructureRecords;

/** City-only additional native offers, appended before the trading menu opens.
 * No global villager scan, replenishment bypass, new currency or duplicate offers. */
@EventBusSubscriber(modid="slavicmyths")
public final class CityTrades {
    public static final String CITY_RESIDENT="SlavicCityResident";
    @SubscribeEvent public static void interact(PlayerInteractEvent.EntityInteract event){
        if(!(event.getEntity() instanceof ServerPlayer player)||!(event.getTarget() instanceof Villager v)||!v.isAlive()||v.isBaby()||v.isTrading())return;
        if(!v.getData(VillageRoles.BUYAN_ROLE).isEmpty()||org.slavicmyths.military.Military.guard(v))return;
        var profession=v.getVillagerData().getProfession();
        if(profession==VillagerProfession.NONE||profession==VillagerProfession.NITWIT)return;
        if(!v.getPersistentData().getBoolean(CITY_RESIDENT)){
            if(!inCity(player.serverLevel(),v.blockPosition()))return;
            v.getPersistentData().putBoolean(CITY_RESIDENT,true);
        }
        populate(v);
    }
    private static boolean inCity(ServerLevel level,BlockPos pos){
        var box=new BoundingBox(pos.getX(),pos.getY(),pos.getZ(),pos.getX(),pos.getY(),pos.getZ());
        if(ManualStructureRecords.get(level).overlapping(box).stream().anyMatch(e->e.family().equals("gorodishche")))return true;
        var type=level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ResourceLocation.fromNamespaceAndPath("slavicmyths","gorodishche"));
        if(type==null)return false;
        var chunk=level.getChunkSource().getChunkNow(pos.getX()>>4,pos.getZ()>>4);
        if(chunk==null)return false;
        var direct=chunk.getStartForStructure(type);
        if(direct!=null&&direct.isValid()&&direct.getBoundingBox().isInside(pos))return true;
        var refs=chunk.getAllReferences().get(type);if(refs==null)return false;
        for(long ref:refs){
            var origin=new ChunkPos(ref);var owner=level.getChunkSource().getChunkNow(origin.x,origin.z);
            if(owner==null)continue;var start=owner.getStartForStructure(type);
            if(start!=null&&start.isValid()&&start.getBoundingBox().isInside(pos))return true;
        }
        return false;
    }
    static void populate(Villager v){
        var offers=v.getOffers();
        var profession=BuiltInRegistries.VILLAGER_PROFESSION.getKey(v.getVillagerData().getProfession());
        if(profession==null)return;
        var coin=ModItems.ANCIENT_COIN.get();
        offer(offers,coin,4,Items.EMERALD,1,12);
        switch(profession.getPath()){
            case "armorer" -> {
                offer(offers,coin,12,Items.SHIELD,1,8);
                offer(offers,coin,18,Items.IRON_CHESTPLATE,1,4);
                offer(offers,coin,48,Items.DIAMOND_CHESTPLATE,1,2);
                if(v.level().getBiome(v.blockPosition()).value().getBaseTemperature()<.3F)
                    offer(offers,coin,8,ModItems.WINTER_STEEL_INGOT.get(),1,8);
            }
            case "weaponsmith","toolsmith" -> {
                offer(offers,coin,8,Items.IRON_INGOT,3,8);
                offer(offers,coin,24,Items.DIAMOND,1,4);
                if(v.level().getBiome(v.blockPosition()).value().getBaseTemperature()<.3F)
                    offer(offers,coin,8,ModItems.WINTER_STEEL_INGOT.get(),1,8);
            }
            case "cleric" -> {
                buy(offers,"ovinnaya_zola",2,3);
                buy(offers,"iskra_ovinnika",1,3);
                buy(offers,"klyk_volkolaka",1,4);
                buy(offers,"nochnoy_kogot",1,4);
                buy(offers,"pylayuschaya_cheshuya",1,4);
                buy(offers,"ognennoe_pero",1,4);
                buy(offers,"uzel_podveya",1,4);
                buy(offers,"vihrevaya_nit",2,3);
                offer(offers,coin,18,Items.GOLDEN_APPLE,1,4);
                offer(offers,coin,5,Items.GLOWSTONE_DUST,4,8);
            }
            case "cartographer" -> {
                offer(offers,coin,5,Items.COMPASS,1,6);
                offer(offers,coin,4,Items.AMETHYST_SHARD,2,8);
                offer(offers,coin,2,Items.PAPER,8,8);
            }
            case "librarian" -> {
                offer(offers,coin,3,Items.BOOK,1,8);
                offer(offers,coin,10,Items.BOOKSHELF,2,6);
            }
            case "farmer","cook","miller" -> {
                offer(offers,coin,2,Items.BREAD,6,12);
                offer(offers,coin,5,Items.GOLDEN_CARROT,3,8);
            }
            case "fletcher","hunter" -> offer(offers,coin,3,Items.ARROW,16,12);
            default -> { }
        }
    }
    private static void buy(MerchantOffers offers,String id,int count,int coins){
        var key=ResourceLocation.fromNamespaceAndPath("slavicmyths",id);
        if(BuiltInRegistries.ITEM.containsKey(key))offer(offers,BuiltInRegistries.ITEM.get(key),count,ModItems.ANCIENT_COIN.get(),coins,8);
    }
    private static void offer(MerchantOffers offers,Item input,int count,Item output,int amount,int uses){
        if(count>input.getDefaultMaxStackSize()||amount>output.getDefaultMaxStackSize())return;
        for(var previous:offers)if(previous.getBaseCostA().is(input)&&previous.getResult().is(output))return;
        offers.add(new MerchantOffer(new ItemCost(input,count),new ItemStack(output,amount),uses,3,.05F));
    }
    private CityTrades(){}
}
