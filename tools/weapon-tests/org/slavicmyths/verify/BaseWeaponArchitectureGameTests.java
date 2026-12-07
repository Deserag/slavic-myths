package org.slavicmyths.verify;

import java.util.Objects;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.core.component.DataComponents;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.combat.ThrowingWeaponItem;
import org.slavicmyths.content.weapons.WeaponCatalog;
import org.slavicmyths.content.weapons.base.BaseWeaponSpec;
import org.slavicmyths.item.SpearItem;

/** Registered defaults compared to the pre-refactor native constructors. Compile now; run only with permission. */
@GameTestHolder("slavicmyths_weapon_architecture")
@PrefixGameTestTemplate(false)
public final class BaseWeaponArchitectureGameTests {
    @GameTest(template="empty")
    public static void baseWeaponRegisteredDefaults(GameTestHelper test) {
        int count=0;
        for(var material:WeaponCatalog.MATERIALS) {
            for(String form:new String[]{"spear","sulitsa","throwing_knife"}) {
                String id=form.equals("spear")&&material.id().equals("stone")?"spear":material.id()+"_"+form;
                var spec=BaseWeaponSpec.find(material.id(),form);
                test.assertTrue(spec!=null&&spec.id().equals(id),"Canonical base definition "+id);
                var actual=Issue217GameTests.item(id).getItem();
                var properties=new Item.Properties();
                if(material.id().equals("netherite"))properties.fireResistant();
                Item expected;
                if(form.equals("spear")) {
                    float damage=material.id().equals("netherite")?10F:material.id().equals("perunite")?8.5F:4+material.tier().getAttackDamageBonus();
                    expected=new SpearItem(material.tier(),damage,properties);
                } else expected=new ThrowingWeaponItem(material.tier(),form.equals("throwing_knife"),properties);
                test.assertTrue(actual.getClass()==expected.getClass(),"Native class "+id);
                test.assertTrue(Objects.equals(actual.components().get(DataComponents.ATTRIBUTE_MODIFIERS),expected.components().get(DataComponents.ATTRIBUTE_MODIFIERS)),"Native attributes "+id);
                test.assertTrue(Objects.equals(actual.components().get(DataComponents.MAX_DAMAGE),expected.components().get(DataComponents.MAX_DAMAGE)),"Durability "+id);
                test.assertTrue(Objects.equals(actual.components().get(DataComponents.MAX_STACK_SIZE),expected.components().get(DataComponents.MAX_STACK_SIZE)),"Stack size "+id);
                test.assertTrue(Objects.equals(actual.components().get(DataComponents.RARITY),expected.components().get(DataComponents.RARITY)),"Rarity "+id);
                test.assertTrue(Objects.equals(actual.components().get(DataComponents.FIRE_RESISTANT),expected.components().get(DataComponents.FIRE_RESISTANT)),"Fire resistance "+id);
                count++;
            }
        }
        test.assertTrue(count==21,"Base family coverage");
        test.succeed();
    }
    private BaseWeaponArchitectureGameTests() {}
}
