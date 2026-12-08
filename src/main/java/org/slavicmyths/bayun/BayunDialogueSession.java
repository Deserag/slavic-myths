package org.slavicmyths.bayun;

import java.util.UUID;
import java.util.function.LongSupplier;
import net.minecraft.nbt.CompoundTag;

/** Original player-owned conversation session keys, admission and replay window. */
final class BayunDialogueSession {
    private BayunDialogueSession() {}

    static UUID open(CompoundTag n, java.util.function.IntSupplier entity, LongSupplier clock) {
        UUID token = UUID.randomUUID();
        n.putUUID("BayunMenu", token);
        n.putInt("BayunMenuEntity", entity.getAsInt());
        n.putInt("BayunMenuSequence", 0);
        n.putLong("BayunMenuExpires", clock.getAsLong() + 1200);
        return token;
    }

    static boolean accepts(CompoundTag n, BayunNetwork.Choice request, long now) {
        return !(!n.hasUUID("BayunMenu")
                || !n.getUUID("BayunMenu").equals(request.token())
                || n.getInt("BayunMenuEntity") != request.entity()
                || request.sequence() <= n.getInt("BayunMenuSequence")
                || request.sequence() > n.getInt("BayunMenuSequence") + 32
                || now > n.getLong("BayunMenuExpires")
                || now < n.getLong("BayunChoiceReady")
                || request.option() < 0 || request.option() > 14);
    }

    static void advance(CompoundTag n, BayunNetwork.Choice request, long now) {
        n.putInt("BayunMenuSequence", request.sequence());
        n.putLong("BayunChoiceReady", now + 10);
    }

    static void close(CompoundTag n) {
        n.remove("BayunMenu");
    }
}
