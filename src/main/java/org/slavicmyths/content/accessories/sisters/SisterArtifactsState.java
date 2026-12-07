package org.slavicmyths.content.accessories.sisters;
import org.slavicmyths.content.accessories.sisters.SisterArtifactRecipe;
import org.slavicmyths.sisters.*;
import com.mojang.serialization.Codec;
import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import org.slavicmyths.item.ItemState;
import org.slavicmyths.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import static org.slavicmyths.content.accessories.sisters.SisterArtifacts.*;

final class SisterArtifactsState {
public static List<String> powers(ItemStack stack){
        if(!isArtifact(stack))return List.of();
        List<String> raw=stack.getOrDefault(POWERS.get(),List.of()),safe=new ArrayList<>();
        for(String id:raw)if(IDS.contains(id)&&!safe.contains(id)&&safe.size()<SisterArtifactDefinitions.MAX_POWERS)safe.add(id);
        return List.copyOf(safe);
    }

public static ItemStack addPower(ItemStack original,String power){
        List<String> old=powers(original);
        if(!IDS.contains(power)||!isArtifact(original)||old.size()>=SisterArtifactDefinitions.MAX_POWERS||old.contains(power))return ItemStack.EMPTY;
        ItemStack out=original.copyWithCount(1);
        List<String> next=new ArrayList<>(old);next.add(power);
        out.set(POWERS.get(),List.copyOf(next));
        return out;
    }
    private SisterArtifactsState() { }
}
