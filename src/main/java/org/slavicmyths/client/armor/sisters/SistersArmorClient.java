package org.slavicmyths.client.armor.sisters;
import org.slavicmyths.sisters.client.*;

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
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.slavicmyths.client.ArmorSlotVisibility;
import org.slavicmyths.content.armor.sisters.SistersArmor;

/** Spectral violet cloth, raised ivory ribs and cyan crystal ornaments. */
public final class SistersArmorClient {
    private static final Map<EquipmentSlot, HumanoidModel<LivingEntity>> MODELS = new EnumMap<>(EquipmentSlot.class);
    private static final Map<EquipmentSlot, HumanoidModel<LivingEntity>> SLIM_MODELS = new EnumMap<>(EquipmentSlot.class);

    public static void register(RegisterClientExtensionsEvent event) {
        IClientItemExtensions extension = new IClientItemExtensions() {
            @Override public HumanoidModel<?> getHumanoidArmorModel(LivingEntity wearer, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                if (!(stack.getItem() instanceof SistersArmor.Piece)) return original;
                boolean slim = wearer instanceof AbstractClientPlayer p && p.getSkin().model() == PlayerSkin.Model.SLIM;
                return ArmorSlotVisibility.apply((slim ? SLIM_MODELS : MODELS).computeIfAbsent(slot, key -> create(key, slim)), slot);
            }
        };
        event.registerItem(extension, SistersArmor.LEDEYA_HELMET.get(), SistersArmor.GNETEYA_CHESTPLATE.get(), SistersArmor.AGNEYA_LEGGINGS.get(), SistersArmor.TRYASEYA_BOOTS.get());
    }

    public static HumanoidModel<LivingEntity> create(EquipmentSlot slot) { return create(slot, false); }

    public static HumanoidModel<LivingEntity> create(EquipmentSlot slot, boolean slim) {
        try (var stream = SistersArmorClient.class.getResourceAsStream("/assets/slavicmyths/sisters_armor/rig.json");
             var reader = new InputStreamReader(Objects.requireNonNull(stream), StandardCharsets.UTF_8)) {
            var data = JsonParser.parseReader(reader).getAsJsonObject();
            var atlas = data.getAsJsonArray("atlas");
            var materials = data.getAsJsonArray("materials");
            var mesh = new MeshDefinition();
            var root = mesh.getRoot();
            for (String name : new String[]{"head", "hat", "body", "left_arm", "right_arm", "left_leg", "right_leg"}) {
                float x = name.equals("left_arm") ? 5 : name.equals("right_arm") ? -5 : name.equals("left_leg") ? 1.9F : name.equals("right_leg") ? -1.9F : 0;
                float y = name.endsWith("arm") ? (slim ? 2.5F : 2F) : name.endsWith("leg") ? 12F : 0;
                root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offset(x, y, 0));
            }
            int index = 0;
            for (var raw : data.getAsJsonArray("parts")) {
                var p = raw.getAsJsonArray();
                if (!p.get(0).getAsString().equals(slot.getName())) continue;
                String bone = p.get(1).getAsString(), material = p.get(2).getAsString();
                int tile = 0;
                while (tile < materials.size() && !materials.get(tile).getAsString().equals(material)) tile++;
                if (tile == materials.size()) throw new IllegalArgumentException("Unknown sisters armor material " + material);
                float x = p.get(3).getAsFloat(), w = p.get(6).getAsFloat();
                if (slim && bone.endsWith("arm")) {
                    float center = bone.equals("left_arm") ? 1F : -1F;
                    x = (x - center) * .75F + center * .5F;
                    w *= .75F;
                }
                root.getChild(bone).addOrReplaceChild("spectral_" + index++,
                    CubeListBuilder.create().texOffs(tile % 4 * 64, tile / 4 * 64)
                        .addBox(x, p.get(4).getAsFloat(), p.get(5).getAsFloat(), w, p.get(7).getAsFloat(), p.get(8).getAsFloat()), PartPose.ZERO);
            }
            return new HumanoidModel<>(LayerDefinition.create(mesh, atlas.get(0).getAsInt(), atlas.get(1).getAsInt()).bakeRoot());
        } catch (java.io.IOException ex) {
            throw new IllegalStateException("Cannot read sisters armor geometry", ex);
        }
    }

    private SistersArmorClient() {}
}
