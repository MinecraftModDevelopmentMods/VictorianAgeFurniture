package zone.moddev.mc.victorianagefurniture;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

import com.google.common.base.Function;
import com.google.common.collect.ImmutableMap;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ICustomModelLoader;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.IRetexturableModel;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.common.model.IModelState;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColour;
import zone.moddev.mc.skysfurniturecore.client.model.UpholsteryModelLoader;

/** Core selects the cloth colour for both item and block. VAF supplies the two matching velvet textures. */
@SideOnly(Side.CLIENT)
final class VelvetModelLoader implements ICustomModelLoader {
	private static final String MODID = VictorianAgeFurniture.MODID;
	private static final String PREFIX = "models/block/velvet/";

	static void register() {
		ModelLoaderRegistry.registerLoader(new VelvetModelLoader());
		UpholsteryModelLoader.register(MODID, name -> "velvet/" + name);
	}

	@Override
	public boolean accepts(ResourceLocation location) {
		return MODID.equals(location.getResourceDomain()) && location.getResourcePath().startsWith(PREFIX);
	}

	@Override
	public IModel loadModel(ResourceLocation location) throws Exception {
		String name = location.getResourcePath().substring(PREFIX.length());
		IModel model = ModelLoaderRegistry.getModel(new ResourceLocation(MODID, "block/" + name));
		return new VelvetModel((IRetexturableModel) model);
	}

	@Override public void onResourceManagerReload(IResourceManager manager) { }

	private static final class VelvetModel implements IRetexturableModel {
		private final IRetexturableModel base;

		VelvetModel(IRetexturableModel base) {
			this.base = base;
		}

		private static String fabric(UpholsteryColour colour) {
			String name = colour == UpholsteryColour.RED ? "claret" : colour.getSerializedName();
			return MODID + ":blocks/" + name;
		}

		@Override
		public Collection<ResourceLocation> getTextures() {
			Set<ResourceLocation> textures = new LinkedHashSet<>(base.getTextures());
			for (UpholsteryColour colour : UpholsteryColour.values()) {
				textures.add(new ResourceLocation(fabric(colour) + "_velvet"));
				textures.add(new ResourceLocation(fabric(colour) + "_tufts"));
			}
			return textures;
		}

		@Override
		public IModel retexture(ImmutableMap<String, String> textures) {
			// Core 1.10 supplies the vanilla wool sprite in the cloth slot, including silver for light gray.
			for (UpholsteryColour colour : UpholsteryColour.values()) {
				if (("minecraft:blocks/wool_colored_" + colour.getTextureName()).equals(textures.get("cloth"))) {
					String fabric = fabric(colour);
					return base.retexture(ImmutableMap.of("velvet", fabric + "_velvet", "tuft", fabric + "_tufts"));
				}
			}
			return base.retexture(textures);
		}

		@Override public Collection<ResourceLocation> getDependencies() { return base.getDependencies(); }
		@Override public IModelState getDefaultState() { return base.getDefaultState(); }

		@Override
		public IBakedModel bake(IModelState state, VertexFormat format, Function<ResourceLocation, TextureAtlasSprite> textures) {
			return base.bake(state, format, textures);
		}
	}
}
