package com.tomevoll.routerreborn.gui.block.modules;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.GuiModuleClient;
import com.tomevoll.routerreborn.gui.block.IFakeInventory;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.container.GuiScreenBase;
import com.tomevoll.routerreborn.gui.block.slots.GuiFakeSlotFakeInventory;
import com.tomevoll.routerreborn.gui.widget.GuiCheckbox;
import com.tomevoll.routerreborn.network.NetworkHandler;
import com.tomevoll.routerreborn.network.S01_GuiMessage;
import com.tomevoll.routerreborn.tileentity.TileConduit;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;

public class ModuleItemFilterClient extends GuiModuleClient {
	private GuiCheckbox	btnItemFilter;
	private GuiCheckbox	btnKeepStock;
	private GuiCheckbox	btnMetadata;
	private GuiCheckbox	btnOreDict;
	private GuiCheckbox	btnwhitelist;
	private boolean		hasKeepInStock	= true;
	private ItemStack	icon			= ItemStack.EMPTY;
	int					sidelocal;

	public ModuleItemFilterClient(Direction side) {
		super(side);
		this.sidelocal = side.getIndex();
	}

	public ModuleItemFilterClient(ItemStack itemStack, Direction side, boolean hasKeepStock) {
		super(side);
		this.hasKeepInStock = hasKeepStock;
		this.sidelocal = side.getIndex();
		this.icon = itemStack;
	}

	@Override
	public void drawBackground(MatrixStack matrix, GuiScreenBase gui, GuiContainerBase container) {

		final IFakeInventory fake = container.getTileFakeInventory();
		this.btnwhitelist.selected = fake.getGuiValueOf(4, this.sidelocal) == 0;
		this.btnMetadata.selected = fake.getGuiValueOf(2, this.sidelocal) == 1;
		this.btnOreDict.selected = fake.getGuiValueOf(3, this.sidelocal) == 1;
		this.btnItemFilter.selected = !this.hasKeepInStock || fake.getGuiValueOf(5, this.sidelocal) == 0;
		if (this.hasKeepInStock) {
			this.btnKeepStock.selected = fake.getGuiValueOf(5, this.sidelocal) == 1;

			this.btnKeepStock.setEnabled(fake.getGuiValueOf(0, this.sidelocal) != TileConduit.CONNECTOR_INPUT);
		}

		this.btnwhitelist.setEnabled(fake.getGuiValueOf(3, this.sidelocal) != 1 && (!this.hasKeepInStock || fake.getGuiValueOf(5, this.sidelocal) != 1));

		if (this.sidelocal == -1)
			return;

		int			x11	= ((gui.width - gui.getXSize()) / 2) + 7;
		int			x21	= x11 + 58 + 7;
		final int	y11	= ((gui.height - gui.getYSize()) / 2) + 27;
		final int	y21	= y11 + 24;

		GuiScreenBase.drawRect(x11, y11, x21, y21, 0xff7d8c9d);
		GuiScreenBase.drawRect(x11 + 1, y11 + 1, x21 - 1, y21 - 1, 0xffa6a6a6);

		x11 = x21 + 3;
		x21 = x11 + 93;
		// y11 = ((gui.height - gui.getYSize()) / 2) + 28;
		// y21 = y11 + 23;

		GuiScreenBase.drawRect(x11, y11, x21, y21, 0xff7d8c9d);
		GuiScreenBase.drawRect(x11 + 1, y11 + 1, x21 - 1, y21 - 1, 0xffa6a6a6);

		// render "inventory" string manually in the correct place

	}

	@Override
	public void drawForeground(MatrixStack matrixStack, int mouseX, int mouseY, GuiScreenBase guiScreenBase, GuiContainerBase container2) {

		this.mc.font.draw(matrixStack, this.container.getPlayerInventory().getDisplayName(), 7.0f, 77f, 4210752);

	}

	@Override
	public ItemStack GetItem() {
		return this.icon.isEmpty() ? new ItemStack(ModBlocks.ITEM_FILTER_CHEST) : this.icon;
	}

	@Override
	public String getModuleID() {
		return "itemfilter";
	}

	@Override
	public void hide(GuiContainerBase container) {
		super.hide(container);

		this.btnwhitelist.visible = false;
		this.btnMetadata.visible = false;
		this.btnOreDict.visible = false;
		this.btnItemFilter.visible = false;
		if (this.hasKeepInStock)
			this.btnKeepStock.visible = false;
	}

