package com.tomevoll.routerreborn.gui.craftgrid.beta;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.craftgrid.beta.inventory.InventoryGridItem;
import com.tomevoll.routerreborn.network.C02_CompleteGridList;
import com.tomevoll.routerreborn.network.C03_GridSlotUpdate;
import com.tomevoll.routerreborn.network.NetworkHandler;
import com.tomevoll.routerreborn.network.S02_PlayerPickupGridPacket;
import com.tomevoll.routerreborn.network.S03_InsertGridItemToSlot;
import com.tomevoll.routerreborn.network.S04_ClearCraftingGrid;
import com.tomevoll.routerreborn.tileentity.TileEntityBarrel;
import com.tomevoll.routerreborn.tileentity.TileEntityController;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.recipebook.PlaceRecipeHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Storage terminal menu: a scrolling view of every storage node behind a {@link TileEntityController} plus a 3x3
 * crafting grid with recipe book support (recipes are filled from storage first, then from the player inventory).
 * <p>
 * Slots: 0 result, 1-9 crafting grid, 10-18 hotbar, 19-45 main inventory. The storage entries are not real slots;
 * the server sends them with {@link C02_CompleteGridList}/{@link C03_GridSlotUpdate}, the client predicts clicks and
 * sends S02/S03/S04, and the server re-validates everything against the real storage.
 */
public class ContainerGridBase extends AbstractCraftingMenu {
	private static final int				RESULT_SLOT		= 0;
	private static final int				CRAFT_START		= 1;
	private static final int				CRAFT_END		= 10;
	private static final int				HOTBAR_START	= 10;
	private static final int				MAIN_START		= 19;
	private static final int				INV_END			= 46;

	private final ContainerLevelAccess		access;
	public int								gridRows		= 4;
	public float							currentScroll	= 0;
	protected Inventory						playerInventory;
	protected Player						player;
	protected @Nullable TileEntityController	controller;
	protected InventoryGridItem				TMP_INVENTORY	= new InventoryGridItem();
	List<GridItem>							gridItems		= new ArrayList<>();
	List<GridSlot>							gridSlots		= new ArrayList<>();
	List<GridItem>							gridItemsView	= new ArrayList<>();
	private boolean							dirtyData		= false;
	private boolean							placingRecipe	= false;

	public ContainerGridBase(MenuType<?> type, int id, Player player, Inventory playerInv, @Nullable TileEntityController inventory, ContainerLevelAccess access) {
		super(type, id, 3, 3);
		this.playerInventory = playerInv;
		this.controller = inventory;
		this.player = player;
		this.access = access;

		this.addSlot(new CraftResultSlotEx(player, this.craftSlots, this.resultSlots, 0, 124, 48 + 18, this));
		this.addCraftingGridSlots(30, 48);

		addHotbarSlots();
		addPlayerInvSlots();
		addGridSlots();

		if (!player.level().isClientSide() && controller != null) {
			gridItems.clear();
			gridItems.addAll(createGridItemsFromBarrels());
		}

		scrollTo(0);
	}

	/** Client factory for {@code ModBlocks.CONTAINER_SCROLLING}: reads the controller position and the (unused) size. */
	public static ContainerGridBase fromNetwork(int id, Inventory inv, FriendlyByteBuf buf) {
		final BlockPos pos = buf.readBlockPos();
		buf.readInt(); // size, unused
		final BlockEntity be = inv.player.level().getBlockEntity(pos);
		return new ContainerGridBase(ModBlocks.CONTAINER_SCROLLING.get(), id, inv.player, inv, be instanceof TileEntityController c ? c : null, ContainerLevelAccess.NULL);
	}

	// ------------------------------------------------------------------ slots / layout

	public void addGridSlots() {
		this.gridSlots.clear();
		final int top = 45 - (18 * this.gridRows);
		final int left = 9;
		for (int i = 0; i < this.gridRows; ++i)
			for (int j = 0; j < 9; ++j)
				this.gridSlots.add(new GridSlot(left + (j * 18), top + (i * 18), TMP_INVENTORY, i * 9 + j));
	}

