package com.tomevoll.routerreborn.tileentity;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.BlockConduit;
import com.tomevoll.routerreborn.cablenetwork.Grid;
import com.tomevoll.routerreborn.cablenetwork.WorldGridHandler;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.modules.ModuleInputOutPutServer;
import com.tomevoll.routerreborn.gui.block.modules.ModuleInputOutputClient;
import com.tomevoll.routerreborn.iface.ICammo;
import com.tomevoll.routerreborn.iface.IConnector;
import com.tomevoll.routerreborn.renderer.modelproperties.PropertyBlockState;
import com.tomevoll.routerreborn.renderer.modelproperties.PropertyInteger;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractConduitConnector;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import java.util.UUID;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import com.tomevoll.routerreborn.tileentity.TickableTile;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.model.data.IModelData;
import net.minecraftforge.client.model.data.ModelDataMap;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.registries.ForgeRegistries;

public abstract class TileConduit extends AbstractGuiTile implements TickableTile, ICammo {

	public static final PropertyBlockState<BlockState>	BLOCKSTATE			= new PropertyBlockState<BlockState>();
	public static final int								CONNECTOR_CABLE		= 1;
	public static final int								CONNECTOR_INPUT		= 2;
	public static final int								CONNECTOR_NONE		= 0;
	public static final int								CONNECTOR_OUTPUT	= 3;
	public static final int								REDSTONE_HIGH		= 1;
	public static final int								REDSTONE_LOW		= 2;
	public static final int								REDSTONE_NONE		= 0;
	public static final PropertyInteger<Integer>		STATECOLOR			= new PropertyInteger<Integer>();

	public static void markBlockForUpdate(Level world, BlockPos pos) {
		if (world.isClientSide)
			return;

		world.markAndNotifyBlock(pos, world.getChunkAt(pos), world.getBlockState(pos), world.getBlockState(pos), 3, 0);
		// ((ServerWorld) world).blockEntityChanged(pos, null);
	}

	protected AbstractConduitConnector[]	_connection;							// = new Connector[6];
	private int								cammoColor;
	private boolean							cammoshow			= false;
	private BlockState						cammoState;
	protected int							currentOutputIndex	= -1;
	protected UUID							ID					= null;
	private boolean							lastCammostate		= false;
	protected int							lastOutputSide		= 0;
	BlockState								lastState			= null;
	public int								lastTab				= 0;
	boolean									needRescan			= true;
	private final boolean[]					renderside			= new boolean[6];
	int										rstone				= -1;
	protected int							side				= -1;

	VoxelShape								voxelshape;

	public TileConduit(BlockEntityType<?> tileEntityTypeIn) {
		super(tileEntityTypeIn);

	}

	private boolean shouldConnectTo(Direction opposite) {
		return !this._connection[opposite.getIndex()].getForced();
	}

	boolean checkRedstone(int side) {
		if (this._connection[side].getRedstoneMode() == REDSTONE_NONE)
			return true;

		if (this.rstone > 0)
			return this._connection[side].getRedstoneMode() == REDSTONE_HIGH;
		else
			return this._connection[side].getRedstoneMode() == REDSTONE_LOW;
	}

	private void createVoxelShape(BlockState state) {

		// fixes really slow loading of the game as this is called multiple times
		// without a world
		// Any item of this conduit will always be just the core so lets not generate
		// any hitboxes when not needed
		VoxelShape result = BlockConduit.CORE_AABB;
		// BlockState state = getBlockState();

		if (state != null && state.hasProperty(BlockConduit.NORTH)) {
			switch (state.get(BlockConduit.NORTH).getCommandResult()) {
			case 2:
			case 3:
				result = Shapes.or(result, BlockConduit.CONNECTOR_NORTH_AABB);
			case 1:
				result = Shapes.or(result, BlockConduit.CONDUIT_NORTH_AABB);
			}

			switch (state.get(BlockConduit.SOUTH).getCommandResult()) {
			case 2:
			case 3:
				result = Shapes.or(result, BlockConduit.CONNECTOR_SOUTH_AABB);
			case 1:
				result = Shapes.or(result, BlockConduit.CONDUIT_SOUTH_AABB);
			}

			switch (state.get(BlockConduit.UP).getCommandResult()) {
			case 2:
			case 3:
				result = Shapes.or(result, BlockConduit.CONNECTOR_UP_AABB);
			case 1:
				result = Shapes.or(result, BlockConduit.CONDUIT_UP_AABB);
			}

			switch (state.get(BlockConduit.DOWN).getCommandResult()) {
			case 2:
			case 3:
				result = Shapes.or(result, BlockConduit.CONNECTOR_DOWN_AABB);
			case 1:
				result = Shapes.or(result, BlockConduit.CONDUIT_DOWN_AABB);
			}

			switch (state.get(BlockConduit.EAST).getCommandResult()) {
			case 2:
			case 3:
				result = Shapes.or(result, BlockConduit.CONNECTOR_EAST_AABB);
			case 1:
				result = Shapes.or(result, BlockConduit.CONDUIT_EAST_AABB);
			}

			switch (state.get(BlockConduit.WEST).getCommandResult()) {
			case 2:
			case 3:
				result = Shapes.or(result, BlockConduit.CONNECTOR_WEST_AABB);
			case 1:
				result = Shapes.or(result, BlockConduit.CONDUIT_WEST_AABB);
			}
		}
		this.voxelshape = result;
	}

