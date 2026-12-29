package org.slavicmyths.bogatyr;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import org.slavicmyths.commands.CommandTree;

/** Compatibility for the previously distributed route command. */
public final class HeroBattleRoutes {
    public static void commands(CommandTree tree) {
        tree.add(Commands.literal("slavicmyths").then(Commands.literal("hero")
            .then(Commands.literal("route").then(Commands.argument("hero", StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(HeroIntroductions.IDS, builder))
                .executes(context -> {
                    var player = context.getSource().getPlayerOrException();
                    int hero = HeroIntroductions.IDS.indexOf(StringArgumentType.getString(context, "hero"));
                    if (hero < 0) return 0;
                    HeroGuides.retry(player, hero);
                    return 1;
                })))));
    }

    private HeroBattleRoutes() {}
}
