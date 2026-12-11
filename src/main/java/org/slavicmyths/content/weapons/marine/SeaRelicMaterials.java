package org.slavicmyths.content.weapons.marine;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
public final class SeaRelicMaterials {
 private static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
 public static void init(){}
 static{
  ITEMS.put("captain_soul",ModItems.ITEMS.register("captain_soul",()->new Item(new Item.Properties().rarity(Rarity.RARE))));
  ITEMS.put("cursed_steel",ModItems.ITEMS.register("cursed_steel",()->new Item(new Item.Properties().rarity(Rarity.RARE))));
  ITEMS.put("spectral_chain_link",ModItems.ITEMS.register("spectral_chain_link",()->new Item(new Item.Properties().rarity(Rarity.RARE))));
  ITEMS.put("captain_seal",ModItems.ITEMS.register("captain_seal",()->new Item(new Item.Properties().rarity(Rarity.RARE))));
  ITEMS.put("navigator_soul",ModItems.ITEMS.register("navigator_soul",()->new Item(new Item.Properties().rarity(Rarity.RARE))));
  ITEMS.put("spectral_pearl",ModItems.ITEMS.register("spectral_pearl",()->new Item(new Item.Properties().rarity(Rarity.RARE))));
  ITEMS.put("dead_sea_shard",ModItems.ITEMS.register("dead_sea_shard",()->new Item(new Item.Properties().rarity(Rarity.RARE))));
  ITEMS.put("navigator_seal",ModItems.ITEMS.register("navigator_seal",()->new Item(new Item.Properties().rarity(Rarity.RARE))));
  ITEMS.put("mor_abyss_core",ModItems.ITEMS.register("mor_abyss_core",()->new Item(new Item.Properties().rarity(Rarity.RARE))));
  ITEMS.put("infected_tentacle",ModItems.ITEMS.register("infected_tentacle",()->new Item(new Item.Properties().rarity(Rarity.RARE))));
  ITEMS.put("mor_scale",ModItems.ITEMS.register("mor_scale",()->new Item(new Item.Properties().rarity(Rarity.RARE))));
  ITEMS.put("depth_pressure_crystal",ModItems.ITEMS.register("depth_pressure_crystal",()->new Item(new Item.Properties().rarity(Rarity.RARE))));
  ITEMS.put("infected_prismarine",ModItems.ITEMS.register("infected_prismarine",()->new Item(new Item.Properties().rarity(Rarity.RARE))));
  ITEMS.put("sunken_kingdom_seal",ModItems.ITEMS.register("sunken_kingdom_seal",()->new Item(new Item.Properties().rarity(Rarity.RARE))));
 }
 public static Item item(String id){return java.util.Objects.requireNonNull(ITEMS.get(id),id).get();}
 private SeaRelicMaterials(){}
}
