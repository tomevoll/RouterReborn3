package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.property.ConnectionInfo;
import com.tomevoll.routerreborn.iface.ICammo;
import com.tomevoll.routerreborn.iface.IWrench;
import com.tomevoll.routerreborn.tileentity.TileConduit;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.Containers;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.network.NetworkHooks;

public abstract class BlockConduit extends AbstractGuiBlock {
//	public static final BooleanProperty CAMMO = BooleanProperty.create("cammo");
	// public static final PRopBlock COPIEDBLOCK = PRopBlock.create("cammoblock");

	public enum HitType {
		CONDUIT_DOWN, CONDUIT_EAST, CONDUIT_NORTH, CONDUIT_SOUTH, CONDUIT_UP, CONDUIT_WEST, CONNECTOR_DOWN, CONNECTOR_EAST, CONNECTOR_NORTH, CONNECTOR_SOUTH, CONNECTOR_UP, CONNECTOR_WEST, CORE, NONE
	}

	public static final VoxelShape		CONDUIT_DOWN_AABB		= Block.box(7.25D, 7D, 7.25D, 8.75D, 0D, 8.75D);
	public static final VoxelShape		CONDUIT_EAST_AABB		= Block.box(9D, 7.25D, 7.25D, 16D, 8.75D, 8.75D);
	public static final VoxelShape		CONDUIT_NORTH_AABB		= Block.box(7.25D, 7.25D, 0D, 8.75D, 8.75D, 7D);
	public static final VoxelShape		CONDUIT_SOUTH_AABB		= Block.box(7.25D, 7.25D, 9D, 8.75D, 8.75D, 16D);
	public static final VoxelShape		CONDUIT_UP_AABB			= Block.box(7.25D, 9D, 7.25D, 8.75D, 16D, 8.75D);
	public static final VoxelShape		CONDUIT_WEST_AABB		= Block.box(0D, 7.25D, 7.25D, 7D, 8.75D, 8.75D);
	public static final VoxelShape		CONNECTOR_DOWN_AABB		= Shapes.or(Block.box(3D, 0D, 3D, 13D, 1D, 13D), Block.box(6D, 1D, 6D, 10D, 2D, 10D));
	public static final VoxelShape		CONNECTOR_EAST_AABB		= Shapes.or(Block.box(15D, 3D, 3D, 16D, 13D, 13D), Block.box(14D, 6D, 6D, 15D, 10D, 10D));
	public static final VoxelShape		CONNECTOR_NORTH_AABB	= Shapes.or(Block.box(3D, 3D, 0D, 13D, 13D, 1D), Block.box(6D, 6D, 1D, 10D, 10D, 2D));
	public static final VoxelShape		CONNECTOR_SOUTH_AABB	= Shapes.or(Block.box(3D, 3D, 15D, 13D, 13D, 16D), Block.box(6D, 6D, 14D, 10D, 10D, 15D));
	public static final VoxelShape		CONNECTOR_UP_AABB		= Shapes.or(Block.box(3D, 15D, 3D, 13D, 16D, 13D), Block.box(6D, 14D, 6D, 10D, 15D, 10D));
	public static final VoxelShape		CONNECTOR_WEST_AABB		= Shapes.or(Block.box(0D, 3D, 3D, 1D, 13D, 13D), Block.box(1D, 6D, 6D, 2D, 10D, 10D));
	public static final VoxelShape		CORE_AABB				= Block.box(7.0D, 7.0D, 7.0D, 9.0D, 9.0D, 9.0D);
	public static final ConnectionInfo	DOWN					= ConnectionInfo.create("down");
	public static final ConnectionInfo	EAST					= ConnectionInfo.create("east");
	public static final VoxelShape		FULL_AABB				= Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D);
	public static final ConnectionInfo	NORTH					= ConnectionInfo.create("north");
	public static final ConnectionInfo	SOUTH					= ConnectionInfo.create("south");
	public static final ConnectionInfo	UP						= ConnectionInfo.create("up");

	public static final ConnectionInfo	WEST					= ConnectionInfo.create("west");

	public BlockConduit(Properties properties) {
		super(properties.dynamicShape().notSolid());

	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(UP, DOWN, NORTH, EAST, SOUTH, WEST);
	}

	@SuppressWarnings("deprecation")
	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter reader, BlockPos pos) {
		return super.getCollisionShape(state, reader, pos);
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
		/*
		 * if( !(worldIn instanceof Level)) { return CORE_AABB;
		 *
		 * } else { Level w = (Level)worldIn; if(!w.isClientSide()) { return CORE_AABB; }
		 *
		 * }
		 *
		 * boolean hasItemCammo = false;
		 *
		 *
		 *
		 * if (context.getEntity() instanceof Player) { Player player = (Player) context.getEntity(); hasItemCammo = player.getMainHandItem().getItem().equals(ModBlocks.ITEM_WRENCH.getItem()) ||
		 * player.getOffhandItem().getItem().equals(ModBlocks.ITEM_WRENCH .getItem());
		 *
		 * }
		 *
		 */
		// if (state.get(CAMMO) ) //&& !hasItemCammo)
		final BlockEntity tile = worldIn.getBlockEntity(pos);
		if (tile instanceof TileConduit && ((TileConduit) tile).hasCammo())
			return FULL_AABB;
		else
			return this.getShape(state, worldIn, pos, context);
	}

	@SuppressWarnings("incomplete-switch")
	public Direction getConduitDirectionHit(BlockState state, Level world, BlockPos pos, BlockHitResult hit) {
		final Vec3	res			= hit.getHitVec().subtract(new Vec3(pos.getX(), pos.getY(), pos.getZ()));
		final HitType	part_hit	= this.getHitType(res, state);

		Direction		connector	= null;
		switch (part_hit) {
		case CONDUIT_DOWN:
			connector = Direction.DOWN;
			break;
		case CONDUIT_UP:
			connector = Direction.UP;
			break;
		case CONDUIT_NORTH:
			connector = Direction.NORTH;
			break;
		case CONDUIT_SOUTH:
			connector = Direction.SOUTH;
			break;
		case CONDUIT_EAST:
			connector = Direction.EAST;
			break;
		case CONDUIT_WEST:
			connector = Direction.WEST;
			break;
		}
		return connector;
	}

	@SuppressWarnings("incomplete-switch")
	public Direction getConnectorDirectionHit(BlockState state, Level world, BlockPos pos, BlockHitResult hit) {
		final Vec3	res			= hit.getHitVec().subtract(new Vec3(pos.getX(), pos.getY(), pos.getZ()));
		final HitType	part_hit	= this.getHitType(res, state);

		Direction		connector	= null;
		switch (part_hit) {
		case CONNECTOR_DOWN:
			connector = Direction.DOWN;
			break;
		case CONNECTOR_UP:
			connector = Direction.UP;
			break;
		case CONNECTOR_NORTH:
			connector = Direction.NORTH;
			break;
		case CONNECTOR_SOUTH:
			connector = Direction.SOUTH;
			break;
		case CONNECTOR_EAST:
			connector = Direction.EAST;
			break;
		case CONNECTOR_WEST:
			connector = Direction.WEST;
			break;
		}
		return connector;
	}

	private HitType getHitType(Vec3 vec, BlockState state) {
		if (state.get(NORTH).getCommandResult() > 1)
			if (CONNECTOR_NORTH_AABB.getBoundingBox().grow(0.01d).contains(vec))
				return HitType.CONNECTOR_NORTH;
		if (state.get(SOUTH).getCommandResult() > 1)
			if (CONNECTOR_SOUTH_AABB.getBoundingBox().grow(0.01d).contains(vec))
				return HitType.CONNECTOR_SOUTH;
		if (state.get(UP).getCommandResult() > 1)
			if (CONNECTOR_UP_AABB.getBoundingBox().grow(0.01d).contains(vec))
				return HitType.CONNECTOR_UP;
		if (state.get(DOWN).getCommandResult() > 1)
			if (CONNECTOR_DOWN_AABB.getBoundingBox().grow(0.01d).contains(vec))
				return HitType.CONNECTOR_DOWN;
		if (state.get(EAST).getCommandResult() > 1)
			if (CONNECTOR_EAST_AABB.getBoundingBox().grow(0.01d).contains(vec))
				return HitType.CONNECTOR_EAST;
		if (state.get(WEST).getCommandResult() > 1)
			if (CONNECTOR_WEST_AABB.getBoundingBox().grow(0.01d).contains(vec))
				return HitType.CONNECTOR_WEST;

		if (state.get(NORTH).getCommandResult() > 0)
			if (CONDUIT_NORTH_AABB.getBoundingBox().grow(0.01d).contains(vec))
				return HitType.CONDUIT_NORTH;
		if (state.get(SOUTH).getCommandResult() > 0)
			if (CONDUIT_SOUTH_AABB.getBoundingBox().grow(0.01d).contains(vec))
				return HitType.CONDUIT_SOUTH;
		if (state.get(UP).getCommandResult() > 0)
			if (CONDUIT_UP_AABB.getBoundingBox().grow(0.01d).contains(vec))
				return HitType.CONDUIT_UP;
		if (state.get(DOWN).getCommandResult() > 0)
			if (CONDUIT_DOWN_AABB.getBoundingBox().grow(0.01d).contains(vec))
				return HitType.CONDUIT_DOWN;
		if (state.get(EAST).getCommandResult() > 0)
			if (CONDUIT_EAST_AABB.getBoundingBox().grow(0.01d).contains(vec))
				return HitType.CONDUIT_EAST;
		if (state.get(WEST).getCommandResult() > 0)
			if (CONDUIT_WEST_AABB.getBoundingBox().grow(0.01d).contains(vec))
				return HitType.CONDUIT_WEST;

		if (CORE_AABB.getBoundingBox().grow(0.01d).contains(vec))
			return HitType.CORE;

		return HitType.NONE;
	}

	@Override
	public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
		return 0;
	}

	@Override
	public VoxelShape getRenderShape(BlockState state, BlockGetter worldIn, BlockPos pos) {
		if ((worldIn instanceof EmptyBlockGetter))
			return CORE_AABB;

		final Minecraft		mc			= Minecraft.getInstance();
		boolean				hasCammo	= false;
		final BlockEntity	tile		= worldIn.getBlockEntity(pos);
		if (tile instanceof TileConduit)
			hasCammo = ((TileConduit) tile).hasCammo() && ((TileConduit) tile).showCammo();

		return (mc.player.getMainHandItem().getItem().equals(ModBlocks.ITEM_CAMMO.getItem()) || !hasCammo ? CORE_AABB : FULL_AABB);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {

		if ((worldIn instanceof EmptyBlockGetter))
			return CORE_AABB;
		boolean hasItemCammo = false;

		if (context.getEntity() instanceof Player) {
			final Player player = (Player) context.getEntity();
			hasItemCammo = player.getMainHandItem().getItem().equals(ModBlocks.ITEM_CAMMO.getItem()) || player.getOffhandItem().getItem().equals(ModBlocks.ITEM_CAMMO.getItem());

		}
		boolean				hasCammo	= false;
		final BlockEntity	tile		= worldIn.getBlockEntity(pos);
		if (tile instanceof ICammo)
			hasCammo = ((ICammo) tile).hasCammo() && ((TileConduit) tile).showCammo();

		if (hasCammo && !hasItemCammo)
			return FULL_AABB;

		if (tile != null && tile instanceof TileConduit)
			return ((TileConduit) tile).getShape();
		else
			return CORE_AABB;
	}

	@Override
	public StateDefinition<Block, BlockState> getStateDefinition() {
		return super.getStateDefinition();
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {

		return this.defaultBlockState().setValue(UP, 0).setValue(DOWN, 0).setValue(NORTH, 0).setValue(EAST, 0).setValue(SOUTH, 0).setValue(WEST, 0);
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	public boolean useShapeForLightOcclusion(BlockState state) {
		return true;
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {

		boolean hasItemCammo = false;
		// if(worldIn.get)

		hasItemCammo = player.getMainHandItem().getItem().equals(ModBlocks.ITEM_CAMMO.getItem());
		boolean				hasCammo	= false;
		final BlockEntity	tileentity	= world.getBlockEntity(pos);
		if (tileentity instanceof ICammo)
			hasCammo = ((ICammo) tileentity).hasCammo() && ((TileConduit) tileentity).showCammo();
		if (hasCammo && !hasItemCammo)
			return InteractionResult.FAIL;

		if (tileentity instanceof TileConduit) {
			if (!world.isClientSide) {

				final boolean		wrench		= (!player.getItemInHand(hand).isEmpty() && player.getItemInHand(hand).getItem() instanceof IWrench);

				final TileConduit	tile		= (TileConduit) tileentity;
				// Vec3 ii = hit.getHitVec();
				// use this to find what connector or conduit was hit

				final Direction		connector	= this.getConnectorDirectionHit(state, world, pos, hit);
				if (connector != null && !player.isShiftKeyDown() && !wrench)
					if (tile.hasGuiOnSide(connector.getIndex())) {
						tile.setGuiDir(connector);
						NetworkHooks.openGui((ServerPlayer) player, tile, (buf) -> {
							buf.writeBlockPos(tile.getPos());
							buf.writeInt(connector.getIndex());
						});
						return InteractionResult.SUCCESS;
					}

				final Direction conduit = this.getConduitDirectionHit(state, world, pos, hit);

				if (conduit != null)
					if (wrench)
						if (!player.isShiftKeyDown()) {
							tile.wrenchedConduit(conduit, player.isShiftKeyDown());
							// player.displayClientMessage(new StringTextComponent("NETWORK ID: " + tile.getNetworkID().toString() + " SIZE: " + WorldGridHandler.getGridSize(world, tile.getNetworkID())), false);
							return InteractionResult.SUCCESS;
						} else {
							world.removeBlock(pos, false);
							Containers.dropItemStack(world, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(this));
							return InteractionResult.SUCCESS;
						}
				if (connector != null)
					if (wrench)
						if (!player.isShiftKeyDown()) {

							tile.wrenchedConnector(connector, player.isShiftKeyDown());

							return InteractionResult.SUCCESS;
						} else {
							world.removeBlock(pos, false);
							Containers.dropItemStack(world, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(this));
							return InteractionResult.SUCCESS;
						}

				if (wrench)
					if (!player.isShiftKeyDown()) {
						tile.wrenchedCore(hit.getDirection(), player.isShiftKeyDown());
						return InteractionResult.SUCCESS;
					} else {
						world.removeBlock(pos, false);
						Containers.dropItemStack(world, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(this));
						return InteractionResult.SUCCESS;
					}

				return InteractionResult.FAIL;

			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.FAIL;
	}

	@Override
	public void wasExploded(Level worldIn, BlockPos pos, Explosion explosionIn) {
		if (!worldIn.isClientSide()) {
			final BlockEntity tile = worldIn.getBlockEntity(pos);
			if (tile instanceof TileConduit)
				if (((TileConduit) tile).getNetworkID() != null)
					((TileConduit) tile).invalidateNetwork();
		}
		super.wasExploded(worldIn, pos, explosionIn);
	}

	@Override
	public void destroy(LevelAccessor worldIn, BlockPos pos, BlockState state) {

		super.destroy(worldIn, pos, state);
	}

	@Override
	public void onRemove(BlockState state, Level worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
		if (state.getBlock() != newState.getBlock()) {
			final BlockEntity tileentity = worldIn.getBlockEntity(pos);
			if (tileentity instanceof TileConduit)
				//
				((TileConduit) tileentity).dropExtraItems();
		} else
			state.initCache();
		// call this so the tileentity get removed
		super.onRemove(state, worldIn, pos, newState, isMoving);
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
		return true;
	}

	@Override
	public boolean removedByPlayer(BlockState state, Level world, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {

		if (!world.isClientSide()) {
			final BlockEntity tile = world.getBlockEntity(pos);
			if (tile instanceof TileConduit)
				if (((TileConduit) tile).getNetworkID() != null)
					((TileConduit) tile).invalidateNetwork();
		}

		// Block.byItem(Items.ACACIA_PLANKS)
		return super.removedByPlayer(state, world, pos, player, willHarvest, fluid);
	}

}