	private void addPlayerInvSlots() {
		final int top = 112; // room for the "Inventory" label
		final int left = 9;
		for (int l = 0; l < 3; ++l)
			for (int k = 0; k < 9; ++k)
				this.addSlot(new Slot(this.playerInventory, (k + l * 9) + 9, left + (k * 18), top + (l * 18)));
	}

	private void addHotbarSlots() {
		final int left = 9;
		final int top = 168;
		for (int i = 0; i < 9; i++)
			this.addSlot(new Slot(this.playerInventory, i, left + (i * 18), top));
	}

	/** Updates the visible grid cells based on the scroll position (client). */
	public void scrollTo(float pos) {
		currentScroll = pos;
		final int i = (this.gridItemsView.size() + 9 - 1) / 9 - this.gridRows;
		int j = (int) (pos * i + 0.5D);
		if (j < 0)
			j = 0;

		for (int k = 0; k < this.gridRows; ++k)
			for (int l = 0; l < 9; ++l) {
				final int i1 = l + (k + j) * 9;
				if (i1 >= 0 && i1 < this.gridItemsView.size())
					TMP_INVENTORY.setGridItem(l + k * 9, this.gridItemsView.get(i1));
				else
					TMP_INVENTORY.setGridItem(l + k * 9, null);
			}
	}

	public boolean canScroll() {
		return this.gridItemsView.size() >= gridRows * 9;
	}

	@Override
	public boolean stillValid(Player playerIn) {
		return controller == null || !controller.isRemoved();
	}

	public boolean isDirty() {
		if (this.dirtyData) {
			this.dirtyData = false;
			return true;
		}
		return false;
	}

	/** Setting this makes the client rebuild the visible grid list. */
	void setDirty() {
		this.dirtyData = true;
	}

	private boolean isClient() {
		return player.level().isClientSide();
	}

	// ------------------------------------------------------------------ server: storage access

	private List<GridItem> createGridItemsFromBarrels() {
		final List<GridItem> grid = new ArrayList<>();
		if (controller == null)
			return grid;
		int index = 0;
		for (final TileEntityBarrel tile : controller.getBarrels()) {
			final ItemStack type = tile.getItemType();
			final int count = tile.getItemCount();
			final ItemStack stack = type.isEmpty() || count <= 0 ? ItemStack.EMPTY : type.copyWithCount(count);
			grid.add(new GridItem(GridItem.SLOT_TYPE.INVENTORY, index, tile.getTierLimit(), tile.locked, stack, type));
			index++;
		}
		return grid;
	}

	/** Inserts into storage: first nodes that already hold (or are locked to) the item, then empty ones. */
	private ItemStack insertIntoStorage(ItemStack stack) {
		if (controller == null || stack.isEmpty())
			return stack;
		ItemStack rest = stack;
		final List<GridItem> current = createGridItemsFromBarrels();
		for (int pass = 0; pass < 2; pass++)
			for (final GridItem g : current) {
				final boolean candidate = pass == 0 ? !g.isEmpty() && g.checkStackSame(rest) : g.isEmpty();
				if (candidate) {
					rest = controller.insertItem(g.inventoryIndex, rest.copy(), false);
					if (rest.isEmpty())
						return ItemStack.EMPTY;
				}
			}
		return rest;
	}

	/** Takes up to {@code count} of an ingredient out of storage (recipe placement). */
	private ItemStack extractFromStorage(Holder<Item> item, ItemStack existing, int count) {
		if (controller == null)
			return ItemStack.EMPTY;
		for (final GridItem g : createGridItemsFromBarrels()) {
			final ItemStack s = g.getStack();
			if (!s.isEmpty() && s.is(item) && Inventory.isUsableForCrafting(s) && (existing.isEmpty() || ItemStack.isSameItemSameComponents(existing, s))) {
				final ItemStack got = controller.extractItem(g.inventoryIndex, count, false);
				if (!got.isEmpty())
					return got;
			}
		}
		return ItemStack.EMPTY;
	}

