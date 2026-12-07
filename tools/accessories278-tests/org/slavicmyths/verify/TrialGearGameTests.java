package org.slavicmyths.verify;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.content.runes.TrialRunes;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.dungeon.*;
import org.slavicmyths.rpg.*;
@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class TrialGearGameTests {
    @GameTest(template="empty") public static void trialGearPools(GameTestHelper h){
        Random rng=new Random(5821);
        for(String boss:List.of("great_poloz","zmey_gorynych","deep_sea_serpent","fire_serpent","tugarin_zmey","morovoy_fire_zmey","nine_mor_serpent","skarapeya","hala","indrik_zmey","lamya","basilisk","aspid","viy","agneya","ledeya","tryaseya","gneteya","lomeya","neveya","ice_queen","snow_queen","copper_mistress","unknown")){
            h.assertTrue(!TrialGearLoot.allowedBoss(boss),"protected source "+boss);
        }
        for(String region:List.of("desert","badlands","winter","savanna"))for(var tier:TrialRewardRules.Key.values()){
            Set<String> eligible=new HashSet<>();
            for(boolean armor:new boolean[]{false,true})for(var e:TrialGearLoot.eligible(region,tier,armor)){
                h.assertTrue(TrialGearLoot.allowed(e),"only explicit approved source");
                eligible.add(e.id());
            }
            h.assertTrue(!eligible.isEmpty(),"registered gear pool "+region+" "+tier);
            for(int i=0;i<400;i++){
                var loot=TrialGearLoot.rewards(h.getLevel(),region,tier,rng);
                h.assertTrue(loot.size()<=2&&loot.stream().filter(Runes::armor).count()<=1,"one weapon/armor maximum");
                for(var s:loot){
                    h.assertTrue(eligible.contains(BuiltInRegistries.ITEM.getKey(s.getItem()).getPath()),"no unlisted items");
                    h.assertTrue(Runes.slots(s)<=Runes.capacity(s)&&Runes.occupied(s)<=Runes.slots(s),"socket capacity");
                    for(String id:Runes.list(s))h.assertTrue(TrialRunes.rune(id)&&Runes.compatible(s,id),"trial rune compatible");
                }
                var extras=TrialCaskets.extras(region,tier,5,rng);
                h.assertTrue(extras.size()>=1+tier.ordinal()&&extras.size()<=3+tier.ordinal(),"minor loot count");
                h.assertTrue(extras.stream().noneMatch(ItemStack::isEmpty),"no empty minor loot");
                if(region.equals("badlands"))h.assertTrue(extras.stream().noneMatch(s->BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().equals("winter_steel_ingot")),"no winter materials in Badlands");
            }
        }
        h.succeed();
    }
}
