package org.slavicmyths.client;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.slavicmyths.content.armor.regional.RegionalArmor;
import org.slavicmyths.content.armor.regional.RegionalArmor.SetKind;

/** Independent, articulated regional armor models for both player skin types. */
public final class RegionalArmorModel implements IClientItemExtensions {
    private final Map<EquipmentSlot, HumanoidModel<?>> models = new EnumMap<>(EquipmentSlot.class);
    private final Map<EquipmentSlot, HumanoidModel<?>> slimModels = new EnumMap<>(EquipmentSlot.class);

    private RegionalArmorModel(SetKind kind) {
        for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            models.put(slot, create(kind, slot, false));
            slimModels.put(slot, create(kind, slot, true));
        }
    }

    public static void register(RegisterClientExtensionsEvent event) {
        for(var kind:SetKind.values()){
            var extension=new RegionalArmorModel(kind);
            for(var holder:RegionalArmor.ITEMS.get(kind).values())event.registerItem(extension,holder.get());
        }
    }

    public static HumanoidModel<?> create(SetKind kind, EquipmentSlot slot) { return create(kind, slot, false); }

    public static HumanoidModel<?> create(SetKind kind, EquipmentSlot slot, boolean slim) {
        try (var stream = RegionalArmorModel.class.getResourceAsStream("/assets/slavicmyths/"+kind.key+"_armor/rig.json");
             var reader = new InputStreamReader(java.util.Objects.requireNonNull(stream), StandardCharsets.UTF_8)) {
            var data = JsonParser.parseReader(reader).getAsJsonObject();
            var atlas = data.getAsJsonArray("atlas");
            var materials = data.getAsJsonArray("materials");
            var mesh = new MeshDefinition();
            var root = mesh.getRoot();
            for (String name : new String[]{"head", "hat", "body", "left_arm", "right_arm", "left_leg", "right_leg"}) {
                float x = name.equals("left_arm") ? 5 : name.equals("right_arm") ? -5 :
                    name.equals("left_leg") ? 1.9F : name.equals("right_leg") ? -1.9F : 0;
                float y = name.endsWith("arm") ? (slim ? 2.5F : 2F) : name.endsWith("leg") ? 12 : 0;
                root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offset(x, y, 0));
            }
            int index = 0;
            for (var raw : data.getAsJsonArray("parts")) {
                var p = raw.getAsJsonArray();
                if (!p.get(0).getAsString().equals(slot.getName())) continue;
                String bone = p.get(1).getAsString(), material = p.get(2).getAsString();
                int tile = 0;
                while (tile < materials.size() && !materials.get(tile).getAsString().equals(material)) tile++;
                if (tile == materials.size()) throw new IllegalArgumentException("Unknown regional armor material " + material);
                float x = p.get(3).getAsFloat(), w = p.get(6).getAsFloat();
                if (slim && bone.endsWith("arm")) {
                    float center = bone.equals("left_arm") ? 1F : -1F;
                    x = (x - center) * .75F + center * .5F;
                    w *= .75F;
                }
                root.getChild(bone).addOrReplaceChild("regional_plate_" + index++,
                    CubeListBuilder.create().texOffs(tile % 4 * 64, tile / 4 * 64)
                        .addBox(x, p.get(4).getAsFloat(), p.get(5).getAsFloat(),
                            w, p.get(7).getAsFloat(), p.get(8).getAsFloat()), PartPose.ZERO);
            }
            return new HumanoidModel<>(LayerDefinition.create(mesh, atlas.get(0).getAsInt(), atlas.get(1).getAsInt()).bakeRoot());
        } catch (java.io.IOException ex) {
            throw new IllegalStateException("Cannot read regional armor geometry", ex);
        }
    }

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
        boolean slim = entity instanceof AbstractClientPlayer player && player.getSkin().model() == PlayerSkin.Model.SLIM;
        var model = (slim ? slimModels : models).get(slot);
        return model == null ? original : ArmorSlotVisibility.apply(model, slot);
    }
}
