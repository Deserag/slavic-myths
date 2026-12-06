package org.slavicmyths.content.accessories.desert;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.desert.*;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.combat.*;
import org.slavicmyths.content.accessories.FolkAccessoryItem;
import org.slavicmyths.registry.*;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.ClassControl;
import static org.slavicmyths.content.accessories.desert.RegionalDesertAccessories.*;
import static org.slavicmyths.content.accessories.desert.RegionalDesertAccessoryEffects.*;

/** Family-internal saved-state/clock access; facade retains event wiring. */
final class RegionalDesertAccessoryState {
static final String P="RegionalDesert",POISON=P+"Poison",FIRE=P+"Fire",TOX=P+"Toxicity",WOUND=P+"Wound",BURN=P+"Burn";

static final Set<String> BLEED=Set.of("cut","rare_bleeding","wolf_cut");

static final Set<String> VENOM=Set.of("poison","indrik_poison","skarapeya_poison","skarapeya_black_blood","desert_poison");

static final Set<String> EXTRA=Set.of("desert_infected_wound","desert_sun_burn","desert_sand_vortex");

static final Set<String> FIRE_SKILL=Set.of("solar_magic","lamya_fire","fire_serpent","fire_wave","kupala_fire","mor_fire","ember_projectile","nether_fire");

static final Map<String,List<String>> TROPHIES=Map.of("indrik_zmey",List.of("serpent_venom_necklace"),"ant_queen",List.of("ant_queen_charm","royal_swarm_charm"),"sand_king",List.of("scorpion_sting_ring","sand_king_diadem"));

static boolean ready(ServerPlayer p,String k){return PathData.data(p).getLong(P+k)<=clock(p);}

static void cd(ServerPlayer p,String k,int ticks){PathData.data(p).putLong(P+k,clock(p)+ticks);}

static final Map<UUID,Vortex> VORTICES=new HashMap<>();
    private RegionalDesertAccessoryState() { }
}
