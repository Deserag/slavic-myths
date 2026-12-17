package org.slavicmyths.verify.safety;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.GameRules;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.slavicmyths.combat.WeaponInputHandler.Action;
import org.slavicmyths.content.weapons.end.EndWeaponSpec;
import org.slavicmyths.content.weapons.steppe.SteppeWeaponSpec;
import org.slavicmyths.content.weapons.steppe.SteppeWeapons;

/** Isolated actual client key-mapping -> router -> server -> effect -> rendered frames. */
@EventBusSubscriber(modid="ship_client_safety", value=Dist.CLIENT)
public final class WeaponSkillVisualCapture {
    private record Scene(String name, String item, Action action, String effect) {}
    private static final List<Scene> SCENES = List.of(
            new Scene("choir-left", "end_sphere_choir", Action.LEFT_CLICK, "resistance"),
            new Scene("choir-right", "end_sphere_choir", Action.RIGHT_CLICK, "cleanse"),
            new Scene("choir-shift-left", "end_sphere_choir", Action.SHIFT_LEFT_CLICK, "speed"),
            new Scene("choir-shift-right", "end_sphere_choir", Action.SHIFT_RIGHT_CLICK, "strength"),
            new Scene("chalice-left", "end_living_star_chalice", Action.LEFT_CLICK, "heal"),
            new Scene("blade-shift-right", "skarapeya_blade", Action.SHIFT_RIGHT_CLICK, "split"),
            new Scene("kladenets-left", "end_kladenets", Action.LEFT_CLICK, "damage62"),
            new Scene("kladenets-right", "end_kladenets", Action.RIGHT_CLICK, "damage82"),
            new Scene("kladenets-shift-left", "end_kladenets", Action.SHIFT_LEFT_CLICK, "damage72heal"),
            new Scene("kladenets-shift-right", "end_kladenets", Action.SHIFT_RIGHT_CLICK, "damage150"));
    private static final Path OUTPUT = Path.of("skill-frames");
    private static boolean requested, finished;
    private static int sceneIndex, phase, age, captured, frameIndex;
    private static String pendingFrame;
    private static CameraType pendingCamera;
    private static long progress = System.nanoTime();
    private static volatile boolean prepared, serverShift;
    private static volatile String proof, failure;
    private static volatile boolean probePending;
    private static net.minecraft.world.entity.monster.Pillager target; // server thread only
    private static String hudProof;

