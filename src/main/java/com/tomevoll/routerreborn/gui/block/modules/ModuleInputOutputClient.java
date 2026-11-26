package com.tomevoll.routerreborn.gui.block.modules;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.GuiModuleClient;
import com.tomevoll.routerreborn.gui.block.IFakeInventory;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.container.GuiScreenBase;
import com.tomevoll.routerreborn.gui.widget.GuiCheckbox;
import com.tomevoll.routerreborn.network.NetworkHandler;
import com.tomevoll.routerreborn.network.S01_GuiMessage;
import com.tomevoll.routerreborn.tileentity.TileConduit;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;

public class ModuleInputOutputClient extends GuiModuleClient {
	private GuiCheckbox	btnExtract;
	private GuiCheckbox	btnOutput;
	int					sidelocal	= -1;

	public ModuleInputOutputClient(Direction side) {
		super(side);
		this.sidelocal = side.getIndex();
	}

	private void checkOutput(GuiScreenBase screen) {
		if (!this.btnExtract.selected) {
			screen.removeModule("speed", this.direction, false);
			screen.removeModule("bandwidth", this.direction, true);
		}
	}

	@Override
	public void drawBackground(MatrixStack matrix, GuiScreenBase gui, GuiContainerBase container) {

		// Minecraft mc = Minecraft.getInstance();
		final IFakeInventory fake = container.getTileFakeInventory();
		this.btnExtract.selected = fake.getGuiValueOf(0, this.sidelocal) == TileConduit.CONNECTOR_INPUT;
		this.btnOutput.selected = fake.getGuiValueOf(0, this.sidelocal) == TileConduit.CONNECTOR_OUTPUT;

		final int	x11	= ((gui.width - gui.getXSize()) / 2) + 7;
		final int	x21	= x11 + 58 + 7;
		final int	y11	= ((gui.height - gui.getYSize()) / 2) + 27;
		final int	y21	= y11 + 24;

		GuiScreenBase.drawRect(x11, y11, x21, y21, 0xff7d8c9d);
		GuiScreenBase.drawRect(x11 + 1, y11 + 1, x21 - 1, y21 - 1, 0xffa6a6a6);

	}

	@Override
	public ItemStack GetItem() {
		return new ItemStack(ModBlocks.ITEM_CONDUIT_BLOCK);
	}

	@Override
	public String getModuleID() {
		return "inout";
	}

	@Override
	public void hide(GuiContainerBase container) {
		super.hide(container);

		this.btnExtract.visible = false;
		this.btnOutput.visible = false;
	}

	@Override
	public void initScreen(GuiScreenBase screen) {
		super.initScreen(screen);
		final int	k	= (screen.width - screen.getXSize()) / 2;
		int			l	= (screen.height - screen.getYSize()) / 2;
		l += 5;

		this.btnExtract = new GuiCheckbox(k + 11, l + 26, 10, 10, "Extract", (button) -> {
			boolean isBlack = this.container.getTileFakeInventory().getGuiValueOf(0, this.sidelocal) == TileConduit.CONNECTOR_INPUT;
			isBlack = !isBlack;
			this.btnExtract.selected = isBlack;
			this.btnOutput.selected = !isBlack;
			this.checkOutput(screen);
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(0, isBlack ? TileConduit.CONNECTOR_INPUT : TileConduit.CONNECTOR_OUTPUT, "inout"));
		}, this.container.getTileFakeInventory().getGuiValueOf(0, this.sidelocal) == TileConduit.CONNECTOR_INPUT);

		this.btnOutput = new GuiCheckbox(k + 11, l + 36, 10, 10, "Output", (button) -> {
			boolean isBlack = this.container.getTileFakeInventory().getGuiValueOf(0, this.sidelocal) == TileConduit.CONNECTOR_INPUT;
			isBlack = !isBlack;
			this.btnExtract.selected = isBlack;
			this.btnOutput.selected = !isBlack;
			this.checkOutput(screen);

			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(0, isBlack ? TileConduit.CONNECTOR_INPUT : TileConduit.CONNECTOR_OUTPUT, "inout"));
		}, this.container.getTileFakeInventory().getGuiValueOf(0, this.sidelocal) == TileConduit.CONNECTOR_INPUT);

		screen.registerButton(this.btnExtract);
		screen.registerButton(this.btnOutput);

		this.sendToServer(10, 0);
	}

	@Override
	public void onNetworkMessage(int id, int value, String text) {
		this.container.getTileFakeInventory().setValue(id, value, this.sidelocal);
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {

	}

	@Override
	public void showTitle(GuiContainerBase container) {
		super.showTitle(container);
		this.btnExtract.visible = true;
		this.btnOutput.visible = true;
	}

}
