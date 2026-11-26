package com.tomevoll.routerreborn.tileentity;

import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.BlockConduit;
import com.tomevoll.routerreborn.cablenetwork.Grid;
import com.tomevoll.routerreborn.cablenetwork.WorldGridHandler;
import com.tomevoll.routerreborn.gui.block.modules.ModuleInputOutput;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.iface.ICammo;
import com.tomevoll.routerreborn.iface.IConnector;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractConduitConnector;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;

/**
 * Base block entity of all conduits. Keeps the per-side connectors, the conduit network membership (see
 * {@link WorldGridHandler}) and the camouflage block.
 */
public abstract class TileConduit extends AbstractGuiTile implements TickableTile, ICammo {

	/** Camouflage block state for the conduit model (read by the client renderer). */
	public static final ModelProperty<BlockState>	BLOCKSTATE			= new ModelProperty<>();
	/** Camouflage tint colour (read by the client renderer). */
	public static final ModelProperty<Integer>		STATECOLOR			= new ModelProperty<>();

	public static final int							CONNECTOR_CABLE		= 1;
	public static final int							CONNECTOR_INPUT		= 2;
	public static final int							CONNECTOR_NONE		= 0;
	public static final int							CONNECTOR_OUTPUT	= 3;
	public static final int							REDSTONE_HIGH		= 1;
	public static final int							REDSTONE_LOW		= 2;
	public static final int							REDSTONE_NONE		= 0;

	/** Block state from a "namespace:path" id (camouflage save format), or null if unknown. */
	public static @Nullable BlockState blockFromId(@Nullable String id) {
		if (id == null || id.isEmpty())
			return null;
		final Identifier rl = Identifier.tryParse(id);
		if (rl == null)
			return null;
		return BuiltInRegistries.BLOCK.getOptional(rl).map(Block::defaultBlockState).orElse(null);
	}

	public static String idOf(BlockState state) {
		return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
	}

	protected AbstractConduitConnector[]	_connection;
	private int								cammoColor;
	private boolean							cammoshow			= false;
	private @Nullable BlockState			cammoState;
	protected int							currentOutputIndex	= -1;
	protected @Nullable UUID				ID					= null;
	private boolean							lastCammostate		= false;
	protected int							lastOutputSide		= 0;
	public int								lastTab				= 0;
	boolean									needRescan			= true;
	private final boolean[]					renderside			= new boolean[6];
	int										rstone				= -1;
	/** Side currently handled by the extraction round robin (was "side"), -1 = not started. */
	protected int							currentSide			= -1;

	public TileConduit(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	private boolean shouldConnectTo(Direction opposite) {
		return !this._connection[opposite.ordinal()].getForced();
	}

	boolean checkRedstone(int side) {
		if (this._connection[side].getRedstoneMode() == REDSTONE_NONE)
			return true;

		if (this.rstone > 0)
			return this._connection[side].getRedstoneMode() == REDSTONE_HIGH;
		else
			return this._connection[side].getRedstoneMode() == REDSTONE_LOW;
	}

	@Override
	public abstract void dropExtraItems();

	protected abstract int getConnectionTypeTo(BlockEntity tile, Direction side);

	// ---- camouflage ------------------------------------------------------------------------------------------

	@Override
	public @Nullable BlockState getCammo() {
		return this.cammoState;
	}

	@Override
	public boolean hasCammo() {
		return this.cammoState != null;
	}

	/** Toggles the camouflage: removes it if present, otherwise sets the given state. */
	@Override
	public void setCammo(@Nullable BlockState state, int color) {
		if (this.cammoState != null)
			this.cammoState = null;
		else
			this.cammoState = state;

		this.cammoColor = color;
		this.setChanged();
		this.syncToClients();
	}

	@Override
	public boolean shouldRender(Direction dir) {
		return this.renderside[dir.ordinal()];
	}

	/** False while the local player holds the camouflage item (client), so the conduit itself is visible. */
	@Override
	public boolean showCammo() {
		return !this.cammoshow;
	}

	@Override
	public ModelData getModelData() {
		final ModelData.Builder b = ModelData.builder().with(STATECOLOR, this.cammoColor);
		if (this.cammoState != null)
			b.with(BLOCKSTATE, this.cammoState);
		return b.build();
	}

	/** Shape of the conduit for its current connection state. */
	public VoxelShape getVoxelShape() {
		return BlockConduit.shapeFor(this.getBlockState());
	}

	// ---- capabilities ----------------------------------------------------------------------------------------

	/** Capability of the block entity next to this conduit on {@code facing}, seen from the conduit. */
	public <T> LazyOptional<T> getConnectorCapability(Capability<T> capability, Direction facing) {
		if (this.level == null)
			return LazyOptional.empty();
		final BlockEntity tile = this.level.getBlockEntity(this.worldPosition.relative(facing));
		if (tile != null && !tile.isRemoved())
			return tile.getCapability(capability, facing.getOpposite());
		return LazyOptional.empty();
	}

	protected @Nullable BlockEntity getTile(Direction side) {
		return this.level == null ? null : this.level.getBlockEntity(this.worldPosition.relative(side));
	}

	// ---- GUI -------------------------------------------------------------------------------------------------

	@Override
	protected void registerModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
		if (side != null)
			modules.add(new ModuleInputOutput(side));
	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return true;
	}

