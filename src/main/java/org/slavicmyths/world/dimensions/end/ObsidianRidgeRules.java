package org.slavicmyths.world.dimensions.end;

import org.slavicmyths.world.terrain.DeterministicNoise;

/** Pure geology and sparse vegetation rules, shared by terrain and feature placement. */
public final class ObsidianRidgeRules {
    public enum Material { AMETHYST, CRYSTAL_STONE, OBSIDIAN, MOSS, BASALT, DEEPSLATE, BLACKSTONE, CHARRED, CRACKED }
    public enum Decoration { NONE, GRASS, FLOWER, CRYSTAL }

    public static Material material(long seed, boolean surface, int x, int y, int z) {
        double band = DeterministicNoise.sample(seed ^ 0x4D6321BFL, x + y * 2, z - y, 22);
        if (band > 0.78D) return Material.AMETHYST;
        if (band > 0.68D) return Material.CRYSTAL_STONE;
        if (band > 0.56D) return Material.OBSIDIAN;
        if (surface && DeterministicNoise.sample(seed ^ 0x52BA27DL, x, z, 17) > 0.54D) return Material.MOSS;
        double rock = DeterministicNoise.sample(seed ^ 0x2187B4L, x, z, 31);
        if (surface && rock < -0.25D) return Material.CRACKED;
        if (rock > 0.28D) return Material.BASALT;
        if (rock < -0.42D) return Material.DEEPSLATE;
        if (rock > -0.08D) return Material.BLACKSTONE;
        return Material.CHARRED;
    }

    public static Decoration surfaceDecoration(long seed, int x, int z, Material ground) {
        double value = DeterministicNoise.sample(seed ^ 0x13AC4E21L, x, z, 1);
        if (ground == Material.MOSS) {
            if (value > 0.92D) return Decoration.FLOWER;
            if (value > 0.36D) return Decoration.GRASS;
        }
        if (ground == Material.AMETHYST || ground == Material.CRYSTAL_STONE || ground == Material.OBSIDIAN) {
            if (value > 0.72D) return Decoration.CRYSTAL;
        } else if (value > 0.992D) {
            return Decoration.CRYSTAL;
        }
        return Decoration.NONE;
    }

    public static boolean caveCrystal(long seed, int x, int y, int z, boolean ceiling, Material ground) {
        boolean mineral = ground == Material.AMETHYST || ground == Material.CRYSTAL_STONE || ground == Material.OBSIDIAN;
        double value = DeterministicNoise.sample(seed ^ (ceiling ? 0x22F51BL : 0xC8619DL), x + y, z - y, 1);
        return value > (mineral ? 0.74D : 0.985D);
    }

    private ObsidianRidgeRules() {}
}
