package zone.moddev.mc.victorianagefurniture;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.oredict.ShapedOreRecipe;
import zone.moddev.mc.skysfurniturecore.api.display.FurnitureWoods;
import zone.moddev.mc.skysfurniturecore.api.item.ItemBlockUpholsteredFurniture;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColour;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColourHelper;

final class ChairInitialiser {
	enum Style {
		PARLOUR("parlour", ParlourChair::new, "P  ", "PCP", "S S"),
		SHORT_STOOL("stool_short", PaddedStool::shortStool, "PCP", "S S"),
		TALL_STOOL("stool_tall", PaddedStool::tallStool, "PCP", "S S", "S S"),
		ARMCHAIR("armchair", Armchair::new, "PPP", "PCP", "S S");

		final String id;
		final String prefix;
		final Supplier<VictorianSeat> factory;
		private final String[] pattern;

		Style(String id, Supplier<VictorianSeat> factory, String... pattern) {
			this.id = id;
			this.prefix = "chair_wood_victorian_" + id + "_";
			this.factory = factory;
			this.pattern = pattern;
		}

		ShapedOreRecipe recipe(Block seat, ItemStack planks, UpholsteryColour colour) {
			return new ShapedOreRecipe(UpholsteryColourHelper.createStack(seat, 1, colour),
				pattern, 'P', planks, 'C', carpet(colour), 'S', "stickWood");
		}
	}

	static ItemStack carpet(UpholsteryColour colour) {
		return new ItemStack(Blocks.CARPET, 1, colour.getCarpetMetadata());
	}

	private final Map<WoodVariant, EnumMap<Style, VictorianSeat>> chairs = new LinkedHashMap<>();
	private final EnumSet<Style> recipeStyles = EnumSet.noneOf(Style.class);
	private Item oakIcon;

	private final CreativeTabs tab = new CreativeTabs(VictorianAgeFurniture.MODID) {
		@Override
		public Item getTabIconItem() {
			return oakIcon == null ? Items.STICK : oakIcon;
		}

		@Override
		public boolean hasSearchBar() {
			return true;
		}
	};

	void registerBlocks(Configuration config) {
		for (Style style : Style.values()) {
			if (config.getBoolean(style.id, "recipes", true,
					"Add the built-in recipes for this design. Disabling them keeps the blocks and items.")) {
				recipeStyles.add(style);
			}
		}
		List<String> suffixes = new ArrayList<>();
		for (WoodVariant wood : WoodVariant.catalogue()) {
			String mod = wood.modId();
			if (!mod.equals("minecraft") && (!config.getBoolean(mod, "integrations", true,
					"Enable wood variants from " + mod) || !Loader.isModLoaded(mod))) continue;

			EnumMap<Style, VictorianSeat> seats = new EnumMap<>(Style.class);
			for (Style style : Style.values()) {
				String name = style.prefix + wood.suffix;
				VictorianSeat chair = style.factory.get();
				chair.setRegistryName(VictorianAgeFurniture.MODID, name);
				chair.setUnlocalizedName(VictorianAgeFurniture.MODID + "." + name);
				chair.setCreativeTab(tab);
				GameRegistry.register(chair);
				Item item = new ItemBlockUpholsteredFurniture(chair);
				GameRegistry.register(item.setRegistryName(chair.getRegistryName()));
				if (style == Style.PARLOUR && wood.suffix.equals("oak")) oakIcon = item;
				seats.put(style, chair);
			}
			chairs.put(wood, seats);
			suffixes.add(wood.suffix);
		}
		FurnitureWoods.register(VictorianAgeFurniture.MODID, suffixes);
	}

	@SideOnly(Side.CLIENT)
	void registerModels() {
		VelvetModelLoader.register();
		for (Map<Style, VictorianSeat> seats : chairs.values()) {
			for (VictorianSeat chair : seats.values()) {
				String name = chair.getRegistryName().getResourcePath();
				for (UpholsteryColour colour : UpholsteryColour.values()) {
					ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(chair), colour.getItemMetadata(),
						new ModelResourceLocation(VictorianAgeFurniture.MODID + ":upholstered/"
							+ colour.getSerializedName() + "/" + name, "inventory"));
				}
			}
		}
	}

	void registerRecipes() {
		// Resolve optional planks after every mod has registered its blocks.
		chairs.forEach((wood, seats) -> {
			Block planks = Block.getBlockFromName(wood.planks);
			if (planks == null || planks == Blocks.AIR || Item.getItemFromBlock(planks) == null) return;
			for (int meta : wood.metadata) {
				ItemStack plank = new ItemStack(planks, 1, meta);
				for (UpholsteryColour colour : UpholsteryColour.values()) {
					for (Style style : recipeStyles) {
						GameRegistry.addRecipe(style.recipe(seats.get(style), plank, colour));
					}
				}
			}
		});
	}
}
