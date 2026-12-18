package zone.moddev.mc.victorianagefurniture;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;

import net.minecraftforge.fml.common.Mod;
import org.junit.BeforeClass;
import org.junit.Test;

public class ModDeclarationTest {
	private static final Properties BUILD = new Properties();
	private final Mod mod = VictorianAgeFurniture.class.getAnnotation(Mod.class);

	@BeforeClass
	public static void loadBuildProperties() throws IOException {
		try (InputStream input = Files.newInputStream(Paths.get("gradle.properties"))) {
			BUILD.load(input);
		}
	}

	@Test
	public void targetsForge1102() {
		assertEquals("victorianagefurniture", mod.modid());
		assertEquals("[1.10.2]", mod.acceptedMinecraftVersions());
		assertEquals(BUILD.getProperty("mod_version"), mod.version());
	}

	@Test
	public void onlyCoreIsRequired() {
		assertEquals("required-after:skysfurniturecore@[" + BUILD.getProperty("furniture_core_version") + "]",
			mod.dependencies());
	}
}
