# Great Griffon Vulture — approved two-phase fight (#540)
- Health 1000, danger 6 / blue bossbar, attack 24, armor 12, toughness 4, approximate height 4.5 blocks, spread wings ~12–14 blocks.
- Phase I above 500 HP: flight/glide/dive (36), grab (18 + fall), flock call, wing (22), peck (24). Phase II at <=500 HP: damaged right wing and ground fight, wing, peck, dust (8), charge (30); 25% raw damage bonus, 20% shorter cooldown.
- Player retaliation only. Initial flock 3–6, shared boss ownership, single reinforcement call limited to three replacements. Boss death releases loaded birds; missing boss association expires for other birds after load. No proactive attack on bystanders.
- Head x1.35, wing x.85, legs x.75. Wing damage 110 actual health lost triggers 100 ticks of grounded recovery in phase I. Grab can be interrupted by 60 actual damage and collision checks. Part centers use same procedural pose as renderer.
- Geometry directly transcribed from approved Python prototype Mesh.bird; separate body/neck/head/jaw, layered two-joint wings, talons, tail. Damage shortens right primary feathers. A separate pose sampler drives renderer and hit sections.
- Temporary rare natural spawn and creative egg. Nest/worldgen, unique rewards/trophy and dedicated audio not agreed yet; vanilla feather loot, placeholder phantom vocal effects. No vegetation.
- Save state: phase, flock creation, reinforcement budget, call, cooldowns, home, wing damage, threat expiration. In-progress grabs/attacks restart safely on load.
- Verification: isolated Java rules/pose test plus full CI build. In-game tests needed for multipart picking, fall damage, animation/render parity, spawn terrain, save/reload and multiplayer. 