	@Override
	public int getGuiValueOf(int par, int side) {
		final AbstractConduitConnector c = this._connection[side];
		return switch (par) {
		case 0 -> c.getConnectionType(false);
		case 1 -> c.redstoneMode;
		case 2 -> c.getUseMeta() ? 1 : 0;
		case 3 -> c.getUseOreDict() ? 1 : 0;
		case 4 -> c.getWhiteList() ? 1 : 0;
		case 5 -> c.getKeepStock() ? 1 : 0;
		default -> 0;
		};
	}

	@Override
	public void setValue(int id, int value, int side) {
		final AbstractConduitConnector c = this._connection[side];
		switch (id) {
		case 0:
			if (c.getConnectionType(false) != value) {
				c.setConnectionType(this, value);
				if (this.level != null && !this.level.isClientSide()) {
					this.stateChanged();
					this.needRescan = true;
				}
			}
			break;
		case 1:
			c.redstoneMode = value;
			break;
		case 2:
			c.setUseMeta(value == 1);
			break;
		case 3:
			c.setUseOreDict(value == 1);
			break;
		case 4:
			c.setWhiteList(value == 1);
			break;
		case 5:
			c.setKeepStock(value == 1);
			break;
		default:
			break;
		}
		this.setChanged();
	}

	// ---- network ---------------------------------------------------------------------------------------------

	public UUID getNetworkID() {
		if (this.ID == null)
			this.setNewUUID();
		return this.ID;
	}

	public void setNetworkID(@Nullable UUID networkID) {
		this.ID = networkID;
	}

	/** Make sure this conduit has a network id and is registered in that network's grid. */
	public void setNewUUID() {
		if (this.level == null)
			return;
		if (this.ID == null) {
			this.ID = UUID.randomUUID();
			this.setChanged();
		}
		final Grid g = WorldGridHandler.getGrid(this.level).computeIfAbsent(this.ID.toString(), k -> new Grid(this.ID));
		if (!g.cable.contains(this))
			g.cable.add(this);
	}

	/** Splits this conduit's network apart: every member forgets its id and rescans. */
	public void invalidateNetwork() {
		if (this.level == null || this.ID == null)
			return;
		final Grid net1 = WorldGridHandler.getGrid(this.level).get(this.ID.toString());
		if (net1 != null) {
			for (final TileConduit entry : net1.output)
				if (entry != this) {
					entry.setNetworkID(null);
					entry.needRescan = true;
				}
			for (final TileConduit entry : net1.input)
				if (entry != this) {
					entry.setNetworkID(null);
					entry.needRescan = true;
				}
			for (final TileConduit entry : net1.cable)
				if (entry != this) {
					entry.setNetworkID(null);
					entry.needRescan = true;
				}
			net1.cable.clear();
			net1.input.clear();
			net1.output.clear();
		}

		WorldGridHandler.getGrid(this.level).remove(this.ID.toString());
		this.ID = null;
		this.setChanged();
	}

	protected @Nullable Grid getGrid() {
		return this.level == null ? null : WorldGridHandler.getGrid(this.level).get(this.getNetworkID().toString());
	}

