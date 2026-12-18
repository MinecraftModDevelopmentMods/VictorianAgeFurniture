import mods.victorianagefurniture.Seating;

// Requires Iron Age Furniture with oak stools and Classic Chairs enabled.
// Replace the oak recipes for all 16 colours. Leave other woods alone.
for colour in Seating.colours() {
    val carpet = Seating.carpet(colour);
    val shortStool = Seating.get("stool_short", "oak", colour);
    val tallStool = Seating.get("stool_tall", "oak", colour);
    val chair = Seating.get("parlour", "oak", colour);

    recipes.remove(shortStool);
    recipes.remove(tallStool);
    recipes.remove(chair);
    recipes.addShapeless(shortStool, [<ironagefurniture:chair_wood_ironage_stool_short_oak>, carpet]);
    recipes.addShapeless(tallStool, [<ironagefurniture:chair_wood_ironage_stool_tall_oak>, carpet]);
    recipes.addShapeless(chair, [<ironagefurniture:chair_wood_ironage_classic_oak>, carpet]);
}
