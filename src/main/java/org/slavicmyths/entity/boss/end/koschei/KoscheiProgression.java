package org.slavicmyths.entity.boss.end.koschei;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.slavicmyths.progression.Knowledge;

/** A new accepted Mother Dragon victory can recover a lost quest ingredient before Koschei is defeated. */
public final class KoscheiProgression {
    private static final String CREDIT="slavicmyths:primordial_dragon_fragment_granted";
    public static boolean grantDragonFragment(ServerPlayer player){
        if(player==null||!player.isAlive()||player.isCreative()||player.isSpectator())return false;
        if(player.getInventory().countItem(KoscheiContent.DRAGON_FRAGMENT.get())>0
                ||player.getInventory().countItem(KoscheiContent.NEEDLE.get())>0)return false;
        if(player.getPersistentData().getBoolean(CREDIT)&&Knowledge.knows(player,"defeat_koschei"))return false;
        ItemStack stack=new ItemStack(KoscheiContent.DRAGON_FRAGMENT.get());
        if(!player.addItem(stack))player.drop(stack,false);
        player.getPersistentData().putBoolean(CREDIT,true);return true;
    }
    private KoscheiProgression(){}
}
