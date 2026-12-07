package org.slavicmyths.content.weapons.winter;


import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.rpg.PathData;

@EventBusSubscriber(modid="slavicmyths")
public final class WinterSkillSync {
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        var stack=p.getMainHandItem();var item=stack.getItem();
        if(!(item instanceof WinterMeleeItem||item instanceof WinterPairItem||item instanceof WinterLegendItem||item instanceof WinterRanged.Bow||item instanceof WinterRanged.Crossbow||item instanceof org.slavicmyths.rewards.KalinSabreCombo.Sabre))return;
        var data=PathData.data(p);
        var tag=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        boolean changed=WinterCooldownMirror.mirror(data,tag);
        if(changed)stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
    }
    private WinterSkillSync(){}
}
