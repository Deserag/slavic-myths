package org.slavicmyths.combat;

/** Conditional native neutrality evaluated after settlement intent and before vanilla neutral mobs. */
public interface NativeIdleNeutralIntent {
    boolean hasIdleNeutralIntent();
}
