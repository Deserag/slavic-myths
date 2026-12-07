package org.slavicmyths.content.accessories.rewards;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
/** Reward content retains acquisition/order; the accessory module owns construction. */
public final class TrophyAccessoryFactory {
    public static Item create(String id) { return new org.slavicmyths.content.accessories.FolkAccessoryItem(new Item.Properties().rarity(Rarity.RARE),id.contains("ring")?"ring":id.contains("belt")?"belt":"necklace"); }
    private TrophyAccessoryFactory() { }
}
