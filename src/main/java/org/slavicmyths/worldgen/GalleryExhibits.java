package org.slavicmyths.worldgen;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Keeps stationary exhibits stable when the gallery is opened through the ordinary development client. */
@EventBusSubscriber(modid="slavicmyths")
public final class GalleryExhibits {
    public static final String WORLD="Creatures - Nether and End";
    public static final String TAG="slavicmyths.gallery_exhibit";

    public static boolean contains(Entity entity){
        return !FMLEnvironment.production && entity.isInvulnerable()
            && entity.getTags().contains(TAG)
            && entity.level() instanceof ServerLevel level
            && level.getServer().getWorldData().getLevelName().equals(WORLD);
    }

    @SubscribeEvent
    public static void keepStill(EntityTickEvent.Pre event){
        if(contains(event.getEntity()))event.setCanceled(true);
    }

    private GalleryExhibits(){}
}
