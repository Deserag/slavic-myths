package org.slavicmyths.content.accessories.finist;
import org.slavicmyths.finist.*;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.Heightmap;
import org.slavicmyths.entity.creatures.wildlife.WildlifeEntity;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.military.GreyWolfStory;
import org.slavicmyths.rpg.PathData;
import top.theillusivec4.curios.api.*;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import static org.slavicmyths.content.accessories.finist.GreyPackRing.*;
import static org.slavicmyths.content.accessories.finist.GreyPackRingEffects.*;

final class GreyPackRingState {
public static net.minecraft.nbt.CompoundTag data(ServerPlayer p){var d=PathData.data(p);if(!d.contains("GreyPack",10))d.put("GreyPack",new net.minecraft.nbt.CompoundTag());return d.getCompound("GreyPack");}

public static long now(ServerPlayer p){return p.getServer().overworld().getGameTime();}
    private GreyPackRingState() { }
}
