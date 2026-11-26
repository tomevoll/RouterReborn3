package com.tomevoll.routerreborn.gui.craftgrid.beta;

import com.tomevoll.routerreborn.gui.craftgrid.beta.inventory.InventoryGridItem;
import com.tomevoll.routerreborn.network.*;
import com.tomevoll.routerreborn.tileentity.TileEntityBarrel;
import com.tomevoll.routerreborn.tileentity.TileEntityController;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.Container;
import net.minecraft.inventory.container.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.item.crafting.*;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContainerGridBase extends RecipeBookContainer<CraftingContainer>  {

    private final CraftingContainer craftMatrix = new CraftingContainer(this, 3, 3);
    private final ResultContainer craftResult = new ResultContainer();
    private final ContainerLevelAccess worldPosCallable;
    public int gridRows = 4;
    public float currentScroll = 0;
    protected Inventory playerInventory;
    protected Player player;
    protected TileEntityController controller;
    protected InventoryGridItem TMP_INVENTORY = new InventoryGridItem();
    List<GridItem> gridItems = new ArrayList<GridItem>();
    List<GridSlot> gridSlots = new ArrayList<GridSlot>();
    List<GridItem> gridItemsView = new ArrayList<GridItem>();
    List<ServerPlayer> listeners = new ArrayList<>();
    private boolean isDirty = false;
    private IRecipe<?> irecipe;
    private ServerPlayer craftPlayer;


    public ContainerGridBase(ContainerType<?> type, int id, Player player, Inventory playerInv, TileEntityController inventory, ContainerLevelAccess worldPosCallable) {
        super(type, id);
        this.inventory = playerInv;
        this.controller = inventory;
        this.player = player;
        this.access = worldPosCallable;

        this.addSlot(new CraftResultSlotEx(player, this.craftSlots, this.resultSlots, 0, 124, 48 + 18, this));


        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 3; ++j) {
                this.addSlot(new Slot(this.craftSlots, j + i * 3, 30 + j * 18, 48 + i * 18));
            }
        }

        addHotbarSlots();
        addPlayerInvSlots();
        addGridSlots();

        if (!player.level.isClientSide) {
            gridItems.clear();
            gridItems.addAll(createGridITemsFromBarrels(controller.getBarrels()));
        }

        scrollTo(0);
    }

    protected static void slotChangedCraftingGrid(int id, Level world, Player player, CraftingContainer inventory, ResultContainer inventoryResult) {
        if (!world.isClientSide) {
            ServerPlayer serverplayerentity = (ServerPlayer) player;
            ItemStack itemstack = ItemStack.EMPTY;
            Optional<ICraftingRecipe> optional = world.getServer().getRecipeManager().byKey(IRecipeType.CRAFTING, inventory, world);
            if (optional.isPresent()) {
                ICraftingRecipe icraftingrecipe = optional.get();
                if (inventoryResult.setRecipeUsed(world, serverplayerentity, icraftingrecipe)) {
                    itemstack = icraftingrecipe.assemble(inventory);
                }
            }

            inventoryResult.setItem(0, itemstack);
            serverplayerentity.connection.sendRecipes(new ClientboundContainerSetSlotPacket(id, 0, itemstack));

        }
    }

    public ItemStack transferStackInSlot2(Player playerIn, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (index == 0) {
                this.access.execute((p_217067_2_, p_217067_3_) -> {
                    itemstack1.getItem().onCraftedBy(itemstack1, p_217067_2_, playerIn);
                });
                if (!this.moveItemStackTo(itemstack1, 10, 46, true)) {
                    return ItemStack.EMPTY;
                }

                slot.onQuickCraft(itemstack1, itemstack);
            } else if (index >= 10 && index < 46) {
                if (!this.moveItemStackTo(itemstack1, 1, 10, false)) {
                    if (index < 37) {
                        if (!this.moveItemStackTo(itemstack1, 37, 46, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (!this.moveItemStackTo(itemstack1, 10, 37, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (!this.moveItemStackTo(itemstack1, 10, 46, false)) {
                return ItemStack.EMPTY;
            }

            if (itemstack1.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (itemstack1.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }

            ItemStack itemstack2 = slot.onTake(playerIn, itemstack1);
            if (index == 0) {
                playerIn.drop(itemstack2, false);
            }
        }

        return itemstack;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {


        Slot slot = inventorySlots.get(index);
        ItemStack stack = slot.getItem();
        ItemStack origStack = slot.getItem().copy();


        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            stack = itemstack1.copy();
            if (index == 0) {
                this.access.execute((p_217067_2_, p_217067_3_) -> {
                    itemstack1.getItem().onCraftedBy(itemstack1, p_217067_2_, player);
                });
                if (this.moveItemStackTo(itemstack1, 10, 46, true)) {
                    slot.onTake(player, stack);
                    // slot.onQuickCraft(itemstack1, stack);
                    broadcastChanges();
                    setDirty();
                    return ItemStack.EMPTY;
                }


                return stack;
            }
          /*
           else if (index > 0 && index < 10) {
                if (this.moveItemStackTo(itemstack1, 10, 46, true)) {
                    slot.onTake(player,stack);
                    // slot.onQuickCraft(itemstack1, stack);
                    broadcastChanges();
                    setDirty();
                    return ItemStack.EMPTY;
                }


                return stack;
            }
*/

        }


        for (GridItem item : gridItems) {
            if (!item.isEmpty()) {

                stack = item.insertItem(stack.copy());
                if (stack.getCount() < slot.getItem().getCount()) {
                    int ammount = slot.getItem().getCount() - stack.getCount();
                    slot.decrStackSize(ammount);
                    if (!player.level.isClientSide) {
                        item.getItem().shrink(1);
                        controller.setItem(item.getInventoryIndex(), origStack);
                    }

                    stack = slot.getItem().copy();
                    setDirty();
                }
                if (stack.isEmpty())
                    return stack;

            }
        }

        for (GridItem item : gridItems) {
            if (item.isEmpty()) {
                stack = item.insertItem(stack.copy());
                if (stack.getCount() < slot.getItem().getCount()) {
                    int ammount = slot.getItem().getCount() - stack.getCount();
                    slot.decrStackSize(ammount);
                    if (!player.level.isClientSide) {
                        item.getItem().shrink(1);
                        controller.setItem(item.getInventoryIndex(), origStack);
                    }
                    stack = slot.getItem().copy();
                    setDirty();
                }

                if (stack.isEmpty())
                    return stack;
            }
        }


        if (!stack.isEmpty()) {
            for (int i = 0; i < 9; i++) {
                if (index != i + 10) {

                    if (player.inventory.items.get(i).isEmpty()) {
                        player.inventory.items.set(i, stack.copy());
                        slot.set(ItemStack.EMPTY);
                        return ItemStack.EMPTY;
                    } else if (ItemStack.tagMatches(stack, player.inventory.items.get(i)) && ItemStack.isSame(stack, player.inventory.items.get(i))) {
                        int max = Math.min(player.inventory.items.get(i).getMaxStackSize() - player.inventory.items.get(i).getCount(), stack.getCount());

                        if (max > 0) {
                            stack.shrink(max);
                            player.inventory.items.get(i).grow(max);
                        }
                        if (stack.isEmpty()) {
                            slot.set(ItemStack.EMPTY);

                            return ItemStack.EMPTY;
                        }
                    }
                }
            }

            for (int i = 9; i < 36; i++) {
                if (index != i + 10) {

                    if (player.inventory.items.get(i).isEmpty()) {
                        player.inventory.items.set(i, stack.copy());
                        slot.set(ItemStack.EMPTY);
                        return ItemStack.EMPTY;
                    } else if (ItemStack.tagMatches(stack, player.inventory.items.get(i)) && ItemStack.isSame(stack, player.inventory.items.get(i))) {
                        int max = Math.min(player.inventory.items.get(i).getMaxStackSize() - player.inventory.items.get(i).getCount(), stack.getCount());
                        if (max > 0) {
                            stack.shrink(max);
                            player.inventory.items.get(i).grow(max);
                        }
                        if (stack.isEmpty()) {
                            slot.set(ItemStack.EMPTY);

                            return ItemStack.EMPTY;
                        }
                    }
                }
            }

        }

        //ItemStack ret = controller.insertItem();
        //slot.set(stack.copy());
        return stack;
    }

    @Override
    public void broadcastChanges() {
        //this updates player inv and so on, wont bother us
        super.broadcastChanges();

        if (player.level.isClientSide)
            return;

        List<TileEntityBarrel> lst = controller.getBarrels();
        List<GridItem> gitems = createGridITemsFromBarrels(lst);
        if (lst.size() != gridItems.size()) {
            gridItems.clear();
            gridItems.addAll(gitems);

            for (ServerPlayer player : listeners)
                sendAll(player);

            lst.clear();
            gitems.clear();
            return;
        }

        int index = 0;
        for (GridItem item : gitems) {
            boolean hasChanged = false;
            GridItem current = gridItems.get(index);

            if (item.maxStacks != current.maxStacks)
                hasChanged = true;

            if (item.isLocked != current.isLocked)
                hasChanged = true;

            if (item.inventoryIndex != current.inventoryIndex)
                hasChanged = true;

            if (!ItemStack.areItemStacksEqual(item.item, current.item))
                hasChanged = true;

            if (!ItemStack.areItemStacksEqual(item.lockedItem, current.lockedItem))
                hasChanged = true;

            if (hasChanged) {
                gridItems.set(index, item);
                for (ServerPlayer player : listeners)
                    NetworkHandler.sendToClient(new C03_GridSlotUpdate(item), player);
            }

            index++;
        }

        lst.clear();
        gitems.clear();

        if (irecipe != null) {
            //  IRecipe<?> r = irecipe;
            //  irecipe = null;
            //   (new ServerRecipePlacerEx(this)).recipeClicked((ServerPlayer) this.craftPlayer, r, false);
            //  broadcastChanges();

        }
    }

    private List<GridItem> createGridITemsFromBarrels(List<TileEntityBarrel> lst) {
        List<GridItem> grid = new ArrayList<>();
        int index = 0;
        for (TileEntityBarrel tile : lst) {
            GridItem g = new GridItem(GridItem.SLOT_TYPE.TAB_INVENTORY, index, tile.getTierLimit(), tile.locked, tile.getCarried(), tile.slot);
            grid.add(g);

            index++;
        }
        return grid;
    }

    @Override
    public void addListener(IContainerListener listener) {
        super.addListener(listener);
        if (listener instanceof ServerPlayer) {
            listeners.add((ServerPlayer) listener);
            NetworkHandler.sendToClient(new C02_CompleteGridList(gridItems), (ServerPlayer) listener);
        }
    }

    @Override
    public void removeSlotListener(IContainerListener listener) {
        super.removeSlotListener(listener);
        listeners.remove(listener);
    }

    public void addGridSlots() {
        this.gridSlots.clear();
        int _top = 45 - (18 * this.gridRows);
        int _left = 9;
        for (int i = 0; i < this.gridRows; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.gridSlots.add(new GridSlot(_left + (j * 18), _top + (i * 18), TMP_INVENTORY, i * 9 + j));
            }
        }
    }

    private void addPlayerInvSlots() {
        int _top = 106;
        int _left = 9;
        for (int l = 0; l < 3; ++l)
            for (int k = 0; k < 9; ++k)
                this.addSlot(new Slot(this.inventory, (k + l * 9) + 9, _left + (k * 18), _top + (l * 18)));
    }

    private void addHotbarSlots() {

        int _left = 9;
        int _top = 162;
        for (int i = 0; i < 9; i++)
            this.addSlot(new Slot(this.inventory, i, _left + (i * 18), _top));

    }

    /**
     * Updates the gui slots ItemStack's based on scroll position.
     */
    public void scrollTo(float pos) {
        currentScroll = pos;
        int i = (this.gridItemsView.size() + 9 - 1) / 9 - this.gridRows;
        int j = (int) ((double) (pos * (float) i) + 0.5D);
        if (j < 0) {
            j = 0;
        }

        for (int k = 0; k < this.gridRows; ++k) {
            for (int l = 0; l < 9; ++l) {
                int i1 = l + (k + j) * 9;
                if (i1 >= 0 && i1 < this.gridItemsView.size()) {
                    TMP_INVENTORY.setGridItem(l + k * 9, this.gridItemsView.get(i1));
                } else {
                    TMP_INVENTORY.setGridItem(l + k * 9, null);
                }
            }
        }
    }

    public boolean canScroll() {
        return this.gridItemsView.size() >= gridRows * 9;
    }

    @Override
    public boolean stillValid(Player playerIn) {
        return true;
    }

    public boolean isDirty() {
        if (this.dirtyData) {
            this.dirtyData = false;
            return true;
        } else
            return false;
    }

    // Setting this causes the client to update the visible grid list
    void setDirty() {
        this.dirtyData = true;
    }

    @OnlyIn(Dist.CLIENT)
    public void handleSlotUpdatePacket(GridItem grid) {

        for (int i = 0; i < gridItems.size(); i++) {
            GridItem item = gridItems.get(i);
            if (item.getInventoryIndex() == grid.inventoryIndex) {
                gridItems.set(i, grid);
                setDirty(); // TODO: may not need this since the item list did not change
                return;
            }
        }
        // not in our list so add it
        gridItems.add(grid);
        setDirty();
    }

    @OnlyIn(Dist.CLIENT)
    public void handleSetAllGridItemsPacket(List<GridItem> list) {
        gridItems.clear();
        gridItems.addAll(list);
        setDirty();
    }

    // TODO: Implement in onMouseCLick
    @OnlyIn(Dist.CLIENT)
    public ItemStack GridItemClick(int mouseX, int mouseY, GridItem item, ClickType type, LocalPlayer player, int dragtype) {
        if (type == ClickType.PICKUP || type == ClickType.QUICK_MOVE) {
            if (player.inventory.getCarried().isEmpty() || (!player.inventory.getCarried().isEmpty() && item != null && item.checkStackSame(player.inventory.getCarried()) && player.inventory.getCarried().getCount() < player.inventory.getCarried().getMaxStackSize())) // pickup
            {
                if (item == null)
                    return ItemStack.EMPTY;

                ItemStack toret = item.extractItem(Math.min(player.inventory.getCarried().getMaxStackSize() - player.inventory.getCarried().getCount(),   dragtype == 1 ? 1 : item.item.getMaxStackSize()));
                if (type == ClickType.PICKUP) {
                    if (player.inventory.getCarried().isEmpty())
                        player.inventory.setCarried(toret);
                    else
                        player.inventory.getCarried().grow(toret.getCount());
                    NetworkHandler.INSTANCE.sendToServer(new S02_PlayerPickupGridPacket(toret, item, type, true, dragtype));

                } else
                    item.insertItem(transferStackToSlot(player, item, toret, dragtype));
                setDirty();
                player.inventory.setChanged();
                return toret;

            } else // insert
            {


                ItemStack toInsert = player.inventory.getCarried().copy();
                if (dragtype == 1)
                    toInsert.setCount(1);

                for (GridItem grid : gridItems) {
                    if (!grid.isEmpty()) {
                        ItemStack res = grid.insertItem(toInsert.copy());
                        if (!ItemStack.areItemStacksEqual(res, toInsert)) {
                            int ammount = toInsert.getCount() - res.getCount();
                            ItemStack toRet = toInsert.copy();
                            toRet.setCount(ammount);
                            //TODO: Network message
                            NetworkHandler.INSTANCE.sendToServer(new S02_PlayerPickupGridPacket(toRet, grid, type, false, dragtype));
                            player.inventory.getCarried().shrink(ammount);
                            setDirty();
                            player.inventory.setChanged();
                            if (dragtype == 1)
                                return player.inventory.getCarried();
                            if (player.inventory.getCarried().isEmpty())
                                return ItemStack.EMPTY;
                        }
                    }
                }
                for (GridItem grid : gridItems) {
                    if (grid.isEmpty()) {
                        ItemStack res = grid.insertItem(toInsert.copy());
                        if (!ItemStack.areItemStacksEqual(res, toInsert)) {
                            int ammount = toInsert.getCount() - res.getCount();
                            ItemStack toRet = toInsert.copy();
                            toRet.setCount(ammount);
                            //TODO: Network message
                            NetworkHandler.INSTANCE.sendToServer(new S02_PlayerPickupGridPacket(toRet, grid, type, false, dragtype));
                            player.inventory.getCarried().shrink(ammount);
                            setDirty();
                            player.inventory.setChanged();
                            if (dragtype == 1)
                                return player.inventory.getCarried();
                            if (player.inventory.getCarried().isEmpty())
                                return ItemStack.EMPTY;
                        }
                    }
                }


            }
        }
        setDirty();
        player.inventory.setChanged();
        return ItemStack.EMPTY;
    }

    // Used for QUICK_MOVE from the grid
    @OnlyIn(Dist.CLIENT)
    private ItemStack transferStackToSlot(LocalPlayer player, GridItem item, ItemStack stack2, int dragtype) {
        // 0-9 hotbar
        // 9 to 36 main inv
        ItemStack stack = stack2.copy();

        // first try inserting to any slot that already has the item, hotbar then main
        for (int i = 0 + 10; i < 36 + 10; i++) {
            Slot slot = inventorySlots.get(i);
            ItemStack slotStack = slot.getItem();
            if (!slotStack.isEmpty() && consideredTheSameItem(slotStack, stack)) {
                int maxInsert = Math.min(stack.getCount(), slotStack.getMaxStackSize() - slotStack.getCount());


                if (maxInsert > 0) {
                    ItemStack send = stack.copy();
                    send.setCount(maxInsert);
                    item.extractItem(maxInsert);
                    NetworkHandler.INSTANCE.sendToServer(new S03_InsertGridItemToSlot(send, item, slot.index));
                    slotStack.grow(maxInsert);
                    stack.shrink(maxInsert);
                    setDirty();

                }
                if (stack.isEmpty())
                    return stack;
            }
        }

        // try inserting to Hotbar
        for (int i = 0 + 10; i < 9 + 10; i++) {
            Slot slot = inventorySlots.get(i);
            ItemStack slotStack = slot.getItem();
            if (slotStack.isEmpty()) {
                int maxInsert = stack.getCount();
                if (maxInsert > 0) {
                    ItemStack send = stack.copy();
                    send.setCount(maxInsert);
                    ItemStack s = item.extractItem(maxInsert);
                    NetworkHandler.INSTANCE.sendToServer(new S03_InsertGridItemToSlot(send, item, slot.index));
                    slot.set(s);
                    stack.shrink(maxInsert);
                    setDirty();
                    if (stack.isEmpty())
                        return ItemStack.EMPTY;
                }
            }
        }

        // try inserting to Main Inv
        for (int i = 9 + 10; i < 36 + 10; i++) {
            Slot slot = inventorySlots.get(i);
            ItemStack slotStack = slot.getItem();
            if (slotStack.isEmpty()) {
                int maxInsert = stack.getCount();
                if (maxInsert > 0) {
                    ItemStack send = stack.copy();
                    send.setCount(maxInsert);
                    ItemStack s = item.extractItem(maxInsert);
                    NetworkHandler.INSTANCE.sendToServer(new S03_InsertGridItemToSlot(send, item, slot.index));
                    slot.set(s);
                    stack.shrink(maxInsert);
                    setDirty();
                    if (stack.isEmpty())
                        return ItemStack.EMPTY;
                }
            }
        }

        return stack;
    }

    public void playerPickupGridHandler(ServerPlayer sender, GridItem grid, ItemStack item, ClickType type, boolean isPickup, int dragtype) {
        //if pickup the Grid is the source and player the target,
        // if not pickup player is the source and grid the target, iten is the items that should be extracted and inserted
        // make sure this match what you get here or its out of sync, if out of sync do a sendAll to resync
        if (isPickup) {
            ItemStack i = controller.extractItem(grid.inventoryIndex, item.getCount(), false);
            if (!sender.inventory.getCarried().isEmpty()) {
                if (ItemStack.tagMatches(sender.inventory.getCarried(), i) && ItemStack.isSame(sender.inventory.getCarried(), i)) {
                    sender.inventory.getCarried().grow(i.getCount());

                } else {
                    sendAll(sender);
                }

            } else
                sender.inventory.setCarried(i);

        } else {
            if (dragtype != 1)
                sender.inventory.setCarried(controller.insertItem(grid.inventoryIndex, sender.inventory.getCarried(), false));
            else {
                ItemStack res = controller.insertItem(grid.inventoryIndex, sender.inventory.getCarried().split(1), false);
                if (!res.isEmpty()) {
                    sender.inventory.getCarried().grow(res.getCount());
                    broadcastChanges();
                    sendAll(sender);
                }

            }
        }

        broadcastChanges();
        setDirty();
    }

    private GridItem getGrid(int inventoryIndex) {
        for (GridItem grid : gridItems) {
            if (grid.inventoryIndex == inventoryIndex)
                return grid;
        }
        return null;
    }

    public void insertGridToSlotHandler(ServerPlayer sender, GridItem grid, ItemStack item, int slotNumber) {
        ItemStack toInsert = controller.extractItem(grid.inventoryIndex, item.getCount(), false);
        Slot s = inventorySlots.get(slotNumber);
        if (!s.hasItem()) {
            s.set(item);
            broadcastChanges();
        } else {
            if (areItemsAndTagsEqual(s.getItem(), item)) {
                ItemStack slotStack = s.getItem();
                int maxInsert = slotStack.getMaxStackSize() - slotStack.getCount();

                if (maxInsert < item.getCount())//something is wrong
                {
                    slotStack.grow(maxInsert);
                    s.set(slotStack.copy());
                    slotStack.setCount(item.getCount() - maxInsert);
                    //could not insert all so return the rest to where it came from
                    controller.insertItem(grid.inventoryIndex, slotStack, false);
                    broadcastChanges();
                    sendAll(sender);
                    return;
                }

                slotStack.grow(item.getCount());
                s.set(slotStack);
                broadcastChanges();
                setDirty();
                return;
            }

            //not equal so put it back where it came from
            controller.insertItem(grid.inventoryIndex, toInsert, false);
            broadcastChanges();


            sendAll(sender);

        }

    }

    //forces a full update of both player and grid
    private void sendAll(ServerPlayer player) {
        removeSlotListener(player);
        addListener(player);
    }

    /**
     * Callback for when the crafting matrix is changed.
     */
    public void slotsChanged(Container inventoryIn) {
        this.access.execute((p_217069_1_, p_217069_2_) -> {
            slotChangedCraftingGrid(this.containerId, p_217069_1_, this.player, this.craftSlots, this.resultSlots);
        });
    }

    public void fillStackedContents(RecipeItemHelper itemHelperIn) {

        if (!controller.getLevel().isClientSide)
            for (int i = 0; i < controller.getContainerSize(); i++)
                itemHelperIn.accountSimpleStack(controller.getItem(i));
        else
            for (int i = 0; i < gridItems.size(); i++)
                if (!gridItems.get(i).getItem().isEmpty()) itemHelperIn.accountSimpleStack(gridItems.get(i).getItem());


        this.craftSlots.fillStackedContents(itemHelperIn);
    }

    public void clear() {
        this.craftSlots.clear();
        this.resultSlots.clear();

    }

    public boolean matches(IRecipe<? super CraftingContainer> recipeIn) {
        return recipeIn.matches(this.craftSlots, this.player.level);
    }

    public int getOutputSlot() {
        return 0;
    }

    public int getWidth() {
        return this.craftSlots.getWidth();
    }

    public int getHeight() {
        return this.craftSlots.getHeight();
    }

    @OnlyIn(Dist.CLIENT)
    public int getSize() {
        return 10;
    }

    @OnlyIn(Dist.CLIENT)
    public RecipeBookCategory getRecipeBookType() {
        return RecipeBookCategory.CRAFTING;
    }

    public void handlePlacement(boolean p_217056_1_, IRecipe<?> p_217056_2_, ServerPlayer player) {
        this.resultSlots.clear();
        clearCraftingGrid(player);
        (new ServerRecipePlacerEx(this)).recipeClicked(player, p_217056_2_, p_217056_1_);
    }

    @Override
    public void removed(Player playerIn) {
        clearCraftingGrid(playerIn);
        super.removed(playerIn);
    }

    public void clearCraftingGrid(Player player) {
        if(player.level.isClientSide)
        {
            NetworkHandler.INSTANCE.sendToServer(new S04_ClearCraftingGrid());
        }
        this.resultSlots.clear();
        boolean changed = false;
        for (int i = 1; i < 10; i++) {
            if (this.slots.get(i).hasItem()) {
                ItemStack res = quickMoveStack(player, i);
                if (!this.slots.get(i).hasItem())
                {
                    changed = true;
                    if(!player.level.isClientSide)
                    {
                        ((ServerPlayer)player).slotChanged(this,i,ItemStack.EMPTY );
                    }
                }

            }
        }
        if (changed) {
            this.craftSlots.clear();
            player.inventory.setChanged();
            broadcastChanges();
        }
    }

    public void onCraftin(IRecipe<?> recipe, Player player) {
        if (!player.level.isClientSide) {
            this.irecipe = recipe;
            this.craftPlayer = (ServerPlayer) player;
            //try placing recipe again
            //craftMatrix.clear();

        } else {
            setDirty();
        }

    }



    public static class ServerRecipePlacerEx extends ServerRecipePlacer {


        public ServerRecipePlacerEx(RecipeBookContainer recipeBookContainer) {
            super(recipeBookContainer);
        }

        private GridItem findGridItemMatchingItem(ItemStack item) {
            for (GridItem grid : ((ContainerGridBase) recipeBookContainer).gridItems) {
                if (grid.checkStackSame(item) && grid.getItem().getCount() > 0)
                    return grid;
            }

            return null;
        }

        protected void moveItemToGrid(Slot slotToFill, ItemStack ingredientIn) {

            GridItem grid = findGridItemMatchingItem(ingredientIn);

            if (grid != null) {
                ItemStack s = ((ContainerGridBase) recipeBookContainer).controller.extractItem(grid.inventoryIndex, 1, false);
                if (slotToFill.getItem().isEmpty()) {
                    slotToFill.set(s);
                } else {
                    slotToFill.getItem().grow(1);
                }

            } else {
                int i = this.inventory.findSlotMatchingUnusedItem(ingredientIn);
                if (i != -1) {
                    ItemStack itemstack = this.inventory.getItem(i).copy();
                    if (!itemstack.isEmpty()) {
                        if (itemstack.getCount() > 1) {
                            this.inventory.decrStackSize(i, 1);
                        } else {
                            this.inventory.removeItemNoUpdate(i);
                        }

                        itemstack.setCount(1);
                        if (slotToFill.getItem().isEmpty()) {
                            slotToFill.set(itemstack);
                        } else {
                            slotToFill.getItem().grow(1);
                        }


                    }
                }
            }
            recipeBookContainer.broadcastChanges();
            ((ContainerGridBase) recipeBookContainer).setDirty();
        }

    }

}
