package org.slavicmyths.entity.boss.marine.geometry;

import net.neoforged.neoforge.entity.PartEntity;

/** Native part IDs follow the parent's ID in the original array order.
 * Null guards are required because setId may run during parent construction.
 */
public final class MarinePartIdentity {
    private MarinePartIdentity() {}

    public static void assign(int parentId,PartEntity<?>[] parts) {
        if(parts!=null)
            for(int i=0;i<parts.length;i++)
                if(parts[i]!=null)parts[i].setId(parentId+i+1);
    }
}
