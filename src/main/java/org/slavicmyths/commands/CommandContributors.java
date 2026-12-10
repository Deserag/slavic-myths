package org.slavicmyths.commands;

import java.util.List;
import java.util.function.Consumer;

/**
 * Single ordered registry of command contributors. Each contributor owns its
 * gameplay callbacks; only SlavicCommands installs the composed Brigadier tree.
 * No dispatcher or server state is retained between reloads.
 */
final class CommandContributors {
    record Contributor(String owner, Consumer<CommandTree> register) {}

    private static final List<Contributor> ORDERED = List.of(
            new Contributor("org.slavicmyths.bandit.CampCommands", org.slavicmyths.bandit.CampCommands::register),
            new Contributor("org.slavicmyths.bayun.BayunCommands", org.slavicmyths.bayun.BayunCommands::register),
            new Contributor("org.slavicmyths.bogatyr.BogatyrCommands", org.slavicmyths.bogatyr.BogatyrCommands::register),
            new Contributor("org.slavicmyths.chud.AbandonedCommands", org.slavicmyths.chud.AbandonedCommands::register),
            new Contributor("org.slavicmyths.chud.ChudCommands", org.slavicmyths.chud.ChudCommands::register),
            new Contributor("org.slavicmyths.chud.ChudGenerateCommands", org.slavicmyths.chud.ChudGenerateCommands::register),
            new Contributor("org.slavicmyths.chud.ChudSearchCommands", org.slavicmyths.chud.ChudSearchCommands::register),
            new Contributor("org.slavicmyths.depths.DepthsCommands", org.slavicmyths.depths.DepthsCommands::register),
            new Contributor("org.slavicmyths.earth.EarthCommands", org.slavicmyths.earth.EarthCommands::register),
            new Contributor("org.slavicmyths.finist.FinistEvents", org.slavicmyths.finist.FinistEvents::commands),
            new Contributor("org.slavicmyths.firebird.FirebirdCommands", org.slavicmyths.firebird.FirebirdCommands::register),
            new Contributor("org.slavicmyths.gorodishche.CityCommands", org.slavicmyths.gorodishche.CityCommands::register),
            new Contributor("org.slavicmyths.hunt.BossCommands", org.slavicmyths.hunt.BossCommands::register),
            new Contributor("org.slavicmyths.hunt.HuntCommands", org.slavicmyths.hunt.HuntCommands::register),
            new Contributor("org.slavicmyths.kalin.KalinEvents", org.slavicmyths.kalin.KalinEvents::commands),
            new Contributor("org.slavicmyths.kurgan.KurganCommands", org.slavicmyths.kurgan.KurganCommands::register),
            new Contributor("org.slavicmyths.dungeon.DungeonCommands", org.slavicmyths.dungeon.DungeonCommands::register),
            new Contributor("org.slavicmyths.badlands.temple.BasiliskTempleCommands", org.slavicmyths.badlands.temple.BasiliskTempleCommands::register),
            new Contributor("org.slavicmyths.desert.oasis.LostOasisCommands", org.slavicmyths.desert.oasis.LostOasisCommands::register),
            new Contributor("org.slavicmyths.desert.temple.SunTempleCommands", org.slavicmyths.desert.temple.SunTempleCommands::register),
            new Contributor("org.slavicmyths.desert.winds.FourWindsCommands", org.slavicmyths.desert.winds.FourWindsCommands::register),
            new Contributor("org.slavicmyths.desert.indrik.IndrikLairCommands", org.slavicmyths.desert.indrik.IndrikLairCommands::register),
            new Contributor("org.slavicmyths.kuzya.KuzyaResidence", org.slavicmyths.kuzya.KuzyaResidence::commands),
            new Contributor("org.slavicmyths.marinka.MarinkaCommands", org.slavicmyths.marinka.MarinkaCommands::register),
            new Contributor("org.slavicmyths.military.MilitaryCommands", org.slavicmyths.military.MilitaryCommands::register),
            new Contributor("org.slavicmyths.mor.MorBlockCommands", org.slavicmyths.mor.MorBlockCommands::register),
            new Contributor("org.slavicmyths.navigation.NavigationCommands", org.slavicmyths.navigation.NavigationCommands::register),
            new Contributor("org.slavicmyths.poloz.PolozCommands", org.slavicmyths.poloz.PolozCommands::register),
            new Contributor("org.slavicmyths.quest185.Quest185Commands", org.slavicmyths.quest185.Quest185Commands::register),
            new Contributor("org.slavicmyths.rpg.classes.ClassCommands", org.slavicmyths.rpg.classes.ClassCommands::register),
            new Contributor("org.slavicmyths.sanctuary.SanctuaryCommands", org.slavicmyths.sanctuary.SanctuaryCommands::register),
            new Contributor("org.slavicmyths.serpenthill.HillCommands", org.slavicmyths.serpenthill.HillCommands::register),
            new Contributor("org.slavicmyths.sivka.SivkaCommands", org.slavicmyths.sivka.SivkaCommands::register),
            new Contributor("org.slavicmyths.skim.SkimEvents", org.slavicmyths.skim.SkimEvents::commands),
            new Contributor("org.slavicmyths.swamp.SwampCommands", org.slavicmyths.swamp.SwampCommands::register),
            new Contributor("org.slavicmyths.underground.UndergroundCommands", org.slavicmyths.underground.UndergroundCommands::register),
            new Contributor("org.slavicmyths.village.VillageCommands", org.slavicmyths.village.VillageCommands::register),
            new Contributor("org.slavicmyths.village.VillageShowcase", org.slavicmyths.village.VillageShowcase::register),
            new Contributor("org.slavicmyths.water.RusalkaPreviewCommand", org.slavicmyths.water.RusalkaPreviewCommand::register),
            new Contributor("org.slavicmyths.wolf.WolfCommands", org.slavicmyths.wolf.WolfCommands::register),
            new Contributor("org.slavicmyths.auka.AukaCommands", org.slavicmyths.auka.AukaCommands::register),
            new Contributor("org.slavicmyths.wood.WoodlandCommands", org.slavicmyths.wood.WoodlandCommands::register),
            new Contributor("org.slavicmyths.navya.NavyaCommands", org.slavicmyths.navya.NavyaCommands::register),
            new Contributor("org.slavicmyths.posad.PosadBossSearch", org.slavicmyths.posad.PosadBossSearch::register),
            new Contributor("org.slavicmyths.posad.PosadCommands", org.slavicmyths.posad.PosadCommands::register),
            new Contributor("org.slavicmyths.marine.cursedship.CursedShipCommands", org.slavicmyths.marine.cursedship.CursedShipCommands::register),
            new Contributor("org.slavicmyths.buyan.BuyanCommands", org.slavicmyths.buyan.BuyanCommands::register),
            new Contributor("org.slavicmyths.netherstructures.ManualNetherBuildings", org.slavicmyths.netherstructures.ManualNetherBuildings::register),
            new Contributor("org.slavicmyths.worldgen.ManualStructureCommands", org.slavicmyths.worldgen.ManualStructureCommands::register),
            new Contributor("org.slavicmyths.yaga.YagaCommands", org.slavicmyths.yaga.YagaCommands::register),
            new Contributor("org.slavicmyths.winter.WinterPalace", org.slavicmyths.winter.WinterPalace::register),
            new Contributor("org.slavicmyths.winter.FrozenShip", org.slavicmyths.winter.FrozenShip::register),
            new Contributor("org.slavicmyths.badlands.kingdom.MalachiteCommands", org.slavicmyths.badlands.kingdom.MalachiteCommands::register),
            new Contributor("org.slavicmyths.badlands.workshop.IvanWorkshop", org.slavicmyths.badlands.workshop.IvanWorkshop::register),
            new Contributor("org.slavicmyths.badlands.workshop.IvanWorkshopCommands", org.slavicmyths.badlands.workshop.IvanWorkshopCommands::register),
            new Contributor("org.slavicmyths.netherboss.NetherEncounterCommands", org.slavicmyths.netherboss.NetherEncounterCommands::register),
            new Contributor("org.slavicmyths.netherores.NetherOreCommands", org.slavicmyths.netherores.NetherOreCommands::register),
            new Contributor("org.slavicmyths.content.accessories.sisters.SisterArtifactCommands", org.slavicmyths.content.accessories.sisters.SisterArtifactCommands::register)
    );

    static void collect(CommandTree tree) {
        for (Contributor contributor : ORDERED) {
            contributor.register().accept(tree);
        }
    }

    static List<String> owners() {
        return ORDERED.stream().map(Contributor::owner).toList();
    }

    private CommandContributors() {}
}
