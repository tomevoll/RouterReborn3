package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.gui.item.ItemGuiModuleBase;
import com.tomevoll.routerreborn.gui.item.modules.ItemInventory;
import com.tomevoll.routerreborn.iface.IChestUpgrade;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.fml.network.NetworkHooks;

public abstract class ItemChestUpgradeBase extends Item implements IChestUpgrade {

	protected boolean		blacklist		= false;
	protected boolean		ignoreMetadata	= false;
	protected boolean		ignoreNBTdata	= false;
	private String			name;
	protected ItemStack[]	slots			= new ItemStack[9];
	protected String		uniqueID		= "";

	public ItemChestUpgradeBase(Properties properties) {
		super(properties.stacksTo(1));

	}

	public void addInfo(ItemStack item, Level worldIn, List<Component> lst, TooltipFlag flagIn, String space) {
		CompoundTag tag = null;
		if (item.getTag() != null) {

			final List<ItemStack> filters = new ArrayList<ItemStack>();

			tag = item.getTag();
			ItemStack[]	slots2			= null;
			boolean		blacklist2		= false;
			boolean		ignoreNBTdata2	= false;
			boolean		ignoreMetadata2	= false;

			if (tag != null) {

				slots2 = new ItemStack[9];

				for (int i = 0; i < slots2.length; i++)
					slots2[i] = ItemStack.EMPTY;

				blacklist2 = tag.getBoolean("blacklist");

				if (this instanceof ItemChestUpgradeItemFilterAdv) {
					ignoreMetadata2 = tag.getBoolean("ignoreMetadata");
					ignoreNBTdata2 = tag.getBoolean("ignoreNBTdata");
				}
				// Gets the custom taglist we write to this compound, if any
				// 1.7.2 change to compound.getTagList("ItemInventory", Constants.NBT.TAG_COMPOUND);
				final ListTag items = tag.getList("ItemInventory", Constants.NBT.TAG_COMPOUND);

				for (int i = 0; i < items.size(); ++i) {
					// 1.7.2 change to items.getCompoundTagAt(i)
					final CompoundTag	item2	= items.getCompound(i);
					final int			slot	= item2.getInt("iSlot");

					// Just double-checking that the saved slot index is within our inventory array bounds
					if (slot >= 0 && slot < slots2.length)
						slots2[slot] = ItemStack.read(item2);
				}

				lst.add(new TranslatableComponent(space + "Mode: " + (blacklist2 == true ? "blacklist" : "whitelist")));

				if (this instanceof ItemChestUpgradeItemFilterAdv) {
					lst.add(new TranslatableComponent(space + "NBT: " + (ignoreNBTdata2 == true ? "ignore" : "use")));
					lst.add(new TranslatableComponent(space + "Meta: " + (ignoreMetadata2 == true ? "ignore" : "use")));
				}

				lst.add(new TranslatableComponent(space + "Filter:"));

				if (slots2 != null)
					for (final ItemStack stack : slots2)
						if (!stack.isEmpty())
							if ((stack.getItem() instanceof ItemChestUpgradeItemFilterAdv) || (stack.getItem() instanceof ItemChestUpgradeItemFilter))
								filters.add(stack);
							else
								lst.add(new TranslatableComponent(space + "     " + stack.getDisplayName().getString()));

				if (filters.size() > 0)
					for (final ItemStack stack : filters)
						if (stack.getItem() instanceof ItemChestUpgradeItemFilterAdv) {
							lst.add(new TranslatableComponent(space + "     " + stack.getDisplayName().getString()));
							((ItemChestUpgradeItemFilterAdv) stack.getItem()).addInfo(stack, worldIn, lst, flagIn, space + "      ");
						} else if (stack.getItem() instanceof ItemChestUpgradeItemFilter) {
							lst.add(new TranslatableComponent(space + "     " + stack.getDisplayName().getString()));
							((ItemChestUpgradeItemFilter) stack.getItem()).addInfo(stack, worldIn, lst, flagIn, space + "      ");
						}

			}
		}

		// super.appendHoverText(stack, worldIn, tooltip, flagIn);
	}

	@Override
	public void appendHoverText(ItemStack item, Level worldIn, List<Component> lst, TooltipFlag flagIn) {
		this.addInfo(item, worldIn, lst, flagIn, "");
	}

	@Override
	public abstract void doUpgradeUpdate(Level world, int side, ItemStack[] upgrades, Container chest, ItemStack myStack, BlockEntity[] inv);

	@Override
	public Component getDisplayName(ItemStack stack) {
		return this.getName();
	}

	@Override
	public Component getName() {
		return new TranslatableComponent(this.name);
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 1;
	}

