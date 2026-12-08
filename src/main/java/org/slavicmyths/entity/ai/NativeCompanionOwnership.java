package org.slavicmyths.entity.ai;

import java.util.UUID;

/**
 * Entity-local affiliation for native companions at the existing post-tamable stage.
 * A null owner remains a terminal affiliation result. Player responsibility is
 * distinct: false falls through to the remaining legacy player-owner rules.
 * Earlier legacy NBT keys and vanilla tame ownership retain their precedence.
 */
public interface NativeCompanionOwnership {
    UUID nativeAffiliationOwner();

    default boolean nativePlayerResponsible() {
        return false;
    }
}
