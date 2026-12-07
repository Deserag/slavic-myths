package org.slavicmyths.verify;

import java.util.Collection;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** Snapshot actual registered defaults, including engine property overrides. Test-only. */
final class WeaponPropertySnapshot {
    static com.google.gson.JsonArray capture(Collection<String> ids) {
        var rows=new com.google.gson.JsonArray();
        for(String path:ids.stream().sorted().toList()) {
            var id=path.contains(":")?ResourceLocation.parse(path):ResourceLocation.fromNamespaceAndPath("slavicmyths",path);
            if(!BuiltInRegistries.ITEM.containsKey(id))throw new AssertionError("Missing weapon "+id);
            var item=BuiltInRegistries.ITEM.get(id);var stack=new ItemStack(item);
            var row=new com.google.gson.JsonObject();row.addProperty("id",id.toString());
            row.addProperty("durability",stack.getMaxDamage());row.addProperty("max_stack",stack.getMaxStackSize());
            row.addProperty("rarity",stack.getRarity().name());row.addProperty("enchantability",item.getEnchantmentValue());
            row.addProperty("fire_resistant",stack.has(DataComponents.FIRE_RESISTANT));
            var attributes=new com.google.gson.JsonArray();
            for(var entry:stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS,ItemAttributeModifiers.EMPTY).modifiers()) {
                var attribute=new com.google.gson.JsonObject();
                attribute.addProperty("attribute",entry.attribute().unwrapKey().map(key->key.location().toString()).orElse("<direct>"));
                attribute.addProperty("id",entry.modifier().id().toString());attribute.addProperty("amount",entry.modifier().amount());
                attribute.addProperty("operation",entry.modifier().operation().name());attribute.addProperty("slot",entry.slot().toString());
                attributes.add(attribute);
            }
            row.add("attributes",attributes);rows.add(row);
        }
        return rows;
    }
    static void verifyBaseline() {
        try(var stream=WeaponPropertySnapshot.class.getResourceAsStream("/weapon-defaults-baseline.json")) {
            if(stream==null)throw new AssertionError("Missing weapon default-component baseline");
            var expected=com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonArray();
            var ids=new java.util.ArrayList<String>();
            for(var row:expected)ids.add(row.getAsJsonObject().get("id").getAsString());
            var actual=capture(ids);
            if(!actual.equals(expected))for(int row=0;row<expected.size();row++) {
                if(!actual.get(row).equals(expected.get(row)))throw new AssertionError("Weapon defaults changed: expected="+expected.get(row)+" actual="+actual.get(row));
            }
        }catch(java.io.IOException failure){throw new RuntimeException(failure);}
    }
    private WeaponPropertySnapshot(){}
}
