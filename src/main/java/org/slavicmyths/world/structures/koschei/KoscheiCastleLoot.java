package org.slavicmyths.world.structures.koschei;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;

/** Deferred vanilla chest loot. No rewards from the future boss or refill on reload. */
public final class KoscheiCastleLoot {
    public static void initialize(WorldGenLevel world,BlockPos pos,KoscheiCastlePlan.Material material){
        String path=switch(material){
            case CHEST_SUPPLY -> "supplies";
            case CHEST_ARCHIVE -> "archive";
            case CHEST_ARMORY -> "armory";
            case CHEST_TREASURE -> "reliquary";
            default -> null;
        };
        if(path==null)return;
        if(!(world.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity chest))
            throw new IllegalStateException("Не создан контейнер замка Кощея: "+pos.toShortString());
        ResourceKey<LootTable> key=ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath("slavicmyths","chests/koschei_castle/"+path));
        long seed=world.getSeed()^Long.rotateLeft(pos.asLong()*0x9E3779B97F4A7C15L,17);
        chest.setLootTable(key,seed==0?1:seed);
        chest.setChanged();
    }
    private KoscheiCastleLoot(){}
}
