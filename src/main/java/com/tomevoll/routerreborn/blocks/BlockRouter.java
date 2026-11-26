package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileEntityRouter;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockRouter<E extends BlockEntity> extends AbstractGuiBlock {

	protected static final VoxelShape	CORE_AABB	= Block.box(15.8D, 15.8D, 15.8D, 0.2D, 0.2D, 0.2D);
	protected static final VoxelShape	CORE2_AABB	= Block.box(16.0D, 0.0D, 16.0D, 0.0D, 2.0D, 0.0D);
	protected static final VoxelShape	CORE3_AABB	= Block.box(15.0D, 2.0D, 15.0D, 1.0D, 14.0D, 1.0D);
	protected static final VoxelShape	ROUTER		= Shapes.or(Shapes.or(CORE_AABB, CORE2_AABB), CORE3_AABB);

	private static boolean never(BlockState state, BlockGetter reader, BlockPos pos) {
		return true;
	}

	public BlockRouter() {

		super(Properties.create(Material.GLASS).sound(SoundType.METAL).strength(1.0f).notSolid().isViewBlocking(BlockRouter::never).isRedstoneConductor(BlockRouter::never).hasPostProcess(BlockRouter::never));

		this.setRegistryName("router");

	}

	@Override
	public BlockEntity createTileEntity(BlockState state, BlockGetter world) {
		return new TileEntityRouter();
	}

	@Override
	public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
		return 0; // worldIn.getMaxLightLevel();
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
		return CORE_AABB;// super.getShape(state, worldIn, pos, context);
	}

	@OnlyIn(Dist.CLIENT)
	public boolean hasCustomBreakingProgress(BlockState state) {
		return true;
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	public boolean useShapeForLightOcclusion(BlockState state) {
		return false;
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
		return true;
	}
}
