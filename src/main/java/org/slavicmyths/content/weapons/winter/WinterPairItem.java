package org.slavicmyths.content.weapons.winter;


import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.WeaponInputHandler;
import org.slavicmyths.combat.WeaponProjectile;

@EventBusSubscriber(modid="slavicmyths")
public final class WinterPairItem extends org.slavicmyths.combat.MaceItem implements WeaponInputHandler {
    private final boolean captain;
    public WinterPairItem(boolean captain){
        super(Tiers.DIAMOND,attributes(captain).damage(),attributes(captain).speed(),0,attributes(captain).knockback(),
                new Item.Properties().rarity(Rarity.valueOf((captain?WinterWeaponSpec.CAPTAIN_AXES:WinterWeaponSpec.WANDERER_HAMMERS).rarity().name())));
        this.captain=captain;
    }
    private static WinterWeaponSpec.PairAttributes attributes(boolean captain) {
        return (captain?WinterWeaponSpec.CAPTAIN_AXES:WinterWeaponSpec.WANDERER_HAMMERS).pairAttributes();
    }
    public boolean captain(){return captain;}
    @Override public boolean intercepts(Action action){
        return (captain?WinterWeaponSpec.CAPTAIN_AXES:WinterWeaponSpec.WANDERER_HAMMERS).intercepts(action.spec(),false);
    }
    public static List<WeaponProjectile> axesInFlight(net.minecraft.world.entity.player.Player p){
        return p.level().getEntitiesOfClass(WeaponProjectile.class,p.getBoundingBox().inflate(80),v->v.isAlive()&&v.getItem().getItem() instanceof WinterPairItem item&&item.captain()&&v.getOwner()==p);
    }
    @Override public void onWeaponAction(ServerPlayer p,ItemStack held,Action action){
        if(p.getMainHandItem()!=held||held.getItem()!=this||!p.isAlive()||p.isSpectator()||!p.getOffhandItem().isEmpty())return;
        if((action==Action.SHIFT_LEFT_CLICK||action==Action.SHIFT_RIGHT_CLICK)!=p.isShiftKeyDown())return;
        WinterPairSkills.action(captain,p,held,action,captain?axesInFlight(p):List.of());
    }
    @SubscribeEvent public static void spin(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        if(!p.getPersistentData().contains(WinterWeaponState.CAPTAIN_SPIN))return;
        boolean holdingCaptain=p.getMainHandItem().getItem() instanceof WinterPairItem item && item.captain();
        boolean flying=holdingCaptain && p.isAlive() && !p.isSpectator()
                && p.serverLevel().getGameTime()<=p.getPersistentData().getLong(WinterWeaponState.CAPTAIN_SPIN)
                && !axesInFlight(p).isEmpty();
        WinterPairSkills.spin(p,holdingCaptain,flying);
    }
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<net.minecraft.network.chat.Component> lines,TooltipFlag flag){
        lines.add(net.minecraft.network.chat.Component.translatable(getDescriptionId()+".skills"));
    }
}
