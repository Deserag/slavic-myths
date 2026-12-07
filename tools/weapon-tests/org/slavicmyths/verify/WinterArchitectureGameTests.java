package org.slavicmyths.verify;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.combat.WeaponInputHandler;

/** Runs unchanged on the baseline and migrated source: actual server skill damage, not metadata. */
@GameTestHolder("slavicmyths_weapon_architecture")
@PrefixGameTestTemplate(false)
public final class WinterArchitectureGameTests {
    @GameTest(template="empty")
    public static void winterMeleeActualSkillDamage(GameTestHelper t) {
        String[] ids={"ice_sword","ice_axe","ice_mace","ice_halberd","ice_scythe","northern_beast_claws","snow_wanderer_hammers","absolute_silence_sword","ice_captain_axes","ice_queen_spear_staff"};
        float[] expected={14,22,16,18,17,30,34,36,44,48};
        for(int i=0;i<ids.length;i++) {
            var player=Issue217GameTests.player(t,"WinterDamage"+i);
            player.setYRot(0);player.setXRot(0);player.setOnGround(true);
            var target=EntityType.SLIME.create(t.getLevel());target.setSize(4,true);
            target.setNoAi(true);target.setNoGravity(true);
            target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(500);
            target.getAttribute(Attributes.ARMOR).setBaseValue(0);target.setHealth(500);
            target.moveTo(player.getX(),player.getY(),player.getZ()+2.5);
            t.getLevel().addFreshEntity(target);
            var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",ids[i])));
            player.setItemInHand(InteractionHand.MAIN_HAND,stack);
            var action=i>=8?WeaponInputHandler.Action.SHIFT_LEFT_CLICK:WeaponInputHandler.Action.RIGHT_CLICK;
            player.setShiftKeyDown(action.shifted());
            ((WeaponInputHandler)stack.getItem()).onWeaponAction(player,stack,action);
            float damage=500-target.getHealth();
            t.assertTrue(Math.abs(damage-expected[i])<.001F,ids[i]+" skill damage="+damage+" expected="+expected[i]);
            target.invulnerableTime=0;
            ((WeaponInputHandler)stack.getItem()).onWeaponAction(player,stack,action);
            t.assertTrue(target.getHealth()==500-damage,ids[i]+" repeated damage during cooldown");
            target.discard();
        }
        t.succeed();
    }
    private static int arrows(net.minecraft.server.level.ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack->stack.is(net.minecraft.world.item.Items.ARROW))
                .mapToInt(ItemStack::getCount).sum();
    }

    @GameTest(template="empty")
    public static void winterRangedAmmoAndCharge(GameTestHelper t) {
        var bowPlayer=Issue217GameTests.player(t,"WinterIceArrow");
        var bow=Issue225GameTests.item("winter_hunt_bow");
        bowPlayer.setItemInHand(InteractionHand.MAIN_HAND,bow);bowPlayer.setShiftKeyDown(true);
        bowPlayer.getInventory().add(new ItemStack(net.minecraft.world.item.Items.ARROW,2));
        var bowHandler=(WeaponInputHandler)bow.getItem();
        bowHandler.onWeaponAction(bowPlayer,bow,WeaponInputHandler.Action.SHIFT_LEFT_CLICK);
        t.assertTrue(arrows(bowPlayer)==1 && bow.getDamageValue()==1,"Winter ice arrow cost");
        t.assertTrue(org.slavicmyths.rpg.PathData.data(bowPlayer).getLong("CD_winter_bow_2")==bowPlayer.server.overworld().getGameTime()+100,"Winter ice arrow cooldown");
        bowHandler.onWeaponAction(bowPlayer,bow,WeaponInputHandler.Action.SHIFT_LEFT_CLICK);
        t.assertTrue(arrows(bowPlayer)==1 && bow.getDamageValue()==1,"Winter ice arrow repeated cost");
        for(var shard:t.getLevel().getEntitiesOfClass(org.slavicmyths.entity.boss.winter.morozko.FrostShard.class,bowPlayer.getBoundingBox().inflate(4),entity->entity.getOwner()==bowPlayer))shard.discard();

        var volleyPlayer=Issue217GameTests.player(t,"WinterVolley");
        var volley=Issue225GameTests.item("winter_hunt_bow");
        volleyPlayer.setItemInHand(InteractionHand.MAIN_HAND,volley);volleyPlayer.setShiftKeyDown(true);
        volleyPlayer.getInventory().add(new ItemStack(net.minecraft.world.item.Items.ARROW,3));
        ((WeaponInputHandler)volley.getItem()).onWeaponAction(volleyPlayer,volley,WeaponInputHandler.Action.SHIFT_RIGHT_CLICK);
        var shots=t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.projectile.Arrow.class,
                volleyPlayer.getBoundingBox().inflate(4),arrow->arrow.getOwner()==volleyPlayer);
        t.assertTrue(shots.size()==3 && arrows(volleyPlayer)==0 && volley.getDamageValue()==1,"Partial volley ammunition/cost");
        for(var shot:shots){t.assertTrue(Math.abs(shot.getBaseDamage()-16F/3F)<.00001 && shot.getPersistentData().getBoolean(org.slavicmyths.content.weapons.winter.WinterRanged.SHOT),"Volley projectile parameters");shot.discard();}

        var crossPlayer=Issue217GameTests.player(t,"WinterCrossbow");
        var crossbow=Issue225GameTests.item("ice_crossbow");
        var handler=(WeaponInputHandler)crossbow.getItem();
        crossPlayer.setItemInHand(InteractionHand.MAIN_HAND,crossbow);
        crossPlayer.getInventory().add(new ItemStack(net.minecraft.world.item.Items.ARROW,2));
        handler.onWeaponAction(crossPlayer,crossbow,WeaponInputHandler.Action.SHIFT_RIGHT_CLICK);
        t.assertTrue(!org.slavicmyths.content.weapons.winter.WinterRanged.charged(crossbow),"Forged crossbow modifier accepted");
        crossPlayer.setShiftKeyDown(true);
        handler.onWeaponAction(crossPlayer,crossbow,WeaponInputHandler.Action.SHIFT_RIGHT_CLICK);
        t.assertTrue(org.slavicmyths.content.weapons.winter.WinterRanged.charged(crossbow) && arrows(crossPlayer)==2,"Crossbow charge consumed ammo");
        handler.onWeaponAction(crossPlayer,crossbow,WeaponInputHandler.Action.SHIFT_LEFT_CLICK);
        t.assertTrue(org.slavicmyths.content.weapons.winter.WinterRanged.charged(crossbow) && arrows(crossPlayer)==2,"Crossbow bypassed charge delay");
        t.runAfterDelay(20,()->{
            handler.onWeaponAction(crossPlayer,crossbow,WeaponInputHandler.Action.SHIFT_LEFT_CLICK);
            t.assertTrue(!org.slavicmyths.content.weapons.winter.WinterRanged.charged(crossbow) && arrows(crossPlayer)==1 && crossbow.getDamageValue()==1,"Crossbow fire did not consume one charge and arrow");
            t.assertTrue(org.slavicmyths.rpg.PathData.data(crossPlayer).getLong("CD_winter_crossbow_fire")==crossPlayer.server.overworld().getGameTime()+25,"Crossbow fire cooldown");
            handler.onWeaponAction(crossPlayer,crossbow,WeaponInputHandler.Action.SHIFT_LEFT_CLICK);
            t.assertTrue(arrows(crossPlayer)==1 && crossbow.getDamageValue()==1,"Crossbow repeated fire cost");
            for(var shard:t.getLevel().getEntitiesOfClass(org.slavicmyths.entity.boss.winter.morozko.FrostShard.class,crossPlayer.getBoundingBox().inflate(64),entity->entity.getOwner()==crossPlayer||entity.getOwner()==bowPlayer))shard.discard();
            t.succeed();
        });
    }

    @GameTest(template="empty")
    public static void badlandsRegisteredDefinitionCompatibility(GameTestHelper t) {
        for(var kind:org.slavicmyths.content.weapons.badlands.BadlandsWeapons.Kind.values()) {
            var item=org.slavicmyths.content.weapons.badlands.BadlandsWeapons.item(kind);
            var id=BuiltInRegistries.ITEM.getKey(item);
            t.assertTrue(id.getPath().equals(kind.id),"Badlands registry ID changed");
            var definition=org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.byId(kind.id);
            t.assertTrue(definition!=null && definition.damage==kind.damage && definition.speed==kind.speed
                    && definition.durability==kind.durability && definition.rank==kind.rank
                    && definition.skills.equals(java.util.Arrays.asList(kind.skills)),"Badlands facade mismatch "+id);
        }
        t.succeed();
    }

    @GameTest(template="empty")
    public static void fullWeaponCatalogRuntimeOwnership(GameTestHelper t) {
        WeaponPropertySnapshot.verifyBaseline();
        t.assertTrue(org.slavicmyths.content.weapons.RegisteredWeaponCatalog.all().size()==org.slavicmyths.content.weapons.WeaponDefinitionCatalog.ids().size(),"Registry view omitted weapons");

        var rows=new com.google.gson.JsonArray();
        for(var entry:org.slavicmyths.content.weapons.WeaponDefinitionCatalog.entries().values()) {
            var id=ResourceLocation.fromNamespaceAndPath("slavicmyths",entry.id());
            t.assertTrue(BuiltInRegistries.ITEM.containsKey(id),"Weapon catalogue declares missing ID "+id);
            var item=BuiltInRegistries.ITEM.get(id);var stack=new ItemStack(item);
            var registered=org.slavicmyths.content.weapons.RegisteredWeaponCatalog.find(id);
            t.assertTrue(registered!=null && registered.item()==item && registered.durability()==stack.getMaxDamage()
                    && registered.maxStackSize()==stack.getMaxStackSize() && registered.rarity().name().equals(stack.getRarity().name()),"Registered profile differs from authoritative defaults "+id);

            for(boolean mode:new boolean[]{false,true}) {
                net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,stack,tag->{tag.putBoolean(org.slavicmyths.content.weapons.winter.WinterWeaponState.STAFF_MODE,mode);tag.putBoolean(org.slavicmyths.content.weapons.steppe.SteppeWeaponState.SPLIT_KEY,mode);});
                var snapshot=stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
                t.assertTrue(org.slavicmyths.content.weapons.winter.WinterLegendItem.staffMode(stack)==org.slavicmyths.content.weapons.winter.WinterLegendItem.staffMode(stack,snapshot),"Winter snapshot mode mismatch "+id);
                t.assertTrue(org.slavicmyths.content.weapons.steppe.SteppeWeapons.split(stack)==org.slavicmyths.content.weapons.steppe.SteppeWeapons.split(stack,snapshot),"Steppe snapshot mode mismatch "+id);
            }
            var placement=org.slavicmyths.registry.CreativeCatalog.entry(entry.id());
            if(entry.definition()!=null)t.assertTrue(stack.getRarity().name().equals(entry.definition().rarity().name()),"Definition rarity differs from registered item "+id);
            var row=new com.google.gson.JsonObject();row.addProperty("id",id.toString());
            row.addProperty("family",entry.family().name());row.addProperty("implementation",item.getClass().getName());
            row.addProperty("definition",entry.definition()==null?"registered item defaults":entry.definition().getClass().getName());
            row.addProperty("tab",placement==null?"uncatalogued":placement.tab());
            row.addProperty("group",placement==null?"uncatalogued":placement.group());
            row.addProperty("live_durability",stack.getMaxDamage());row.addProperty("rarity",stack.getRarity().name());
            var attributes=stack.getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS,net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
            var list=new com.google.gson.JsonArray();
            for(var attribute:attributes.modifiers()) {
                var value=new com.google.gson.JsonObject();value.addProperty("attribute",attribute.attribute().unwrapKey().map(key->key.location().toString()).orElse("<direct>"));
                value.addProperty("id",attribute.modifier().id().toString());value.addProperty("amount",attribute.modifier().amount());
                value.addProperty("operation",attribute.modifier().operation().name());list.add(value);
            }
            row.add("default_attributes",list);rows.add(row);
        }
        for(var entry:org.slavicmyths.registry.CreativeCatalog.entries().entrySet())if(entry.getValue().tab().equals("weapons"))
            t.assertTrue(org.slavicmyths.content.weapons.WeaponDefinitionCatalog.contains(entry.getKey()),"Visible weapon omitted from logical catalogue "+entry.getKey());
        try{
            java.nio.file.Files.writeString(java.nio.file.Path.of("weapon-definition-runtime.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(rows));
            java.nio.file.Files.writeString(java.nio.file.Path.of("weapon-default-components.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(WeaponPropertySnapshot.capture(org.slavicmyths.content.weapons.WeaponDefinitionCatalog.ids())));
        }
        catch(java.io.IOException failure){throw new RuntimeException(failure);}
        t.succeed();
    }

    @GameTest(template="empty")
    public static void legacyMarineHarpoonSavedStackAlias(GameTestHelper t) {
        var original=Issue225GameTests.item("storm_harpoon");original.setCount(23);
        original.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("Legacy harpoon"));
        original.enchant(t.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.LOYALTY),2);
        net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,original,tag->{tag.putInt("MarineHarpoonHits",3);tag.putString("legacy_payload","keep");});
        var saved=(net.minecraft.nbt.CompoundTag)original.save(t.getLevel().registryAccess());
        saved.putString("id","slavicmyths:storm_harpoon_ammo");
        var loaded=ItemStack.parseOptional(t.getLevel().registryAccess(),saved);
        t.assertTrue(ItemStack.matches(original,loaded),"Legacy harpoon alias lost item count or components");
        t.assertTrue(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","storm_harpoon_ammo"))==original.getItem(),"Legacy alias does not resolve to canonical weapon");
        var descriptor=org.slavicmyths.content.weapons.RegisteredWeaponCatalog.find(ResourceLocation.fromNamespaceAndPath("slavicmyths","storm_harpoon_ammo"));
        t.assertTrue(descriptor!=null && descriptor.id().equals("storm_harpoon"),"Registry catalogue did not resolve the legacy alias");
        t.succeed();
    }

}
