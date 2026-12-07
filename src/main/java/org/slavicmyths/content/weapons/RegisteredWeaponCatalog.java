package org.slavicmyths.content.weapons;

import java.util.List;
import java.util.Objects;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.slavicmyths.combat.definitions.WeaponDefinition;

/**
 * Common-side registry adapter for every declared weapon, including existing native implementations.
 * Reads authoritative registered defaults; never substitutes them for per-stack runes, modes or enchantments.
 * Call after registration. Queries do not cache numerical values or mutate items.
 */
public final class RegisteredWeaponCatalog {
    public record Entry(WeaponDefinitionCatalog.Entry descriptor, Item item) implements WeaponDefinition {
        public Entry { Objects.requireNonNull(descriptor);Objects.requireNonNull(item); }
        @Override public String id(){return descriptor.id();}
        @Override public Family family(){return descriptor.family();}
        @Override public Rarity rarity(){return Rarity.valueOf(defaults().getOrDefault(DataComponents.RARITY,net.minecraft.world.item.Rarity.COMMON).name());}
        public DataComponentMap defaults(){return item.components();}
        public int durability(){return defaults().getOrDefault(DataComponents.MAX_DAMAGE,0);}
        public int maxStackSize(){return Objects.requireNonNull(defaults().get(DataComponents.MAX_STACK_SIZE));}
        public ItemAttributeModifiers defaultAttributes(){return defaults().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS,ItemAttributeModifiers.EMPTY);}
        public ItemStack newStack(){return new ItemStack(item);}
    }

    public static Entry find(ResourceLocation id) {
        if(id==null || !id.getNamespace().equals("slavicmyths"))return null;
        // containsKey tests physical entries; get also resolves NeoForge saved-ID aliases.
        var item=BuiltInRegistries.ITEM.get(id);
        if(item==null)return null;
        var canonical=BuiltInRegistries.ITEM.getKey(item);
        if(canonical==null || !canonical.getNamespace().equals("slavicmyths"))return null;
        var descriptor=WeaponDefinitionCatalog.find(canonical.getPath());
        return descriptor==null?null:new Entry(descriptor,item);
    }

    public static Entry find(ItemStack stack) {
        return stack.isEmpty()?null:find(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static List<Entry> all() {
        return WeaponDefinitionCatalog.ids().stream().map(path->{
            var entry=find(ResourceLocation.fromNamespaceAndPath("slavicmyths",path));
            if(entry==null)throw new IllegalStateException("Unregistered declared weapon: "+path);
            return entry;
        }).toList();
    }

    private RegisteredWeaponCatalog(){}
}
