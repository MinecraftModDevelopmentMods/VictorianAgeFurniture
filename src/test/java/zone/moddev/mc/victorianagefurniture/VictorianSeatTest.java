package zone.moddev.mc.victorianagefurniture;

import static org.junit.Assert.*;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.imageio.ImageIO;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.BeforeClass;
import org.junit.Test;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.common.property.IExtendedBlockState;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockUpholsteredFurniture;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColourHelper;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColourProperty;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryTile;
import zone.moddev.mc.victorianagefurniture.ChairInitialiser.Style;

public class VictorianSeatTest {
	private static final String ASSETS = "/assets/victorianagefurniture/";

	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
	}

	@Test
	public void matchingPlanksAndEveryCarpetProduceTheRightSeat() {
		for (int meta = 0; meta < 6; meta++) {
			ItemStack planks = new ItemStack(Blocks.PLANKS, 1, meta);
			for (int carpet = 0; carpet < 16; carpet++) {
				UpholsteryColour colour = UpholsteryColour.byCarpetMetadata(carpet);
				checkRecipe(Style.PARLOUR, planks, colour, "P  " + "PCP" + "S S");
				checkRecipe(Style.SHORT_STOOL, planks, colour, "   " + "PCP" + "S S");
				checkRecipe(Style.TALL_STOOL, planks, colour, "PCP" + "S S" + "S S");
				checkRecipe(Style.ARMCHAIR, planks, colour, "PPP" + "PCP" + "S S");
			}
		}
	}

	private void checkRecipe(Style expected, ItemStack planks, UpholsteryColour colour, String layout) {
		InventoryCrafting grid = new InventoryCrafting(new Container() {
			@Override public boolean canInteractWith(EntityPlayer player) { return true; }
		}, 3, 3);
		for (boolean mirror : new boolean[] {false, true}) {
			int lastPlank = -1;
			int carpet = -1;
			for (int i = 0; i < 9; i++) {
				int slot = mirror ? i + 2 - 2 * (i % 3) : i;
				ItemStack input = null;
				switch (layout.charAt(i)) {
				case 'P':
					lastPlank = slot;
					input = planks.copy();
					break;
				case 'C':
					carpet = slot;
					input = new ItemStack(Blocks.CARPET, 1, colour.getCarpetMetadata());
					break;
				case 'S':
					input = new ItemStack(Items.STICK);
					break;
				}
				grid.setInventorySlotContents(slot, input);
			}
			for (Style style : Style.values()) {
				IRecipe recipe = style.recipe(Blocks.OAK_STAIRS, planks, colour);
				assertEquals(expected == style, recipe.matches(grid, null));
			}
			IRecipe recipe = expected.recipe(Blocks.OAK_STAIRS, planks, colour);
			ItemStack output = recipe.getCraftingResult(grid);
			assertEquals(colour.getItemMetadata(), output.getMetadata());
			assertEquals(colour.getSerializedName(), output.getTagCompound().getString("Color"));
			assertSame(colour, UpholsteryColourHelper.getColour(output));
			grid.setInventorySlotContents(lastPlank, new ItemStack(Blocks.PLANKS, 1, (planks.getMetadata() + 1) % 6));
			assertFalse(recipe.matches(grid, null));
			grid.setInventorySlotContents(lastPlank, planks.copy());
			grid.setInventorySlotContents(carpet, new ItemStack(Blocks.CARPET, 1, (colour.getCarpetMetadata() + 1) % 16));
			assertFalse(recipe.matches(grid, null));
		}
	}

	@Test
	public void blockAndItemListingsAgreeOnAllSixteenTaggedColours() {
		// Use a registered block for Core's stack lookup in the vanilla test registry.
		ItemBlockUpholsteredFurniture item = new ItemBlockUpholsteredFurniture(Blocks.OAK_STAIRS);
		List<ItemStack> items = new ArrayList<>();
		item.getSubItems(item, null, items);
		assertEquals(16, items.size());
		for (Style style : Style.values()) {
			List<ItemStack> blocks = new ArrayList<>();
			style.factory.get().getSubBlocks(item, null, blocks);
			assertEquals(items.size(), blocks.size());
			for (int i = 0; i < items.size(); i++) {
				assertTrue(ItemStack.areItemStacksEqual(items.get(i), blocks.get(i)));
			}
		}
	}

	@Test
	public void colourIsIndependentOfSavedFacingAndDefaultsToRed() {
		ParlourChair chair = new ParlourChair();
		assertSame(UpholsteryColour.RED, UpholsteryColour.byItemMetadata(0));
		assertSame(UpholsteryColour.WHITE, UpholsteryColour.byCarpetMetadata(0));
		assertSame(UpholsteryColour.RED, ((UpholsteryTile) chair.createTileEntity(null, chair.getDefaultState())).getColour());
		for (int meta = 0; meta < 4; meta++) {
			IExtendedBlockState state = (IExtendedBlockState) chair.getStateFromMeta(meta);
			for (UpholsteryColour colour : UpholsteryColour.values()) {
				IExtendedBlockState rendered = state.withProperty(UpholsteryColourProperty.COLOUR, colour);
				assertSame(colour, rendered.getValue(UpholsteryColourProperty.COLOUR));
				assertEquals(meta, chair.getMetaFromState(rendered));
			}
		}
	}

	@Test
	public void everyColourHasBothVelvetTextures() throws IOException {
		for (UpholsteryColour colour : UpholsteryColour.values()) {
			String name = colour == UpholsteryColour.RED ? "claret" : colour.getSerializedName();
			for (String part : new String[] {"velvet", "tufts"}) {
				String path = ASSETS + "textures/blocks/" + name + "_" + part + ".png";
				try (InputStream stream = getClass().getResourceAsStream(path)) {
					assertNotNull(path, stream);
					BufferedImage texture = ImageIO.read(stream);
					assertNotNull(path, texture);
					assertEquals(path, part.equals("tufts") ? 32 : 16, texture.getWidth());
					assertEquals(path, texture.getWidth(), texture.getHeight());
				}
			}
		}
	}

	@Test
	public void plankInputsAreUniqueAndRetainTheIAFWoodSuffixes() {
		Map<String, String> inputs = new HashMap<>();
		for (WoodVariant wood : WoodVariant.catalogue()) {
			for (int meta : wood.metadata) {
				assertNull(wood.suffix, inputs.put(wood.planks + ":" + meta, wood.suffix));
			}
		}
		assertEquals(67, inputs.size());
		String[] vanilla = {"oak", "spruce", "birch", "jungle", "acacia", "big_oak"};
		for (int meta = 0; meta < vanilla.length; meta++) {
			assertEquals(vanilla[meta], inputs.get("minecraft:planks:" + meta));
		}
		for (int meta = 0; meta < 3; meta++) {
			assertEquals("immersiveengineering_treatedWood", inputs.get("immersiveengineering:treatedWood:" + meta));
		}
	}

	@Test
	public void eachWoodHasALocalisedNameAndFourUpholsteredRotations() throws IOException {
		Properties lang = new Properties();
		try (InputStream stream = getClass().getResourceAsStream(ASSETS + "lang/en_US.lang")) {
			lang.load(stream);
		}
		WoodVariant[] woods = WoodVariant.catalogue();
		assertEquals(65, woods.length);
		for (WoodVariant wood : woods) {
			checkModel(lang, wood, Style.PARLOUR, "parlour_chair");
			checkModel(lang, wood, Style.SHORT_STOOL, "stool_short");
			checkModel(lang, wood, Style.TALL_STOOL, "stool_tall");
			checkModel(lang, wood, Style.ARMCHAIR, "armchair");
		}
	}

	private void checkModel(Properties lang, WoodVariant wood, Style style, String template) throws IOException {
		String id = style.prefix + wood.suffix;
		assertNotNull(id, lang.getProperty("tile.victorianagefurniture." + id + ".name"));
		JsonObject block = json("models/block/" + id);
		assertEquals("victorianagefurniture:block/template_" + template, block.get("parent").getAsString());
		JsonObject textures = block.getAsJsonObject("textures");
		assertEquals(textures.get("planks"), textures.get("particle"));
		assertNotNull(textures.get("trim"));
		JsonObject variants = json("blockstates/" + id).getAsJsonObject("variants");
		for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
			JsonObject variant = variants.getAsJsonObject("facing=" + facing.getName());
			assertEquals("victorianagefurniture:upholstered/velvet/" + id, variant.get("model").getAsString());
			assertEquals(90 * facing.getHorizontalIndex(), variant.has("y") ? variant.get("y").getAsInt() : 0);
		}
	}

	@Test
	public void stoolsShareTheFootprintAndHaveDifferentSeatHeights() {
		SeatDefinition low = PaddedStool.shortStool().getSeatDefinition();
		SeatDefinition high = PaddedStool.tallStool().getSeatDefinition();
		assertEquals(4, low.getHeight(false) * 16, 1e-6);
		assertEquals(9.6, high.getHeight(false) * 16, 1e-6);
		for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
			assertEquals(new AxisAlignedBB(.125, 0, .125, .875, 7.0 / 16, .875), low.getOutline(facing));
			assertEquals(new AxisAlignedBB(.125, 0, .125, .875, 13.0 / 16, .875), high.getOutline(facing));
			assertEquals(1, low.getCollision(facing).size());
			assertEquals(1, high.getCollision(facing).size());
		}
	}

	@Test
	public void armchairKeepsTheRiderBetweenThePaddedArms() {
		SeatDefinition armchair = new Armchair().getSeatDefinition();
		for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
			List<AxisAlignedBB> boxes = armchair.getCollision(facing);
			assertEquals(6, boxes.size());
			assertEquals(24, armchair.getOutline(facing).maxY * 16, 1e-6);
			assertEquals(9, boxes.get(0).maxY * 16, 1e-6);
			AxisAlignedBB rider = new AxisAlignedBB(.2, 9.0 / 16, .2, .8, 2, .8);
			for (AxisAlignedBB box : boxes) assertFalse(box.intersectsWith(rider));
		}
	}

	@Test
	public void cushionHeightAndBackCollisionFollowPlacement() {
		SeatDefinition seat = new ParlourChair().getSeatDefinition();
		assertEquals((9 - 3.2) / 16, seat.getHeight(false), 1e-6);
		for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
			List<AxisAlignedBB> boxes = seat.getCollision(facing);
			assertEquals(2, boxes.size());
			assertEquals(9, boxes.get(0).maxY * 16, 1e-6);
			AxisAlignedBB back = boxes.get(1);
			assertEquals(26, back.maxY * 16, 1e-6);
			assertEquals(8 + 6.5 * facing.getFrontOffsetX(), (back.minX + back.maxX) * 8, 1e-6);
			assertEquals(8 + 6.5 * facing.getFrontOffsetZ(), (back.minZ + back.maxZ) * 8, 1e-6);
			assertEquals(boxes.get(0).union(back), seat.getOutline(facing));
		}
	}

	private JsonObject json(String path) throws IOException {
		try (InputStream stream = getClass().getResourceAsStream(ASSETS + path + ".json")) {
			assertNotNull(path, stream);
			return new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
		}
	}
}
