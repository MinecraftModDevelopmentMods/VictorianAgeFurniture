package zone.moddev.mc.victorianagefurniture;

import java.util.Arrays;

import minetweaker.MineTweakerAPI;
import minetweaker.api.item.IItemStack;
import minetweaker.api.minecraft.MineTweakerMC;
import net.minecraft.block.Block;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;
import zone.moddev.mc.skysfurniturecore.api.display.FurnitureWoods;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColourHelper;
import zone.moddev.mc.victorianagefurniture.ChairInitialiser.Style;

/** Named stacks for CraftTweaker's ordinary crafting and ingredient APIs. */
@ZenClass("mods.victorianagefurniture.Seating")
public final class SeatingScripts {
	private SeatingScripts() { }

	static void register() {
		MineTweakerAPI.registerClass(SeatingScripts.class);
	}

	/** @return the seat designs accepted by the script API */
	@ZenMethod
	public static String[] styles() {
		return Arrays.stream(Style.values()).map(style -> style.id).toArray(String[]::new);
	}

	/** @return wood suffixes enabled for this installation */
	@ZenMethod
	public static String[] woods() {
		return FurnitureWoods.getEnabledWoodSuffixes(VictorianAgeFurniture.MODID).toArray(new String[0]);
	}

	/** @return the upholstery names used by Core */
	@ZenMethod
	public static String[] colours() {
		return Arrays.stream(UpholsteryColour.values()).map(UpholsteryColour::getSerializedName).toArray(String[]::new);
	}

	/**
	 * @param style design from {@link #styles()}
	 * @param wood suffix from {@link #woods()}
	 * @param colour upholstery from {@link #colours()}
	 * @return one seat with the same metadata and colour tag as a crafted seat
	 */
	@ZenMethod
	public static IItemStack get(String style, String wood, String colour) {
		Style design = Arrays.stream(Style.values()).filter(s -> s.id.equals(style)).findFirst()
			.orElseThrow(() -> new IllegalArgumentException("Unknown VAF design '" + style + "'. See Seating.styles()."));
		if (!FurnitureWoods.getEnabledWoodSuffixes(VictorianAgeFurniture.MODID).contains(wood)) {
			throw new IllegalArgumentException("Unknown or disabled VAF wood '" + wood + "'. See Seating.woods().");
		}
		Block seat = Block.getBlockFromName(VictorianAgeFurniture.MODID + ":" + design.prefix + wood);
		if (!(seat instanceof VictorianSeat)) throw new IllegalStateException("Missing VAF seat " + design.prefix + wood);
		return MineTweakerMC.getIItemStack(UpholsteryColourHelper.createStack(seat, 1, requireColour(colour)));
	}

	/**
	 * @param colour upholstery from {@link #colours()}
	 * @return the matching vanilla carpet
	 */
	@ZenMethod
	public static IItemStack carpet(String colour) {
		return MineTweakerMC.getIItemStack(ChairInitialiser.carpet(requireColour(colour)));
	}

	static UpholsteryColour requireColour(String name) {
		// Core defaults old save data to red. A typo in a removal script must never select red.
		UpholsteryColour colour = UpholsteryColour.byName(name);
		if (!colour.getSerializedName().equalsIgnoreCase(name)) {
			throw new IllegalArgumentException("Unknown VAF colour '" + name + "'. See Seating.colours().");
		}
		return colour;
	}
}