	public boolean getUseMeta(ItemStack myItemStack) {
		this.readFromNBT(myItemStack.getTag());
		return !this.ignoreMetadata;
	}

	public boolean getUseNBT(ItemStack myItemStack) {
		this.readFromNBT(myItemStack.getTag());
		return !this.ignoreNBTdata;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public boolean hasEffect(ItemStack stack) {
		return false;
	}

	protected abstract boolean hasGui();

	@Override
	public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
	}

	public boolean isBlackList(ItemStack myItemStack) {
		this.readFromNBT(myItemStack.getTag());
		return this.blacklist;
	}

	@Override
	public abstract boolean isBlackListItemOK(ItemStack itemStack, ItemStack myStack);

	@Override
	public boolean isComplex() {
		return false;
	}

	@Override
	public abstract boolean isFilter();

	@Override
	public abstract int isWhitelistItemOK(ItemStack itemStack, ItemStack myStack);

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
		if (!world.isClientSide)
			if (!player.isShiftKeyDown() && this.hasGui()) {
				final MenuProvider in = new ItemInventory(player.getItemInHand(hand));

				NetworkHooks.openGui((ServerPlayer) player, in, buf -> {
					buf.writeBlockPos(player.blockPosition());
					buf.writeItem(player.getItemInHand(hand));
				});
			}
		return new InteractionResultHolder<ItemStack>(InteractionResult.SUCCESS, player.getItemInHand(hand));
	}

	public void readFromNBT(CompoundTag compound) {
		this.slots = new ItemStack[9];
		for (int i = 0; i < this.slots.length; i++)
			this.slots[i] = ItemStack.EMPTY;

		if (compound == null)
			compound = new CompoundTag();
		if ("".equals(this.token)) {
			// try to read unique ID from NBT
			this.token = compound.getString("uniqueID");
			// if it's still "", assign a new one:
			if ("".equals(this.token))
				this.token = UUID.randomUUID().toString();
		}
		this.blacklist = compound.getBoolean("blacklist");
		if (this instanceof ItemChestUpgradeItemFilterAdv) {
			this.ignoreMetadata = compound.getBoolean("ignoreMetadata");
			this.ignoreNBTdata = compound.getBoolean("ignoreNBTdata");
		}

		// Gets the custom taglist we wrote to this compound, if any
		// 1.7.2 change to compound.getTagList("ItemInventory", Constants.NBT.TAG_COMPOUND);
		final ListTag items = compound.getList("ItemInventory", Constants.NBT.TAG_COMPOUND);

		for (int i = 0; i < items.size(); ++i) {
			// 1.7.2 change to items.getCompoundTagAt(i)
			final CompoundTag	item	= items.getCompound(i);
			final int			slot	= item.getInt("iSlot");

			// Just double-checking that the saved slot index is within our inventory array bounds
			if (slot >= 0 && slot < this.slots.length)
				this.slots[slot] = ItemStack.read(item);
		}
	}

	public abstract ItemGuiModuleBase registerScreen();

	public void setBlackList(boolean value, ItemStack myItemStack) {
		this.readFromNBT(myItemStack.getTag());
		this.blacklist = value;
		myItemStack.setTag(this.save());
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setUseMeta(boolean value, ItemStack myItemStack) {
		this.readFromNBT(myItemStack.getTag());
		this.ignoreMetadata = !value;
		myItemStack.setTag(this.save());
	}

	public void setUseNBT(boolean value, ItemStack myItemStack) {
		this.readFromNBT(myItemStack.getTag());
		this.ignoreNBTdata = !value;
		myItemStack.setTag(this.save());
	}

	public abstract void setValue(int id, int value, ItemStack myStack, String senderModule);

	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
		return false;
	}

	public CompoundTag save() {
		final CompoundTag tagcompound = new CompoundTag();

		tagcompound.putString("uniqueID", this.token);

		// Create a new NBT Tag List to store itemstacks as NBT Tags
		final ListTag items = new ListTag();

		for (int i = 0; i < this.slots.length; ++i)
			// Only write stacks that contain items
			if (this.slots[i] != null) {
				// Make a new NBT Tag Compound to write the itemstack and slot index to
				final CompoundTag item = new CompoundTag();
				item.putInt("iSlot", i);
				// Writes the itemstack in slot(i) to the Tag Compound we just made
				this.slots[i].write(item);

				// add the tag compound to our tag list
				items.add(item);
			}

		tagcompound.put("ItemInventory", items);
		tagcompound.putBoolean("blacklist", this.blacklist);
		if (this instanceof ItemChestUpgradeItemFilterAdv) {
			tagcompound.putBoolean("ignoreMetadata", this.ignoreMetadata);
			tagcompound.putBoolean("ignoreNBTdata", this.ignoreNBTdata);
		}

		return tagcompound;

	}

}
