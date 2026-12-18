package zone.moddev.mc.victorianagefurniture;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import zone.moddev.mc.skysfurniturecore.SkysFurnitureCore;

/** Forge entry point for Victorian Age Furniture. */
@Mod(modid = VictorianAgeFurniture.MODID, name = "Victorian Age Furniture",
	version = VictorianAgeFurniture.VERSION, acceptedMinecraftVersions = "[1.10.2]",
	dependencies = "required-after:" + SkysFurnitureCore.MODID + "@[0.1.0.110021]")
public final class VictorianAgeFurniture {
	public static final String MODID = "victorianagefurniture";
	public static final String VERSION = "0.1.0.110021";
	private final ChairInitialiser chairs = new ChairInitialiser();

	/**
	 * Register enabled wood variants on both sides.
	 * @param event Forge's common pre-initialisation event
	 */
	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		event.getModLog().info("Victorian Age Furniture {} with Sky's Furniture Core. Iron Age Furniture loaded = {}",
			VERSION, Loader.isModLoaded("ironagefurniture"));
		Configuration config = new Configuration(event.getSuggestedConfigurationFile());
		config.load();
		chairs.registerBlocks(config);
		if (config.hasChanged()) config.save();
		if (event.getSide().isClient()) chairs.registerModels();
	}

	/**
	 * Add recipes once optional wood providers are ready.
	 * @param event Forge's common initialisation event
	 */
	@Mod.EventHandler
	public void init(FMLInitializationEvent event) {
		chairs.registerRecipes();
	}

	/** Register the optional ZenScript helpers before CraftTweaker loads pack scripts.
	 * @param event Forge's post-initialisation event
	 */
	@Mod.EventHandler
	public void postInit(FMLPostInitializationEvent event) {
		if (Loader.isModLoaded("MineTweaker3")) SeatingScripts.register();
	}
}
