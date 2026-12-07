package org.slavicmyths.content.armor.rewards;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.registry.ModSounds;
import static org.slavicmyths.rewards.RewardContent.*;

/** Owned armor construction behind the unchanged encounter reward registration facade. */
public final class TrophyArmorFactory {
    public static ArmorItem piece(String id) { return new ArmorItem(id.equals("trophy_idol_chest")?ArmorMaterials.DIAMOND:ArmorMaterials.LEATHER,ArmorItem.Type.CHESTPLATE,new Item.Properties().durability(id.equals("trophy_idol_chest")?528:240).rarity(Rarity.RARE)){
   @Override public ResourceLocation getArmorTexture(ItemStack s,net.minecraft.world.entity.Entity e,net.minecraft.world.entity.EquipmentSlot slot,ArmorMaterial.Layer layer,boolean inner){return ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/models/armor/"+id+".png");}
   @Override public void appendHoverText(ItemStack s,Item.TooltipContext c,List<Component> l,TooltipFlag f){l.add(Component.translatable(getDescriptionId()+".desc"));}
  }; }
    private TrophyArmorFactory() { }
}
