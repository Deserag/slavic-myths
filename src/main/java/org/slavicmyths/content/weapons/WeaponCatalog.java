package org.slavicmyths.content.weapons;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.item.ModGear;
import org.slavicmyths.content.weapons.base.BaseWeaponSpec;
import org.slavicmyths.content.weapons.base.BaseWeaponItems;
import org.slavicmyths.content.weapons.base.BaseFlailSpec;
import org.slavicmyths.content.weapons.base.FieldBowSpec;

/** Actual material families; old spear, silver_spear and flail IDs stay canonical. */
public final class WeaponCatalog {
    public record Material(String id, Tier tier, Supplier<Item> ingredient, int sockets) { }
    public static final List<Material> MATERIALS=List.of(
        new Material("stone",Tiers.STONE,()->Items.COBBLESTONE,1),
        new Material("iron",Tiers.IRON,()->Items.IRON_INGOT,1),
        new Material("gold",Tiers.GOLD,()->Items.GOLD_INGOT,1),
        new Material("diamond",Tiers.DIAMOND,()->Items.DIAMOND,2),
        new Material("netherite",Tiers.NETHERITE,()->Items.NETHERITE_INGOT,2),
        new Material("silver",ModGear.SILVER,()->ModItems.SILVER_INGOT.get(),1),
        new Material("perunite",ModGear.PERUNITE,()->ModItems.PERUNITE.get(),3));
    public static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    public static String weaponId(String material,String type) {
        BaseWeaponSpec spec=BaseWeaponSpec.find(material,type);
        if(spec!=null)return spec.id();
        if(type.equals("flail")) {
            var flailSpec = BaseFlailSpec.find(material);
            if(flailSpec != null) return flailSpec.id();
        }
        return material+"_"+type;
    }
    private static Item.Properties properties(String material) {
        Item.Properties p=new Item.Properties();return material.equals("netherite")?p.fireResistant():p;
    }
    public static void register() {
        if(!ITEMS.isEmpty())return;
        for(String id:List.of("iron_blank","spear_shaft","short_shaft","flail_handle","flail_chain"))
            ITEMS.put(id,ModItems.ITEMS.register(id,()->new Item(new Item.Properties())));
        for(Material m:MATERIALS) {
            for(String part:List.of("spearhead","light_spearhead","flail_ball")) {
                String id=m.id()+"_"+part;
                ITEMS.put(id,ModItems.ITEMS.register(id,()->new Item(properties(m.id()))));
            }
            for(String type:List.of("spear","sulitsa","flail","throwing_knife")) {
                String id=weaponId(m.id(),type);
                if(id.equals("spear")||id.equals("silver_spear")||id.equals("flail"))continue;
                BaseWeaponSpec spec=BaseWeaponSpec.find(m.id(),type);
                ITEMS.put(id,ModItems.ITEMS.register(id,()->spec!=null
                    ?BaseWeaponItems.create(spec,m.tier(),properties(m.id()))
                    :BaseWeaponItems.create(BaseFlailSpec.find(m.id()),m.tier(),properties(m.id()))));
            }
        }
        for(var spec:FieldBowSpec.values())
            ITEMS.put(spec.id(),ModItems.ITEMS.register(spec.id(),()->BaseWeaponItems.create(spec)));
    }
    public static Item item(String id) {
        return switch(id) {case "spear"->ModItems.SPEAR.get();case "silver_spear"->ModItems.SILVER_SPEAR.get();case "flail"->ModItems.FLAIL.get();default->ITEMS.get(id).get();};
    }
    private WeaponCatalog() { }
}