	@Override
	public abstract void dropExtraItems();

	@Override
	public BlockState getCammo() {
		return this.cammoState;
	}

	protected abstract int getConnectionTypeTo(BlockEntity tile, Direction side);

	public <T> net.minecraftforge.common.util.LazyOptional<T> getConnectorCapability(net.minecraftforge.common.capabilities.Capability<T> capability, Direction facing) {

		final BlockEntity tile = this.level.getBlockEntity(this.worldPosition.add(facing.getNormal()));
		// if (tile == null || tile.isRemoved()) {
		// _connection[facing.getIndex()].setTile(world.getBlockEntity(getPos().add(Direction.values()[facing.getIndex()].getNormal())));
		// }

		if (tile != null && !tile.isRemoved())
			return tile.getCapability(capability, facing.getOpposite());

		return net.minecraftforge.common.util.LazyOptional.empty();
	}

	@Override
	public Component getDisplayName() {
		return new TextComponent("TileConduit");
	}

	@Override
	public int getGuiValueOf(int par, int side) {

		switch (par) {
		case 0:
			return this._connection[side].getConnectionType(false);
		case 1:
			return this._connection[side].redstoneMode;
		case 2:
			return this._connection[side].getUseMeta() ? 1 : 0;
		case 3:
			return this._connection[side].getUseOreDict() ? 1 : 0;
		case 4:
			return this._connection[side].getWhiteList() ? 1 : 0;
		case 5:
			return this._connection[side].getKeepStock() ? 1 : 0;

		}

		return 0;
	}

	@Override
	public IModelData getModelData() {
		final ModelDataMap map = new ModelDataMap.Builder().build(); // super.getModelData().setData(ModelProperty<BlockState>, data);
		map.setData(BLOCKSTATE, this.cammoState);
		map.setData(STATECOLOR, this.cammoColor);
		return map;

	}

	public UUID getNetworkID() {
		if (this.ID == null)
			this.setNewUUID();
		return this.ID;
	}

	protected BlockEntity getTile(Direction side) {
		return this.level.getBlockEntity(this.worldPosition.add(side.getNormal()));// _connection[side.getIndex()].getTile(side);
	}

	public VoxelShape getShape() {
		if (this.voxelshape == null)
			this.createVoxelShape(this.getBlockState());
		return this.voxelshape;

	}

	@Override
	public boolean hasCammo() {
		return this.cammoState != null;
	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return true;
	}

	public void invalidateNetwork() {
		final Grid net1 = WorldGridHandler.getGrid(this.level).get(this.getNetworkID().toString());
		for (final TileConduit entry : net1.output)
			if (!entry.equals(this)) {
				entry.setNetworkID(null);
				entry.needRescan = true;
			}
		for (final TileConduit entry : net1.from)
			if (!entry.equals(this)) {
				entry.setNetworkID(null);
				entry.needRescan = true;
			}
		for (final TileConduit entry : net1.cable)
			if (!entry.equals(this)) {
				entry.setNetworkID(null);
				entry.needRescan = true;
			}
		net1.cable.clear();
		net1.from.clear();
		net1.output.clear();

		WorldGridHandler.getGrid(this.level).remove(this.getNetworkID().toString());
		this.ID = null;
		this.setChanged();

	}

