package org.slavicmyths.buyan;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.slavicmyths.combat.IndependentWeaponCooldowns;
import org.slavicmyths.combat.WeaponInputHandler.Action;
import org.slavicmyths.combat.WeaponInputNetwork;
import org.slavicmyths.content.accessories.marine.MarineAccessories;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.rpg.PathData;
import top.theillusivec4.curios.api.CuriosApi;

/** Real registered payload dispatch. Tests are excluded from production. */
@GameTestHolder("slavicmyths_buyan_final")
@PrefixGameTestTemplate(false)
public final class BuyanSupportGameTests {
    private static final class TestConnection extends Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel = new io.netty.channel.embedded.EmbeddedChannel();
        TestConnection() { super(PacketFlow.SERVERBOUND); NetworkRegistry.configureMockConnection(this); }
        @Override public io.netty.channel.Channel channel() { return channel; }
    }
    static final class Listener extends ServerGamePacketListenerImpl {
        final java.util.List<net.minecraft.network.chat.Component> messages=new java.util.ArrayList<>();
        Listener(ServerPlayer player) {
            super(player.getServer(), new TestConnection(), player,
                    CommonListenerCookie.createInitial(player.getGameProfile(), false));
        }
        @Override public void send(Packet<?> packet) { if(packet instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket chat)messages.add(chat.content()); }
        @Override public void send(Packet<?> packet, PacketSendListener listener) {send(packet);}
    }
    static ServerPlayer player(GameTestHelper helper) {
        var player=detachedPlayer(helper);
        helper.getLevel().addNewPlayer(player);
        // ServerPlayer#doTick normally comes from the live network listener; this
        // embedded listener intentionally has no user connection or desktop client.
        helper.onEachTick(() -> { if (!player.isRemoved()) player.doTick(); });
        return player;
    }
    private static ServerPlayer detachedPlayer(GameTestHelper helper) {
        var world = helper.getLevel();
        var player = new ServerPlayer(world.getServer(), world,
                new GameProfile(UUID.randomUUID(), "BuyanQA"+UUID.randomUUID().toString().substring(0,8)), ClientInformation.createDefault());
        player.connection = new Listener(player);
        player.setGameMode(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(17);
        player.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(3, 2, 3))));
        player.setNoGravity(true);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SEVEN_SEAS_STAFF.get()));
        return player;
    }
    private static void packet(ServerPlayer player, Action action) {
        player.setShiftKeyDown(action.shifted());
        NetworkRegistry.handleModdedPayload(player.connection,
                new ServerboundCustomPayloadPacket(new WeaponInputNetwork.Input(action.id())));
    }
    private static long cooldown(ServerPlayer player, String name, boolean alternate) {
        return PathData.data(player).getLong(IndependentWeaponCooldowns.key(name, alternate));
    }
    private static void crown(ServerPlayer player, boolean equipped) {
        var inventory = CuriosApi.getCuriosInventory(player).orElseThrow();
        var head = inventory.getCurios().get("head");
        if (head == null) throw new AssertionError("Missing Curios head slot");
        head.getStacks().setStackInSlot(0, equipped ? new ItemStack(MarineAccessories.SEA_LORD_CROWN.get()) : ItemStack.EMPTY);
    }
    @GameTest(template="empty", timeoutTicks=80)
    public static void selfHealingPacketAndStackSwap(GameTestHelper h) {
        var p = player(h); p.setHealth(2);
        long now = h.getLevel().getGameTime(); packet(p, Action.LEFT_CLICK);
        h.assertTrue(Math.abs(p.getHealth()-10) < .001, "LMB packet must heal eight HP");
        h.assertTrue(cooldown(p, IndependentWeaponCooldowns.HEALING_STAFF, false) == now+300, "300 tick cooldown");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SEVEN_SEAS_STAFF.get()));
        h.runAfterDelay(3, () -> {
            packet(p, Action.LEFT_CLICK);
            h.assertTrue(Math.abs(p.getHealth()-10) < .001, "Replacing staff bypassed cooldown");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.FIRE_HEALING_STAFF.get()));
            packet(p, Action.RIGHT_CLICK);
            h.assertTrue(Math.abs(p.getHealth()-10) < .001, "Fire staff bypassed shared cooldown");
            p.discard(); h.succeed();
        });
    }
    @GameTest(template="empty", timeoutTicks=60)
    public static void fullHealthDoesNotSpendHealingCooldown(GameTestHelper h) {
        var p = player(h); p.setHealth(p.getMaxHealth()); packet(p, Action.LEFT_CLICK);
        h.assertTrue(cooldown(p, IndependentWeaponCooldowns.HEALING_STAFF, false) == 0, "Full HP spent skill cooldown");
        p.discard(); h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=80)
    public static void crownOnlyWorksInHeadAndRemovesModifiers(GameTestHelper h) {
        var p = player(h); float base = p.getMaxHealth();
        p.getInventory().setItem(10, new ItemStack(MarineAccessories.SEA_LORD_CROWN.get()));
        h.runAfterDelay(2, () -> {
            h.assertTrue(Math.abs(p.getMaxHealth()-base) < .001, "Inventory crown grants health");
            crown(p, true);
            h.runAfterDelay(2, () -> {
                h.assertTrue(Math.abs(p.getMaxHealth()-base*1.15F) < .001, "Crown health multiplier");
                crown(p, false);
                h.runAfterDelay(2, () -> {
                    h.assertTrue(Math.abs(p.getMaxHealth()-base) < .001, "Crown modifier not removed");
                    p.discard(); h.succeed();
                });
            });
        });
    }
    @GameTest(template="empty", timeoutTicks=80)
    public static void crownAndAuraHealElevenPointSix(GameTestHelper h) {
        var p = player(h); crown(p, true);
        h.runAfterDelay(2, () -> {
            packet(p, Action.SHIFT_RIGHT_CLICK);
            p.setHealth(1); packet(p, Action.LEFT_CLICK);
            h.assertTrue(Math.abs(p.getHealth()-12.6F) < .002, "8 * (1 + .15 + .30) = 11.6 HP");
            p.discard(); h.succeed();
        });
    }
    @GameTest(template="empty", timeoutTicks=60)
    public static void prisonAndTidePacketsAreIndependentAndHarmless(GameTestHelper h) {
        var p = player(h); p.setYRot(0); p.setXRot(0);
        var zombie = EntityType.ZOMBIE.create(h.getLevel()); zombie.setNoAi(true); zombie.setNoGravity(true);
        zombie.moveTo(p.position().add(0, 0, 8)); h.getLevel().addFreshEntity(zombie);
        float hp = zombie.getHealth(); long now = h.getLevel().getGameTime();
        packet(p, Action.RIGHT_CLICK);
        h.assertTrue(zombie.hasEffect(ModEffects.SEVEN_SEAS_PRISON), "RMB packet missed ordinary enemy");
        h.assertTrue(zombie.getEffect(ModEffects.SEVEN_SEAS_PRISON).getDuration() == 100, "Prison duration");
        h.assertTrue(cooldown(p, "seven_seas_control", false) == now+500, "Prison cooldown");
        packet(p, Action.SHIFT_LEFT_CLICK);
        h.assertTrue(zombie.hasEffect(ModEffects.SEVEN_SEAS_SLOW), "Shift+LMB packet blocked by prison cooldown");
        h.assertTrue(zombie.getEffect(ModEffects.SEVEN_SEAS_SLOW).getAmplifier() == 1, "Ordinary enemy slow must be 60%");
        h.assertTrue(zombie.getEffect(ModEffects.SEVEN_SEAS_SLOW).getDuration() == 160, "Tide duration");
        h.assertTrue(cooldown(p, "seven_seas_control", true) == now+400, "Tide cooldown");
        h.assertTrue(zombie.getHealth() == hp, "Support skills dealt damage");
        zombie.discard(); p.discard(); h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=60)
    public static void prisonRejectsWallAndPeacefulTarget(GameTestHelper h) {
        var p = player(h); p.setYRot(0); p.setXRot(0);
        var zombie = EntityType.ZOMBIE.create(h.getLevel()); zombie.setNoAi(true);
        zombie.moveTo(p.position().add(0,0,8)); h.getLevel().addFreshEntity(zombie);
        for (int y=0;y<4;y++) h.getLevel().setBlock(p.blockPosition().offset(0,y,4),Blocks.STONE.defaultBlockState(),3);
        packet(p, Action.RIGHT_CLICK);
        h.assertTrue(!zombie.hasEffect(ModEffects.SEVEN_SEAS_PRISON), "Prison crossed a solid wall");
        h.assertTrue(cooldown(p,"seven_seas_control",false)==0, "Blocked prison spent cooldown");
        for (int y=0;y<4;y++) h.getLevel().setBlock(p.blockPosition().offset(0,y,4),Blocks.AIR.defaultBlockState(),3);
        zombie.discard();
        var peaceful=EntityType.COW.create(h.getLevel()); peaceful.setNoAi(true);
        peaceful.moveTo(p.position().add(0,0,8)); h.getLevel().addFreshEntity(peaceful);
        var second=player(h); second.setYRot(0); second.setXRot(0); packet(second,Action.RIGHT_CLICK);
        h.assertTrue(!peaceful.hasEffect(ModEffects.SEVEN_SEAS_PRISON),"Prison controlled a peaceful animal");
        h.assertTrue(cooldown(second,"seven_seas_control",false)==0,"Rejected animal spent cooldown");
        peaceful.discard(); second.discard(); p.discard(); h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=100)
    public static void auraPersistsAfterWeaponChangeAndDoesNotStack(GameTestHelper h) {
        var a = player(h); var b = player(h); var recipient = player(h);
        a.setPos(a.position().add(1,0,0)); b.setPos(b.position().add(-1,0,0));
        var board = h.getLevel().getScoreboard(); var team = board.addPlayerTeam("buyan_qa_"+UUID.randomUUID().toString().substring(0,8));
        for (var p : new ServerPlayer[]{a,b,recipient}) board.addPlayerToTeam(p.getScoreboardName(),team);
        packet(a, Action.SHIFT_RIGHT_CLICK); packet(b, Action.SHIFT_RIGHT_CLICK);
        a.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
        b.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
        recipient.setHealth(1); recipient.heal(8);
        h.assertTrue(Math.abs(recipient.getHealth()-11.4F)<.002,"Auras stack or disappear on weapon swap");
        recipient.setHealth(1);
        h.runAfterDelay(59,()->h.assertTrue(Math.abs(recipient.getHealth()-1)<.002,"Aura pulsed before 60 ticks"));
        h.runAfterDelay(61,()->{
            h.assertTrue(Math.abs(recipient.getHealth()-2.3F)<.002,"Pulse duplicated or disappeared on weapon swap, health="+recipient.getHealth()+", now="+h.getLevel().getGameTime()+", next="+PathData.data(a).getLong("SevenSeasAuraNext"));
            a.discard(); b.discard(); recipient.discard(); board.removePlayerTeam(team); h.succeed();
        });
    }
    @GameTest(template="empty", timeoutTicks=60)
    public static void normalMeleeNeverDamages(GameTestHelper h) {
        var p=player(h); var zombie=EntityType.ZOMBIE.create(h.getLevel()); zombie.setNoAi(true);
        zombie.moveTo(p.position().add(0,0,1)); h.getLevel().addFreshEntity(zombie);
        float before=zombie.getHealth(); p.attack(zombie);
        h.assertTrue(zombie.getHealth()==before,"Ordinary attack with support staff dealt damage");
        zombie.discard(); p.discard(); h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=80)
    public static void crownNativePlayerSaveLoadPreservesHealth(GameTestHelper h) {
        var p=player(h); crown(p,true);
        h.runAfterDelay(2,()->{
            p.setHealth(p.getMaxHealth()-.25F); float expected=p.getHealth(),maximum=p.getMaxHealth();
            var tag=p.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            var restored=detachedPlayer(h); restored.load(tag);
            h.assertTrue(Math.abs(restored.getMaxHealth()-maximum)<.001,"Permanent crown maximum not loaded");
            h.assertTrue(Math.abs(restored.getHealth()-expected)<.001,"Native load clamped saved crown health");
            restored.discard(); p.discard(); h.succeed();
        });
    }
    @GameTest(template="empty", timeoutTicks=60)
    public static void respawnSafetyRejectsFluidAtBodyEdge(GameTestHelper h) throws Exception {
        var p=player(h); var feet=h.absolutePos(new BlockPos(3,2,3));
        h.getLevel().setBlock(feet.below(),Blocks.STONE.defaultBlockState(),3);
        h.getLevel().setBlock(feet,Blocks.AIR.defaultBlockState(),3);
        h.getLevel().setBlock(feet.above(),Blocks.AIR.defaultBlockState(),3);
        h.getLevel().setBlock(feet.east(),Blocks.WATER.defaultBlockState(),3);
        Vec3 target=new Vec3(feet.getX()+.9,feet.getY(),feet.getZ()+.5);
        var safe=BuyanGateTravel.class.getDeclaredMethod("safe",net.minecraft.server.level.ServerLevel.class,ServerPlayer.class,Vec3.class);
        safe.setAccessible(true);
        h.assertTrue(!(boolean)safe.invoke(null,h.getLevel(),p,target),"Body intersects adjacent water despite dry feet column");
        h.getLevel().setBlock(feet.east(),Blocks.LAVA.defaultBlockState(),3);
        h.assertTrue(!(boolean)safe.invoke(null,h.getLevel(),p,target),"Body intersects adjacent lava");
        h.getLevel().setBlock(feet.east(),Blocks.AIR.defaultBlockState(),3);
        h.assertTrue((boolean)safe.invoke(null,h.getLevel(),p,target),"Dry supported destination rejected");
        p.discard();h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=60)
    public static void handInPreflightDistinctTokensAndFreedSlots(GameTestHelper h) throws Exception {
        var p=player(h);p.getInventory().clearContent();
        var method=BuyanGateTravel.class.getDeclaredMethod("trophies");method.setAccessible(true);
        @SuppressWarnings("unchecked") var tokens=(java.util.List<net.minecraft.world.item.Item>)method.invoke(null);
        h.assertTrue(tokens.size()==9&&tokens.stream().distinct().count()==9,"Nine distinct trophy identities");
        for(int absent=0;absent<9;absent++){
            p.getInventory().clearContent();
            for(int i=0;i<9;i++)if(i!=absent)p.getInventory().setItem(i,new ItemStack(tokens.get(i),2));
            h.assertTrue(!BuyanGateTravel.canClaim(p),"Missing token accepted at index "+absent);
            for(int i=0;i<9;i++)if(i!=absent)h.assertTrue(p.getInventory().getItem(i).getCount()==2,"Failure consumed a token");
        }
        p.getInventory().clearContent();p.getInventory().setItem(0,new ItemStack(tokens.getFirst(),9));
        h.assertTrue(!BuyanGateTravel.canClaim(p)&&p.getInventory().getItem(0).getCount()==9,"Nine identical tokens accepted/consumed");
        for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));
        for(int i=0;i<9;i++)p.getInventory().setItem(i,new ItemStack(tokens.get(i),2));
        h.assertTrue(!BuyanGateTravel.canClaim(p),"Full inventory accepted without three reward slots");
        for(int i=0;i<9;i++)h.assertTrue(p.getInventory().getItem(i).getCount()==2,"Capacity failure consumed tokens");
        for(int i=0;i<3;i++)p.getInventory().setItem(i,new ItemStack(tokens.get(i)));
        h.assertTrue(BuyanGateTravel.canClaim(p),"Slots freed by consumed trophies were ignored");
        for(int i=0;i<3;i++)h.assertTrue(p.getInventory().getItem(i).getCount()==1,"Preflight consumed tokens");
        p.discard();h.succeed();
    }
    private static BlockPos plaza(GameTestHelper h) {
        BlockPos origin=h.absolutePos(new BlockPos(23,2,23));
        for(int x=-16;x<=16;x++)for(int z=-16;z<=16;z++)if(BuyanGateTemple.inside(x,z))
            h.getLevel().setBlock(origin.offset(x,0,z),BuyanGateTemple.plaza(x,z),2);
        return origin;
    }
    @GameTest(template="empty", timeoutTicks=100)
    public static void templeBuildWritesNativeBlueprint(GameTestHelper h) {
        var origin=plaza(h);
        var error=BuyanGateTemple.placeAt(h.getLevel(),origin);
        h.assertTrue(error==null,"Clear plaza rejected: "+error);
        var blueprint=BuyanGateTemple.blueprint();
        for(var e:blueprint.entrySet())h.assertTrue(h.getLevel().getBlockState(origin.offset(e.getKey())).equals(e.getValue()),"Native temple differs at "+e.getKey());
        h.assertTrue(BuyanGateTemple.placeAt(h.getLevel(),origin)!=null,"Existing temple rebuilt");
        for(var e:blueprint.entrySet())h.assertTrue(h.getLevel().getBlockState(origin.offset(e.getKey())).equals(e.getValue()),"Rejected rebuild changed blocks");
        h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=100)
    public static void templeOccupiedInteriorFailsWithoutWrites(GameTestHelper h) {
        var origin=plaza(h);var obstacle=origin.offset(0,12,0);
        h.getLevel().setBlock(obstacle,Blocks.CHEST.defaultBlockState(),2);
        h.assertTrue(BuyanGateTemple.placeAt(h.getLevel(),origin)!=null,"Occupied interior accepted");
        h.assertTrue(h.getLevel().getBlockState(obstacle).is(Blocks.CHEST),"Failure removed obstacle");
        for(int x=-16;x<=16;x++)for(int z=-16;z<=16;z++)if(BuyanGateTemple.inside(x,z)) {
            h.assertTrue(h.getLevel().getBlockState(origin.offset(x,0,z)).equals(BuyanGateTemple.plaza(x,z)),"Failure changed plaza");
            for(int y=1;y<=33;y++)if(!origin.offset(x,y,z).equals(obstacle))
                h.assertTrue(h.getLevel().getBlockState(origin.offset(x,y,z)).isAir(),"Failure partially placed temple at "+origin.offset(x,y,z)+" block="+h.getLevel().getBlockState(origin.offset(x,y,z)));
        }
        h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=60)
    public static void remoteHandInCannotConsumeTrophies(GameTestHelper h) throws Exception {
        var p=player(h);p.getInventory().clearContent();
        var method=BuyanGateTravel.class.getDeclaredMethod("trophies");method.setAccessible(true);
        @SuppressWarnings("unchecked") var tokens=(java.util.List<net.minecraft.world.item.Item>)method.invoke(null);
        for(int i=0;i<9;i++)p.getInventory().setItem(i,new ItemStack(tokens.get(i),2));
        h.assertTrue(BuyanGateTemple.submitOrders(p.createCommandSourceStack())==0,"Hand-in without nearby prince accepted");
        for(int i=0;i<9;i++)h.assertTrue(p.getInventory().getItem(i).getCount()==2,"Remote failure consumed trophy");
        p.discard();h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=60)
    public static void stonePersistentCooldownRejectsReplacementAndNativeReload(GameTestHelper h) {
        var p=player(h);long ready=h.getLevel().getGameTime()+600;
        PathData.data(p).putLong("BuyanReturnStoneReady",ready);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ModItems.BUYAN_RETURN_STONE.get()));
        var before=p.position();var result=p.getMainHandItem().getItem().use(h.getLevel(),p,InteractionHand.MAIN_HAND);
        h.assertTrue(result.getResult()==net.minecraft.world.InteractionResult.FAIL&&p.position().equals(before),"Persistent cooldown allowed stone use");
        p.getCooldowns().removeCooldown(ModItems.BUYAN_RETURN_STONE.get());
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ModItems.BUYAN_RETURN_STONE.get()));
        h.assertTrue(p.getMainHandItem().getItem().use(h.getLevel(),p,InteractionHand.MAIN_HAND).getResult()==net.minecraft.world.InteractionResult.FAIL,"Replacement bypassed ledger");
        var tag=p.saveWithoutId(new net.minecraft.nbt.CompoundTag());var restored=detachedPlayer(h);restored.load(tag);
        restored.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ModItems.BUYAN_RETURN_STONE.get()));
        h.assertTrue(PathData.data(restored).getLong("BuyanReturnStoneReady")==ready,"Native save/load lost stone deadline");
        h.assertTrue(restored.getMainHandItem().getItem().use(h.getLevel(),restored,InteractionHand.MAIN_HAND).getResult()==net.minecraft.world.InteractionResult.FAIL,"Native reload bypassed deadline");
        restored.discard();p.discard();h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=100)
    public static void crownWaterBreathingSwimAndPotionCoexist(GameTestHelper h) {
        var p=player(h);crown(p,true);
        var at=p.blockPosition();
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)for(int y=0;y<3;y++)h.getLevel().setBlock(at.offset(x,y,z),Blocks.WATER.defaultBlockState(),2);
        p.setAirSupply(3);
        h.runAfterDelay(5,()->{
            h.assertTrue(p.getAirSupply()>=p.getMaxAirSupply()-1,"Crown did not replenish underwater air");
            h.assertTrue(Math.abs(p.getAttributeValue(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED)-1.2)<.001,"Crown swim multiplier");
            h.assertTrue(p.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION),"Crown underwater vision absent");
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION,1200,0));
            crown(p,false);
            h.runAfterDelay(3,()->{
                h.assertTrue(p.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION)&&p.getEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION).getDuration()>1000,"Removing crown removed potion vision");
                h.assertTrue(Math.abs(p.getAttributeValue(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED)-1)<.001,"Swim bonus survived removal");
                p.discard();h.succeed();
            });
        });
    }

    private static void leaveThroughNativeReturn(ServerPlayer p) throws Exception {
        var state=java.util.Arrays.stream(BuyanGateTravel.class.getDeclaredClasses()).filter(c->c.getSimpleName().equals("State")).findFirst().orElseThrow();
        var get=state.getDeclaredMethod("get",net.minecraft.server.level.ServerLevel.class);get.setAccessible(true);
        var leave=BuyanGateTravel.class.getDeclaredMethod("leave",ServerPlayer.class,BuyanState.Site.class,state);leave.setAccessible(true);
        leave.invoke(null,p,null,get.invoke(null,p.server.overworld()));
    }
    @GameTest(template="empty", timeoutTicks=100)
    public static void gateReturnUsesNativeBedRespawn(GameTestHelper h) throws Exception {
        var p=player(h);var bed=h.absolutePos(new BlockPos(25,2,25));
        for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)h.getLevel().setBlock(bed.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
        var foot=Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING,net.minecraft.core.Direction.SOUTH);
        h.getLevel().setBlock(bed,foot,2);
        h.getLevel().setBlock(bed.south(),foot.setValue(net.minecraft.world.level.block.BedBlock.PART,net.minecraft.world.level.block.state.properties.BedPart.HEAD),2);
        p.setRespawnPosition(net.minecraft.world.level.Level.OVERWORLD,bed.south(),0,false,false);
        leaveThroughNativeReturn(p);
        h.assertTrue(p.blockPosition().distSqr(bed)<25,"Return did not use bed spawn");
        h.assertTrue(h.getLevel().getBlockState(bed).is(Blocks.RED_BED)&&h.getLevel().getBlockState(bed.south()).is(Blocks.RED_BED),"Return destroyed bed");
        h.assertTrue(h.getLevel().noCollision(p)&&!h.getLevel().containsAnyLiquid(p.getBoundingBox()),"Bed return unsafe");
        h.assertTrue(p.fallDistance==0&&p.getDeltaMovement().lengthSqr()==0,"Return retained falling motion");
        p.discard();h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=100)
    public static void gateReturnUsesAnchorWithoutConsumingCharge(GameTestHelper h) throws Exception {
        var p=player(h);var nether=p.server.getLevel(net.minecraft.world.level.Level.NETHER);
        h.assertTrue(nether!=null,"Native test server has no Nether level");
        var anchor=new BlockPos(h.absolutePos(BlockPos.ZERO).getX(),80,h.absolutePos(BlockPos.ZERO).getZ());
        for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)for(int y=-1;y<5;y++)
            nether.setBlock(anchor.offset(x,y,z),(y==-1?Blocks.STONE:Blocks.AIR).defaultBlockState(),2);
        nether.setBlock(anchor,Blocks.RESPAWN_ANCHOR.defaultBlockState().setValue(net.minecraft.world.level.block.RespawnAnchorBlock.CHARGE,4),2);
        p.setRespawnPosition(net.minecraft.world.level.Level.NETHER,anchor,0,false,false);
        leaveThroughNativeReturn(p);
        h.assertTrue(p.serverLevel()==nether&&p.blockPosition().distSqr(anchor)<25,"Return did not use charged Nether anchor");
        h.assertTrue(nether.getBlockState(anchor).getValue(net.minecraft.world.level.block.RespawnAnchorBlock.CHARGE)==4,"Return consumed anchor charge");
        h.assertTrue(nether.noCollision(p)&&!nether.containsAnyLiquid(p.getBoundingBox()),"Anchor return unsafe");
        p.discard();h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=80)
    public static void susceptibleMarineBossReceivesShortControlWithoutDamage(GameTestHelper h) {
        var p=player(h);p.setYRot(0);p.setXRot(0);
        var boss=org.slavicmyths.marine.PharaohkaContent.LEADER.get().create(h.getLevel());
        boss.setNoAi(true);boss.setNoGravity(true);boss.moveTo(p.position().add(0,0,8));h.getLevel().addFreshEntity(boss);
        float hp=boss.getHealth();packet(p,Action.RIGHT_CLICK);packet(p,Action.SHIFT_LEFT_CLICK);
        h.assertTrue(boss.hasEffect(ModEffects.SEVEN_SEAS_PRISON)&&boss.getEffect(ModEffects.SEVEN_SEAS_PRISON).getDuration()==40,"Susceptible boss prison must last 40 ticks");
        h.assertTrue(boss.hasEffect(ModEffects.SEVEN_SEAS_SLOW)&&boss.getEffect(ModEffects.SEVEN_SEAS_SLOW).getAmplifier()==0&&boss.getEffect(ModEffects.SEVEN_SEAS_SLOW).getDuration()==160,"Susceptible boss tide must be 30% for 160 ticks");
        h.assertTrue(boss.getHealth()==hp,"Boss control dealt damage");boss.discard();p.discard();h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=80)
    public static void prisonRangeAndTideWidthRejectOutsideTargets(GameTestHelper h) {
        var p=player(h);p.setYRot(0);p.setXRot(0);
        var far=EntityType.ZOMBIE.create(h.getLevel());far.setNoAi(true);far.moveTo(p.position().add(0,0,22));h.getLevel().addFreshEntity(far);
        packet(p,Action.RIGHT_CLICK);h.assertTrue(!far.hasEffect(ModEffects.SEVEN_SEAS_PRISON)&&cooldown(p,"seven_seas_control",false)==0,"Prison exceeded 20 blocks");far.discard();
        var inside=EntityType.ZOMBIE.create(h.getLevel());inside.setNoAi(true);inside.moveTo(p.position().add(3.5,0,10));h.getLevel().addFreshEntity(inside);
        var outside=EntityType.ZOMBIE.create(h.getLevel());outside.setNoAi(true);outside.moveTo(p.position().add(4.5,0,10));h.getLevel().addFreshEntity(outside);
        packet(p,Action.SHIFT_LEFT_CLICK);
        h.assertTrue(inside.hasEffect(ModEffects.SEVEN_SEAS_SLOW)&&!outside.hasEffect(ModEffects.SEVEN_SEAS_SLOW),"Tide eight-block width violated");inside.discard();outside.discard();p.discard();h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=80)
    public static void staffCannotControlOrDamageAnotherPlayer(GameTestHelper h) {
        var p=player(h);var ally=player(h);ally.moveTo(p.position().add(0,0,4));p.setYRot(0);p.setXRot(0);
        float hp=ally.getHealth();packet(p,Action.RIGHT_CLICK);packet(p,Action.SHIFT_LEFT_CLICK);p.attack(ally);
        h.assertTrue(!ally.hasEffect(ModEffects.SEVEN_SEAS_PRISON)&&!ally.hasEffect(ModEffects.SEVEN_SEAS_SLOW)&&ally.getHealth()==hp,"Support staff harmed or controlled another player");
        ally.discard();p.discard();h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=80)
    public static void stoneDeadlineSurvivesActualDeathAndNativeClone(GameTestHelper h) {
        var p=player(h);long ready=h.getLevel().getGameTime()+600;PathData.data(p).putLong("BuyanReturnStoneReady",ready);
        p.hurt(p.damageSources().genericKill(),Float.MAX_VALUE);h.assertTrue(!p.isAlive(),"Test player did not die through native damage");
        var replacement=detachedPlayer(h);replacement.setUUID(p.getUUID());replacement.restoreFrom(p,false);
        replacement.setHealth(replacement.getMaxHealth());replacement.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ModItems.BUYAN_RETURN_STONE.get()));
        h.assertTrue(PathData.data(replacement).getLong("BuyanReturnStoneReady")==ready,"Death/clone reset stone deadline");
        h.assertTrue(replacement.getMainHandItem().getItem().use(h.getLevel(),replacement,InteractionHand.MAIN_HAND).getResult()==net.minecraft.world.InteractionResult.FAIL,"Death/clone bypassed stone deadline");
        replacement.discard();p.discard();h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=200)
    public static void cityReservationRejectsProtectedConstructionBeforeTerrain(GameTestHelper h) {
        var world=h.getLevel();var site=new BuyanState.Site(0,0,350,63);var layout=BuyanCityPlan.calculate(world,site);
        var at=new BlockPos(layout.centerX(),layout.centerY(),layout.centerZ());
        h.assertTrue(BuyanCityPlan.siteAvailable(world,site),"Empty future city reservation rejected");
        var original=world.getBlockState(at);world.setBlock(at,Blocks.COBBLED_DEEPSLATE.defaultBlockState(),2);
        h.assertTrue(!BuyanCityPlan.siteAvailable(world,site)&&world.getBlockState(at).is(Blocks.COBBLED_DEEPSLATE),"Protected masonry accepted or overwritten during reservation");
        world.setBlock(at,Blocks.CHEST.defaultBlockState(),2);
        h.assertTrue(!BuyanCityPlan.siteAvailable(world,site)&&world.getBlockEntity(at)!=null,"Protected container accepted or overwritten during reservation");
        world.setBlock(at,original,2);h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=80)
    public static void crownAddsTenPercentNativeAquaticDamage(GameTestHelper h) {
        var p=player(h);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
        var plain=EntityType.DROWNED.create(h.getLevel());plain.setNoAi(true);plain.moveTo(p.position().add(0,0,6));h.getLevel().addFreshEntity(plain);
        float hp=plain.getHealth();plain.hurt(p.damageSources().playerAttack(p),4);float baseline=hp-plain.getHealth();plain.discard();crown(p,true);
        h.runAfterDelay(2,()->{
            var target=EntityType.DROWNED.create(h.getLevel());target.setNoAi(true);target.moveTo(p.position().add(0,0,6));h.getLevel().addFreshEntity(target);
            float before=target.getHealth();target.hurt(p.damageSources().playerAttack(p),4);
            h.assertTrue(baseline>0&&Math.abs((before-target.getHealth())-baseline*1.1F)<.002,"Crown native aquatic damage must increase ten percent");target.discard();p.discard();h.succeed();
        });
    }
    @GameTest(template="empty", timeoutTicks=80)
    public static void crownClearsAndPreventsRealAbyssPressure(GameTestHelper h) throws Exception {
        var p=player(h);var boss=org.slavicmyths.marine.forbiddencity.MorCityContent.LORD.get().create(h.getLevel());boss.setNoAi(true);boss.moveTo(p.position().add(0,0,8));h.getLevel().addFreshEntity(boss);
        var field=boss.getClass().getDeclaredField("pressure");field.setAccessible(true);var pressure=field.get(boss);
        var add=pressure.getClass().getDeclaredMethod("add",net.minecraft.world.entity.player.Player.class,int.class);add.setAccessible(true);
        var states=pressure.getClass().getDeclaredField("states");states.setAccessible(true);add.invoke(pressure,p,80);
        var state=((java.util.Map<?,?>)states.get(pressure)).get(p.getUUID());h.assertTrue(state!=null,"Pressure baseline not attached");
        var value=state.getClass().getDeclaredField("pressure");value.setAccessible(true);h.assertTrue(value.getInt(state)==80,"Pressure baseline did not accumulate");
        crown(p,true);add.invoke(pressure,p,80);h.assertTrue(value.getInt(state)==0,"Crown did not clear accumulated pressure");add.invoke(pressure,p,80);h.assertTrue(value.getInt(state)==0,"Crown allowed new pressure");boss.discard();p.discard();h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=80)
    public static void auraSharesAreaCooldownWithIceAndFireStaffs(GameTestHelper h) {
        var p=player(h);long now=h.getLevel().getGameTime();packet(p,Action.SHIFT_RIGHT_CLICK);
        h.assertTrue(cooldown(p,IndependentWeaponCooldowns.HEALING_STAFF,true)==now+900,"Aura area cooldown");
        var items=java.util.List.of(ModItems.ICE_HEALING_STAFF.get(),ModItems.FIRE_HEALING_STAFF.get());
        for(int i=0;i<items.size();i++){
            final int index=i;
            h.runAfterDelay(3+3*i,()->{
                p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(items.get(index)));packet(p,Action.SHIFT_RIGHT_CLICK);
                h.assertTrue(!PathData.data(p).contains(org.slavicmyths.desert.HealingStaffItem.AREA),"Other healing staff bypassed aura area cooldown");
                h.assertTrue(cooldown(p,IndependentWeaponCooldowns.HEALING_STAFF,true)==now+900,"Other staff overwrote shared deadline");
                if(index==items.size()-1){p.discard();h.succeed();}
            });
        }
    }

    @GameTest(template="empty", timeoutTicks=80)
    public static void princeProgressMessagesCoverZeroThroughNine(GameTestHelper h) throws Exception {
        var p=player(h);p.getInventory().clearContent();var method=BuyanGateTravel.class.getDeclaredMethod("trophies");method.setAccessible(true);
        @SuppressWarnings("unchecked") var all=(java.util.List<net.minecraft.world.item.Item>)method.invoke(null);
        var listener=(Listener)p.connection;
        for(int count=0;count<=9;count++){
            if(count>0)p.getInventory().setItem(count-1,new ItemStack(all.get(count-1)));
            listener.messages.clear();BuyanGateTravel.describeOrders(p);
            var progress=listener.messages.stream().map(net.minecraft.network.chat.Component::getContents).filter(c->c instanceof net.minecraft.network.chat.contents.TranslatableContents t&&t.getKey().equals("buyan.final.progress")).map(c->(net.minecraft.network.chat.contents.TranslatableContents)c).findFirst().orElseThrow();
            h.assertTrue(progress.getArgs().length==2&&progress.getArgs()[0].equals(count)&&progress.getArgs()[1].equals(9),"Incorrect real progress message at "+count);
        }
        p.discard();h.succeed();
    }

    private static Object helmsmanCombat(net.minecraft.world.entity.LivingEntity boss)throws Exception{
        var field=boss.getClass().getDeclaredField("combat");field.setAccessible(true);return field.get(boss);
    }
    private static void beginHelmsman(Object combat,net.minecraft.world.entity.LivingEntity target,String skill)throws Exception{
        var kind=Class.forName("org.slavicmyths.marine.cursedship.boss.HelmsmanSkill");
        @SuppressWarnings({"rawtypes","unchecked"}) var value=Enum.valueOf((Class)kind,skill);
        var begin=combat.getClass().getDeclaredMethod("begin",kind,net.minecraft.world.entity.LivingEntity.class,org.slavicmyths.ships.FirstShipEntity.class);begin.setAccessible(true);begin.invoke(combat,value,target,null);
    }
    @GameTest(template="empty", timeoutTicks=160)
    public static void crownRejectsEntireDeadSeaCurseButNotOrdinaryVortex(GameTestHelper h)throws Exception{
        var normal=player(h);var crowned=player(h);crowned.moveTo(normal.position().add(2,0,0));crown(crowned,true);
        var boss=org.slavicmyths.marine.cursedship.boss.HelmsmenContent.NAVIGATOR.get().create(h.getLevel());boss.setNoAi(true);boss.moveTo(normal.position().add(0,0,8));h.getLevel().addFreshEntity(boss);
        h.runAfterDelay(65,()->{try{
        var combat=helmsmanCombat(boss);beginHelmsman(combat,normal,"DEAD_SEA");normal.moveTo(normal.position().add(1,0,0));
        var age=combat.getClass().getDeclaredField("age");age.setAccessible(true);age.setInt(combat,30);
        var execute=combat.getClass().getDeclaredMethod("execute",net.minecraft.server.level.ServerLevel.class,org.slavicmyths.ships.FirstShipEntity.class,net.minecraft.world.entity.LivingEntity.class);execute.setAccessible(true);
        float plainHp=normal.getHealth(),crownHp=crowned.getHealth();execute.invoke(combat,h.getLevel(),null,normal);
        h.assertTrue(normal.getHealth()<plainHp&&normal.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN),"Real Dead Sea curse baseline did not execute");
        h.assertTrue(crowned.getHealth()==crownHp&&!crowned.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN)&&crowned.getDeltaMovement().lengthSqr()==0,"Crown allowed curse damage, slow or pull");
        beginHelmsman(combat,normal,"VORTEX");age.setInt(combat,30);execute.invoke(combat,h.getLevel(),null,normal);
        h.assertTrue(crowned.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN),"Crown incorrectly grants immunity to ordinary vortex");boss.discard();normal.discard();crowned.discard();h.succeed();
        }catch(Exception failure){throw new RuntimeException(failure);}});
    }
    @GameTest(template="empty", timeoutTicks=80)
    public static void staffRejectsControlImmuneCreature(GameTestHelper h){
        var p=player(h);p.setYRot(0);p.setXRot(0);
        var type=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","winter_owl"));
        var target=(net.minecraft.world.entity.LivingEntity)type.create(h.getLevel());if(target instanceof net.minecraft.world.entity.Mob mob)mob.setNoAi(true);
        target.moveTo(p.position().add(0,0,8));h.getLevel().addFreshEntity(target);
        h.assertTrue(target.getType().is(org.slavicmyths.combat.CombatTargeting.CONTROL_IMMUNE),"Fixture creature missing actual control-immunity tag");float hp=target.getHealth();
        packet(p,Action.RIGHT_CLICK);packet(p,Action.SHIFT_LEFT_CLICK);
        h.assertTrue(!target.hasEffect(ModEffects.SEVEN_SEAS_PRISON)&&!target.hasEffect(ModEffects.SEVEN_SEAS_SLOW)&&target.getHealth()==hp,"Support staff controlled or damaged protected creature");target.discard();p.discard();h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=100)
    public static void susceptibleBossScriptContinuesDuringPrison(GameTestHelper h)throws Exception{
        var p=player(h);p.setYRot(0);p.setXRot(0);
        var boss=org.slavicmyths.marine.cursedship.boss.HelmsmenContent.NAVIGATOR.get().create(h.getLevel());boss.moveTo(p.position().add(0,0,8));boss.setTarget(p);h.getLevel().addFreshEntity(boss);
        var combat=helmsmanCombat(boss);beginHelmsman(combat,p,"SOULS");packet(p,Action.RIGHT_CLICK);
        h.assertTrue(boss.hasEffect(ModEffects.SEVEN_SEAS_PRISON),"Prison missed scripted susceptible boss");
        var age=combat.getClass().getDeclaredField("age");age.setAccessible(true);var skill=combat.getClass().getDeclaredField("skill");skill.setAccessible(true);
        h.runAfterDelay(3,()->{
            try{h.assertTrue(age.getInt(combat)>=2&&skill.get(combat).toString().equals("SOULS")&&!boss.isNoAi(),"Prison froze or replaced boss script");}catch(IllegalAccessException e){throw new RuntimeException(e);}
            boss.discard();p.discard();h.succeed();
        });
    }

    private static void assertWorldSpawnReturn(GameTestHelper h,ServerPlayer p,String reason){
        var spawn=h.getLevel().getSharedSpawnPos();
        h.assertTrue(p.serverLevel()==h.getLevel()&&Math.hypot(p.getX()-spawn.getX(),p.getZ()-spawn.getZ())<32,reason);
        h.assertTrue(h.getLevel().noCollision(p)&&!h.getLevel().containsAnyLiquid(p.getBoundingBox())&&p.fallDistance==0,"Fallback spawn is unsafe");
    }
    @GameTest(template="empty", timeoutTicks=100)
    public static void destroyedBedFallsBackToWorldSpawn(GameTestHelper h)throws Exception{
        var p=player(h);var bed=h.absolutePos(new BlockPos(25,2,25));
        h.getLevel().setBlock(bed,Blocks.AIR.defaultBlockState(),2);h.getLevel().setBlock(bed.south(),Blocks.AIR.defaultBlockState(),2);
        p.setRespawnPosition(net.minecraft.world.level.Level.OVERWORLD,bed,0,false,false);leaveThroughNativeReturn(p);
        assertWorldSpawnReturn(h,p,"Destroyed bed did not fall back to world spawn");p.discard();h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=100)
    public static void blockedBedFallsBackWithoutSuffocation(GameTestHelper h)throws Exception{
        var p=player(h);var bed=h.absolutePos(new BlockPos(25,2,25));
        for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)for(int y=-1;y<5;y++)h.getLevel().setBlock(bed.offset(x,y,z),Blocks.STONE.defaultBlockState(),2);
        var foot=Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING,net.minecraft.core.Direction.SOUTH);
        h.getLevel().setBlock(bed,foot,2);h.getLevel().setBlock(bed.south(),foot.setValue(net.minecraft.world.level.block.BedBlock.PART,net.minecraft.world.level.block.state.properties.BedPart.HEAD),2);
        p.setRespawnPosition(net.minecraft.world.level.Level.OVERWORLD,bed.south(),0,false,false);leaveThroughNativeReturn(p);
        assertWorldSpawnReturn(h,p,"Blocked bed did not fall back to world spawn");h.assertTrue(h.getLevel().getBlockState(bed).is(Blocks.RED_BED),"Fallback destroyed blocked bed");p.discard();h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=80)
    public static void crownCoexistsWithFullMarineArmorCharmAndPotion(GameTestHelper h){
        var p=player(h);var armor=org.slavicmyths.content.armor.marine.MarineArmor.HELMET.get();
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(armor));
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST,new ItemStack(org.slavicmyths.content.armor.marine.MarineArmor.CHESTPLATE.get()));
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS,new ItemStack(org.slavicmyths.content.armor.marine.MarineArmor.LEGGINGS.get()));
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET,new ItemStack(org.slavicmyths.content.armor.marine.MarineArmor.BOOTS.get()));
        var charm=CuriosApi.getCuriosInventory(p).orElseThrow().getCurios().get("charm");
        h.assertTrue(charm!=null,"Missing native charm slot");charm.getStacks().setStackInSlot(0,new ItemStack(MarineAccessories.ZHELVA_AMULET.get()));
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION,2400));
        h.runAfterDelay(3,()->{
            float base=p.getMaxHealth();double baseArmor=p.getAttributeValue(Attributes.ARMOR);
            h.assertTrue(Math.abs(base-36)<.001,"Marine full set +16 health missing");
            h.assertTrue(p.getAttribute(Attributes.ARMOR).getModifier(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","zhelva_amulet_armor"))!=null,"Other accessory not active");
            crown(p,true);h.runAfterDelay(3,()->{
                h.assertTrue(Math.abs(p.getMaxHealth()-base*1.15)<.001,"Crown conflicts with marine set health");
                h.assertTrue(p.getAttributeValue(Attributes.ARMOR)==baseArmor&&p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(armor),"Crown replaced armor or charm bonus");
                crown(p,false);h.runAfterDelay(3,()->{
                    h.assertTrue(Math.abs(p.getMaxHealth()-base)<.001&&p.getAttributeValue(Attributes.ARMOR)==baseArmor,"Crown removal changed other equipment modifiers");
                    h.assertTrue(p.getEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION).getDuration()>2300,"Crown removed potion");p.discard();h.succeed();
                });
            });
        });
    }

}
