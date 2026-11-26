package com.tomevoll.routerreborn.tileentity;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.BlockChest;
import com.tomevoll.routerreborn.gui.block.ISixSideInventory;
import com.tomevoll.routerreborn.gui.block.modules.ModuleChestMain;
import com.tomevoll.routerreborn.gui.block.modules.ModuleChestSide;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModularMenu;
import com.tomevoll.routerreborn.iface.IChestUpgrade;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;
import com.tomevoll.routerreborn.util.ChestUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestLidController;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

/**
 * Chest with 9 upgrade slots per side. Container slots 0..26 are the chest; slots 27 + 9 * side + n (n = 0..8) are the
 * upgrades of that side (what {@link ModuleChestSide} shows). Only the chest slots count for
 * {@link #getContainerSize()} (hoppers, comparators, vanilla dropping).
 */
public class TileSpecialChest extends AbstractGuiTile implements LidBlockEntity, TickableTile, WorldlyContainer, ISixSideInventory {

	public static final int								CHEST_SIZE		= 27;
	public static final int								UPGRADE_SLOTS	= 9;

	private static final int[]							FACE_SLOTS		= new int[CHEST_SIZE];
	static {
		for (int i = 0; i < CHEST_SIZE; i++)
			FACE_SLOTS[i] = i;
	}

	protected final NonNullList<ItemStack>				items			= NonNullList.withSize(CHEST_SIZE, ItemStack.EMPTY);
	public final ItemStack[][]							upgrades		= new ItemStack[6][UPGRADE_SLOTS];
	public BlockEntity[]								invs			= new BlockEntity[6];
	private boolean										hadInit			= false;
	protected final LazyOptional<IItemHandlerModifiable>[]	handlers		= SidedInvWrapper.create(this, Direction.values());

	private final ChestLidController					lid				= new ChestLidController();
	private int											openCount;

	public TileSpecialChest(BlockPos pos, BlockState state) {
		super(ModBlocks.CHEST_TILE.get(), pos, state);
		for (final ItemStack[] side : this.upgrades)
			java.util.Arrays.fill(side, ItemStack.EMPTY);
	}

	// ---- GUI -------------------------------------------------------------------------------------------------

