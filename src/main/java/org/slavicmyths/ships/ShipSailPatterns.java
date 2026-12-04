package org.slavicmyths.ships;

import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;

/** The live banner registry is also the sail catalogue; datapack patterns remain usable. */
public final class ShipSailPatterns {
    public static List<ResourceLocation> catalogue(RegistryAccess access,int category){
        return access.registryOrThrow(Registries.BANNER_PATTERN).keySet().stream()
            .filter(id->!id.getPath().equals("base"))
            .filter(id->category==0||category==1&&id.getNamespace().equals("slavicmyths")||category==2&&id.getNamespace().equals("minecraft"))
            .sorted(java.util.Comparator.comparing(ResourceLocation::toString)).toList();
    }
    public static Component label(RegistryAccess access,ResourceLocation id){
        var pattern=access.registryOrThrow(Registries.BANNER_PATTERN).get(id);
        return pattern==null?Component.literal(id.toString()):Component.translatable(pattern.translationKey()+(id.getNamespace().equals("minecraft")?".white":""));
    }
    private ShipSailPatterns(){}
}
