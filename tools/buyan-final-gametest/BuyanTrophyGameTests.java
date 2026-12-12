package org.slavicmyths.buyan;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.marine.*;
import org.slavicmyths.marine.cursedship.boss.HelmsmenContent;
import org.slavicmyths.marine.forbiddencity.MorCityContent;
import org.slavicmyths.content.weapons.marine.SeaRelicMaterials;

/** Accelerated finishing blows through native melee/arrow damage and actual world drops.
 * Does not claim to test a complete boss fight or the projectile flight trajectory. */
@GameTestHolder("slavicmyths_buyan_final")
@PrefixGameTestTemplate(false)
public final class BuyanTrophyGameTests {
    private record Case(String id, Supplier<? extends EntityType<? extends LivingEntity>> entity,
                        Supplier<Item> token, String ledger, int expected) {}
    private static List<Case> cases() {
        return List.of(
                new Case("pharaohka_leader", PharaohkaContent.LEADER, MarineRewards.PHARAOHKA_TOKEN, null, 1),
                new Case("ordinary_pharaohka", PharaohkaContent.PHARAOHKA, MarineRewards.PHARAOHKA_TOKEN, null, 0),
                new Case("deep_serpent", DeepSeaSerpentContent.BOSS, MarineRewards.DEEP_SERPENT_TOKEN, null, 1),
                new Case("ocean_zmey", OceanZmeyContent.BOSS, MarineRewards.OCEAN_ZMEY_TOKEN, null, 1),
                new Case("stratim", StratimBirdContent.BOSS, MarineRewards.STRATIM_TOKEN, null, 1),
                new Case("tsar_pike", TsarPikeContent.BOSS, MarineRewards.TSAR_PIKE_TOKEN, null, 1),
                new Case("zhelva", ZhelvaContent.BOSS, MarineRewards.ZHELVA_TOKEN, null, 1),
                new Case("captain", HelmsmenContent.CAPTAIN, () -> SeaRelicMaterials.item("captain_seal"), "CAPTAIN", 1),
                new Case("navigator", HelmsmenContent.NAVIGATOR, () -> SeaRelicMaterials.item("navigator_seal"), "NAVIGATOR", 1),
                new Case("abyss", MorCityContent.LORD, () -> SeaRelicMaterials.item("sunken_kingdom_seal"), "ABYSS", 1));
    }
    @GameTestGenerator public static List<TestFunction> trophyVictories() {
        List<TestFunction> tests = new ArrayList<>();
        for (Case entry : cases()) for (boolean ranged : new boolean[]{false,true})
            tests.add(new TestFunction("buyan_final_trophies", "buyan_final_"+entry.id+(ranged?"_arrow":"_melee"),
                    "slavicmyths_buyan_final:empty", 160, 0, true,
                    helper -> victory(helper, entry, ranged)));
        return tests;
    }
    private static void victory(GameTestHelper h, Case entry, boolean ranged) {
        var winner=BuyanSupportGameTests.player(h);
        var other=BuyanSupportGameTests.player(h); other.moveTo(other.position().add(12,0,0));
        h.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT).set(true,h.getLevel().getServer());
        winner.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ranged?Items.BOW:Items.DIAMOND_SWORD));
        class Repeat {
            int round;
            void kill() {
                var boss=entry.entity.get().create(h.getLevel());
                h.assertTrue(boss!=null,"Missing boss factory "+entry.id);
                if(boss instanceof Mob mob)mob.setNoAi(true);
                boss.setNoGravity(true); boss.moveTo(winner.position().add(0,0,3));
                h.assertTrue(h.getLevel().addFreshEntity(boss),"Spawn rejected "+entry.id);
                boss.setHealth(.01F);
                AbstractArrow projectile=null;
                try {
                    if(ranged) {
                        projectile=EntityType.ARROW.create(h.getLevel()); projectile.setOwner(winner);
                        projectile.moveTo(winner.getEyePosition()); projectile.setDeltaMovement(0,0,1); projectile.setBaseDamage(40);
                        h.getLevel().addFreshEntity(projectile);
                        var contact=AbstractArrow.class.getDeclaredMethod("onHitEntity",EntityHitResult.class);
                        contact.setAccessible(true);contact.invoke(projectile,new EntityHitResult(boss));
                    } else winner.attack(boss);
                } catch(ReflectiveOperationException error) { throw new RuntimeException(error); }
                h.assertTrue(!boss.isAlive(),"Native finishing hit did not kill "+entry.id);
                h.assertTrue(boss.getKillCredit()==winner,"Wrong credited winner "+entry.id);
                if(projectile!=null)projectile.discard();
                var position=boss.position();
                h.runAfterDelay(2,()->{
                    var drops=h.getLevel().getEntitiesOfClass(ItemEntity.class,new AABB(position,position).inflate(4));
                    int count=drops.stream().filter(drop->drop.getItem().is(entry.token.get()))
                            .mapToInt(drop->drop.getItem().getCount()).sum();
                    h.assertTrue(count==entry.expected,"Wrong trophy count "+entry.id+" round="+round+" actual="+count);
                    if(entry.ledger!=null) {
                        var credited=winner.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound("SeaRelicFirstVictories");
                        var unrelated=other.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound("SeaRelicFirstVictories");
                        h.assertTrue(credited.getBoolean(entry.ledger),"Winner ledger missing");
                        h.assertTrue(!unrelated.getBoolean(entry.ledger),"Bystander received victory credit");
                    }
                    drops.forEach(ItemEntity::discard);boss.discard();
                    if(++round<2)kill();else{winner.discard();other.discard();h.succeed();}
                });
            }
        }
        new Repeat().kill();
    }
}