	@Override
	protected void registerModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
		if (side == null)
			modules.add(new ModuleChestMain(null));
		else
			modules.add(new ModuleChestSide(side));
	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return true;
	}

	@Override
	public void onGuiOpened(Player player, @Nullable Direction side) {
		if (player.isSpectator())
			return;
		if (this.openCount < 0)
			this.openCount = 0;
		if (this.openCount++ == 0)
			this.playSound(SoundEvents.CHEST_OPEN);
		this.signalOpenCount();
	}

	@Override
	public void onGuiClosed(Player player, @Nullable Direction side) {
		if (player.isSpectator())
			return;
		if (--this.openCount <= 0) {
			this.openCount = 0;
			this.playSound(SoundEvents.CHEST_CLOSE);
		}
		this.signalOpenCount();
	}

	/** Recount players that have this chest's GUI open (in case a close was missed). */
	private void recountOpeners() {
		int i = 0;
		for (final Player p : this.level.getEntitiesOfClass(Player.class, new AABB(this.worldPosition).inflate(5.0)))
			if (p.containerMenu instanceof ModularMenu m && m.getHost() == this)
				i++;
		if (i != this.openCount) {
			this.openCount = i;
			this.signalOpenCount();
		}
	}

	protected void signalOpenCount() {
		final Block block = this.getBlockState().getBlock();
		if (block instanceof BlockChest && this.level != null) {
			this.level.blockEvent(this.worldPosition, block, 1, this.openCount);
			this.level.updateNeighborsAt(this.worldPosition, block);
		}
	}

	private void playSound(SoundEvent sound) {
		if (this.level == null)
			return;
		this.level.playSound(null, this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 0.5D, this.worldPosition.getZ() + 0.5D, sound, SoundSource.BLOCKS, 0.5F,
				this.level.getRandom().nextFloat() * 0.1F + 0.9F);
	}

	@Override
	public boolean triggerEvent(int id, int type) {
		if (id == 1) {
			this.lid.shouldBeOpen(type > 0);
			return true;
		}
		return super.triggerEvent(id, type);
	}

	@Override
	public float getOpenNess(float partialTicks) {
		return this.lid.getOpenness(partialTicks);
	}

	// ---- ticking / upgrades ----------------------------------------------------------------------------------

	@Override
	public void tick() {
		if (this.level.isClientSide()) {
			this.lid.tickLid();
			return;
		}
		if (!this.hadInit) {
			this.TileNeighborChanged(this.worldPosition, null);
			this.hadInit = true;
		}
		final long time = this.level.getGameTime();
		if (this.openCount > 0 && (time + this.worldPosition.getX() + this.worldPosition.getY() + this.worldPosition.getZ()) % 200 == 0)
			this.recountOpeners();
		if (time % 2 == 0)
			for (int side = 0; side < this.upgrades.length; side++)
				for (int slot = 0; slot < this.upgrades[side].length; slot++) {
					final ItemStack upg = this.upgrades[side][slot];
					if (upg.getItem() instanceof IChestUpgrade u)
						u.doUpgradeUpdate(this.level, side, this.upgrades[side], this, upg, this.invs);
				}
	}

	@Override
	public void TileNeighborChanged(BlockPos target, @Nullable BlockEntity t) {
		if (this.level == null || this.level.isClientSide())
			return;
		this.invs = new BlockEntity[6];
		for (final Direction dir : Direction.values()) {
			final BlockEntity tile = this.level.getBlockEntity(this.worldPosition.relative(dir));
			if (tile instanceof Container || tile != null && tile.getCapability(ForgeCapabilities.ITEM_HANDLER, dir.getOpposite()).isPresent())
				this.invs[dir.get3DDataValue()] = tile;
		}
	}

	/** Upgrades are not part of {@link #getContainerSize()}, so vanilla doesn't drop them. */
	@Override
	public void dropExtraItems() {
		if (this.level == null)
			return;
		for (final ItemStack[] side : this.upgrades)
			for (int i = 0; i < side.length; i++)
				if (!side[i].isEmpty()) {
					Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), side[i]);
					side[i] = ItemStack.EMPTY;
				}
	}

	// ---- Container (slot index >= 27 = upgrade slots) -------------------------------------------------------

	private static boolean isUpgradeIndex(int index) {
		return index >= CHEST_SIZE && index < CHEST_SIZE + 6 * UPGRADE_SLOTS;
	}

	private ItemStack getUpgrade(int index) {
		final int i = index - CHEST_SIZE;
		return this.upgrades[i / UPGRADE_SLOTS][i % UPGRADE_SLOTS];
	}

	private void setUpgrade(int index, ItemStack stack) {
		final int i = index - CHEST_SIZE;
		this.upgrades[i / UPGRADE_SLOTS][i % UPGRADE_SLOTS] = stack;
	}

	@Override
	public int getContainerSize() {
		return CHEST_SIZE;
	}

	@Override
	public boolean isEmpty() {
		for (final ItemStack s : this.items)
			if (!s.isEmpty())
				return false;
		return true;
	}

	@Override
	public ItemStack getItem(int index) {
		if (index >= 0 && index < CHEST_SIZE)
			return this.items.get(index);
		return isUpgradeIndex(index) ? this.getUpgrade(index) : ItemStack.EMPTY;
	}

	@Override
	public ItemStack removeItem(int index, int count) {
		ItemStack ret = ItemStack.EMPTY;
		if (index >= 0 && index < CHEST_SIZE)
			ret = ContainerHelper.removeItem(this.items, index, count);
		else if (isUpgradeIndex(index))
			ret = this.getUpgrade(index).split(count);
		if (!ret.isEmpty())
			this.setChanged();
		return ret;
	}

	@Override
	public ItemStack removeItemNoUpdate(int index) {
		if (index >= 0 && index < CHEST_SIZE)
			return ContainerHelper.takeItem(this.items, index);
		if (isUpgradeIndex(index)) {
			final ItemStack ret = this.getUpgrade(index);
			this.setUpgrade(index, ItemStack.EMPTY);
			return ret;
		}
		return ItemStack.EMPTY;
	}

	@Override
	public void setItem(int index, ItemStack stack) {
		if (index >= 0 && index < CHEST_SIZE)
			this.items.set(index, stack);
		else if (isUpgradeIndex(index))
			this.setUpgrade(index, stack);
		this.setChanged();
	}

	/** Chest slots take anything; upgrade slots only chest upgrades. */
	@Override
	public boolean canPlaceItem(int index, ItemStack stack) {
		if (index >= 0 && index < CHEST_SIZE)
			return true;
		return isUpgradeIndex(index) && stack.getItem() instanceof IChestUpgrade;
	}

	@Override
	public void clearContent() {
		this.items.clear();
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return FACE_SLOTS;
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack item, @Nullable Direction direction) {
		return direction == null || ChestUtil.checkFilter(item, this.upgrades[direction.get3DDataValue()]);
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack item, Direction side) {
		return side == null || ChestUtil.checkFilter(item, this.upgrades[side.get3DDataValue()]);
	}

	// ---- capability ------------------------------------------------------------------------------------------

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
		if (cap == ForgeCapabilities.ITEM_HANDLER && side != null)
			return this.handlers[side.get3DDataValue()].cast();
		return super.getCapability(cap, side);
	}

	@Override
	public void setRemoved() {
		super.setRemoved();
		for (final LazyOptional<?> h : this.handlers)
			h.invalidate();
	}

	// ---- save ------------------------------------------------------------------------------------------------

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		this.items.clear();
		ContainerHelper.loadAllItems(in, this.items);
		for (final ItemStack[] side : this.upgrades)
			java.util.Arrays.fill(side, ItemStack.EMPTY);
		int s = 0;
		for (final ValueInput sideIn : in.childrenListOrEmpty("upgrades")) {
			if (s >= this.upgrades.length)
				break;
			final NonNullList<ItemStack> l = NonNullList.withSize(UPGRADE_SLOTS, ItemStack.EMPTY);
			ContainerHelper.loadAllItems(sideIn, l);
			for (int i = 0; i < UPGRADE_SLOTS; i++)
				this.upgrades[s][i] = l.get(i);
			s++;
		}
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		ContainerHelper.saveAllItems(out, this.items);
		final ValueOutput.ValueOutputList list = out.childrenList("upgrades");
		for (final ItemStack[] side : this.upgrades)
			ContainerHelper.saveAllItems(list.addChild(), NonNullList.of(ItemStack.EMPTY, side));
	}

	/** Clients only need the lid state (block events), not the contents. */
	@Override
	protected void writeSync(ValueOutput out) {
	}
}
