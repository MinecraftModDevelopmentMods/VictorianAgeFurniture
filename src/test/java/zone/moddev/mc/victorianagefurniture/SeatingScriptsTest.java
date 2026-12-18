package zone.moddev.mc.victorianagefurniture;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.HashSet;

import org.junit.BeforeClass;
import org.junit.Test;

import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColour;

public class SeatingScriptsTest {
	@BeforeClass
	public static void bootstrap() {
		Bootstrap.register();
	}

	@Test
	public void listsTheScriptNamesAndEnabledVanillaWoods() {
		assertArrayEquals(new String[] {"parlour", "stool_short", "stool_tall", "armchair"}, SeatingScripts.styles());
		assertArrayEquals(new String[] {"oak", "spruce", "birch", "jungle", "acacia", "big_oak"}, SeatingScripts.woods());
		assertEquals(16, new HashSet<>(Arrays.asList(SeatingScripts.colours())).size());
	}

	@Test
	public void namedCarpetsMatchCoreIncludingRedAndWhite() {
		for (String name : SeatingScripts.colours()) {
			ItemStack carpet = ChairInitialiser.carpet(SeatingScripts.requireColour(name));
			assertSame(Item.getItemFromBlock(Blocks.CARPET), carpet.getItem());
			assertEquals(name, UpholsteryColour.byCarpetMetadata(carpet.getMetadata()).getSerializedName());
			assertEquals(1, carpet.stackSize);
		}
	}

	@Test
	public void aMisspellingCannotSelectTheDefaultRedSeat() {
		assertThrows(IllegalArgumentException.class, () -> SeatingScripts.carpet("crimson"));
		assertThrows(IllegalArgumentException.class, () -> SeatingScripts.carpet(null));
		assertThrows(IllegalArgumentException.class, () -> SeatingScripts.get("missing", "oak", "red"));
		assertThrows(IllegalArgumentException.class, () -> SeatingScripts.get("parlour", "missing", "red"));
	}
}
