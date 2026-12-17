package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.slavicmyths.combat.FieldBowItem;
import org.slavicmyths.content.weapons.WeaponCatalog;
import org.slavicmyths.finist.FinistItems;

/** Vanilla BOW pose, timed to these bows' existing draw durations. Rendering only. */
public final class BowDrawClient {
    @SubscribeEvent public static void extensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm,
                    ItemStack stack, float partialTick, float equip, float swing) {
                if(player==null||!player.isUsingItem()||player.getUseItemRemainingTicks()<=0||player.getUseItem()!=stack)return false;
                HumanoidArm usingArm=player.getUsedItemHand()==InteractionHand.MAIN_HAND?player.getMainArm():player.getMainArm().getOpposite();
                if(usingArm!=arm)return false;
                float ticks=stack.getUseDuration(player)-(player.getUseItemRemainingTicks()-partialTick+1.0F);
                if(stack.getItem() instanceof org.slavicmyths.finist.FinistBow){
                    drawFinistPose(pose,arm==HumanoidArm.LEFT,equip,ticks,visualPower(ticks,30));
                    return true;
                }
                if(stack.getItem() instanceof org.slavicmyths.content.weapons.desert.MirageBowItem || stack.getItem() instanceof org.slavicmyths.content.weapons.badlands.BadlandsWeapons.Bow){
                    // OBJ bows use explicit hand transforms: Mirage points along -X,
                    // Badlands along +X. Both map to camera -Z. Do not apply flat-item yaw
                    // or depth scaling to the animated meshes; it turns the arrow sideways.
                    var kind=org.slavicmyths.content.weapons.badlands.BadlandsWeapons.kind(stack);
                    float power=visualPower(ticks,kind==org.slavicmyths.content.weapons.badlands.BadlandsWeapons.Kind.GREAT_BOW?30:20);
                    drawObjPose(pose,arm==HumanoidArm.LEFT,equip,ticks,power);
                    return true;
                }
                int duration=stack.getItem() instanceof FieldBowItem bow?bow.drawTicks():30;
                float power=stack.getItem() instanceof org.slavicmyths.content.weapons.nether.InfernalBow infernal?infernal.drawPower(Math.max(0,(int)ticks)):visualPower(ticks,duration);
                drawPose(pose,arm==HumanoidArm.LEFT,equip,ticks,power);
                return true;
            }
        },WeaponCatalog.item("short_bow"),WeaponCatalog.item("heavy_bow"),FinistItems.BOW.get(),org.slavicmyths.content.weapons.nether.NetherWeapons.ITEMS.get("infernal_bow").get(), org.slavicmyths.content.weapons.nether.NetherWeapons.ITEMS.get("empowered_infernal_bow").get(),org.slavicmyths.registry.ModItems.MIRAGE_BOW.get(),org.slavicmyths.content.weapons.badlands.BadlandsWeapons.item(org.slavicmyths.content.weapons.badlands.BadlandsWeapons.Kind.GREAT_BOW),org.slavicmyths.content.weapons.badlands.BadlandsWeapons.item(org.slavicmyths.content.weapons.badlands.BadlandsWeapons.Kind.BOW));
    }

    /** Finist's OBJ arrow is directed (-X,+Y,0). Its authored hand rotation leaves a 20-degree upward tilt.
     * Correct that tilt in camera space; retain the mesh's grip and do not stretch the arrow with vanilla flat-item transforms.
     */
    public static void drawFinistPose(PoseStack pose,boolean left,float equip,float ticks,float power) {
        int sign=left?-1:1;
        // The mirrored left display has the same +X translation as the right after ItemTransform.apply.
        float modelGripOffset=1.13F/16F;
        pose.translate(sign*(.25F-.09F*power)-modelGripOffset,-.34F+.08F*power-equip*.6F,-1.02F+.05F*power);
        pose.mulPose(Axis.XP.rotationDegrees(-20F));
        if(power>.1F)pose.translate(0,Mth.sin((ticks-.1F)*1.3F)*(power-.1F)*.004F,0);
    }

    /** Shared OBJ draw transform: keep camera -Z invariant as the mesh changes. */
    public static void drawObjPose(PoseStack pose,boolean left,float equip,float ticks,float power) {
        int sign=left?-1:1;
        pose.translate(sign*(.38F-.18F*power),-.34F+.08F*power-equip*.6F,-1.02F+.05F*power);
        pose.mulPose(Axis.ZP.rotationDegrees(sign*(5F-3F*power)));
        if(power>.1F)pose.translate(0,Mth.sin((ticks-.1F)*1.3F)*(power-.1F)*.004F,0);
    }

    public static float visualPower(float ticks,int duration) {
        float value=Math.max(0,ticks)/duration;
        return Math.min(1,(value*value+2*value)/3);
    }

    /** Installed ItemInHandRenderer BOW branch, with its20-tick divisor parameterized. */
    public static void drawPose(PoseStack pose,boolean left,float equip,float ticks,int duration) {
        drawPose(pose,left,equip,ticks,visualPower(ticks,duration));
    }
    public static void drawPose(PoseStack pose,boolean left,float equip,float ticks,float power) {
        int sign=left?-1:1;
        pose.translate(sign*.56F,-.52F+equip*-.6F,-.72F);
        pose.translate(sign*-.2785682F,.18344387F,.15731531F);
        pose.mulPose(Axis.XP.rotationDegrees(-13.935F));
        pose.mulPose(Axis.YP.rotationDegrees(sign*35.3F));
        pose.mulPose(Axis.ZP.rotationDegrees(sign*-9.785F));
        if(power>.1F)pose.translate(0,Mth.sin((ticks-.1F)*1.3F)*(power-.1F)*.004F,0);
        pose.translate(0,0,power*.04F);
        pose.scale(1,1,1+power*.2F);
        pose.mulPose(Axis.YN.rotationDegrees(sign*45F));
    }
    private BowDrawClient() {}
}
