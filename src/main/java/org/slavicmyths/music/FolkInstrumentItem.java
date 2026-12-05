package org.slavicmyths.music;

import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import org.slavicmyths.registry.ModSounds;

/** Ordinary craftable instruments, independent of magical artifacts and boss weapons. */
@EventBusSubscriber(modid="slavicmyths")
public final class FolkInstrumentItem extends Item {
    public enum Kind {
        GUSLI(6,0), BALALAIKA(5,0), DOMRA(6,-2), GUDOK(7,-5), SVIREL(6,5), BUBEN(5,0);
        final int step, transpose;
        Kind(int step,int transpose){this.step=step;this.transpose=transpose;}
        SoundEvent sound(){return switch(this){
            case GUSLI -> ModSounds.FOLK_GUSLI.get();
            case BALALAIKA -> ModSounds.FOLK_BALALAIKA.get();
            case DOMRA -> ModSounds.FOLK_DOMRA.get();
            case GUDOK -> ModSounds.FOLK_GUDOK.get();
            case SVIREL -> ModSounds.FOLK_SVIREL.get();
            case BUBEN -> ModSounds.FOLK_BUBEN.get();
        };}
    }
    private static final String TUNE="SlavicFolkTune";
    private static final int REST=-99;
    // Original modal phrases; each instrument has a distinct tempo, sample and voicing.
    private static final int[][] TUNES={
        {0,2,3,7,5,3,2,0,0,3,5,7,10,7,5,REST,3,5,7,5,3,2,0,REST,0,2,3,5,3,2,0,REST},
        {0,0,5,7,5,3,2,REST,0,3,5,7,8,7,5,REST,7,7,8,10,7,5,3,REST,3,5,3,2,0,0,REST,REST},
        {0,3,2,0,REST,3,5,3,2,0,2,3,5,7,5,REST,7,5,3,2,3,5,7,REST,5,3,2,0,2,0,REST,REST}
    };
    private static final int[][] DRUM={
        {0,REST,3,REST,0,0,3,REST,0,REST,3,0,REST,0,3,REST},
        {0,3,0,3,0,REST,3,3,0,3,0,REST,0,3,3,REST},
        {0,REST,REST,3,0,REST,3,REST,0,0,REST,3,0,REST,3,REST}
    };
    private final Kind kind;
    public FolkInstrumentItem(Kind kind){super(new Item.Properties().stacksTo(1));this.kind=kind;}
    public Kind kind(){return kind;}
    public static int tune(ItemStack stack){
        return Math.floorMod(stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt(TUNE),3);
    }
    @Override public int getUseDuration(ItemStack stack,LivingEntity entity){return 72000;}
    @Override public UseAnim getUseAnimation(ItemStack stack){return UseAnim.BOW;}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);
        if(hand!=InteractionHand.MAIN_HAND||!player.getOffhandItem().isEmpty()||player.isPassenger()){
            if(!level.isClientSide)player.displayClientMessage(Component.translatable("message.slavicmyths.folk.free_hand"),true);
            return InteractionResultHolder.fail(stack);
        }
        if(player.isShiftKeyDown()){
            if(!level.isClientSide){
                int next=(tune(stack)+1)%3;
                CustomData.update(DataComponents.CUSTOM_DATA,stack,tag->tag.putInt(TUNE,next));
                player.displayClientMessage(Component.translatable("message.slavicmyths.folk.tune",next+1),true);
                player.getCooldowns().addCooldown(this,6);
            }
            return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }
    @Override public void onUseTick(Level level,LivingEntity entity,ItemStack stack,int remaining){
        if(!(entity instanceof Player player))return;
        if(!player.isAlive()||player.isPassenger()||!player.getOffhandItem().isEmpty()){
            player.stopUsingItem();return;
        }
        player.setSprinting(false);
        if(level.isClientSide)return;
        int age=getUseDuration(stack,entity)-remaining;
        if(age<0||age%kind.step!=0)return;
        int[] phrase=(kind==Kind.BUBEN?DRUM:TUNES)[tune(stack)];
        int index=age/kind.step;
        int note=phrase[index%phrase.length];
        if(note==REST)return;
        int transposed=Math.max(-12,Math.min(12,note+kind.transpose));
        float pitch=(float)Math.pow(2.0,transposed/12.0);
        // Server broadcasts one spatial sound per note, including to the performer.
        level.playSound(null,player.getX(),player.getY()+1,player.getZ(),kind.sound(),SoundSource.PLAYERS,1.5F,pitch);
        if(kind==Kind.GUSLI&&index%4==0){
            float chord=(float)Math.pow(2.0,Math.min(12,transposed+7)/12.0);
            level.playSound(null,player.getX(),player.getY()+1,player.getZ(),kind.sound(),SoundSource.PLAYERS,.65F,chord);
        }
    }
    @SubscribeEvent public static void attack(AttackEntityEvent event){
        Player player=event.getEntity();
        if(player.isUsingItem()&&player.getUseItem().getItem() instanceof FolkInstrumentItem)event.setCanceled(true);
    }
}
