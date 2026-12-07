package org.slavicmyths.buyan;

import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Single resident slot roster and native role metadata; trade definitions remain separate. */
final class BuyanResidentRoles {
    static final int CITIZENS = 24;
    private static final int PRINCE = CITIZENS;
    private static final int TOTAL = CITIZENS + 1;
    private static final String[] ROLES = {
        "zemledelec", "zemledelec", "zemledelec", "zemledelec",
        "rybak", "rybak", "rybak", "kuznec", "kuznec",
        "tkach", "tkach", "travnik", "travnik",
        "kupec", "kupec", "kupec",
        "obychny", "obychny", "obychny", "obychny",
        "obychny", "obychny", "obychny", "obychny"
    };

    private BuyanResidentRoles(){}
    static String role(int slot){return slot==PRINCE?"knyaz":ROLES[slot];}
    static Block workstation(String role) {
        return switch (role) {
            case "zemledelec" -> Blocks.COMPOSTER;
            case "rybak" -> Blocks.BARREL;
            case "kuznec" -> Blocks.BLAST_FURNACE;
            case "tkach" -> Blocks.LOOM;
            case "travnik" -> Blocks.BREWING_STAND;
            case "kupec", "knyaz" -> Blocks.LECTERN;
            default -> null;
        };
    }

    static VillagerProfession profession(String role) {
        return switch (role) {
            case "zemledelec" -> VillagerProfession.FARMER;
            case "rybak" -> VillagerProfession.FISHERMAN;
            case "kuznec" -> VillagerProfession.ARMORER;
            case "tkach" -> VillagerProfession.SHEPHERD;
            case "travnik" -> VillagerProfession.CLERIC;
            case "kupec", "knyaz" -> VillagerProfession.LIBRARIAN;
            default -> VillagerProfession.NONE;
        };
    }

    static String display(String role) {
        return switch (role) {
            case "zemledelec" -> "Земледелец Буяна";
            case "rybak" -> "Рыбак Буяна";
            case "kuznec" -> "Кузнец Буяна";
            case "tkach" -> "Ткач Буяна";
            case "travnik" -> "Травник Буяна";
            case "kupec" -> "Купец Буяна";
            case "knyaz" -> "Князь Буяна";
            default -> "Житель Буяна";
        };
    }
}
