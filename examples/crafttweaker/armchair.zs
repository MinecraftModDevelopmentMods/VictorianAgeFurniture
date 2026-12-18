import mods.victorianagefurniture.Seating;

// Give a white oak Parlour Chair wooden arms. Leave every other Armchair recipe alone.
val armchair = Seating.get("armchair", "oak", "white");
val chair = Seating.get("parlour", "oak", "white");
recipes.remove(armchair);
recipes.addShaped(armchair, [[<minecraft:planks:0>, chair, <minecraft:planks:0>]]);
