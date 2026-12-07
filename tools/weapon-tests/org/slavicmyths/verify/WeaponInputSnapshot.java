package org.slavicmyths.verify;

import java.util.Collection;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.slavicmyths.combat.WeaponInputHandler;

/** Registered input interception for all four combinations, independent of catalogue metadata. */
final class WeaponInputSnapshot {
 static com.google.gson.JsonArray capture(Collection<String> ids) {
  var rows=new com.google.gson.JsonArray();
  for(String name:ids.stream().sorted().toList()) {
   var id=ResourceLocation.parse(name);var item=BuiltInRegistries.ITEM.get(id);
   if(!BuiltInRegistries.ITEM.containsKey(id))throw new AssertionError("Missing weapon "+id);
   var row=new com.google.gson.JsonObject();row.addProperty("id",id.toString());
   row.addProperty("native_animation",item.getUseAnimation(new ItemStack(item)).name());
   row.addProperty("has_handler",item instanceof WeaponInputHandler);
   var actions=new com.google.gson.JsonObject();
   for(var action:WeaponInputHandler.Action.values())actions.addProperty(action.name(),item instanceof WeaponInputHandler handler && handler.intercepts(action));
   row.add("intercepts",actions);rows.add(row);
  }
  return rows;
 }
 private WeaponInputSnapshot() {}
}
