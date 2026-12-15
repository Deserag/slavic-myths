package org.slavicmyths.verify;

import java.util.Objects;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Rarity;
import net.minecraft.core.component.DataComponents;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.combat.ThrowingWeaponItem;
import org.slavicmyths.content.weapons.WeaponCatalog;
import org.slavicmyths.content.weapons.base.BaseWeaponSpec;
import org.slavicmyths.item.SpearItem;

/** Registered defaults compared with legacy input values and native attribute builders without constructing unregistered items. */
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
                boolean spear=form.equals("spear"), knife=form.equals("throwing_knife");
                var tier=material.tier();
                float damage=material.id().equals("netherite")?10F:material.id().equals("perunite")?8.5F:4+tier.getAttackDamageBonus();
                var expectedAttributes=spear?SpearItem.attributes(tier,damage):ThrowingWeaponItem.attributes(tier,knife);
                test.assertTrue(actual.getClass()==(spear?SpearItem.class:ThrowingWeaponItem.class),"Native class "+id);
                if(!spear)test.assertTrue(((ThrowingWeaponItem)actual).knife==knife,"Native throwing form "+id);
                test.assertTrue(Objects.equals(actual.components().get(DataComponents.ATTRIBUTE_MODIFIERS),expectedAttributes),"Native attributes "+id);
                test.assertTrue(Objects.equals(actual.components().get(DataComponents.MAX_DAMAGE),tier.getUses()),"Durability "+id);
                test.assertTrue(Objects.equals(actual.components().get(DataComponents.MAX_STACK_SIZE),1),"Stack size "+id);
                test.assertTrue(actual.components().get(DataComponents.RARITY)==Rarity.COMMON,"Rarity "+id);
                test.assertTrue((actual.components().get(DataComponents.FIRE_RESISTANT)!=null)==material.id().equals("netherite"),"Fire resistance "+id);
                count++;
            }
        }
        test.assertTrue(count==21,"Base family coverage");
        test.succeed();
    }
    private BaseWeaponArchitectureGameTests() {}
}
