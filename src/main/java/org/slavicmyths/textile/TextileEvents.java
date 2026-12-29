package org.slavicmyths.textile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;

@EventBusSubscriber(modid="slavicmyths")
public final class TextileEvents {
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOW) public static void drops(LivingDropsEvent e){
        if(!(e.getEntity().level() instanceof ServerLevel level))return;
        if(e.getEntity() instanceof Player p){BeltData.death(p,e.getDrops());return;}
        var a=e.getEntity();
        if(!CarcassAnimals.eligible(a)||e.getDrops().isEmpty()||!level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return;
        // Environment damage may retain vanilla player kill credit. An unrelated mob kill is excluded.
        if(!(e.getSource().getEntity() instanceof Player)&&(!e.isRecentlyHit()||!(a.getKillCredit() instanceof Player)||e.getSource().getEntity() instanceof net.minecraft.world.entity.LivingEntity))return;
        Carcass.Kind kind=CarcassAnimals.kind(a);
        // Equine death drops also contain saddles, armour and chest contents.
        // Only natural leather enters the bundle; equipment is never multiplied.
        var harvest=new java.util.ArrayList<>(e.getDrops());
        if(a instanceof net.minecraft.world.entity.animal.horse.AbstractHorse)harvest.removeIf(drop->!drop.getItem().is(net.minecraft.world.item.Items.LEATHER));
        if(harvest.isEmpty())return;
        Carcass carcass=Textiles.CARCASS.get().create(level);if(carcass==null)return;carcass.setup(kind,a.isOnFire());carcass.moveTo(a.getX(),a.getY(),a.getZ(),a.getYRot(),0);
        carcass.storeLoot(harvest);
        var player=org.slavicmyths.content.accessories.PeacefulAccessories.lootOwner(a,e.getSource(),e.isRecentlyHit());
        if(player!=null)org.slavicmyths.content.accessories.PeacefulAccessories.markCarcass(player,a,carcass);
        if(level.addFreshEntity(carcass))e.getDrops().removeAll(harvest); // Equipment stays outside the bundle.
    }
    @SubscribeEvent public static void sleep(PlayerWakeUpEvent e){
        Player p=e.getEntity();
        // ServerLevel completed deep sleep calls stopSleepInBed(false,false).
        // Manual/interrupted wakes use different flags; no saved player sleep flags or player scans.
        if(p.level() instanceof ServerLevel && !e.wakeImmediately() && !e.updateLevel() && p.isSleepingLongEnough()
            && p.getSleepingPos().filter(pos->p.level().getBlockState(pos).is(Textiles.BLOCKS.get("linen_bed").get())).isPresent())p.addEffect(new MobEffectInstance(Textiles.RESTED,12000,0));
    }
    private TextileEvents(){}
}
