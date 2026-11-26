package com.tomevoll.routerreborn.gui.item.container;

import java.util.Optional;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class WorkBenchContainerItem extends RecipeBookMenu<CraftingContainer> {
	private final CraftingContainer		craftMatrix	= new CraftingContainer(this, 3, 3);
	private final ResultContainer	craftResult	= new ResultContainer();
	private final ContainerLevelAccess		worldPosCallable;
	private final Player			player;

	public WorkBenchContainerItem(int id, Inventory playerInventory) {
		this(id, playerInventory, ContainerLevelAccess.NULL);
	}

	public WorkBenchContainerItem(int id, Inventory playerInventory, ContainerLevelAccess p_i50090_3_) {
		super(MenuType.CRAFTING, id);
		this.access = p_i50090_3_;
		this.player = playerInventory.player;

		this.addSlot(new ResultSlot(playerInventory.player, this.craftSlots, this.resultSlots, 0, 124, 35));

		for (int i = 0; i < 3; ++i) {
			for (int j = 0; j < 3; ++j) {
				this.addSlot(new Slot(this.craftSlots, j + i * 3, 30 + j * 18, 17 + i * 18));
			}
		}

		for (int k = 0; k < 3; ++k) {
			for (int i1 = 0; i1 < 9; ++i1) {
				this.addSlot(new Slot(playerInventory, i1 + k * 9 + 9, 8 + i1 * 18, 84 + k * 18));
			}
		}

		for (int l = 0; l < 9; ++l) {
			this.addSlot(new Slot(playerInventory, l, 8 + l * 18, 142));
		}

	}

	protected static void slotChangedCraftingGrid(int id, Level world, Player player, CraftingContainer inventory, ResultContainer inventoryResult) {
		if (!world.isClientSide) {
			ServerPlayer			serverplayerentity	= (ServerPlayer) player;
			ItemStack					itemstack			= ItemStack.EMPTY;
			Optional<CraftingRecipe>	optional			= world.getServer().getRecipeManager().getRecipe(RecipeType.CRAFTING, inventory, world);
			if (optional.isPresent()) {
				CraftingRecipe icraftingrecipe = optional.get();
				if (inventoryResult.setRecipeUsed(world, serverplayerentity, icraftingrecipe)) {
					itemstack = icraftingrecipe.assemble(inventory);
				}
			}

			inventoryResult.setItem(0, itemstack);
			serverplayerentity.connection.sendPacket(new ClientboundContainerSetSlotPacket(id, 0, itemstack));
		}
	}

	/**
	 * Callback for when the crafting matrix is changed.
	 */
	public void slotsChanged(Container inventoryIn) {
		this.access.execute((p_217069_1_, p_217069_2_) -> {
			slotChangedCraftingGrid(this.containerId, p_217069_1_, this.player, this.craftSlots, this.resultSlots);
		});
	}

	public void fillStackedContents(StackedContents itemHelperIn) {
		this.craftSlots.fillStackedContents(itemHelperIn);
	}

	public void clear() {
		this.craftSlots.clear();
		this.resultSlots.clear();
	}

	public boolean matches(Recipe<? super CraftingContainer> recipeIn) {
		return recipeIn.matches(this.craftSlots, this.player.level);
	}

	/**
	 * Called when the container is closed.
	 */

	/**
	 * Determines whether supplied player can use this container
	 */
	public boolean stillValid(Player playerIn) {
		return true;
	}

	/**
	 * Handle when the stack in slot {@code index} is shift-clicked. Normally this moves the stack between the player inventory and the other inventory(s).
	 */
	public ItemStack quickMoveStack(Player playerIn, int index) {
		ItemStack	itemstack	= ItemStack.EMPTY;
		Slot		slot		= this.slots.get(index);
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

	/**
	 * Called to determine if the current slot is valid for the stack merging (double-click) code. The stack passed in is null for the initial slot that was double-clicked.
	 */
	public boolean canTakeItemForPickAll(ItemStack stack, Slot slotIn) {
		return slotIn.inventory != this.resultSlots && super.canTakeItemForPickAll(stack, slotIn);
	}

	public int getResultSlotIndex() {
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
	public RecipeBookType getRecipeBookType() {
		return RecipeBookType.CRAFTING;
	}

	@Override
	public void removed(Player playerIn) {

		// final CraftingContainer craftMatrix = ObfuscationReflectionHelper.getPrivateValue(WorkbenchContainer.class, this, "craftMatrix");
		Containers.dropContents(playerIn.level, playerIn.blockPosition(), craftMatrix);
		super.removed(playerIn);
	}
}