	@Override
	public void initScreen(GuiScreenBase screen) {
		super.initScreen(screen);

		final int	k	= (screen.width - screen.getXSize()) / 2;
		int			l	= (screen.height - screen.getYSize()) / 2;
		l += 5;

		this.btnwhitelist = new GuiCheckbox(k + 125, l + 26, 10, 10, "BlackList", (button) -> {
			boolean isBlack = this.container.getTileFakeInventory().getGuiValueOf(4, this.sidelocal) == 1;
			isBlack = !isBlack;

			if (this.btnOreDict.selected == false && (!this.hasKeepInStock || this.btnKeepStock.selected == false)) {
				this.btnwhitelist.selected = !isBlack;
				NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(4, isBlack ? 1 : 0, "itemfilter"));
			}
		}, this.container.getTileFakeInventory().getGuiValueOf(4, this.sidelocal) == 0);

		this.btnMetadata = new GuiCheckbox(k + 79, l + 26, 10, 10, "Use Meta", (button) -> {
			boolean isBlack = this.container.getTileFakeInventory().getGuiValueOf(2, this.sidelocal) == 1;
			isBlack = !isBlack;
			this.btnMetadata.selected = isBlack;
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(2, isBlack ? 1 : 0, "itemfilter"));
		}, this.container.getTileFakeInventory().getGuiValueOf(2, this.sidelocal) == 1);

		this.btnOreDict = new GuiCheckbox(k + 79, l + 36, 10, 10, "Ore Dict", (button) -> {
			boolean isBlack = this.container.getTileFakeInventory().getGuiValueOf(3, this.sidelocal) == 1;
			isBlack = !isBlack;
			this.btnOreDict.selected = isBlack;
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(3, isBlack ? 1 : 0, "itemfilter"));
		}, this.container.getTileFakeInventory().getGuiValueOf(3, this.sidelocal) == 1);

		this.btnItemFilter = new GuiCheckbox(k + 11, l + 26, 10, 10, "Item Filter", (button) -> {
			boolean isBlack = this.container.getTileFakeInventory().getGuiValueOf(5, this.sidelocal) == 1;
			isBlack = !isBlack;
			this.btnItemFilter.selected = !isBlack;
			if (this.hasKeepInStock)
				this.btnKeepStock.selected = isBlack;
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(5, isBlack ? 1 : 0, "itemfilter"));
		}, this.container.getTileFakeInventory().getGuiValueOf(5, this.sidelocal) == 0);

		if (this.hasKeepInStock)
			this.btnKeepStock = new GuiCheckbox(k + 11, l + 36, 10, 10, "Keep in stock", (button) -> {
				boolean isBlack = this.container.getTileFakeInventory().getGuiValueOf(5, this.sidelocal) == 1;
				isBlack = !isBlack;
				this.btnItemFilter.selected = !isBlack;
				this.btnKeepStock.selected = isBlack;
				NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(5, isBlack ? 1 : 0, "itemfilter"));
			}, this.container.getTileFakeInventory().getGuiValueOf(5, this.sidelocal) == 1);

		screen.registerButton(this.btnwhitelist);
		screen.registerButton(this.btnMetadata);
		screen.registerButton(this.btnOreDict);
		screen.registerButton(this.btnItemFilter);
		if (this.hasKeepInStock)
			screen.registerButton(this.btnKeepStock);
	}

	@Override
	public void onNetworkMessage(int id, int value, String text) {

		this.container.getTileFakeInventory().setValue(id, value, this.sidelocal);

	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {

		for (int i = 0; i < 9; i++)
			this.addCustomSlot(new GuiFakeSlotFakeInventory(tile, (this.hasKeepInStock ? i : i + 1), 8 + (i * 18), 58, this.sidelocal));

		this.sendToServer(10, 0);

	}

	@Override
	public void showTitle(GuiContainerBase container) {
		super.showTitle(container);
		this.btnwhitelist.visible = true;
		this.btnMetadata.visible = true;
		this.btnOreDict.visible = true;
		this.btnItemFilter.visible = true;
		if (this.hasKeepInStock)
			this.btnKeepStock.visible = true;
	}

}
