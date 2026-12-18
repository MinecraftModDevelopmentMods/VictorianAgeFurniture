package zone.moddev.mc.victorianagefurniture;

import java.util.List;

import com.google.common.collect.Lists;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.property.ExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import zone.moddev.mc.skysfurniturecore.api.seating.ChairBlock;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColourHelper;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryColourProperty;
import zone.moddev.mc.skysfurniturecore.api.upholstery.UpholsteryTile;

/** Single-block wooden seating with Core's colour stored independently of the facing. */
public abstract class VictorianSeat extends ChairBlock {
	private final SeatDefinition design;

	VictorianSeat(SeatDefinition design) {
		super(Material.WOOD, 10, 1);
		this.design = design;
	}

	@Override
	public SeatDefinition getSeatDefinition() {
		return design;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> stacks) {
		// JEI scans both blocks and items. Use Core's tagged colours in both
		// listings so the default red seat doesn't also appear without a tag.
		item.getSubItems(item, tab, stacks);
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new ExtendedBlockState(this, new IProperty<?>[] { FACING },
			new IUnlistedProperty<?>[] { UpholsteryColourProperty.COLOUR });
	}

	@Override
	public boolean hasTileEntity(IBlockState state) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new UpholsteryTile();
	}

	@Override
	public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
		super.onBlockPlacedBy(world, pos, state, placer, stack);
		if (!world.isRemote) UpholsteryColourHelper.setColour(world, pos, UpholsteryColourHelper.getColour(stack));
	}

	@Override
	public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) {
		return UpholsteryColourHelper.withRenderColour(state, world, pos);
	}

	private ItemStack colouredStack(IBlockAccess world, BlockPos pos) {
		return UpholsteryColourHelper.createStack(this, 1, UpholsteryColourHelper.getColour(world, pos));
	}

	@Override
	public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
		return colouredStack(world, pos);
	}

	@Override
	public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
		return colouredStack(world, pos);
	}

	@Override
	public List<ItemStack> getDrops(IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
		return Lists.newArrayList(colouredStack(world, pos));
	}

	@Override
	public boolean removedByPlayer(IBlockState state, World world, BlockPos pos, EntityPlayer player, boolean willHarvest) {
		if (!willHarvest || world.isRemote) return super.removedByPlayer(state, world, pos, player, willHarvest);
		// Forge 1.10 collects drops after removal. Keep the colour tile until harvestBlock finishes.
		onBlockHarvested(world, pos, state, player);
		return true;
	}

	@Override
	public void harvestBlock(World world, EntityPlayer player, BlockPos pos, IBlockState state, TileEntity tile, ItemStack tool) {
		try {
			super.harvestBlock(world, player, pos, state, tile, tool);
		} finally {
			if (world.getBlockState(pos).getBlock() == this) world.setBlockToAir(pos);
		}
	}
}