    private static boolean enabled() {
        return Boolean.getBoolean("slavicmyths.weaponSkillVisual") && !finished;
    }
    private static void require(boolean valid, String message) {
        if (!valid) throw new IllegalStateException(message);
    }
    private static String itemId(ItemStack s) {
        return BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
    }
    private static boolean same(ItemStack s, Scene scene) {
        return itemId(s).equals("slavicmyths:" + scene.item());
    }
    private static void release(Minecraft mc) {
        mc.options.keyAttack.setDown(false);
        mc.options.keyUse.setDown(false);
        mc.options.keyShift.setDown(false);
    }
    private static void prepare(Minecraft mc, Scene scene) throws Exception {
        release(mc);
        prepared = false; serverShift = false; proof = null; probePending = false;
        frameIndex = 0; hudProof = null;
        var dir = OUTPUT.resolve(scene.name());
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("states.tsv"),
                "frame\titem\tcamera\ttick\thealth\twear\tshift\tswing\tsplit\n");
        var server = mc.getSingleplayerServer();
        var uuid = mc.player.getUUID();
        server.execute(() -> {
            try {
                var p = server.getPlayerList().getPlayer(uuid);
                require(p != null, "Integrated server player unavailable");
                var w = p.serverLevel();
                w.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
                w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
                w.getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false, server);
                w.setDayTime(6000);
                w.setWeatherParameters(12000, 0, false, false);
                p.setGameMode(GameType.SURVIVAL);
                p.stopUsingItem();
                p.getInventory().clearContent();
                p.getInventory().selected = 0;
                var item = BuiltInRegistries.ITEM.getOptional(
                        ResourceLocation.fromNamespaceAndPath("slavicmyths", scene.item())).orElseThrow();
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                p.removeAllEffects();
                if (target != null) { target.discard(); target = null; }
                p.setYRot(0); p.setXRot(0);
                p.setHealth(scene.effect().equals("heal") || scene.effect().equals("damage72heal") ? 8 : p.getMaxHealth());
                if (scene.item().equals("end_kladenets")) {
                    target = net.minecraft.world.entity.EntityType.PILLAGER.create(w);
                    require(target != null, "Kladenets target unavailable");
                    target.moveTo(p.getX(), p.getY(), p.getZ()+3, 0, 0);
                    target.setNoAi(true); target.setNoGravity(true); target.setPersistenceRequired();
                    target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000);
                    target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);
                    target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
                    target.setHealth(scene.effect().equals("damage150") ? 200 : 1000);
                    require(w.addFreshEntity(target), "Kladenets target spawn failed");
                }
                if (scene.effect().equals("cleanse"))
                    p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600, 0));
                require(deadline(p, scene) == 0, "Scene cooldown fixture already used: " + scene.name());
                p.containerMenu.broadcastChanges();
                prepared = true;
            } catch (Throwable ex) { failure = ex.toString(); }
        });
        mc.player.setYRot(0);
        mc.player.setXRot(0);
    }
    private static long deadline(ServerPlayer p, Scene scene) {
        if (scene.effect().equals("split"))
            return p.getPersistentData().getLong(SteppeWeaponSpec.SKARAPEYA_BLADE.cooldownKey(scene.action().spec()));
        var spec = endSpec(scene);
        return p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG)
                .getCompound("EndWeaponCooldowns").getLong(spec.key(scene.action()));
    }
    private static EndWeaponSpec endSpec(Scene scene) {
        return java.util.Arrays.stream(EndWeaponSpec.values()).filter(s->s.id().equals(scene.item())).findFirst().orElseThrow();
    }
    private static String deadlineKey(Scene scene) {
        return scene.effect().equals("split") ? SteppeWeaponSpec.SKARAPEYA_BLADE.cooldownKey(scene.action().spec()) : endSpec(scene).key(scene.action());
    }
    private static boolean targetHealth(float expected) {return target != null && target.isAlive() && Math.abs(target.getHealth()-expected)<.01;}
    private static boolean effect(ServerPlayer p, Scene scene) {
        return switch (scene.effect()) {
            case "resistance" -> p.hasEffect(MobEffects.DAMAGE_RESISTANCE)
                    && p.getEffect(MobEffects.DAMAGE_RESISTANCE).getAmplifier() == 1;
            case "cleanse" -> !p.hasEffect(MobEffects.WEAKNESS);
            case "speed" -> p.hasEffect(MobEffects.MOVEMENT_SPEED)
                    && p.getEffect(MobEffects.MOVEMENT_SPEED).getAmplifier() == 1;
            case "strength" -> p.hasEffect(MobEffects.DAMAGE_BOOST)
                    && p.getEffect(MobEffects.DAMAGE_BOOST).getAmplifier() == 1;
            case "heal" -> Math.abs(p.getHealth() - Math.min(20, p.getMaxHealth())) < .01;
            case "split" -> SteppeWeapons.split(p.getMainHandItem());
            case "damage62" -> targetHealth(938);
            case "damage82" -> targetHealth(918);
            case "damage72heal" -> targetHealth(928) && Math.abs(p.getHealth()-20)<.01;
            case "damage150" -> targetHealth(50);
            default -> false;
        };
    }
    private static void probe(Minecraft mc, Scene scene, boolean afterClick) {
        if (probePending || afterClick && proof != null) return;
        probePending = true;
        var server = mc.getSingleplayerServer();
        var uuid = mc.player.getUUID();
        server.execute(() -> {
            try {
                var p = server.getPlayerList().getPlayer(uuid);
                require(p != null, "Integrated server disconnected");
                serverShift = p.isShiftKeyDown() == scene.action().shifted();
                if (afterClick && same(p.getMainHandItem(), scene) && serverShift && effect(p, scene)) {
                    long now = p.serverLevel().getGameTime();
                    long until = deadline(p, scene);
                    if (until > now) {
                        proof = scene.name() + "\t" + scene.item() + "\t" + scene.action().name()
                                + "\t" + scene.effect() + "\t" + now + "\t" + until + "\t"
                                + p.getHealth() + "\t" + p.getMainHandItem().getDamageValue() + "\t"
                                + p.isShiftKeyDown() + "\t" + SteppeWeapons.split(p.getMainHandItem())
                                + "\t" + (target == null ? -1 : target.getHealth());
                    }
                }
            } catch (Throwable ex) { failure = ex.toString(); }
            finally { probePending = false; }
        });
    }
    private static void hudProbe(Minecraft mc, Scene scene) {
        if (hudProof != null || proof == null || !same(mc.player.getMainHandItem(),scene)) return;
        var stack=mc.player.getMainHandItem();
        boolean split=SteppeWeapons.split(stack);
        if(scene.effect().equals("split") && !split)return;
        var flags=new org.slavicmyths.content.weapons.WeaponHudCatalog.Flags(false,split,false,false);
        var hud=org.slavicmyths.content.weapons.WeaponHudCatalog.slots(scene.item(),flags);
        require(hud!=null && hud.size()==(scene.effect().equals("split")?3:4),"Wrong HUD count "+scene.name());
        String key=deadlineKey(scene), label=scene.action().spec().label;
        var slot=hud.stream().filter(s->s.label().equals(label)).findFirst().orElseThrow();
        require(slot.cooldown().keys().contains(key),"Wrong HUD deadline key "+scene.name());
        var tag=stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        long serverUntil=Long.parseLong(proof.split("\\t",-1)[5]), clientUntil=tag.getLong(key);
        if(clientUntil!=serverUntil)return;
        long now=mc.level.getGameTime();
        long remaining=slot.cooldown().remaining(tag::getLong,now,k->-1,k->-1);
        require(remaining==clientUntil-now,"HUD remaining mismatch "+scene.name());
        if(scene.item().equals("end_kladenets")) {
            for(var h:hud)require(mc.getResourceManager().getResource(ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/gui/weapon_skills/"+h.icon()+".png")).isPresent(),"Missing Kladenets icon "+h.icon());
        }
        hudProof=scene.name()+"\t"+hud.size()+"\t"+label+"\t"+key+"\t"+serverUntil+"\t"+clientUntil+"\t"+now+"\t"+remaining;
    }
    private static void frame(Minecraft mc, String name, CameraType view) {
        require(pendingFrame == null, "Frame already pending");
        mc.options.setCameraType(view);
        pendingCamera = view;
        pendingFrame = name;
    }
    private static boolean initialClientState(Minecraft mc, Scene scene) {
        if (!same(mc.player.getMainHandItem(), scene) || !mc.player.getOffhandItem().isEmpty()
                || mc.player.isUsingItem() || mc.player.swinging || mc.player.getAttackStrengthScale(0) < .999F)
            return false;
        return switch (scene.effect()) {
            case "cleanse" -> mc.player.hasEffect(MobEffects.WEAKNESS);
            case "heal" -> Math.abs(mc.player.getHealth() - 8) < .01;
            case "split" -> !SteppeWeapons.split(mc.player.getMainHandItem());
            case "resistance" -> !mc.player.hasEffect(MobEffects.DAMAGE_RESISTANCE);
            case "speed" -> !mc.player.hasEffect(MobEffects.MOVEMENT_SPEED);
            case "strength" -> !mc.player.hasEffect(MobEffects.DAMAGE_BOOST);
            case "damage62", "damage82", "damage150" -> mc.player.getMainHandItem().getDamageValue()==0;
            case "damage72heal" -> Math.abs(mc.player.getHealth()-8)<.01 && mc.player.getMainHandItem().getDamageValue()==0;
            default -> false;
        };
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (!enabled()) return;
        var mc = Minecraft.getInstance();
        try {
            require(Boolean.getBoolean("shipqa.isolated"), "Skill visual requires an isolated world");
            require(failure == null, failure);
            require(System.nanoTime() - progress < 180_000_000_000L, "Skill visual progress timeout");
            if (!requested) {
                if (mc.screen != null && mc.screen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")) {
                    mc.setScreen(new TitleScreen()); return;
                }
                if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
                requested = true; progress = System.nanoTime();
                mc.options.pauseOnLostFocus = false;
                mc.options.hideGui = false;
                mc.options.renderDistance().set(4);
                mc.options.simulationDistance().set(5);
                mc.options.enableVsync().set(false);
                mc.options.framerateLimit().set(60);
                mc.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE;
                Files.createDirectories(OUTPUT);
                mc.createWorldOpenFlows().createFreshLevel("WeaponSkillVisual-" + System.currentTimeMillis(),
                        new net.minecraft.world.level.LevelSettings("Isolated weapon skill QA", GameType.SURVIVAL,
                                false, net.minecraft.world.Difficulty.NORMAL, true, new GameRules(),
                                net.minecraft.world.level.WorldDataConfiguration.DEFAULT),
                        new net.minecraft.world.level.levelgen.WorldOptions(20261217L, false, false),
                        registry -> registry.registryOrThrow(net.minecraft.core.registries.Registries.WORLD_PRESET)
                                .getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.FLAT)
                                .value().createWorldDimensions(), mc.screen);
                return;
            }
            if (mc.player == null || mc.level == null || mc.screen != null || mc.getOverlay() != null
                    || mc.getSingleplayerServer() == null) return;
            if (sceneIndex == SCENES.size()) {
                release(mc);
                Files.writeString(Path.of("skill-visual-complete.txt"),
                        "checked=" + sceneIndex + " frames=" + captured + "\n");
                System.out.println("WEAPON_SKILL_VISUAL_COMPLETE checked=" + sceneIndex + " frames=" + captured);
                finished = true; mc.stop(); return;
            }
            Scene scene = SCENES.get(sceneIndex);
            if (pendingFrame != null) return;
            switch (phase) {
                case 0 -> { prepare(mc, scene); phase = 1; age = 0; }
                case 1 -> {
                    if (!prepared || !initialClientState(mc, scene)) { age = 0; return; }
                    mc.options.keyShift.setDown(scene.action().shifted());
                    probe(mc, scene, false);
                    if (!serverShift || mc.player.isShiftKeyDown() != scene.action().shifted()) { age = 0; return; }
                    if (++age < 8) return;
                    frame(mc, "pre-first.png", CameraType.FIRST_PERSON); phase = 2;
                }
                case 2 -> { frame(mc, "pre-third.png", CameraType.THIRD_PERSON_FRONT); phase = 3; }
                case 3 -> {
                    mc.options.setCameraType(CameraType.FIRST_PERSON);
                    var key = scene.action() == Action.LEFT_CLICK || scene.action() == Action.SHIFT_LEFT_CLICK
                            ? mc.options.keyAttack : mc.options.keyUse;
                    key.setDown(true);
                    KeyMapping.click(key.getKey());
                    System.out.println("WEAPON_SKILL_VISUAL_INPUT " + scene.name() + " " + scene.action().name());
                    frameIndex = 0; phase = 4;
                }
                case 4 -> {
                    mc.options.keyAttack.setDown(false); mc.options.keyUse.setDown(false);
                    probe(mc, scene, true);
                    hudProbe(mc,scene);
                    if (frameIndex < 20) {
                        int n = frameIndex++;
                        frame(mc, String.format(Locale.ROOT, "action-%02d.png", n),
                                n < 10 ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_FRONT);
                    } else { phase = 5; age = 0; }
                }
                case 5 -> {
                    probe(mc, scene, true);
                    hudProbe(mc,scene);
                    require(++age < 100 || proof != null && hudProof != null, "No server/HUD receipt for " + scene.name());
                    if (proof == null || hudProof == null) return;
                    if (scene.effect().equals("split") && !SteppeWeapons.split(mc.player.getMainHandItem())) return;
                    frame(mc, "post-first.png", CameraType.FIRST_PERSON); phase = 6;
                }
                case 6 -> { frame(mc, "post-third.png", CameraType.THIRD_PERSON_FRONT); phase = 7; }
                case 7 -> {
                    require(proof != null, "Missing proof for " + scene.name());
                    Files.writeString(OUTPUT.resolve(scene.name()).resolve("receipt.tsv"), proof + "\n");
                    Files.writeString(OUTPUT.resolve(scene.name()).resolve("hud-receipt.tsv"), hudProof + "\n");
                    System.out.println("WEAPON_SKILL_VISUAL_RECEIPT " + proof);
                    release(mc); sceneIndex++; phase = 0; progress = System.nanoTime();
                }
                default -> throw new IllegalStateException("Unknown phase " + phase);
            }
        } catch (Throwable ex) { fail(mc, ex); }
    }

    @SubscribeEvent public static void capture(RenderFrameEvent.Post event) {
        if (!enabled() || pendingFrame == null) return;
        var mc = Minecraft.getInstance();
        try {
            if (mc.player == null || mc.level == null || mc.screen != null || mc.getOverlay() != null) return;
            Scene scene = SCENES.get(sceneIndex);
            require(same(mc.player.getMainHandItem(), scene), "Wrong item in capture " + scene.name());
            require(mc.options.getCameraType() == pendingCamera, "Camera mismatch " + scene.name());
            var dir = OUTPUT.resolve(scene.name());
            String name = pendingFrame;
            try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) { image.writeToFile(dir.resolve(name)); }
            Files.writeString(dir.resolve("states.tsv"),
                    name + "\t" + scene.item() + "\t" + pendingCamera.name() + "\t" + mc.player.tickCount
                            + "\t" + mc.player.getHealth() + "\t" + mc.player.getMainHandItem().getDamageValue()
                            + "\t" + mc.player.isShiftKeyDown() + "\t"
                            + mc.player.getAttackAnim(mc.getTimer().getGameTimeDeltaPartialTick(false)) + "\t"
                            + SteppeWeapons.split(mc.player.getMainHandItem()) + "\n", StandardOpenOption.APPEND);
            captured++; pendingFrame = null; progress = System.nanoTime();
        } catch (Throwable ex) { fail(mc, ex); }
    }

    private static void fail(Minecraft mc, Throwable ex) {
        finished = true; release(mc); ex.printStackTrace();
        System.err.println("WEAPON_SKILL_VISUAL_ERROR " + ex);
        mc.stop();
    }
    private WeaponSkillVisualCapture() {}
}
