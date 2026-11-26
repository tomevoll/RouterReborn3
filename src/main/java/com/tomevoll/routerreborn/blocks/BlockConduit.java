package com.tomevoll.routerreborn.blocks;

import java.util.IdentityHashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.property.ConnectionInfo;
import com.tomevoll.routerreborn.gui.framework.ModularMenu;
import com.tomevoll.routerreborn.iface.ICammo;
import com.tomevoll.routerreborn.iface.IWrench;
import com.tomevoll.routerreborn.tileentity.TileConduit;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Base of the item/energy/router conduits. Each side's connection (0 none, 1 cable, 2 input, 3 output) is a block
 * state property; the block entity decides the values ({@code TileConduit.stateChanged}) and rescans its neighbours
 * when they change ({@code neighborChanged} via AbstractGuiBlock, and {@link #updateShape}).
 */
public abstract class BlockConduit extends AbstractGuiBlock {

	public enum HitType {
		CONDUIT_DOWN, CONDUIT_EAST, CONDUIT_NORTH, CONDUIT_SOUTH, CONDUIT_UP, CONDUIT_WEST, CONNECTOR_DOWN, CONNECTOR_EAST, CONNECTOR_NORTH, CONNECTOR_SOUTH, CONNECTOR_UP, CONNECTOR_WEST, CORE, NONE
	}

	// (the old DOWN arm had min/max Y swapped, which 26.x rejects)
	public static final VoxelShape		CONDUIT_DOWN_AABB		= Block.box(7.25D, 0D, 7.25D, 8.75D, 7D, 8.75D);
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
	public static final VoxelShape		FULL_AABB				= Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D);

	public static final ConnectionInfo	DOWN					= ConnectionInfo.create("down");
	public static final ConnectionInfo	EAST					= ConnectionInfo.create("east");
	public static final ConnectionInfo	NORTH					= ConnectionInfo.create("north");
	public static final ConnectionInfo	SOUTH					= ConnectionInfo.create("south");
	public static final ConnectionInfo	UP						= ConnectionInfo.create("up");
	public static final ConnectionInfo	WEST					= ConnectionInfo.create("west");

	/** Connection properties indexed by {@link Direction#ordinal()}. */
	public static final ConnectionInfo[]				SIDES				= { DOWN, UP, NORTH, SOUTH, WEST, EAST };
	private static final VoxelShape[]					CONDUIT_SHAPES		= { CONDUIT_DOWN_AABB, CONDUIT_UP_AABB, CONDUIT_NORTH_AABB, CONDUIT_SOUTH_AABB,
			CONDUIT_WEST_AABB, CONDUIT_EAST_AABB };
	private static final VoxelShape[]					CONNECTOR_SHAPES	= { CONNECTOR_DOWN_AABB, CONNECTOR_UP_AABB, CONNECTOR_NORTH_AABB, CONNECTOR_SOUTH_AABB,
			CONNECTOR_WEST_AABB, CONNECTOR_EAST_AABB };
	private static final Map<BlockState, VoxelShape>	SHAPE_CACHE			= new IdentityHashMap<>();

	public BlockConduit(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(UP, 0).setValue(DOWN, 0).setValue(NORTH, 0).setValue(EAST, 0).setValue(SOUTH, 0).setValue(WEST, 0));
	}

	/**
	 * Conduit shape for a connection state (core + arms + connector plates), cached per state. Replaces the shape the
	 * old tile rebuilt every 5 ticks.
	 */
	public static VoxelShape shapeFor(@Nullable BlockState state) {
		if (state == null || !state.hasProperty(NORTH))
			return CORE_AABB;
		synchronized (SHAPE_CACHE) {
			return SHAPE_CACHE.computeIfAbsent(state, s -> {
				VoxelShape result = CORE_AABB;
				for (final Direction d : Direction.values()) {
					final int v = s.getValue(SIDES[d.ordinal()]);
					if (v >= 2)
						result = Shapes.or(result, CONNECTOR_SHAPES[d.ordinal()]);
					if (v >= 1)
						result = Shapes.or(result, CONDUIT_SHAPES[d.ordinal()]);
				}
				return result;
			});
		}
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(UP, DOWN, NORTH, EAST, SOUTH, WEST);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState();
	}

	// ---- shapes -----------------------------------------------------------------------------------------------

	private static boolean holdsCammo(CollisionContext context) {
		if (context instanceof EntityCollisionContext ec && ec.getEntity() instanceof Player player)
			return player.getMainHandItem().is(ModBlocks.ITEM_CAMMO.get()) || player.getOffhandItem().is(ModBlocks.ITEM_CAMMO.get());
		return false;
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		if (level.getBlockEntity(pos) instanceof TileConduit tile && tile.hasCammo())
			return FULL_AABB;
		return this.getShape(state, level, pos, context);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		if (level instanceof EmptyBlockGetter)
			return CORE_AABB;

		final BlockEntity tile = level.getBlockEntity(pos);
		final boolean hasCammo = tile instanceof ICammo cammo && cammo.hasCammo() && cammo.showCammo();
		if (hasCammo && !holdsCammo(context))
			return FULL_AABB;

		return shapeFor(state);
	}

	@Override
	protected boolean useShapeForLightOcclusion(BlockState state) {
		return true;
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return true;
	}

	@Override
	protected int getLightDampening(BlockState state) {
		return 0;
	}

	// ---- neighbours -------------------------------------------------------------------------------------------

	/** A neighbour changed shape/state: let the conduit rescan its sides (the connection state itself is set by the tile). */
	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction directionToNeighbour, BlockPos neighbourPos,
			BlockState neighbourState, RandomSource random) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TileConduit tile)
			tile.TileNeighborChanged(neighbourPos, level.getBlockEntity(neighbourPos));
		return state;
	}

	// ---- hit detection ----------------------------------------------------------------------------------------

	public @Nullable Direction getConduitDirectionHit(BlockState state, BlockPos pos, Vec3 hitLocation) {
		return switch (this.getHitType(hitLocation.subtract(pos.getX(), pos.getY(), pos.getZ()), state)) {
		case CONDUIT_DOWN -> Direction.DOWN;
		case CONDUIT_UP -> Direction.UP;
		case CONDUIT_NORTH -> Direction.NORTH;
		case CONDUIT_SOUTH -> Direction.SOUTH;
		case CONDUIT_EAST -> Direction.EAST;
		case CONDUIT_WEST -> Direction.WEST;
		default -> null;
		};
	}

	public @Nullable Direction getConnectorDirectionHit(BlockState state, BlockPos pos, Vec3 hitLocation) {
		return switch (this.getHitType(hitLocation.subtract(pos.getX(), pos.getY(), pos.getZ()), state)) {
		case CONNECTOR_DOWN -> Direction.DOWN;
		case CONNECTOR_UP -> Direction.UP;
		case CONNECTOR_NORTH -> Direction.NORTH;
		case CONNECTOR_SOUTH -> Direction.SOUTH;
		case CONNECTOR_EAST -> Direction.EAST;
		case CONNECTOR_WEST -> Direction.WEST;
		default -> null;
		};
	}

	public @Nullable Direction getConduitDirectionHit(BlockState state, BlockPos pos, BlockHitResult hit) {
		return this.getConduitDirectionHit(state, pos, hit.getLocation());
	}

	public @Nullable Direction getConnectorDirectionHit(BlockState state, BlockPos pos, BlockHitResult hit) {
		return this.getConnectorDirectionHit(state, pos, hit.getLocation());
	}

	private static boolean hits(VoxelShape shape, Vec3 vec) {
		return shape.bounds().inflate(0.01d).contains(vec);
	}

	private HitType getHitType(Vec3 vec, BlockState state) {
		if (state.getValue(NORTH) > 1 && hits(CONNECTOR_NORTH_AABB, vec))
			return HitType.CONNECTOR_NORTH;
		if (state.getValue(SOUTH) > 1 && hits(CONNECTOR_SOUTH_AABB, vec))
			return HitType.CONNECTOR_SOUTH;
		if (state.getValue(UP) > 1 && hits(CONNECTOR_UP_AABB, vec))
			return HitType.CONNECTOR_UP;
		if (state.getValue(DOWN) > 1 && hits(CONNECTOR_DOWN_AABB, vec))
			return HitType.CONNECTOR_DOWN;
		if (state.getValue(EAST) > 1 && hits(CONNECTOR_EAST_AABB, vec))
			return HitType.CONNECTOR_EAST;
		if (state.getValue(WEST) > 1 && hits(CONNECTOR_WEST_AABB, vec))
			return HitType.CONNECTOR_WEST;

		if (state.getValue(NORTH) > 0 && hits(CONDUIT_NORTH_AABB, vec))
			return HitType.CONDUIT_NORTH;
		if (state.getValue(SOUTH) > 0 && hits(CONDUIT_SOUTH_AABB, vec))
			return HitType.CONDUIT_SOUTH;
		if (state.getValue(UP) > 0 && hits(CONDUIT_UP_AABB, vec))
			return HitType.CONDUIT_UP;
		if (state.getValue(DOWN) > 0 && hits(CONDUIT_DOWN_AABB, vec))
			return HitType.CONDUIT_DOWN;
		if (state.getValue(EAST) > 0 && hits(CONDUIT_EAST_AABB, vec))
			return HitType.CONDUIT_EAST;
		if (state.getValue(WEST) > 0 && hits(CONDUIT_WEST_AABB, vec))
			return HitType.CONDUIT_WEST;

		if (hits(CORE_AABB, vec))
			return HitType.CORE;

		return HitType.NONE;
	}

	// ---- interaction ------------------------------------------------------------------------------------------

	/**
	 * All interaction runs here (the old single {@code use} method). Vanilla calls useItemOn first even with an empty
	 * hand, and we never return TRY_WITH_EMPTY_HAND, so {@link #useWithoutItem} is only a fallback for direct callers
	 * (e.g. the wrench's air-click).
	 */
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return this.onConduitUse(state, level, pos, player, hand, hit);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		return this.onConduitUse(state, level, pos, player, InteractionHand.MAIN_HAND, hit);
	}

	private void breakAndDrop(Level level, BlockPos pos) {
		level.removeBlock(pos, false);
		Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(this));
	}

	/**
	 * Connector click opens that side's GUI, wrench toggles conduit arm / connector direction / forced core side,
	 * sneak + wrench breaks the conduit. FAIL lets the held item's useOn run (camouflage item).
	 */
	protected InteractionResult onConduitUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		final boolean hasItemCammo = player.getMainHandItem().is(ModBlocks.ITEM_CAMMO.get());
		final BlockEntity tileentity = level.getBlockEntity(pos);
		final boolean hasCammo = tileentity instanceof ICammo cammo && cammo.hasCammo() && cammo.showCammo();
		if (hasCammo && !hasItemCammo)
			return InteractionResult.FAIL;

		if (!(tileentity instanceof TileConduit tile))
			return InteractionResult.FAIL;

		if (level.isClientSide())
			return InteractionResult.SUCCESS;

		final ItemStack held = player.getItemInHand(hand);
		final boolean wrench = !held.isEmpty() && held.getItem() instanceof IWrench;
		final boolean sneaking = player.isShiftKeyDown();

		final Direction connector = this.getConnectorDirectionHit(state, pos, hit);
		if (connector != null && !sneaking && !wrench && tile.hasGuiOnSide(connector.ordinal())) {
			if (player instanceof ServerPlayer sp)
				ModularMenu.open(sp, tile, connector);
			return InteractionResult.SUCCESS;
		}

		if (!wrench)
			return InteractionResult.FAIL;

		if (sneaking) {
			this.breakAndDrop(level, pos);
			return InteractionResult.SUCCESS;
		}

		final Direction conduit = this.getConduitDirectionHit(state, pos, hit);
		if (conduit != null)
			tile.wrenchedConduit(conduit, false);
		else if (connector != null)
			tile.wrenchedConnector(connector, false);
		else
			tile.wrenchedCore(hit.getDirection(), false);
		return InteractionResult.SUCCESS;
	}
}
