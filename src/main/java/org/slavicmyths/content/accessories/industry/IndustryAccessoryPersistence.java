package org.slavicmyths.content.accessories.industry;
import org.slavicmyths.industry.*;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.content.runes.Runes;
import top.theillusivec4.curios.api.*;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import static org.slavicmyths.content.accessories.industry.IndustryAccessories.*;
/** Existing night-vision persistence/provenance and recursive effect codec, unchanged. */
final class IndustryAccessoryPersistence {
static final ThreadLocal<Boolean> OUR_EFFECT=ThreadLocal.withInitial(()->false);

public static CompoundTag elapsed(CompoundTag source,long ticks){
        CompoundTag n=source.copy();int duration=n.getInt("duration");if(duration>=0)n.putInt("duration",(int)Math.max(0,duration-Math.min(Integer.MAX_VALUE,Math.max(0,ticks))));
        if(n.contains("hidden_effect")){var hidden=elapsed(n.getCompound("hidden_effect"),ticks);n.put("hidden_effect",hidden);if(n.getInt("duration")==0){if(n.contains("id"))hidden.put("id",n.get("id"));return hidden;}}return n;
    }

static MobEffectInstance external(LivingEntity e){var d=e.getPersistentData();if(!d.contains("IndustryExternalNV"))return null;var n=elapsed(d.getCompound("IndustryExternalNV"),e.level().getGameTime()-d.getLong("IndustryNVAt"));return n.getInt("duration")==0?null:MobEffectInstance.load(n);}

static void storeExternal(LivingEntity e,MobEffectInstance effect){var d=e.getPersistentData();if(effect==null)d.remove("IndustryExternalNV");else d.put("IndustryExternalNV",effect.save());d.putLong("IndustryNVAt",e.level().getGameTime());}

static void goggles(LivingEntity e,boolean equipped){
        var d=e.getPersistentData();boolean active=d.getBoolean("IndustryGogglesNV");
        if(equipped){if(!active){storeExternal(e,e.getEffect(MobEffects.NIGHT_VISION));d.putBoolean("IndustryGogglesNV",true);}var current=e.getEffect(MobEffects.NIGHT_VISION);
            if(current==null||!current.isInfiniteDuration()&&current.getDuration()<500){OUR_EFFECT.set(true);try{e.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,520,0,true,false,false));}finally{OUR_EFFECT.set(false);}}
        }else if(active){var restore=external(e);d.remove("IndustryGogglesNV");d.remove("IndustryExternalNV");d.remove("IndustryNVAt");OUR_EFFECT.set(true);try{e.removeEffect(MobEffects.NIGHT_VISION);if(restore!=null)e.addEffect(restore);}finally{OUR_EFFECT.set(false);}}
    }
    private IndustryAccessoryPersistence() { }
}
