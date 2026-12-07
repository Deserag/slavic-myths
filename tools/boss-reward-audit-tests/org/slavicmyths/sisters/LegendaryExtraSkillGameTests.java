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
    public static void steppeAddedSlots(GameTestHelper t){
        var p=FakePlayerFactory.get(t.getLevel(),new GameProfile(UUID.randomUUID(),"SteppeLegendary"));
        var axe=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","polkan_axe")));
        p.setItemInHand(InteractionHand.MAIN_HAND,axe);
        var handler=(org.slavicmyths.combat.WeaponInputHandler)p.getMainHandItem().getItem();
        t.assertTrue(handler.intercepts(Action.SHIFT_RIGHT_CLICK),"Axe missing fourth action");
        p.setShiftKeyDown(false);handler.onWeaponAction(p,p.getMainHandItem(),Action.SHIFT_RIGHT_CLICK);
        t.assertTrue(p.getPersistentData().getLong("SteppeCD_polkan_axe_3")==0,"Wrong Shift state accepted");
        p.setShiftKeyDown(true);handler.onWeaponAction(p,p.getMainHandItem(),Action.SHIFT_RIGHT_CLICK);
        t.assertTrue(p.hasEffect(MobEffects.DAMAGE_RESISTANCE),"Axe command failed");
        t.assertTrue(p.getPersistentData().getLong("SteppeCD_polkan_axe_3")==p.server.overworld().getGameTime()+240,"Wrong axe deadline");
        var needle=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","skarapeya_needle")));
        p.setItemInHand(InteractionHand.MAIN_HAND,needle);p.setShiftKeyDown(false);
        var needleHandler=(org.slavicmyths.combat.WeaponInputHandler)p.getMainHandItem().getItem();
        needleHandler.onWeaponAction(p,p.getMainHandItem(),Action.RIGHT_CLICK);
        t.assertTrue(p.getPersistentData().getLong("SteppeCD_skarapeya_needle_1")==p.server.overworld().getGameTime()+100,"Needle did not activate");
        t.assertTrue(p.getPersistentData().getLong("SteppeCD_skarapeya_needle_0")==0,"Needle primary timer changed");
        p.removeAllEffects();p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        t.succeed();
    }
    @GameTest(template="empty")
    public static void packetModifierAndOffhandShields(GameTestHelper t){
        var p=FakePlayerFactory.get(t.getLevel(),new GameProfile(UUID.randomUUID(),"ShieldLegendAudit"));
        p.setShiftKeyDown(false);
        t.assertTrue(org.slavicmyths.combat.WeaponInputNetwork.validInputState(p,Action.RIGHT_CLICK),"Ordinary input rejected");
        t.assertTrue(!org.slavicmyths.combat.WeaponInputNetwork.validInputState(p,Action.SHIFT_RIGHT_CLICK),"Forged Shift accepted");
        t.assertTrue(!org.slavicmyths.combat.WeaponInputNetwork.validInputState(p,null),"Unknown action accepted");
        p.setShiftKeyDown(true);
        t.assertTrue(org.slavicmyths.combat.WeaponInputNetwork.validInputState(p,Action.SHIFT_LEFT_CLICK),"Shift input rejected");
        t.assertTrue(!org.slavicmyths.combat.WeaponInputNetwork.validInputState(p,Action.LEFT_CLICK),"Forged unmodified input accepted");
        var shield=new ItemStack(org.slavicmyths.ninemor.NineMorContent.SHIELD.get());
        p.setItemInHand(InteractionHand.OFF_HAND,shield);
        // Offhand must retain vanilla blocking, even with Shift held.
        shield.getItem().use(t.getLevel(),p,InteractionHand.OFF_HAND);
        t.assertTrue(p.isUsingItem()&&p.getUsedItemHand()==InteractionHand.OFF_HAND,"Offhand Nine Mor shield failed to block");
        t.assertTrue(p.getPersistentData().getLong("SlavicNineMorDomeReady")==0,"Offhand triggered main-hand dome");
        p.stopUsingItem();
        p.setShiftKeyDown(false);
        var shell=new ItemStack(org.slavicmyths.content.weapons.marine.ZhelvaShield.ITEM.get());
        p.setItemInHand(InteractionHand.OFF_HAND,shell);
        long now=t.getLevel().getGameTime();
        p.getPersistentData().putLong("MarineWeapon_perfectBlock",now+240);
        shell.getItem().inventoryTick(shell,t.getLevel(),p,40,false);
        t.assertTrue(!org.slavicmyths.content.weapons.marine.ZhelvaShield.ready(shell,now),"Offhand shell lost guard cooldown");
        t.assertTrue(org.slavicmyths.content.weapons.marine.ZhelvaShield.ready(shell,now+240),"Shell guard did not become ready");
        p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
        t.succeed();
    }
    @GameTest(template="empty")
    public static void netherExtraSlotsAndAmmo(GameTestHelper t){
        var p=FakePlayerFactory.get(t.getLevel(),new GameProfile(UUID.randomUUID(),"NetherLegendary"));
        p.getInventory().clearContent();
        p.setShiftKeyDown(true);
        var knife=stack(Skill.SHADOW_VEIL);p.setItemInHand(InteractionHand.MAIN_HAND,knife);
        LegendaryExtraSkills.cast(p,p.getMainHandItem(),Action.SHIFT_LEFT_CLICK);
        t.assertTrue(p.hasEffect(MobEffects.INVISIBILITY)&&p.hasEffect(MobEffects.MOVEMENT_SPEED),"Shadow veil failed");
        t.assertTrue(PathData.data(p).getLong(Skill.SHADOW_VEIL.key())==t.getLevel().getGameTime()+280,"Shadow cooldown failed");
        t.assertTrue(PathData.data(p).getLong(Skill.OSTROGA_SWEEP.key())==0,"Other weapon cooldown changed");
        p.removeAllEffects();
        for(var skill:new Skill[]{Skill.INFERNAL_QUICK,Skill.EMPOWERED_QUICK}){
            p.getInventory().clearContent();
            var bow=stack(skill);p.setItemInHand(InteractionHand.MAIN_HAND,bow);
            t.assertTrue(!LegendaryExtraSkills.supports(bow,Action.RIGHT_CLICK),"Native draw was intercepted");
            t.assertTrue(!LegendaryExtraSkills.supports(bow,Action.SHIFT_RIGHT_CLICK),"Charged shot was intercepted");
            LegendaryExtraSkills.cast(p,p.getMainHandItem(),Action.SHIFT_LEFT_CLICK);
            t.assertTrue(PathData.data(p).getLong(skill.key())==0,"Ammo-less bow triggered quick-shot cooldown: "+skill);
            p.getInventory().setItem(1,new ItemStack(Items.ARROW,2));
            LegendaryExtraSkills.cast(p,p.getMainHandItem(),Action.SHIFT_LEFT_CLICK);
            t.assertTrue(p.getInventory().getItem(1).getCount()==1,"Quick shot did not consume one arrow: "+skill);
            t.assertTrue(PathData.data(p).getLong(skill.key())==t.getLevel().getGameTime()+skill.cooldown,"Quick shot cooldown failed: "+skill);
            t.assertTrue(org.slavicmyths.content.weapons.nether.NetherSkills.ready(p,bow,skill.weapon),"Quick shot consumed the native charged-skill timer: "+skill);
            LegendaryExtraSkills.cast(p,p.getMainHandItem(),Action.SHIFT_LEFT_CLICK);
            t.assertTrue(p.getInventory().getItem(1).getCount()==1,"Cooldown allowed a second shot: "+skill);
        }
        for(var a:t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.projectile.AbstractArrow.class,
            p.getBoundingBox().inflate(8),a->a.getOwner()==p))a.discard();
        p.getInventory().clearContent();p.setShiftKeyDown(false);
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
