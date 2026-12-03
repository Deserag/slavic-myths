package org.slavicmyths.sisters;

import java.util.HashSet;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.combat.LegendaryExtraSkills;
import org.slavicmyths.combat.LegendaryExtraSkills.Skill;
import org.slavicmyths.combat.WeaponInputHandler.Action;
import org.slavicmyths.rpg.PathData;

@GameTestHolder("slavicmyths_marine_armor")
@PrefixGameTestTemplate(false)
public final class LegendaryExtraSkillGameTests {
    private static ItemStack stack(Skill skill){
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",skill.weapon)));
    }
    @GameTest(template="empty")
    public static void skillSlotsAndKeysAreUnique(GameTestHelper t){
        var slots=new HashSet<String>();var keys=new HashSet<String>();
        for(var skill:Skill.values()){
            var held=stack(skill);
            t.assertTrue(!held.isEmpty(),"Unregistered item "+skill.weapon);
            t.assertTrue(slots.add(skill.weapon+"/"+skill.action),"Duplicate weapon input "+skill.weapon);
            t.assertTrue(keys.add(skill.key()),"Duplicate cooldown key "+skill.key());
            t.assertTrue(LegendaryExtraSkills.skill(held,skill.action)==skill,"Incorrect dispatch for "+skill);
            t.assertTrue(!LegendaryExtraSkills.supports(held,Action.LEFT_CLICK),"Ordinary melee was intercepted");
            t.assertTrue(!LegendaryExtraSkills.supports(new ItemStack(Items.DIAMOND_SWORD),skill.action),"Vanilla item intercepted");
        }
        t.succeed();
    }
    @GameTest(template="empty")
    public static void serverShiftAndCooldownMirror(GameTestHelper t){
        var p=FakePlayerFactory.get(t.getLevel(),new GameProfile(UUID.randomUUID(),"LegendaryAudit"));
        p.setItemInHand(InteractionHand.MAIN_HAND,stack(Skill.AXE));
        p.setShiftKeyDown(false);
        var held=p.getMainHandItem();
        LegendaryExtraSkills.cast(p,held,Action.SHIFT_LEFT_CLICK);
        t.assertTrue(PathData.data(p).getLong(Skill.AXE.key())==0,"Forged Shift request accepted");
        t.assertTrue(!p.hasEffect(MobEffects.ABSORPTION),"Wrong input applied effect");
        p.setShiftKeyDown(true);
        LegendaryExtraSkills.cast(p,held,Action.SHIFT_LEFT_CLICK);
        long now=t.getLevel().getGameTime(),deadline=PathData.data(p).getLong(Skill.AXE.key());
        t.assertTrue(deadline==now+Skill.AXE.cooldown,"Wrong cooldown deadline");
        t.assertTrue(p.hasEffect(MobEffects.ABSORPTION),"Axe ward was not applied");
        t.assertTrue(PathData.data(p).getLong(Skill.ANCHOR.key())==0,"Another weapon cooldown changed");
        p.removeEffect(MobEffects.ABSORPTION);
        p.setItemInHand(InteractionHand.MAIN_HAND,stack(Skill.AXE));
        LegendaryExtraSkills.syncHeld(p);
        var fresh=p.getMainHandItem();
        var tag=fresh.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        t.assertTrue(LegendaryExtraSkills.remaining(tag,Skill.AXE,now)==Skill.AXE.cooldown,"Fresh item lost HUD cooldown");
        LegendaryExtraSkills.cast(p,fresh,Action.SHIFT_LEFT_CLICK);
        t.assertTrue(!p.hasEffect(MobEffects.ABSORPTION),"Fresh item bypassed cooldown");
        p.setItemInHand(InteractionHand.MAIN_HAND,stack(Skill.ANCHOR));
        LegendaryExtraSkills.cast(p,p.getMainHandItem(),Action.SHIFT_LEFT_CLICK);
        t.assertTrue(PathData.data(p).getLong(Skill.ANCHOR.key())==now+Skill.ANCHOR.cooldown,"Independent skill blocked");
        p.removeAllEffects();p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);p.setShiftKeyDown(false);
        t.succeed();
    }
}