	// ------------------------------------------------------------------ server: sync of the storage list

	@Override
	public void broadcastChanges() {
		super.broadcastChanges();

		if (isClient() || controller == null || !(player instanceof ServerPlayer sp))
			return;

		final List<GridItem> fresh = createGridItemsFromBarrels();
		if (fresh.size() != gridItems.size()) {
			gridItems.clear();
			gridItems.addAll(fresh);
			NetworkHandler.sendToPlayer(new C02_CompleteGridList(new ArrayList<>(gridItems)), sp);
			return;
		}

		for (int i = 0; i < fresh.size(); i++) {
			final GridItem item = fresh.get(i);
			if (item.differsFrom(gridItems.get(i))) {
				gridItems.set(i, item);
				NetworkHandler.sendToPlayer(new C03_GridSlotUpdate(item), sp);
			}
		}
	}

	/** Called on open (from setSynchronizer) and to force a resync: also sends the complete storage list. */
	@Override
	public void sendAllDataToRemote() {
		super.sendAllDataToRemote();
		if (!isClient() && controller != null && player instanceof ServerPlayer sp) {
			gridItems.clear();
			gridItems.addAll(createGridItemsFromBarrels());
			NetworkHandler.sendToPlayer(new C02_CompleteGridList(new ArrayList<>(gridItems)), sp);
		}
	}

	/** Forces a full update of both player slots and the storage list. */
	private void sendAll(ServerPlayer player) {
		sendAllDataToRemote();
	}

	// ------------------------------------------------------------------ client: storage list packets

	public void handleSlotUpdatePacket(GridItem grid) {
		for (int i = 0; i < gridItems.size(); i++) {
			final GridItem item = gridItems.get(i);
			if (item.getInventoryIndex() == grid.inventoryIndex) {
				gridItems.set(i, grid);
				setDirty();
				return;
			}
		}
		// not in our list so add it
		gridItems.add(grid);
		setDirty();
	}

	public void handleSetAllGridItemsPacket(List<GridItem> list) {
		gridItems.clear();
		gridItems.addAll(list);
		setDirty();
	}

	// ------------------------------------------------------------------ client: clicks on storage entries

	/** Click on a storage cell (client side prediction + packet to the server). */
	public ItemStack GridItemClick(@Nullable GridItem item, ContainerInput type, Player player, int dragtype) {
		if (type == ContainerInput.PICKUP || type == ContainerInput.QUICK_MOVE) {
			final ItemStack carried = this.getCarried();
			if (carried.isEmpty() || (item != null && item.checkStackSame(carried) && carried.getCount() < carried.getMaxStackSize())) { // pickup
				if (item == null || item.getStack().isEmpty())
					return ItemStack.EMPTY;

				final int space = carried.isEmpty() ? item.getStack().getMaxStackSize() : carried.getMaxStackSize() - carried.getCount();
				final ItemStack toret = item.extractItem(Math.min(space, dragtype == 1 ? 1 : item.getStack().getMaxStackSize()));
				if (toret.isEmpty())
					return ItemStack.EMPTY;
				if (type == ContainerInput.PICKUP) {
					if (carried.isEmpty())
						this.setCarried(toret);
					else
						carried.grow(toret.getCount());
					NetworkHandler.sendToServer(new S02_PlayerPickupGridPacket(toret, item, type, true, dragtype));
				} else
					item.insertItem(transferStackToSlot(item, toret));
				setDirty();
				player.getInventory().setChanged();
				return toret;
			}

			// insert
			for (int pass = 0; pass < 2; pass++)
				for (final GridItem grid : gridItems) {
					if (pass == 0 ? grid.isEmpty() : !grid.isEmpty())
						continue;
					final ItemStack toInsert = this.getCarried().copy();
					if (dragtype == 1)
						toInsert.setCount(1);
					final ItemStack res = grid.insertItem(toInsert.copy());
					if (!ItemStack.matches(res, toInsert)) {
						final int amount = toInsert.getCount() - res.getCount();
						final ItemStack toRet = toInsert.copyWithCount(amount);
						NetworkHandler.sendToServer(new S02_PlayerPickupGridPacket(toRet, grid, type, false, dragtype));
						this.getCarried().shrink(amount);
						setDirty();
						player.getInventory().setChanged();
						if (dragtype == 1)
							return this.getCarried();
						if (this.getCarried().isEmpty())
							return ItemStack.EMPTY;
					}
				}
		}
		setDirty();
		player.getInventory().setChanged();
		return ItemStack.EMPTY;
	}

