package org.slavicmyths.badlands.rewards;

import org.slavicmyths.entity.boss.badlands.Aspid;
import org.slavicmyths.entity.boss.badlands.Basilisk;
import org.slavicmyths.entity.boss.badlands.ClayGolem;
import org.slavicmyths.entity.boss.badlands.GoldLizard;
import org.slavicmyths.entity.boss.badlands.GriffonBoss;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import org.slavicmyths.badlands.*;
import org.slavicmyths.registry.ModItems;

@EventBusSubscriber(modid="slavicmyths")
public final class BadlandsRewardDrops{
    @SubscribeEvent public static void drops(LivingDropsEvent e){
        var b=e.getEntity();if(b.level().isClientSide||!(e.getSource().getEntity() instanceof Player)||!b.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)||b.getPersistentData().getBoolean("BadlandsTrophyClaimed")||org.slavicmyths.artifact.ArtifactEvents.summoned(b))return;
        Item item=b instanceof GriffonBoss?ModItems.GRIFFON_TROPHY_FEATHER.get():b instanceof GoldLizard?ModItems.GOLD_LIZARD_SCALE.get():b instanceof ClayGolem?ModItems.LIVING_CLAY_CORE.get():b instanceof Basilisk?ModItems.BASILISK_EYE.get():b instanceof Aspid?ModItems.ASPID_HEART.get():null;
        if(item==null)return;
        b.getPersistentData().putBoolean("BadlandsTrophyClaimed",true);
        var drop=new ItemEntity(b.level(),b.getX(),b.getY()+.5,b.getZ(),new ItemStack(item,b instanceof ClayGolem?1:2));drop.setDefaultPickUpDelay();e.getDrops().add(drop);
    }
    private BadlandsRewardDrops(){}
}
