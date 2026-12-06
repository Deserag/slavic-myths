package org.slavicmyths.client.armor.nethersmithing;

import org.slavicmyths.client.ArmorSlotVisibility;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/** Forged Alatyr armor, furnace visor, flame medallion and plain split mantle. */
public final class ZharaArmor  {
    private final Map<EquipmentSlot, HumanoidModel<LivingEntity>> models = new EnumMap<>(EquipmentSlot.class);
    private final Map<EquipmentSlot, HumanoidModel<LivingEntity>> slimModels = new EnumMap<>(EquipmentSlot.class);

    public ZharaArmor() {
        for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            models.put(slot, create(slot, false));
            slimModels.put(slot, create(slot, true));
        }
    }

    public static HumanoidModel<LivingEntity> create(EquipmentSlot slot) { return create(slot, false); }

    public static HumanoidModel<LivingEntity> create(EquipmentSlot slot, boolean slim) {
        try (var stream = ZharaArmor.class.getResourceAsStream("/assets/slavicmyths/zhara_armor/rig.json");
             var reader = new InputStreamReader(Objects.requireNonNull(stream), StandardCharsets.UTF_8)) {
            var data = JsonParser.parseReader(reader).getAsJsonObject();
            var atlas = data.getAsJsonArray("atlas");
            var materials = data.getAsJsonArray("materials");
            var mesh = new MeshDefinition();
            var root = mesh.getRoot();
            for (String name : new String[]{"head", "hat", "body", "left_arm", "right_arm", "left_leg", "right_leg"}) {
                float x = name.equals("left_arm") ? 5 : name.equals("right_arm") ? -5 :
                        name.equals("left_leg") ? 1.9F : name.equals("right_leg") ? -1.9F : 0;
                float y = name.endsWith("arm") ? (slim ? 2.5F : 2F) : name.endsWith("leg") ? 12F : 0;
                root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offset(x, y, 0));
            }
            PartDefinition cape = root.getChild("body").addOrReplaceChild("cape", CubeListBuilder.create(),
                    PartPose.offsetAndRotation(0, .55F, 3.65F, .15F, 0, 0));
            int index = 0;
            for (var raw : data.getAsJsonArray("parts")) {
                var p = raw.getAsJsonArray();
                if (!p.get(0).getAsString().equals(slot.getName())) continue;
                String bone = p.get(1).getAsString(), material = p.get(2).getAsString();
                int tile = 0;
                while (tile < materials.size() && !materials.get(tile).getAsString().equals(material)) tile++;
                if (tile == materials.size()) throw new IllegalArgumentException("Unknown Zhara armor material " + material);
                float x = p.get(3).getAsFloat(), w = p.get(6).getAsFloat();
                if (slim && bone.endsWith("arm")) {
                    float center = bone.equals("left_arm") ? 1F : -1F;
                    x = (x - center) * .75F + center * .5F;
                    w *= .75F;
                }
                (bone.equals("cape") ? cape : root.getChild(bone)).addOrReplaceChild("scale_" + index++,
                        CubeListBuilder.create().texOffs(tile % 4 * 64, tile / 4 * 64)
                                .addBox(x, p.get(4).getAsFloat(), p.get(5).getAsFloat(),
                                        w, p.get(7).getAsFloat(), p.get(8).getAsFloat()), PartPose.ZERO);
            }
            return new HumanoidModel<LivingEntity>(LayerDefinition.create(mesh, atlas.get(0).getAsInt(), atlas.get(1).getAsInt()).bakeRoot());
        } catch (java.io.IOException ex) {
            throw new IllegalStateException("Cannot read Zhara armor geometry", ex);
        }
    }

    public HumanoidModel<LivingEntity> model(LivingEntity e, EquipmentSlot slot) {
        boolean slim = e instanceof AbstractClientPlayer p && p.getSkin().model() == PlayerSkin.Model.SLIM;
        var model = (slim ? slimModels : models).get(slot);
        if (model == null) throw new IllegalArgumentException("Unsupported armor slot " + slot);
        if (slot == EquipmentSlot.CHEST) {
            float speed = Math.min(1F, e.walkAnimation.speed());
            float sway = (float)Math.sin(e.walkAnimation.position() * .7F) * .055F * speed;
            var cape = model.body.getChild("cape");
            cape.xRot = .15F + speed * .32F + (e.isCrouching() ? -.30F : 0F) + sway;
            if (e.isSwimming() || e.isFallFlying()) cape.xRot = .8F;
        }
        return ArmorSlotVisibility.apply(model, slot);
    }
}