	/** QUICK_MOVE from the grid: fill matching player stacks, then empty hotbar, then empty main slots. */
	private ItemStack transferStackToSlot(GridItem item, ItemStack stack2) {
		final ItemStack stack = stack2.copy();

		// first try inserting to any slot that already has the item
		for (int i = HOTBAR_START; i < INV_END; i++) {
			final Slot slot = slots.get(i);
			final ItemStack slotStack = slot.getItem();
			if (!slotStack.isEmpty() && ItemStack.isSameItemSameComponents(slotStack, stack)) {
				final int maxInsert = Math.min(stack.getCount(), slotStack.getMaxStackSize() - slotStack.getCount());
				if (maxInsert > 0) {
					item.extractItem(maxInsert);
					NetworkHandler.sendToServer(new S03_InsertGridItemToSlot(stack.copyWithCount(maxInsert), item, slot.index));
					slotStack.grow(maxInsert);
					stack.shrink(maxInsert);
					setDirty();
				}
				if (stack.isEmpty())
					return stack;
			}
		}

		// then empty hotbar slots, then empty main inventory slots
		for (int i = HOTBAR_START; i < INV_END; i++) {
			final Slot slot = slots.get(i);
			if (slot.getItem().isEmpty() && !stack.isEmpty()) {
				final int maxInsert = stack.getCount();
				final ItemStack s = item.extractItem(maxInsert);
				NetworkHandler.sendToServer(new S03_InsertGridItemToSlot(stack.copyWithCount(maxInsert), item, slot.index));
				slot.set(s);
				stack.shrink(maxInsert);
				setDirty();
				if (stack.isEmpty())
					return ItemStack.EMPTY;
			}
		}

		return stack;
	}

	// ------------------------------------------------------------------ server: packet handlers

	public void playerPickupGridHandler(ServerPlayer sender, GridItem grid, ItemStack item, ContainerInput type, boolean isPickup, int dragtype) {
		// pickup: storage is the source and the carried stack the target; otherwise the carried stack goes into storage.
		// The client only says how much it wants; everything is re-checked against the real storage here.
		if (controller == null)
			return;
		final ItemStack carried = this.getCarried();
		if (isPickup) {
			if (item.isEmpty() || (!carried.isEmpty() && !ItemStack.isSameItemSameComponents(carried, item))) {
				sendAll(sender);
				return;
			}
			final int space = carried.isEmpty() ? item.getMaxStackSize() : carried.getMaxStackSize() - carried.getCount();
			final int want = Math.min(item.getCount(), space);
			final ItemStack got = want > 0 ? controller.extractItem(grid.inventoryIndex, want, false) : ItemStack.EMPTY;
			if (got.isEmpty()) {
				sendAll(sender);
				return;
			}
			if (carried.isEmpty())
				this.setCarried(got);
			else if (ItemStack.isSameItemSameComponents(carried, got))
				carried.grow(got.getCount());
			else {
				// not what the client expected: put it back and resync
				controller.insertItem(grid.inventoryIndex, got, false);
				sendAll(sender);
			}
		} else if (dragtype != 1)
			this.setCarried(controller.insertItem(grid.inventoryIndex, carried.copy(), false));
		else {
			final ItemStack res = controller.insertItem(grid.inventoryIndex, carried.split(1), false);
			if (!res.isEmpty()) {
				if (carried.isEmpty())
					this.setCarried(res);
				else
					carried.grow(res.getCount());
				broadcastChanges();
				sendAll(sender);
			}
		}

		broadcastChanges();
	}