	protected void nextOutput() {
		this.currentOutputIndex++;
		final Grid g = WorldGridHandler.getGrid(this.level).get(this.getNetworkID().toString());
		if (g == null || g.output == null)
			this.currentOutputIndex = -1;
		else if (this.currentOutputIndex >= g.output.size())
			this.currentOutputIndex = 0;

	}

	protected void nextOutputSide() {
		for (int i = 0; i < 6; i++) {
			this.lastOutputSide++;
			if (this.lastOutputSide >= 6)
				this.lastOutputSide = 0;
			if (this._connection[this.lastOutputSide] != null && this._connection[this.lastOutputSide].getConnectionType(false) == CONNECTOR_OUTPUT)
				return;
		}
	}

	protected void nextSide() {
		for (int i = 0; i < 6; i++) {
			this.nextSideCheck();
			if (this._connection[this.direction] != null && this._connection[this.direction].getConnectionType(false) == CONNECTOR_INPUT)
				return;
		}
	}

	protected void nextSideCheck() {
		this.direction++;
		if (this.direction >= 6) {
			this.direction = 0;
			this.nextOutput();
		}
	}

	@Override
	public void onLoad() {
		super.onLoad();
		this.needRescan = true;
	}

	@Override
	public void read(BlockState state, CompoundTag nbt) {
		super.read(state, nbt);
		// readNBT(nbt);

		if (nbt.contains("ID")) {
			final UUID id = UUID.fromString(nbt.getString("ID"));
			if (!id.equals(this.ID) && id != null) {
				this.ID = id;
				if (this.hasLevel()) {
					if (WorldGridHandler.getGrid(this.level).get(id.toString()) == null) {
						WorldGridHandler.getGrid(this.level).put(this.ID.toString(), new Grid(this.ID));
						// invalidateNetwork();
						this.needRescan = true;
					}

					final Grid g = WorldGridHandler.getGrid(this.level).get(this.getNetworkID().toString());

					if (!g.cable.contains(this))
						g.cable.add(this);
				}
			}
		}

		final ListTag connectors = nbt.getList("connectors", Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < connectors.size(); i++) {
			// 1.7.2 change to items.getCompoundTagAt(i)
			final CompoundTag	item	= connectors.getCompound(i);
			final int			index	= item.getInt("index");
			final int			ctype	= item.getInt("connectorType");
			final boolean		forced	= item.getBoolean("forced");

			if (this._connection[index].getConnectionType(true) != ctype || this._connection[index].getForced() != forced)
				this.needRescan = true;

			this._connection[index].readFromNBT(item);

		}

		if (!this.hasLevel() || !this.level.isClientSide)
			this.stateChanged();

		String blockname = null;
		if (nbt.contains("cammoblock"))
			blockname = nbt.getString("cammoblock");

		if (blockname != null) {
			final Block bl = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(blockname));
			if (bl != null) {

				if (nbt.contains("cammocolor")) {
					final int id = nbt.getInt("cammocolor");
					this.cammoColor = id;
				}

				this.cammoState = bl.defaultBlockState();
				this.lastCammostate = !this.hasCammo();
			} else
				this.cammoState = null;

		} else
			this.cammoState = null;

	}

	@Override
	public void readSyncFromNBT(CompoundTag tagCompound) {
		this.read(null, tagCompound);
	}

	@Override
	public void registerClientModules(GuiContainerBase container, Direction dir) {
		container.registerModule(new ModuleInputOutputClient(dir));

	}

	@Override
	public void registerServerModules(GuiContainerBase container, Direction dir) {
		container.registerModule(new ModuleInputOutPutServer(dir));
	}

	@Override
	public void remove() {
		/*
		 * if (this.hasLevel() && !world.isClientSide) { if (ID != null) { try { if (WorldGridHandler.getGrid(world).get(ID.toString()) != null) { WorldGridHandler.getGrid(world).get(ID.toString()).cable.remove(this);
		 * WorldGridHandler.getGrid(world).get(ID.toString()).from.remove(this); WorldGridHandler.getGrid(world).get(ID.toString()).output.remove(this); } } catch (Exception e) {
		 *
		 * } } }
		 */
		if (!this.level.isClientSide)
			this.invalidateNetwork();
		super.remove();
	}

	private void ScanNetwork() {

		boolean isDirty = false;
		for (final Direction dir : Direction.values()) {
			final BlockPos		bpos	= this.getBlockPos().add(dir.getNormal());
			final BlockEntity	tile	= this.level.getBlockEntity(bpos);
			if (tile == null || tile.isRemoved()) {
				if (this._connection[dir.getIndex()].getConnectionType(true) != CONNECTOR_NONE) {
					this._connection[dir.getIndex()].setConnectionType(this, CONNECTOR_NONE);
					isDirty = true;
				}
			} else {
				int contype = this.getConnectionTypeTo(tile, dir.getOpposite());
				if (contype == CONNECTOR_NONE)
					if (this._connection[dir.getIndex()].getConnectionType(true) != CONNECTOR_NONE) {
						this._connection[dir.getIndex()].setConnectionType(this, CONNECTOR_NONE);
						isDirty = true;
					}

				if (contype == CONNECTOR_CABLE && !this._connection[dir.getIndex()].getForced())
					if (tile instanceof TileConduit) {
						final TileConduit t = (TileConduit) tile;
						if (!t.getNetworkID().equals(this.getNetworkID()) && t.shouldConnectTo(dir.getOpposite()))
							WorldGridHandler.joinNetworks(this.level, t.getNetworkID(), this.getNetworkID());
					}

				if (tile instanceof TileConduit) {
					final TileConduit t = (TileConduit) tile;
					if (!t.shouldConnectTo(dir.getOpposite()))
						contype = CONNECTOR_NONE;
				}

				if (this._connection[dir.getIndex()].getConnectionType(true) != contype) {

					if (this._connection[dir.getIndex()].getConnectionType(true) <= CONNECTOR_CABLE)
						this._connection[dir.getIndex()].setConnectionType(this, contype);
					this._connection[dir.getIndex()].setTile(tile);

					isDirty = true;

				}
			}
		}

		if (isDirty)
			this.setChanged();
		this.stateChanged();
	}

	@Override
	public void setCammo(BlockState state, int color) {

		if (this.cammoState != null)
			this.cammoState = null;
		else
			this.cammoState = state;

		this.cammoColor = color;
		this.setChanged();
	}

	public void setNetworkID(UUID networkID) {
		this.ID = networkID;

	}

	// GRID NETWORK STUFF
	public void setNewUUID() {
		if (this.ID == null) {
			this.ID = UUID.randomUUID();
			WorldGridHandler.getGrid(this.level).put(this.ID.toString(), new Grid(this.ID));
			final Grid g = WorldGridHandler.getGrid(this.level).get(this.getNetworkID().toString());
			if (!g.cable.contains(this))
				g.cable.add(this);

			this.setChanged();
		} else {
			if (WorldGridHandler.getGrid(this.level).get(this.ID.toString()) == null)
				WorldGridHandler.getGrid(this.level).put(this.ID.toString(), new Grid(this.ID));

			final Grid g = WorldGridHandler.getGrid(this.level).get(this.getNetworkID().toString());

			if (!g.cable.contains(this))
				g.cable.add(this);
		}
	}

	@Override
	public void setValue(int id, int value, int side) {
		switch (id) {
		case 0:
			if (this._connection[side].getConnectionType(false) != value) {
				this._connection[side].setConnectionType(this, value);
				if (!this.level.isClientSide) {
					this.stateChanged();
					this.needRescan = true;
				}
			}
			break;
		case 1:
			this._connection[side].redstoneMode = value;
			break;
		case 2:
			this._connection[side].setUseMeta(value == 1);
			break;
		case 3:
			this._connection[side].setUseOreDict(value == 1);
			break;
		case 4:
			this._connection[side].setWhiteList(value == 1);
			break;
		case 5:
			this._connection[side].setKeepStock(value == 1);
			break;

		}

	}

	@Override
	public boolean shouldRender(Direction dir) {
		return renderside[dir.getIndex()];
	}

	@Override
	public boolean showCammo() {
		return !this.cammoshow;
	}

	protected void stateChanged() {
		this.setNewUUID();
		final Grid	g			= WorldGridHandler.getGrid(this.level).get(this.getNetworkID().toString());
		boolean		hasOutput	= false;
		boolean		hasInput	= false;
		for (final IConnector con : this._connection) {
			if (con.getConnectionType(false) == CONNECTOR_INPUT)
				hasInput = true;
			if (con.getConnectionType(false) == CONNECTOR_OUTPUT)
				hasOutput = true;
		}

		if (hasInput) {
			if (!g.from.contains(this))
				g.from.add(this);
		} else
			g.from.remove(this);

		if (hasOutput) {
			if (!g.output.contains(this))
				g.output.add(this);
		} else
			g.output.remove(this);

		if (!g.cable.contains(this))
			g.cable.add(this);

		if (this.level != null && this.getBlockState() != null)
			if (this.getBlockState().get(BlockConduit.UP).getCommandResult() != this._connection[Direction.UP.getIndex()].getConnectionType(false) || this.getBlockState().get(BlockConduit.DOWN).getCommandResult() != this._connection[Direction.DOWN
					.getIndex()].getConnectionType(false) || this.getBlockState().get(BlockConduit.NORTH).getCommandResult() != this._connection[Direction.NORTH.getIndex()].getConnectionType(false) || this.getBlockState().get(BlockConduit.SOUTH)
							.getCommandResult() != this._connection[Direction.SOUTH.getIndex()].getConnectionType(false) || this.getBlockState().get(BlockConduit.EAST).getCommandResult() != this._connection[Direction.EAST.getIndex()].getConnectionType(false)
					|| this.getBlockState().get(BlockConduit.WEST).getCommandResult() != this._connection[Direction.WEST.getIndex()].getConnectionType(false)) {

				final BlockState newState = this.getBlockState().setValue(BlockConduit.UP, this._connection[Direction.UP.getIndex()].getConnectionType(false)).setValue(BlockConduit.DOWN, this._connection[Direction.DOWN.getIndex()]
						.getConnectionType(false)).setValue(BlockConduit.NORTH, this._connection[Direction.NORTH.getIndex()].getConnectionType(false)).setValue(BlockConduit.SOUTH, this._connection[Direction.SOUTH.getIndex()].getConnectionType(false))
						.setValue(BlockConduit.EAST, this._connection[Direction.EAST.getIndex()].getConnectionType(false)).setValue(BlockConduit.WEST, this._connection[Direction.WEST.getIndex()].getConnectionType(false));
				this.level.setBlock(this.worldPosition, newState, 3);

				this.setChanged();

				// currentOutputIndex = 0;
			}

	}

	@Override
	public void tick() {
		if (this.hasLevel() && !this.level.isClientSide && this.needRescan) {
			this.needRescan = false;
			this.setNewUUID();
			this.ScanNetwork();
		}

		if (this.level.getLevelData().getGameTime() % 5 == 0)
			if (!this.getBlockState().equals(this.lastState)) {
				this.lastState = this.getBlockState();
				this.createVoxelShape(this.lastState);
			}

		if (!this.level.isClientSide) {
			if (this.lastCammostate != this.hasCammo()) {
				this.lastCammostate = this.hasCammo();
				this.level.markAndNotifyBlock(this.getBlockPos(), this.level.getChunkAt(this.getBlockPos()), this.level.getBlockState(this.getBlockPos()), this.level.getBlockState(this.getBlockPos()), 3, 0);
			}

			if ((this.rstone == -1) || (this.level.getLevelData().getGameTime() % 20 == 0))
				this.rstone = this.isBlockIndirectlyGettingPowered(this.worldPosition);

		}

		if (this.level.isClientSide) {

			final Minecraft		mc		= Minecraft.getInstance();
			final BlockState	state	= this.level.getBlockState(this.worldPosition);

			if (this.lastCammostate != this.hasCammo()) {
				this.lastCammostate = this.hasCammo();
				state.initCache();
				// world.setBlock(pos, state, 3);
				this.level.markAndNotifyBlock(this.getBlockPos(), this.level.getChunkAt(this.getBlockPos()), state, state, 3, 512);
				// world.updateNeighborsAt(pos, state.getBlock());
				this.level.getLightEngine().checkBlock(this.worldPosition);
				this.level.setBlocksDirty(this.getBlockPos(), state, state);
				this.requestModelDataUpdate();
			}

			if (mc.player.getMainHandItem().getItem().equals(ModBlocks.ITEM_CAMMO.getItem())) {

				if (!this.cammoshow) {

					for (final Direction dir : Direction.values()) {
						final BlockEntity tile = this.level.getBlockEntity(this.worldPosition.add(dir.getNormal()));
						if (tile instanceof ICammo)
							this.renderside[dir.getIndex()] = !((ICammo) tile).hasCammo();
						else
							this.renderside[dir.getIndex()] = true;
					}

					this.cammoshow = true;
					// world.setBlock(pos, state, 3);//(getPos(), world.getChunkAt(getPos()), state, state, 3, 0);
					state.initCache();
					// world.setBlock(pos, state, 3);
					this.level.markAndNotifyBlock(this.getBlockPos(), this.level.getChunkAt(this.getBlockPos()), state, state, 3, 512);
					// world.updateNeighborsAt(pos, state.getBlock());
					// world.getLightEngine().checkBlock(pos);
					this.level.setBlocksDirty(this.getBlockPos(), state, state);
				}
			} else if (this.cammoshow) {
				this.cammoshow = false;
				state.initCache();
				// world.setBlock(pos, state, 3);
				this.level.markAndNotifyBlock(this.getBlockPos(), this.level.getChunkAt(this.getBlockPos()), state, state, 3, 512);

				// world.updateNeighborsAt(pos, state.getBlock());
				// world.getLightEngine().checkBlock(pos);
				// state.notify();
				this.level.setBlocksDirty(this.getBlockPos(), state, state);

			}

		}

	}

	@Override
	public void TileNeighborChanged(BlockPos target, BlockEntity tile) {
		if (!this.level.isClientSide) {
			this.setNewUUID(); // Create new uuid if none exist
			this.needRescan = true;

		} else {

		}
	}

	public void wrenchedConduit(Direction side, boolean isSneaking) {

		if (!isSneaking) {
			final int ct = this._connection[side.getIndex()].getConnectionType(true);
			if (ct > CONNECTOR_NONE) {
				this._connection[side.getIndex()].setForced(this, !this._connection[side.getIndex()].getForced());
				if (this._connection[side.getIndex()].getForced()) {
					this.invalidateNetwork();
					this.ID = null;
					this.needRescan = true;
				}
				this.stateChanged();
				this.setChanged();
			}
		}

	}

	public void wrenchedConnector(Direction side, boolean isSnakeing) {
		// Minecraft.getInstance().player.displayClientMessage(new TextComponent("Wrenched Connector: " + side.getString()), false);
		if (!isSnakeing) {
			final int ct = this._connection[side.getIndex()].getConnectionType(true);
			if (ct == CONNECTOR_INPUT)
				this._connection[side.getIndex()].setConnectionType(this, CONNECTOR_OUTPUT);
			else if (ct == CONNECTOR_OUTPUT)
				this._connection[side.getIndex()].setConnectionType(this, CONNECTOR_INPUT);

			if (ct > CONNECTOR_CABLE) {
				this.stateChanged();
				this.needRescan = true;
			}
		}
	}

	public void wrenchedCore(Direction face, boolean isSneaking) {
		// Minecraft.getInstance().player.displayClientMessage(new TextComponent("Wrenched Core: " + face.getString()), false);
		if (!isSneaking)
			if (this._connection[face.getIndex()].getForced()) {
				this._connection[face.getIndex()].setForced(this, false);
				this.needRescan = true;
				this.stateChanged();
				this.setChanged();
			}

	}

	@Override
	public CompoundTag write(CompoundTag compound) {
		compound = super.write(compound);
		// compound = fillDefaultJigsawNBT(compound);
		if (this.ID != null)
			compound.putString("ID", this.ID.toString());

		final ListTag connectors = new ListTag();
		for (int i = 0; i < Direction.values().length; i++) {
			CompoundTag dat = new CompoundTag();
			dat.putInt("index", i);
			dat = this._connection[i].save(dat);

			connectors.add(dat);
		}

		String res = null;

		if (this.cammoState != null)
			res = this.cammoState.getBlock().getRegistryName().getNamespace() + ":" + this.cammoState.getBlock().getRegistryName().getPath();

		if (res != null) {
			compound.putString("cammoblock", res);
			compound.putInt("cammocolor", this.cammoColor);
		}
		compound.put("connectors", connectors);
		return compound;
	}

	@Override
	public CompoundTag writeSyncToNBT(CompoundTag tagCompound) {
		return this.write(tagCompound);
	}

}
