package zone.moddev.mc.victorianagefurniture;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.google.gson.Gson;

/** Recipe inputs from the same wood catalogue that supplies the model textures. */
final class WoodVariant {
	String suffix;
	String planks;
	int[] metadata;

	String modId() {
		return planks.substring(0, planks.indexOf(':'));
	}

	static WoodVariant[] catalogue() {
		try (InputStream stream = WoodVariant.class.getResourceAsStream("/assets/victorianagefurniture/woods.json")) {
			if (stream == null) throw new IllegalStateException("Missing Victorian furniture wood catalogue");
			return new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), WoodVariant[].class);
		} catch (IOException e) {
			throw new IllegalStateException("Cannot read Victorian furniture wood catalogue", e);
		}
	}
}
