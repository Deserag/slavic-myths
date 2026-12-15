package org.slavicmyths.content.runes;
import java.util.List;

/** Native substrate bootstrap/presentation metadata; the RuneBase component codec is unchanged. */
public final class RuneFoundationDefinitions {
    public static final int CHISEL_DURABILITY=192;
    public static final List<String> MATERIAL_IDS=List.of("iron_dust","gold_dust","coal_dust","lapis_dust","diamond_dust","perunite_dust","soul_fragment","soul","empowered_soul","bound_soul","soul_fragment_ii","soul_fragment_iii","soul_fragment_iv","soul_fragment_v","end_soul_v");
    public static String material(int tier) { return tier==5?"end_void":tier==1?"iron":tier==2?"diamond":"perunite"; }
    public static String tierLabel(int tier) { return new String[]{"","I","II","III","IV","V"}[tier]; }
    private RuneFoundationDefinitions() {}
}
