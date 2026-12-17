package org.slavicmyths.brewing;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import org.slavicmyths.kitchen.KitchenII;
import org.slavicmyths.kitchen.KitchenTile;
import org.slavicmyths.znakharstvo.ZnakharContent;

/** Clay-vessel extract mode. Existing four-fruit pressing and already-loaded legacy glass are preserved. */
final class ZnakharPress {
    private static final String MODE="ZNAKHAR_PRESS";
    private static final int BOTTLE=8;
    private static final int[] INPUT={3,4,5};
    private static final Set<String> HERBS=Set.of("slavicmyths:chamomile","slavicmyths:yarrow","slavicmyths:wild_aloe");
    private static String key(ItemStack stack){return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();}
    private static boolean berry(ItemStack stack){return stack.is(KitchenII.tag("berries"));}
    private static boolean herb(ItemStack stack){return HERBS.contains(key(stack));}
    private static void hint(Player p,String message){p.displayClientMessage(Component.literal(message),true);}
    static boolean interact(BrewTile t,Player p,InteractionHand hand){
        ItemStack held=p.getItemInHand(hand);
        if(t.total>0&&MODE.equals(t.mode)){hint(p,"Экстракт готовится: "+Math.max(0,(t.total-t.progress+19)/20)+" с");return true;}
        if(!t.items.get(BOTTLE).is(ZnakharContent.item("clay_vessel"))&&!t.items.get(BOTTLE).is(Items.GLASS_BOTTLE)){
            if(!held.is(ZnakharContent.item("clay_vessel")))return false;
            if(t.items.stream().anyMatch(s->!s.isEmpty())){hint(p,"Сначала освободите пресс.");return true;}
            t.items.set(BOTTLE,held.copyWithCount(1));held.consume(1,p);t.pressActions=0;t.setChanged();
            hint(p,"Добавьте ромашку, тысячелистник и алоэ или три любые ягоды.");return true;
        }
        if(held.isEmpty()){
            if(p.isShiftKeyDown()){
                for(int slot:INPUT)KitchenTile.give(p,t.removeItemNoUpdate(slot));
                KitchenTile.give(p,t.removeItemNoUpdate(BOTTLE));t.pressActions=0;t.setChanged();return true;
            }
            if(Arrays.stream(INPUT).anyMatch(i->t.items.get(i).isEmpty())){hint(p,"Требуется три ингредиента.");return true;}
            boolean allBerries=Arrays.stream(INPUT).allMatch(i->berry(t.items.get(i)));
            Set<String> herbs=new HashSet<>();for(int i:INPUT)herbs.add(key(t.items.get(i)));
            if(!allBerries&&!herbs.equals(HERBS)){hint(p,"Несовместимые ингредиенты.");return true;}
            t.pending=new ItemStack(ZnakharContent.item(allBerries?"berry_extract":"healing_extract"));
            for(int i:INPUT)t.items.set(i,ItemStack.EMPTY);
            t.items.set(BOTTLE,ItemStack.EMPTY);t.mode=MODE;t.total=160;t.progress=0;t.pressActions=2;t.setChanged();
            hint(p,"Отжим экстракта: 8 с.");return true;
        }
        if(!berry(held)&&!herb(held)){hint(p,"Подходит только лечебное растение или ягода.");return true;}
        for(int i:INPUT){
            ItemStack s=t.items.get(i);
            if(!s.isEmpty()&&(berry(s)!=berry(held)||herb(held)&&key(s).equals(key(held)))){
                hint(p,"Не смешивайте ягоды с травами; травы должны различаться.");return true;
            }
        }
        // Insert up to three berries from the held stack; each herb occupies one slot.
        int added=0;
        for(int i:INPUT){
            if(!t.items.get(i).isEmpty()||held.getCount()<=added)continue;
            t.items.set(i,held.copyWithCount(1));added++;
            if(herb(held))break;
        }
        if(added>0){held.consume(added,p);t.pressActions=1;t.setChanged();}
        else hint(p,"Сырьё загружено. Нажмите ПКМ пустой рукой.");
        return true;
    }
    static void tick(BrewTile t){
        if(!MODE.equals(t.mode)||t.total<=0||t.pending.isEmpty())return;
        if(t.progress<t.total){t.progress++;t.saveProgress();}
        if(t.progress>=t.total&&t.items.get(1).isEmpty()){
            t.items.set(1,t.pending);t.pending=ItemStack.EMPTY;t.total=t.progress=t.pressActions=0;t.mode="";t.setChanged();
        }
    }
    private ZnakharPress(){}
}
