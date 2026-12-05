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
@GameTestHolder("slavicmyths_weapons")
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
}
