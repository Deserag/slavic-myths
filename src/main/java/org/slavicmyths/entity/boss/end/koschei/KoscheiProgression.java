package org.slavicmyths.entity.boss.end.koschei;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
/** Mother Dragon's own accepted victory callback must invoke this at surrender, once per eligible player.
 * The Mother Dragon is not present on this branch. No reflection or generic death listener.
 */
public final class KoscheiProgression {
    private static final String CREDIT="slavicmyths:primordial_dragon_fragment_granted";
    public static boolean grantDragonFragment(ServerPlayer player){
        if(player==null||player.isCreative()||player.isSpectator()||player.getPersistentData().getBoolean(CREDIT))return false;
        ItemStack stack=new ItemStack(KoscheiContent.DRAGON_FRAGMENT.get());
        if(!player.addItem(stack))player.drop(stack,false);
        player.getPersistentData().putBoolean(CREDIT,true);return true;
    }
    private KoscheiProgression(){}
}
