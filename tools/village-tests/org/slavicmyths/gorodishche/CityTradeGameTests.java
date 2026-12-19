package org.slavicmyths.gorodishche;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.registry.ModItems;

@GameTestHolder("slavicmyths_city") @PrefixGameTestTemplate(false)
public final class CityTradeGameTests {
    @GameTest(template="empty")
    public static void cityCoinOffersAreIdempotent(GameTestHelper t){
        var merchant=EntityType.VILLAGER.create(t.getLevel());
        merchant.setVillagerData(merchant.getVillagerData().setProfession(VillagerProfession.ARMORER));
        try{
            CityTrades.populate(merchant);
            var offers=merchant.getOffers();
            var coin=ModItems.ANCIENT_COIN.get();
            var chest=offers.stream().filter(o->o.getBaseCostA().is(coin)&&o.getResult().is(Items.DIAMOND_CHESTPLATE)).findFirst().orElseThrow();
            t.assertTrue(chest.getBaseCostA().getCount()==48&&chest.getMaxUses()==2,"Diamond chestplate price/stock");
            chest.increaseUses();int before=offers.size();
            CityTrades.populate(merchant);
            t.assertTrue(offers.size()==before&&chest.getUses()==1,"Repeated interaction replenished/duplicated offer");
            var tag=merchant.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            var copy=EntityType.VILLAGER.create(t.getLevel());
            try{
                copy.load(tag);CityTrades.populate(copy);
                var after=copy.getOffers().stream().filter(o->o.getBaseCostA().is(coin)&&o.getResult().is(Items.DIAMOND_CHESTPLATE)).findFirst().orElseThrow();
                t.assertTrue(after.getUses()==1&&copy.getOffers().size()==before,"Offers lost on reload");
            }finally{copy.discard();}
            var cleric=EntityType.VILLAGER.create(t.getLevel());
            try{
                cleric.setVillagerData(cleric.getVillagerData().setProfession(VillagerProfession.CLERIC));
                CityTrades.populate(cleric);
                for(String trophy:new String[]{"ovinnaya_zola","iskra_ovinnika","klyk_volkolaka","nochnoy_kogot","pylayuschaya_cheshuya","ognennoe_pero","uzel_podveya","vihrevaya_nit"}){
                    var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths",trophy));
                    t.assertTrue(cleric.getOffers().stream().anyMatch(o->o.getBaseCostA().is(item)&&o.getResult().is(coin)),"Missing trophy buyer: "+trophy);
                }
            }finally{cleric.discard();}
            t.succeed();
        }finally{merchant.discard();}
    }
}
