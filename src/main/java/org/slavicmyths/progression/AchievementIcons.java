package org.slavicmyths.progression;

import java.util.List;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Display-only icons: no recipes, loot or creative entries. */
public final class AchievementIcons {
    private static final List<String> IDS = List.of(
        "guest_of_yaga",
        "trusted_by_yaga",
        "yaga_thread_earned",
        "talk_to_bayun",
        "bayun_new_tale",
        "friend_of_bayun",
        "mor_invitation",
        "mor_story_complete"
    );
    public static void register(DeferredRegister<Item> items) {
        for (String id : IDS) items.register("achievement_icon_" + id, () -> new Item(new Item.Properties().stacksTo(1)));
    }
    private AchievementIcons() {}
}
