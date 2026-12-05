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
        GUSLI(6,-2), BALALAIKA(5,0), DOMRA(9,3), GUDOK(18,-3), SVIREL(6,5), BUBEN(5,0);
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
    // Original flute phrases retained; the four string instruments now have independent scores.
    private static final int[][] TUNES={
        {0,2,3,7,5,3,2,0,0,3,5,7,10,7,5,REST,3,5,7,5,3,2,0,REST,0,2,3,5,3,2,0,REST},
        {0,0,5,7,5,3,2,REST,0,3,5,7,8,7,5,REST,7,7,8,10,7,5,3,REST,3,5,3,2,0,0,REST,REST},
        {0,3,2,0,REST,3,5,3,2,0,2,3,5,7,5,REST,7,5,3,2,3,5,7,REST,5,3,2,0,2,0,REST,REST}
    };
    // Gusli: ringing open-fifth arpeggios; alternating low and high strings.
    private static final int[][] GUSLI_TUNES={
        {0,7,12,7,3,7,10,7,5,12,10,5,0,7,3,REST,0,7,12,10,7,3,5,7,3,7,10,7,0,7,0,REST},
        {-5,2,7,2,0,7,12,7,5,10,12,10,2,7,2,REST,0,7,10,7,3,10,7,3,-5,2,7,5,0,7,0,REST},
        {0,5,7,12,7,5,2,7,-5,2,7,10,7,2,0,REST,5,7,12,7,3,5,10,7,0,3,7,10,7,3,0,REST}
    };
    // Balalaika: brisk dance figures, off-beat rests and repeated chord strokes.
    private static final int[][] BALALAIKA_TUNES={
        {0,0,7,REST,0,0,5,7,5,5,0,REST,7,7,0,REST,0,2,4,5,7,7,5,REST,4,2,0,0,7,REST,0,REST},
        {5,5,0,5,7,7,5,REST,0,0,4,4,5,7,5,REST,7,5,4,2,0,0,7,REST,5,5,4,2,0,REST,0,REST},
        {0,7,0,7,2,7,2,REST,4,7,4,7,5,7,5,REST,7,7,5,4,2,2,0,REST,5,4,2,0,7,REST,0,REST}
    };
    // Domra: more lyrical picked/tremolo phrases, unequal accents and breathing spaces.
    private static final int[][] DOMRA_TUNES={
        {7,9,7,4,2,4,REST,5,7,9,5,2,REST,4,2,0,REST,4,5,7,4,2,0,REST},
        {0,4,7,9,7,5,4,REST,2,5,4,2,0,REST,5,7,5,2,4,2,0,REST,REST,REST},
        {5,4,2,REST,7,5,4,2,4,7,9,7,REST,5,2,4,2,0,REST,0,2,0,REST,REST}
    };
    // Gudok: widely spaced sustained bowed notes; no fast plucked chord pattern.
    private static final int[][] GUDOK_TUNES={
        {0,-2,-5,-2,0,3,2,0,REST,-5,-3,-5,0,2,0,REST},
        {-5,-3,0,2,0,-3,-5,REST,-2,0,3,2,0,-2,-5,REST},
        {2,0,-3,-2,0,-5,REST,-5,-2,0,2,5,3,2,0,REST}
    };
    private static int[] phrase(Kind kind,int tune){
        return switch(kind){
            case GUSLI -> GUSLI_TUNES[tune];
            case BALALAIKA -> BALALAIKA_TUNES[tune];
            case DOMRA -> DOMRA_TUNES[tune];
            case GUDOK -> GUDOK_TUNES[tune];
            case SVIREL -> TUNES[tune];
            case BUBEN -> DRUM[tune];
        };
    }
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
        int[] phrase=phrase(kind,tune(stack));
        int index=age/kind.step;
        int note=phrase[index%phrase.length];
        if(note==REST)return;
        int transposed=Math.max(-12,Math.min(12,note+kind.transpose));
        float pitch=(float)Math.pow(2.0,transposed/12.0);
        // Server broadcasts one spatial sound per note, including to the performer.
        float accent=switch(kind){
            case BALALAIKA -> index%4==0?1.5F:index%2==0?1.22F:1.04F;
            case GUSLI -> index%4==0?1.20F:.98F;
            case DOMRA -> index%4==0?1.42F:1.12F;
            case GUDOK -> 1.25F;
            default -> 1.5F;
        };
        level.playSound(null,player.getX(),player.getY()+1,player.getZ(),kind.sound(),SoundSource.PLAYERS,accent,pitch);
        if(kind==Kind.GUSLI&&index%8==0){
            float chord=(float)Math.pow(2.0,Math.max(-12,transposed-5)/12.0);
            level.playSound(null,player.getX(),player.getY()+1,player.getZ(),kind.sound(),SoundSource.PLAYERS,.48F,chord);
        }
    }
    @SubscribeEvent public static void attack(AttackEntityEvent event){
        Player player=event.getEntity();
        if(player.isUsingItem()&&player.getUseItem().getItem() instanceof FolkInstrumentItem)event.setCanceled(true);
    }
}