	protected void nextOutput() {
		this.currentOutputIndex++;
		final Grid g = this.getGrid();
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
			if (this._connection[this.currentSide] != null && this._connection[this.currentSide].getConnectionType(false) == CONNECTOR_INPUT)
				return;
		}
	}

	protected void nextSideCheck() {
		this.currentSide++;
		if (this.currentSide >= 6) {
			this.currentSide = 0;
			this.nextOutput();
		}
	}

	private void ScanNetwork() {
		boolean isDirty = false;
		for (final Direction dir : Direction.values()) {
			final AbstractConduitConnector con = this._connection[dir.ordinal()];
			final BlockEntity tile = this.level.getBlockEntity(this.worldPosition.relative(dir));
			if (tile == null || tile.isRemoved()) {
				if (con.getConnectionType(true) != CONNECTOR_NONE) {
					con.setConnectionType(this, CONNECTOR_NONE);
					isDirty = true;
				}
			} else {
				int contype = this.getConnectionTypeTo(tile, dir.getOpposite());
				if (contype == CONNECTOR_NONE && con.getConnectionType(true) != CONNECTOR_NONE) {
					con.setConnectionType(this, CONNECTOR_NONE);
					isDirty = true;
				}

				if (contype == CONNECTOR_CABLE && !con.getForced() && tile instanceof TileConduit t)
					if (!t.getNetworkID().equals(this.getNetworkID()) && t.shouldConnectTo(dir.getOpposite()))
						WorldGridHandler.joinNetworks(this.level, t.getNetworkID(), this.getNetworkID());

				if (tile instanceof TileConduit t && !t.shouldConnectTo(dir.getOpposite()))
					contype = CONNECTOR_NONE;

				if (con.getConnectionType(true) != contype) {
					// only cable/none is decided by the scan; input/output stays as the player set it
					if (con.getConnectionType(true) <= CONNECTOR_CABLE)
						con.setConnectionType(this, contype);
					isDirty = true;
				}
			}
		}

		if (isDirty)
			this.setChanged();
		this.stateChanged();
	}

	/** Updates the network input/output lists and pushes the connection types into the block state. */
	protected void stateChanged() {
		if (this.level == null)
			return;
		this.setNewUUID();
		final Grid g = this.getGrid();
		if (g == null)
			return;
		boolean hasOutput = false;
		boolean hasInput = false;
		for (final IConnector con : this._connection) {
			if (con.getConnectionType(false) == CONNECTOR_INPUT)
				hasInput = true;
			if (con.getConnectionType(false) == CONNECTOR_OUTPUT)
				hasOutput = true;
		}

		if (hasInput) {
			if (!g.input.contains(this))
				g.input.add(this);
		} else
			g.input.remove(this);

		if (hasOutput) {
			if (!g.output.contains(this))
				g.output.add(this);
		} else
			g.output.remove(this);

		if (!g.cable.contains(this))
			g.cable.add(this);

		final BlockState state = this.getBlockState();
		if (!state.hasProperty(BlockConduit.NORTH))
			return;
		BlockState newState = state;
		for (final Direction d : Direction.values())
			newState = newState.setValue(BlockConduit.SIDES[d.ordinal()], this._connection[d.ordinal()].getConnectionType(false));
		if (newState != state) {
			this.level.setBlock(this.worldPosition, newState, Block.UPDATE_ALL);
			this.setChanged();
		}
	}

	// ---- lifecycle -------------------------------------------------------------------------------------------

	@Override
	public void onLoad() {
		super.onLoad();
		this.needRescan = true;
	}

	@Override
	public void setRemoved() {
		if (this.level != null && !this.level.isClientSide())
			this.invalidateNetwork();
		super.setRemoved();
	}

	@Override
	public void tick() {
		if (this.level == null)
			return;

		if (this.level.isClientSide()) {
			ClientTick.tick(this);
			return;
		}

		if (this.needRescan) {
			this.needRescan = false;
			this.setNewUUID();
			this.ScanNetwork();
		}

		if (this.lastCammostate != this.hasCammo()) {
			this.lastCammostate = this.hasCammo();
			this.syncToClients();
		}

		if (this.rstone == -1 || this.level.getGameTime() % 20 == 0)
			this.rstone = this.isBlockIndirectlyGettingPowered(this.worldPosition);
	}

	@Override
	public void TileNeighborChanged(BlockPos target, @Nullable BlockEntity tile) {
		if (this.level != null && !this.level.isClientSide()) {
			this.setNewUUID();
			this.needRescan = true;
		}
	}

	// ---- wrench ----------------------------------------------------------------------------------------------

	public void wrenchedConduit(Direction side, boolean isSneaking) {
		if (isSneaking)
			return;
		final AbstractConduitConnector con = this._connection[side.ordinal()];
		if (con.getConnectionType(true) > CONNECTOR_NONE) {
			con.setForced(this, !con.getForced());
			if (con.getForced()) {
				this.invalidateNetwork();
				this.ID = null;
				this.needRescan = true;
			}
			this.stateChanged();
			this.setChanged();
		}
	}

	public void wrenchedConnector(Direction side, boolean isSneaking) {
		if (isSneaking)
			return;
		final AbstractConduitConnector con = this._connection[side.ordinal()];
		final int ct = con.getConnectionType(true);
		if (ct == CONNECTOR_INPUT)
			con.setConnectionType(this, CONNECTOR_OUTPUT);
		else if (ct == CONNECTOR_OUTPUT)
			con.setConnectionType(this, CONNECTOR_INPUT);

		if (ct > CONNECTOR_CABLE) {
			this.stateChanged();
			this.needRescan = true;
		}
	}

	public void wrenchedCore(Direction face, boolean isSneaking) {
		if (isSneaking)
			return;
		final AbstractConduitConnector con = this._connection[face.ordinal()];
		if (con.getForced()) {
			con.setForced(this, false);
			this.needRescan = true;
			this.stateChanged();
			this.setChanged();
		}
	}

	// ---- save / load -----------------------------------------------------------------------------------------

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		final boolean server = this.level != null && !this.level.isClientSide();

		in.getString("ID").ifPresent(s -> {
			final UUID id;
			try {
				id = UUID.fromString(s);
			} catch (final IllegalArgumentException e) {
				return;
			}
			if (!id.equals(this.ID)) {
				this.ID = id;
				if (server) {
					if (WorldGridHandler.getGrid(this.level).get(id.toString()) == null) {
						WorldGridHandler.getGrid(this.level).put(id.toString(), new Grid(id));
						this.needRescan = true;
					}
					final Grid g = WorldGridHandler.getGrid(this.level).get(id.toString());
					if (!g.cable.contains(this))
						g.cable.add(this);
				}
			}
		});

		for (final ValueInput item : in.childrenListOrEmpty("connectors")) {
			final int index = item.getIntOr("index", -1);
			if (index < 0 || index >= this._connection.length)
				continue;
			final int ctype = item.getIntOr("connectionType", 0);
			final boolean forced = item.getBooleanOr("forced", false);
			if (this._connection[index].getConnectionType(true) != ctype || this._connection[index].getForced() != forced)
				this.needRescan = true;
			this._connection[index].load(item);
		}

		// during chunk load the level isn't set yet; onLoad() schedules a rescan which calls stateChanged()
		if (server)
			this.stateChanged();

		final BlockState cammo = blockFromId(in.getStringOr("cammoblock", ""));
		if (cammo != null) {
			this.cammoColor = in.getIntOr("cammocolor", this.cammoColor);
			this.cammoState = cammo;
			this.lastCammostate = !this.hasCammo();
		} else
			this.cammoState = null;
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		if (this.ID != null)
			out.putString("ID", this.ID.toString());

		final ValueOutput.ValueOutputList connectors = out.childrenList("connectors");
		for (int i = 0; i < this._connection.length; i++) {
			final ValueOutput dat = connectors.addChild();
			dat.putInt("index", i);
			this._connection[i].save(dat);
		}

		if (this.cammoState != null) {
			out.putString("cammoblock", idOf(this.cammoState));
			out.putInt("cammocolor", this.cammoColor);
		}
	}

	// ---- client ----------------------------------------------------------------------------------------------

	/** Client-only tick (separate class so the dedicated server never loads Minecraft). */
	private static final class ClientTick {
		static void tick(TileConduit t) {
			final Level level = t.level;
			final BlockPos pos = t.worldPosition;
			final BlockState state = t.getBlockState();

			if (t.lastCammostate != t.hasCammo()) {
				t.lastCammostate = t.hasCammo();
				t.requestModelDataUpdate();
				rerender(level, pos, state);
				level.getLightEngine().checkBlock(pos);
			}

			final Player player = net.minecraft.client.Minecraft.getInstance().player;
			final boolean holdsCammo = player != null && player.getMainHandItem().is(ModBlocks.ITEM_CAMMO.get());
			if (holdsCammo) {
				// ghost box faces: skip faces towards other camouflaged conduits (no inner walls) and towards solid
				// blocks (they would z-fight with that block's face). Recomputed every tick while the item is held.
				for (final Direction dir : Direction.values()) {
					final BlockPos n = pos.relative(dir);
					final BlockEntity tile = level.getBlockEntity(n);
					final boolean camoNeighbour = tile instanceof ICammo c && c.hasCammo();
					t.renderside[dir.ordinal()] = !camoNeighbour && !level.getBlockState(n).isSolidRender();
				}
				if (!t.cammoshow) {
					t.cammoshow = true;
					rerender(level, pos, state);
				}
			} else if (t.cammoshow) {
				t.cammoshow = false;
				rerender(level, pos, state);
			}
		}

		private static void rerender(Level level, BlockPos pos, BlockState state) {
			level.sendBlockUpdated(pos, state, state, Block.UPDATE_IMMEDIATE);
			level.setBlocksDirty(pos, state, state);
		}
	}
}
