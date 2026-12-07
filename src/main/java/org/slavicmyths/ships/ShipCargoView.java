package org.slavicmyths.ships;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/** Public visual cargo projection, deliberately excludes the server inventory. */
final class ShipCargoView {
    private ShipCargoView() {}

    /** Encodes only installed cargo TYPES to clients; contents stay server-side. */
    static String encode(ShipMovingContraption movingBody) {
        if (movingBody == null) return "";
        StringBuilder view = new StringBuilder();
        for (int n = 0; n < movingBody.cargoCount(); n++) {
            CompoundTag c = movingBody.cargoEntry(n);
            if (view.length() > 0) view.append(';');
            view.append(c.getInt("X")).append(',').append(c.getInt("Y")).append(',')
                    .append(c.getInt("Z")).append(',').append(c.getInt("Kind"));
            // BlockId and the serialized vanilla block properties are public;
            // inventories remain exclusively on the server in the body NBT.
            view.append(',');
            if (c.getInt("Kind") == 6) view.append(c.getString("BlockId"));
            view.append(',');
            CompoundTag properties = c.getCompound("State");
            java.util.List<String> keys = new java.util.ArrayList<>(properties.getAllKeys());
            java.util.Collections.sort(keys);
            for (String key : keys) {
                if (!properties.contains(key, Tag.TAG_STRING)) continue;
                if (view.charAt(view.length() - 1) != ',') view.append('|');
                view.append(key).append('=').append(properties.getString(key));
            }
        }
        for (BlockPos door : movingBody.openDoors()) {
            for (BlockPos half : new BlockPos[]{door, door.above()}) {
                if (view.length() > 0) view.append(';');
                view.append(half.getX()).append(',').append(half.getY()).append(',')
                        .append(half.getZ()).append(",7,,open=true");
            }
        }
        return view.toString();
    }

}
