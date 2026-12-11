# New sea relics — model/registration checkpoint

Eight actual item IDs, separate GUI sprites and held-model geometry. The atlas is a dedicated palette, not a collage of other item sprites. Held models use a shared grip origin and explicit first-/third-person transforms for each hand.

This checkpoint includes ordinary melee attributes and rune socket capacities, not the approved 24 active abilities, animated hook/harpoon return, or survival loot/crafting. Items are intentionally creative-only until the gameplay pass. No changes to other boss loot or accessories/runes.

Visual acceptance: all eight in GUI, both first-person hands, both third-person hands, ground and item frames; test model scale, grip, chain and lantern suspension, hand/claw attachment, long weapons and clipping. The existing paired-item renderer draws a second Fallen Oath blade in the other hand without adding a stack. The Devourer is admitted to the two-handed first-person renderer. Actual clipping and arm positioning still require client QA. No runtime QA claimed.
