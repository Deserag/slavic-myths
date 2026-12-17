package org.slavicmyths.hellqa;

import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.rpg.classes.*;
import org.slavicmyths.rpg.classes.ClassXpService.AwardSource;
import org.slavicmyths.progression.Knowledge;
import org.slavicmyths.progression.AdvancementMilestones;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class ClassProgressQA {
    private static final class TestConnection extends net.minecraft.network.Connection{
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        TestConnection(){super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class TestListener extends net.minecraft.server.network.ServerGamePacketListenerImpl{
        TestListener(ServerPlayer p){super(p.getServer(),new TestConnection(),p,net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(net.minecraft.network.protocol.Packet<?> p){}
        @Override public void send(net.minecraft.network.protocol.Packet<?> p,net.minecraft.network.PacketSendListener l){}
    }
    private static ServerPlayer player(GameTestHelper t){
        var w=t.getLevel();var p=new ServerPlayer(w.getServer(),w,new GameProfile(UUID.randomUUID(),"ClassProgressQA"),ClientInformation.createDefault());
        p.connection=new TestListener(p);p.setGameMode(GameType.SURVIVAL);p.setPos(t.absoluteVec(new Vec3(3,3,3)));return p;
    }
    private static ServerPlayer chosen(GameTestHelper t,String base){
        var p=player(t);t.assertTrue(ClassState.choose(p,base),"Cannot select "+base);return p;
    }
    private static long totalXp(int level){long sum=0;for(int n=1;n<level;n++)sum+=ClassDefinitions.xpForLevel(n);return sum;}
    private static void reach(GameTestHelper t,ServerPlayer p,int level){
        var d=ClassState.data(p);long delta=totalXp(level)-totalXp(d.getInt("Level"))-d.getLong("Xp");
        t.assertTrue(delta>=0&&delta<=ClassDefinitions.MAX_XP_GRANT,"Invalid XP fixture delta");
        if(delta>0)ClassState.awardXp(p,(int)delta);
        t.assertTrue(d.getInt("Level")==level&&d.getLong("Xp")==0,"Exact level threshold "+level);
    }
    @GameTest(template="empty")
    public static void levelAndPointConservationAllSelectableClasses(GameTestHelper t){
        for(String base:ClassDefinitions.SELECTABLE_BASES){
            var p=chosen(t,base);var d=ClassState.data(p);int initial=d.getInt("Points");int vanilla=p.experienceLevel;
            for(int level=1;level<ClassDefinitions.MAX_LEVEL;level++){
                int cost=(int)ClassDefinitions.xpForLevel(level);
                ClassState.awardXp(p,cost-1);
                t.assertTrue(d.getInt("Level")==level&&d.getLong("Xp")==cost-1&&d.getInt("Points")==initial+level-1,"Premature level/point "+base+" "+level);
                ClassState.awardXp(p,1);
                t.assertTrue(d.getInt("Level")==level+1&&d.getLong("Xp")==0&&d.getInt("Points")==initial+level,"Missing level/point "+base+" "+level);
            }
            ClassState.awardXp(p,ClassDefinitions.MAX_XP_GRANT);
            t.assertTrue(d.getInt("Level")==ClassDefinitions.MAX_LEVEL&&d.getInt("Points")==initial+ClassDefinitions.MAX_LEVEL-1&&d.getLong("Xp")<=ClassDefinitions.xpForLevel(ClassDefinitions.MAX_LEVEL),"Level cap or point inflation");
            var snapshot=d.copy();for(int invalid:new int[]{0,-1,Integer.MIN_VALUE,ClassDefinitions.MAX_XP_GRANT+1,Integer.MAX_VALUE})ClassState.awardXp(p,invalid);
            t.assertTrue(d.equals(snapshot)&&p.experienceLevel==vanilla,"Invalid grant mutated data/vanilla XP");
        }
        t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=200)
    public static void everyFinalLineageRequiresParentAndExactLevel(GameTestHelper t){
        int paths=0,transitions=0;
        for(String base:ClassDefinitions.SELECTABLE_BASES){
            var nodes=ClassCatalog.nodes(base);var ids=new HashSet<String>();
            for(var n:nodes)t.assertTrue(ids.add(n.id())&&n.skills().size()==4,"Invalid class graph node "+n.id());
            for(var leaf:nodes.stream().filter(n->n.stage()==5).toList()){
                var p=chosen(t,base);var d=ClassState.data(p);var chain=new ArrayList<ClassCatalog.Node>();
                for(var at=leaf;at!=null;at=ClassCatalog.node(d,at.parent())){
                    for(var prior:chain)t.assertTrue(!prior.id().equals(at.id()),"Cyclic lineage");
                    chain.add(at);t.assertTrue(chain.size()<=5,"Class graph cycle");
                }
                Collections.reverse(chain);
                t.assertTrue(chain.size()==5&&chain.getFirst().id().equals(base),"Incomplete final lineage "+leaf.id());
                t.assertTrue(!ClassState.advance(p,leaf.id()),"Skipped class stages "+leaf.id());
                for(int i=1;i<chain.size();i++){
                    var next=chain.get(i);t.assertTrue(next.stage()==i+1,"Stage sequence");
                    int before=next.level()-1;reach(t,p,before);var old=d.copy();
                    t.assertTrue(!ClassState.advance(p,next.id())&&d.equals(old),"Promotion below level "+next.id());
                    reach(t,p,next.level());int points=d.getInt("Points");
                    t.assertTrue(ClassState.advance(p,next.id())&&ClassCatalog.current(d).id().equals(next.id()),"Promotion rejected "+next.id());
                    t.assertTrue(d.getInt("Points")==points&&d.getLong("Xp")==0,"Promotion granted unearned XP/points "+next.id());
                    t.assertTrue(!ClassState.advance(p,next.id()),"Repeated promotion "+next.id());transitions++;
                }
                paths++;
            }
        }
        t.assertTrue(paths>=3&&transitions==paths*4,"No final lineage coverage");
        System.out.println("CLASS_PROGRESS paths="+paths+" transitions="+transitions);t.succeed();
    }
    @GameTest(template="empty")
    public static void skillBudgetAndBranchIsolation(GameTestHelper t){
        for(String base:ClassDefinitions.SELECTABLE_BASES){
            var p=chosen(t,base);var d=ClassState.data(p);var root=ClassCatalog.current(d);
            String first=root.skills().getFirst();int points=d.getInt("Points");
            t.assertTrue(ClassState.learn(p,first)&&d.getInt("Points")==points-1&&ClassState.rank(p,first)==1,"Initial skill budget");
            t.assertTrue(!ClassState.learn(p,root.skills().get(1)),"Overspent initial skill point");
            var next=ClassCatalog.next(d).getFirst();reach(t,p,next.level());
            t.assertTrue(!ClassState.learn(p,next.skills().getFirst()),"Unselected branch unlocked skill");
            t.assertTrue(ClassState.advance(p,next.id()),"Branch transition");
            int before=d.getInt("Points");
            t.assertTrue(ClassState.learn(p,next.skills().getFirst())&&d.getInt("Points")==before-1,"Selected branch skill rejected");
            var foreign=ClassCatalog.nodes(ClassDefinitions.SELECTABLE_BASES.stream().filter(x->!x.equals(base)).findFirst().orElseThrow()).getFirst().skills().getFirst();
            t.assertTrue(!ClassState.learn(p,foreign)&&ClassState.rank(p,foreign)==0,"Foreign skill learned");
            t.assertTrue(!ClassState.equip(p,next.skills().getFirst(),2),"Forbidden third active slot");
            t.assertTrue(!ClassState.choose(p,ClassDefinitions.SELECTABLE_BASES.stream().filter(x->!x.equals(base)).findFirst().orElseThrow()),"Survival class reset");
        }
        t.succeed();
    }
    @GameTest(template="empty")
    public static void rewardLedgerCapacityAndPlayerIsolation(GameTestHelper t){
        var a=chosen(t,"mage");var b=chosen(t,"okhotnik");
        for(int i=0;i<2048;i++)t.assertTrue(ClassXpService.once(a,AwardSource.STORY,"qa/"+i,1),"Ledger entry refused "+i);
        var d=ClassState.data(a);var snapshot=d.copy();
        t.assertTrue(ClassXpService.ledger(a).size()==2048,"Ledger size");
        t.assertTrue(!ClassXpService.once(a,AwardSource.STORY,"qa/0",200)&&!ClassXpService.once(a,AwardSource.STORY,"overflow",200)&&d.equals(snapshot),"Ledger eviction or duplicate reward");
        t.assertTrue(ClassXpService.once(b,AwardSource.STORY,"qa/0",1)&&ClassXpService.ledger(b).size()==1,"Other player shares reward ledger");
        var c=chosen(t,"mage");
        t.assertTrue(ClassXpService.once(c,AwardSource.STORY,"same",1)&&ClassXpService.once(c,AwardSource.EXPLORATION,"same",1),"Distinct reward source collision");
        t.assertTrue(!ClassXpService.once(c,AwardSource.STORY,"x".repeat(193),1),"Oversized reward key accepted");
        t.succeed();
    }
    @GameTest(template="empty")
    public static void xpWindowPartialGrantAndRestore(GameTestHelper t){
        var p=chosen(t,"mage");var d=ClassState.data(p);
        for(int i=0;i<3;i++)t.assertTrue(ClassXpService.limited(p,AwardSource.COMBAT,70,240),"Window grant rejected");
        t.assertTrue(ClassXpService.limited(p,AwardSource.COMBAT,70,240)&&d.getInt("XpWindowCOMBATUsed")==240,"Partial final award not clamped");
        t.assertTrue(totalXp(d.getInt("Level"))+d.getLong("Xp")==240,"XP total not conserved");
        t.assertTrue(!ClassXpService.limited(p,AwardSource.COMBAT,1,240),"Window overflow");
        var restored=player(t);PathData.data(restored).merge(PathData.data(p).copy());
        t.assertTrue(!ClassXpService.limited(restored,AwardSource.COMBAT,1,240),"Reload reset award limit");
        var rd=ClassState.data(restored);rd.putLong("XpWindowCOMBAT",ClassState.now(restored)/1200-1);
        t.assertTrue(ClassXpService.limited(restored,AwardSource.COMBAT,12,240)&&rd.getInt("XpWindowCOMBATUsed")==12,"New window did not reset");
        t.assertTrue(ClassXpService.limited(restored,AwardSource.ROLE,4,48)&&rd.getInt("XpWindowROLEUsed")==4,"Source windows collided");
        t.succeed();
    }
    @GameTest(template="empty")
    public static void invalidRewardAmountsDoNotConsumeLedger(GameTestHelper t){
        var p=chosen(t,"mage");var d=ClassState.data(p);var ledger=ClassXpService.ledger(p);var snapshot=d.copy();
        for(int invalid:new int[]{0,-1,ClassDefinitions.MAX_XP_GRANT+1,Integer.MAX_VALUE})
            t.assertTrue(!ClassXpService.once(p,AwardSource.STORY,"valid-later",invalid),"Invalid XP amount consumed one-time reward "+invalid);
        t.assertTrue(d.equals(snapshot)&&ledger.isEmpty(),"Invalid reward altered ledger or state");
        t.assertTrue(ClassXpService.once(p,AwardSource.STORY,"valid-later",200),"Valid retry rejected");
        t.succeed();
    }
    @GameTest(template="empty")
    public static void advancementReplayAndClassMilestoneDoNotMintXp(GameTestHelper t){
        var p=chosen(t,"mage");var other=chosen(t,"mage");var d=ClassState.data(p);
        var holder=p.getServer().getAdvancements().get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","discover_dead_bog"));
        t.assertTrue(holder!=null&&!Knowledge.knows(p,"discover_dead_bog"),"Missing fresh advancement fixture");
        long before=totalXp(d.getInt("Level"))+d.getLong("Xp");
        AdvancementMilestones.award(p,"discover_dead_bog");
        t.assertTrue(Knowledge.knows(p,"discover_dead_bog")&&totalXp(d.getInt("Level"))+d.getLong("Xp")==before+200,"Native story award XP");
        for(String criterion:holder.value().criteria().keySet())p.getAdvancements().revoke(holder,criterion);
        AdvancementMilestones.award(p,"discover_dead_bog");
        t.assertTrue(totalXp(d.getInt("Level"))+d.getLong("Xp")==before+200&&!Knowledge.knows(other,"discover_dead_bog"),"Replay or foreign award");
        long xp=totalXp(d.getInt("Level"))+d.getLong("Xp");
        t.assertTrue(ClassState.learn(p,ClassCatalog.current(d).skills().getFirst())&&Knowledge.knows(p,"learn_first_skill"),"Survival learn milestone");
        t.assertTrue(totalXp(d.getInt("Level"))+d.getLong("Xp")==xp,"Class achievement recursively awarded class XP");
        t.succeed();
    }
    @GameTest(template="empty")
    public static void creativeSwitchPreservesSeparatePathsAndSharedRewards(GameTestHelper t){
        var p=chosen(t,"mage");var d=ClassState.data(p);
        t.assertTrue(ClassXpService.once(p,AwardSource.STORY,"shared",200),"Initial story award");
        String skill=ClassCatalog.current(d).skills().getFirst();t.assertTrue(ClassState.learn(p,skill),"Skill learning");
        int level=d.getInt("Level"),points=d.getInt("Points");long xp=d.getLong("Xp");
        p.setGameMode(GameType.CREATIVE);
        t.assertTrue(ClassState.choose(p,"okhotnik")&&ClassState.rank(p,skill)==0&&d.getInt("Level")==1,"Creative path leaked skills/level");
        t.assertTrue(!ClassXpService.once(p,AwardSource.STORY,"creative",200),"Creative award accepted");
        t.assertTrue(ClassState.choose(p,"mage")&&ClassState.rank(p,skill)==1&&d.getInt("Level")==level&&d.getInt("Points")==points&&d.getLong("Xp")==xp,"Original path state lost");
        p.setGameMode(GameType.SURVIVAL);
        t.assertTrue(!ClassXpService.once(p,AwardSource.STORY,"shared",200),"Class switch reset permanent reward ledger");
        t.succeed();
    }
}
