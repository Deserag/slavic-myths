# New sea relics — model/registration checkpoint

Eight actual item IDs, separate GUI sprites and held-model geometry. The atlas is a dedicated palette, not a collage of other item sprites. Held models use a shared grip origin and explicit first-/third-person transforms for each hand.

The gameplay checkpoint adds 26 active slots (including the two ranged primary actions), server-owned cooldown ledgers, a returning physical harpoon, bound temporary sailors and depth pressure. These are source implementations, not gameplay-tested. Survival drops and crafting remain gated until integration of the approved non-weapon reward materials. Animated solid chains and fully rigged tentacles are still visual follow-up; current cast effects use particles. No other boss loot or accessories/runes are changed.

Visual acceptance: all eight in GUI, both first-person hands, both third-person hands, ground and item frames; test model scale, grip, chain and lantern suspension, hand/claw attachment, long weapons and clipping. The existing paired-item renderer draws a second Fallen Oath blade in the other hand without adding a stack. The Devourer is admitted to the two-handed first-person renderer. Actual clipping and arm positioning still require client QA. No runtime QA claimed.