	public void insertGridToSlotHandler(ServerPlayer sender, GridItem grid, ItemStack item, int slotNumber) {
		if (controller == null || slotNumber < HOTBAR_START || slotNumber >= INV_END || item.isEmpty())
			return;
		final Slot s = slots.get(slotNumber);
		final ItemStack slotStack = s.getItem();
		if (!slotStack.isEmpty() && !ItemStack.isSameItemSameComponents(slotStack, item)) {
			sendAll(sender);
			return;
		}
		final int space = slotStack.isEmpty() ? item.getMaxStackSize() : slotStack.getMaxStackSize() - slotStack.getCount();
		final int want = Math.min(item.getCount(), space);
		// use what really came out of storage, never the client's stack
		final ItemStack extracted = want > 0 ? controller.extractItem(grid.inventoryIndex, want, false) : ItemStack.EMPTY;
		if (extracted.isEmpty()) {
			sendAll(sender);
			return;
		}
		if (slotStack.isEmpty())
			s.set(extracted);
		else if (ItemStack.isSameItemSameComponents(slotStack, extracted)) {
			slotStack.grow(extracted.getCount());
			s.set(slotStack);
		} else {
			// not equal so put it back where it came from
			controller.insertItem(grid.inventoryIndex, extracted, false);
			sendAll(sender);
			return;
		}
		if (extracted.getCount() != item.getCount())
			sendAll(sender);
		broadcastChanges();
	}

	// ------------------------------------------------------------------ shift-click / crafting grid

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		final Slot slot = this.slots.get(index);
		if (slot == null || !slot.hasItem())
			return ItemStack.EMPTY;

		final ItemStack stack = slot.getItem();
		final ItemStack orig = stack.copy();

		if (index == RESULT_SLOT) {
			stack.getItem().onCraftedBy(stack, player);
			if (!this.moveItemStackTo(stack, HOTBAR_START, INV_END, true))
				return ItemStack.EMPTY;
			slot.onQuickCraft(stack, orig);
			if (stack.isEmpty())
				slot.setByPlayer(ItemStack.EMPTY);
			else
				slot.setChanged();
			if (stack.getCount() == orig.getCount())
				return ItemStack.EMPTY;
			slot.onTake(player, stack);
			player.drop(stack, false, Prediction.PREDICTED);
			return orig;
		}

		// storage moves are done by the server only; the client gets the result through the normal slot sync
		if (isClient())
			return ItemStack.EMPTY;

