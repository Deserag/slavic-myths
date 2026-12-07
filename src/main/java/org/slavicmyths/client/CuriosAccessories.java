package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.slavicmyths.registry.ModItems;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Existing geometry stays in its renderers; common items do not load client classes. */
public final class CuriosAccessories implements ICurioRenderer {
    @SubscribeEvent public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for(int i=0;i<org.slavicmyths.content.accessories.EarlyAccessories.SPECS.size();i++){final int index=i;var spec=org.slavicmyths.content.accessories.EarlyAccessories.SPECS.get(i);CuriosRendererRegistry.register(org.slavicmyths.content.accessories.EarlyAccessories.item(spec.id()),()->new EarlyAccessoryRenderer(spec,index));}
            for(int i=0;i<org.slavicmyths.content.accessories.NetherAccessories.SPECS.size();i++){final int index=i;var spec=org.slavicmyths.content.accessories.NetherAccessories.SPECS.get(i);CuriosRendererRegistry.register(org.slavicmyths.content.accessories.NetherAccessories.item(spec.id()),()->new NetherAccessoryRenderer(spec,index));}
            for(int i=0;i<org.slavicmyths.content.accessories.winter.RegionalWinterAccessories.SPECS.size();i++){final int index=i;var spec=org.slavicmyths.content.accessories.winter.RegionalWinterAccessories.SPECS.get(i);CuriosRendererRegistry.register(org.slavicmyths.content.accessories.winter.RegionalWinterAccessories.item(spec.id()),()->new RegionalWinterAccessoryRenderer(spec,index));}
            for(int i=0;i<org.slavicmyths.content.accessories.desert.RegionalDesertAccessories.SPECS.size();i++){final int index=i;var spec=org.slavicmyths.content.accessories.desert.RegionalDesertAccessories.SPECS.get(i);CuriosRendererRegistry.register(org.slavicmyths.content.accessories.desert.RegionalDesertAccessories.item(spec.id()),()->new RegionalDesertAccessoryRenderer(spec,index));}
            for(int i=0;i<org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories.SPECS.size();i++){final int index=i;var spec=org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories.SPECS.get(i);CuriosRendererRegistry.register(org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories.item(spec.id()),()->new RegionalSavannaAccessoryRenderer(spec,index));}
            for(int i=0;i<org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessories.SPECS.size();i++){final int index=i;var spec=org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessories.SPECS.get(i);CuriosRendererRegistry.register(org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessories.item(spec.id()),()->new RegionalBadlandsAccessoryRenderer(spec,index));}
            CuriosRendererRegistry.register(org.slavicmyths.finist.FinistItems.QUIVER.get(), FinistQuiverRenderer::new);
            CuriosRendererRegistry.register(org.slavicmyths.content.accessories.savanna.SteppeCloak.ITEM.get(), SteppeCloakRenderer::new);
            CuriosRendererRegistry.register(org.slavicmyths.content.weapons.badlands.BadlandsWeapons.item(org.slavicmyths.content.weapons.badlands.BadlandsWeapons.Kind.CROWN), BadlandsCrownRenderer::new);
            CuriosRendererRegistry.register(org.slavicmyths.content.accessories.Accessories.ITEMS.get("podvey_belt").get(), () -> new NewAccessoryRenderer(true));
            CuriosRendererRegistry.register(org.slavicmyths.content.accessories.Accessories.ITEMS.get("leshy_necklace").get(), () -> new NewAccessoryRenderer(false));
            CuriosRendererRegistry.register(ModItems.POYAS_TUGARINA.get(), CuriosAccessories::new);
            CuriosRendererRegistry.register(ModItems.ODNOGLAZYY_OBEREG.get(), CuriosAccessories::new);
            CuriosRendererRegistry.register(ModItems.OBEREG_PADAYUSCHEY_ZVEZDY.get(), CuriosAccessories::new);
            CuriosRendererRegistry.register(ModItems.ZOLNY_OBEREG.get(), CuriosAccessories::new);
            CuriosRendererRegistry.register(ModItems.VOLCHIY_POYAS.get(), CuriosAccessories::new);
        });
    }
    @Override public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext context,
            PoseStack pose, RenderLayerParent<T,M> parent, MultiBufferSource buffer, int light,
            float limbSwing, float limbAmount, float partial, float age, float yaw, float pitch) {
        if (context.entity().isInvisible()) return;
        if (stack.is(ModItems.POYAS_TUGARINA.get()) || stack.is(ModItems.ODNOGLAZYY_OBEREG.get()))
            BossAccessoryRenderer.render(stack, context.entity(), pose, buffer, light);
        else HuntAccessoryRenderer.render(stack, context.entity(), pose, buffer, light);
    }
}
