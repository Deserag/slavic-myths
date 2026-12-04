package org.slavicmyths.sisters;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.registry.CreativeCatalog;

@GameTestHolder("slavicmyths_marine_armor")
@PrefixGameTestTemplate(false)
public final class WeaponBalanceGameTests {
    private static ItemStack stack(String id){
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id)));
    }
    private static double attr(ItemStack s, boolean damage){
        double value=damage?1:4;
        for(var e:s.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS,ItemAttributeModifiers.EMPTY).modifiers()){
            if(!e.attribute().equals(damage?Attributes.ATTACK_DAMAGE:Attributes.ATTACK_SPEED)||!e.slot().test(EquipmentSlot.MAINHAND))continue;
            if(e.modifier().operation()==AttributeModifier.Operation.ADD_VALUE)value+=e.modifier().amount();
        }
        return value;
    }
    @GameTest(template="empty")
    public static void registryWeaponAudit(GameTestHelper t){
        var ids=new TreeSet<String>();
        CreativeCatalog.entries().forEach((id,entry)->{if(entry.tab().equals("weapons"))ids.add(id);});
        ids.addAll(List.of("neveya_scythe","lomeya_hammer_offhand","retainer_shield","gift_ilya_shield","perunite_shield","ward_shield","ritual_knife","perunite_axe","butchering_knife","chud_multitool_axe"));
        for(String id:ids){
            var s=stack(id);
            if(s.isEmpty()){System.out.println("WEAPON_AUDIT_MISSING\t"+id);continue;}
            System.out.printf(java.util.Locale.ROOT,"WEAPON_AUDIT_ROW\t%s\t%.3f\t%.3f\t%s%n",id,attr(s,true),attr(s,false),s.getItem().getClass().getName());
        }
        var expected=Map.of("storm_anchor",30D,"storm_harpoon",26D,"pharaohka_trident",28D,"abyss_staff",22D,"nine_mor_spear",32D,"nine_mor_axe",41D,"karachun_scythe",30D,"poloz_whip",27D,"tugarin_sword",10D,"four_winds_fists",28D);
        expected.forEach((id,damage)->t.assertTrue(Math.abs(attr(stack(id),true)-damage)<.001,id+" melee attribute expected "+damage+", got "+attr(stack(id),true)));
        Map.of("mytar_sickle",20D,"mytar_shackled_sickle",25D,"nightingale_dagger",14D,"ice_captain_axes",28D,"snow_wanderer_hammers",25D,"silence_blades",24D,"northern_beast_claws",19D,"badlands_wind_horn",22D).forEach((id,damage)->t.assertTrue(Math.abs(attr(stack(id),true)-damage)<.001,id+" melee damage"));
        t.assertTrue(!org.slavicmyths.combat.LegendaryExtraSkills.supports(stack("tugarin_sword"),org.slavicmyths.combat.WeaponInputHandler.Action.SHIFT_RIGHT_CLICK),"Tugarin must not have a Shift+RMB skill");
        t.assertTrue(Math.abs(attr(stack("four_winds_fists"),false)-1.7)<.001,"Four Winds attack speed must be 1.7");
        t.assertTrue(attr(stack("four_winds_fists"),true)*attr(stack("four_winds_fists"),false)<50,"Four Winds sustained melee budget must stay below 50 nominal HP/s");
        t.succeed();
    }
    @GameTest(template="empty")
    public static void zeroTickSpearRelease(GameTestHelper t){
        for(String id:List.of("stone_sulitsa","iron_sulitsa","netherite_sulitsa","zhara_sulitsa","storm_harpoon","pharaohka_trident")){
            var p=FakePlayerFactory.get(t.getLevel(),new GameProfile(UUID.randomUUID(),"Quick"+id.substring(0,Math.min(10,id.length()))));
            var pos=t.absolutePos(new BlockPos(1,2,1));p.setPos(pos.getX()+.5,pos.getY(),pos.getZ()+.5);
            p.setShiftKeyDown(false);p.getInventory().clearContent();
            var s=stack(id);p.setItemInHand(InteractionHand.MAIN_HAND,s);
            s.getItem().use(t.getLevel(),p,InteractionHand.MAIN_HAND);
            s.getItem().releaseUsing(s,t.getLevel(),p,s.getUseDuration(p));
            var shots=t.getLevel().getEntitiesOfClass(AbstractArrow.class,p.getBoundingBox().inflate(5),a->a.getOwner()==p);
            t.assertTrue(shots.size()==1,id+" zero-tick release should create one projectile; got "+shots.size());
            shots.forEach(a->a.discard());p.stopUsingItem();p.getInventory().clearContent();
        }
        t.succeed();
    }
}