		// crafting grid and player inventory go into storage first
		final ItemStack rest = insertIntoStorage(stack.copy());
		if (!rest.isEmpty()) {
			if (index < CRAFT_END)
				this.moveItemStackTo(rest, HOTBAR_START, INV_END, false);
			else if (index < MAIN_START)
				this.moveItemStackTo(rest, MAIN_START, INV_END, false);
			else
				this.moveItemStackTo(rest, HOTBAR_START, MAIN_START, false);
		}
		if (rest.getCount() != orig.getCount())
			slot.setByPlayer(rest.isEmpty() ? ItemStack.EMPTY : rest);
		// one pass only (the move loop in clicked() repeats while a non-empty stack is returned)
		return ItemStack.EMPTY;
	}

	@Override
	public boolean canTakeItemForPickAll(ItemStack carried, Slot target) {
		return target.container != this.resultSlots && super.canTakeItemForPickAll(carried, target);
	}

	/** Callback for when the crafting matrix is changed. */
	@Override
	public void slotsChanged(Container inventoryIn) {
		if (!this.placingRecipe)
			this.access.execute((level, pos) -> {
				if (level instanceof ServerLevel serverLevel)
					updateCraftingResult(serverLevel, null);
			});
	}

	private void updateCraftingResult(ServerLevel level, @Nullable RecipeHolder<CraftingRecipe> recipeHint) {
		if (!(player instanceof ServerPlayer serverPlayer))
			return;
		final CraftingInput input = this.craftSlots.asCraftInput();
		ItemStack result = ItemStack.EMPTY;
		final Optional<RecipeHolder<CraftingRecipe>> maybeRecipe = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level, recipeHint);
		if (maybeRecipe.isPresent()) {
			final RecipeHolder<CraftingRecipe> recipeHolder = maybeRecipe.get();
			if (this.resultSlots.setRecipeUsed(serverPlayer, recipeHolder)) {
				final ItemStack recipeResult = recipeHolder.value().assemble(input);
				if (recipeResult.isItemEnabled(level.enabledFeatures()))
					result = recipeResult;
			}
		}

		this.resultSlots.setItem(0, result);
		this.setRemoteSlot(0, result);
		serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(this.containerId, this.incrementStateId(), 0, result));
	}

	/** Moves everything in the crafting grid back into storage (or the player inventory if storage is full). */
	public void clearCraftingGrid(Player player) {
		if (player.level().isClientSide()) {
			NetworkHandler.sendToServer(new S04_ClearCraftingGrid());
			return;
		}
		boolean changed = false;
		for (int i = CRAFT_START; i < CRAFT_END; i++)
			if (this.slots.get(i).hasItem()) {
				quickMoveStack(player, i);
				changed = true;
			}
		if (changed) {
			player.getInventory().setChanged();
			broadcastChanges();
		}
	}

	@Override
	public void removed(Player playerIn) {
		super.removed(playerIn);
		if (!playerIn.level().isClientSide()) {
			clearCraftingGrid(playerIn);
			// whatever did not fit anywhere goes back to the player (or is dropped)
			this.clearContainer(playerIn, this.craftSlots);
		}
	}

	/** Copies of the crafting grid, taken just before a craft consumes the ingredients. */
	ItemStack[] snapshotGrid() {
		final ItemStack[] out = new ItemStack[this.craftSlots.getContainerSize()];
		for (int i = 0; i < out.length; i++)
			out[i] = this.craftSlots.getItem(i).copy();
		return out;
	}

	/**
	 * Server: after a craft, every grid slot that ran out gets one more of the same ingredient, taken from the player's
	 * inventory or, if it has none, from storage. Shift-clicking the result therefore keeps crafting from storage.
	 */
	void refillGrid(ItemStack[] before, Player player) {
		if (player.level().isClientSide())
			return;
		final Inventory inv = player.getInventory();
		for (int i = 0; i < before.length; i++) {
			final ItemStack wanted = before[i];
			if (wanted.isEmpty() || !this.craftSlots.getItem(i).isEmpty())
				continue;
			ItemStack got = ItemStack.EMPTY;
			for (final ItemStack s : inv.getNonEquipmentItems())
				if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, wanted)) {
					got = s.split(1);
					break;
				}
			if (got.isEmpty())
				got = extractFromStorage(wanted.typeHolder(), wanted, 1);
			if (!got.isEmpty())
				this.craftSlots.setItem(i, got);
		}
		inv.setChanged();
	}

	/** Something was taken out of the result slot. */
	public void onCraftin(Player player) {
		if (player.level().isClientSide())
			setDirty();
	}

	// ------------------------------------------------------------------ recipe book

	@Override
	public void fillCraftSlotsStackedContents(StackedItemContents stackedContents) {
		super.fillCraftSlotsStackedContents(stackedContents);
		// storage counts are not limited to one stack
		final List<GridItem> source = isClient() ? gridItems : createGridItemsFromBarrels();
		for (final GridItem g : source) {
			final ItemStack s = g.getStack();
			if (!s.isEmpty() && Inventory.isUsableForCrafting(s))
				stackedContents.accountStack(s, Integer.MAX_VALUE);
		}
	}

	/**
	 * Recipe book click: the grid is emptied into storage, then the recipe is filled from storage first and the player
	 * inventory second (replaces the old ServerRecipePlacerEx).
	 */
	@Override
	@SuppressWarnings("unchecked")
	public PostPlaceAction handlePlacement(boolean useMaxItems, boolean allowDroppingItemsToClear, RecipeHolder<?> recipe, ServerLevel level, Inventory inventory) {
		final RecipeHolder<CraftingRecipe> typedRecipe = (RecipeHolder<CraftingRecipe>) recipe;
		final CraftingRecipe craftingRecipe = typedRecipe.value();
		this.placingRecipe = true;
		try {
			this.resultSlots.clearContent();
			clearCraftingGrid(player);
			final List<Slot> inputSlots = this.getInputGridSlots();
			for (final Slot s : inputSlots)
				if (s.hasItem())
					return PostPlaceAction.NOTHING; // grid could not be emptied (storage and inventory full)

			final StackedItemContents available = new StackedItemContents();
			inventory.fillStackedContents(available);
			this.fillCraftSlotsStackedContents(available);
			if (!available.canCraft(craftingRecipe, null))
				return PostPlaceAction.PLACE_GHOST_RECIPE;

			final int amount = useMaxItems ? available.getBiggestCraftableStack(craftingRecipe, null) : 1;
			final List<Holder<Item>> itemsUsed = new ArrayList<>();
			if (!available.canCraft(craftingRecipe, amount, itemsUsed::add))
				return PostPlaceAction.NOTHING;
			int adjusted = amount;
			for (final Holder<Item> item : itemsUsed)
				adjusted = Math.min(adjusted, item.components().getOrDefault(DataComponents.MAX_STACK_SIZE, 1));
			if (adjusted != amount) {
				itemsUsed.clear();
				if (!available.canCraft(craftingRecipe, adjusted, itemsUsed::add))
					return PostPlaceAction.NOTHING;
			}

			final int toPlace = adjusted;
			PlaceRecipeHelper.placeRecipe(this.getGridWidth(), this.getGridHeight(), craftingRecipe, craftingRecipe.placementInfo().slotsToIngredientIndex(),
					(ingredientIndex, gridIndex, gridXPos, gridYPos) -> {
						if (ingredientIndex == -1)
							return;
						final Slot target = inputSlots.get(gridIndex);
						final Holder<Item> item = itemsUsed.get(ingredientIndex);
						int remaining = toPlace;
						while (remaining > 0) {
							final int moved = moveIngredientToGrid(target, item, remaining, inventory);
							if (moved <= 0)
								return;
							remaining -= moved;
						}
					});
			inventory.setChanged();
			return PostPlaceAction.NOTHING;
		} finally {
			this.placingRecipe = false;
			updateCraftingResult(level, typedRecipe);
		}
	}

	private int moveIngredientToGrid(Slot target, Holder<Item> item, int count, Inventory inventory) {
		final ItemStack existing = target.getItem();
		// player inventory first, storage when the inventory doesn't have it
		ItemStack got = ItemStack.EMPTY;
		final int slot = inventory.findSlotMatchingCraftingIngredient(item, existing);
		if (slot != -1)
			got = inventory.removeItem(slot, count);
		if (got.isEmpty())
			got = extractFromStorage(item, existing, count);
		if (got.isEmpty())
			return 0;
		if (existing.isEmpty())
			target.set(got);
		else {
			existing.grow(got.getCount());
			target.setChanged();
		}
		return got.getCount();
	}

	@Override
	public Slot getResultSlot() {
		return this.slots.get(RESULT_SLOT);
	}

	@Override
	public List<Slot> getInputGridSlots() {
		return this.slots.subList(CRAFT_START, CRAFT_END);
	}

	@Override
	public RecipeBookType getRecipeBookType() {
		return RecipeBookType.CRAFTING;
	}

	@Override
	protected Player owner() {
		return this.player;
	}
}
