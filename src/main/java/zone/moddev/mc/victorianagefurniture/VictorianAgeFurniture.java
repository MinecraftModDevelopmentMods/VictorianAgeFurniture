package zone.moddev.mc.victorianagefurniture;

import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import zone.moddev.mc.skysfurniturecore.SkysFurnitureCore;

/** Forge entry point for Victorian Age Furniture. */
@Mod(modid = VictorianAgeFurniture.MODID, name = "Victorian Age Furniture",
	version = VictorianAgeFurniture.VERSION, acceptedMinecraftVersions = "[1.10.2]",
	dependencies = "required-after:" + SkysFurnitureCore.MODID + "@[0.1.0.110021]")
public final class VictorianAgeFurniture {
	public static final String MODID = "victorianagefurniture";
	public static final String VERSION = "0.1.0.110021";

	/**
	 * Report the active furniture combination on clients and dedicated servers.
	 * @param event Forge's common pre-initialisation event
	 */
	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		event.getModLog().info("Victorian Age Furniture {} with Sky's Furniture Core. Iron Age Furniture loaded = {}",
			VERSION, Loader.isModLoaded("ironagefurniture"));
	}
}
