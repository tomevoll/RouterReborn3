package com.tomevoll.routerreborn.gui.block;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.container.GuiScreenBase;
import com.tomevoll.routerreborn.gui.block.slots.GuiChestUpgradeSlot;
import com.tomevoll.routerreborn.gui.block.slots.GuiFurnaceResultSlot;
import com.tomevoll.routerreborn.gui.block.slots.GuiSlot;
import com.tomevoll.routerreborn.network.NetworkHandler;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.core.Direction;

public abstract class GuiModuleComon {

	protected boolean			canUninstall	= false;
	protected GuiContainerBase	container;
	protected Inventory	playerinv;
	protected Direction			side;
	private final List<Integer>	slots			= new ArrayList<Integer>();
	protected AbstractGuiTile	tile;

	public GuiModuleComon(Direction side) {
		this.direction = side;
	}

	protected void addCustomSlot(GuiSlot slot) {

		this.slots.add(this.container.registerSlot(slot));

	}

	@SuppressWarnings("resource")
	protected void addSlot(GuiContainerBase container, Inventory inv, AbstractGuiTile tile, int x, int y, int index, boolean isOutput) {
		if (isOutput) {
			final GuiFurnaceResultSlot s = new GuiFurnaceResultSlot(inv.player, (Container) tile, index, x, y);
			if (!tile.getLevel().isClientSide)
				s.showTitle();
			else
				s.hide();

			this.slots.add(container.registerSlot(s));
		} else {
			final GuiSlot s = new GuiSlot((Container) tile, index, x, y);
			if (!tile.getLevel().isClientSide)
				s.showTitle();
			else
				s.hide();

			this.slots.add(container.registerSlot(s));

		}

	}

	@SuppressWarnings("resource")
	protected void addUpgradeSlot(GuiContainerBase container, Inventory inv, AbstractGuiTile tile, int x, int y, int index) {

		final GuiChestUpgradeSlot s = new GuiChestUpgradeSlot((Container) tile, index, x, y);
		if (!tile.getLevel().isClientSide)
			s.showTitle();
		else
			s.hide();

		this.slots.add(container.registerSlot(s));

	}

	public void broadcastChanges(Inventory playerInv, AbstractGuiTile tile) {
	}

	public void drawBackground(MatrixStack matrix, GuiScreenBase guiScreenBase, GuiContainerBase container) {
	}

	public void drawForeground(MatrixStack matrixStack, int mouseX, int mouseY, GuiScreenBase guiScreenBase, GuiContainerBase container2) {
	}

	public abstract String getModuleID();

	public void hide(GuiContainerBase container) {
		for (final Integer guiSlot : this.slots)
			((GuiSlot) container.slots.get(guiSlot)).hide();
	}

	public void init(GuiContainerBase container, AbstractGuiTile tile, Inventory inv) {
		this.tile = tile;
		this.container = container;
		this.playerinv = inv;
	}

	public void onNetworkMessage(int id, int value, String text) {
		if (id == -1 && value == -1)
			this.uninstallGuiTab(this);
	}

	public abstract void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv);

	public void sendToClient(int id, int value) {
		NetworkHandler.sendGuiMessageToClient(id, this.getModuleID(), value, (ServerPlayer) this.playerinv.player, "");
	}

	public void sendToClient(int id, int value, String value2) {
		NetworkHandler.sendGuiMessageToClient(id, this.getModuleID(), value, (ServerPlayer) this.playerinv.player, value2);
	}

	public void sendToServer(int id, int value) {
		NetworkHandler.sendGuiMessageToServer(id, this.getModuleID(), value, "");
	}

	public void sendToServer(int id, int value, String value2) {
		NetworkHandler.sendGuiMessageToServer(id, this.getModuleID(), value, value2);
	}

	public GuiModuleComon setCanUninstall(boolean b) {
		this.canUninstall = b;
		return this;
	}

	public void showTitle(GuiContainerBase container) {
		for (final Integer guiSlot : this.slots) {
			final GuiSlot slot = (GuiSlot) container.slots.get(guiSlot);
			slot.showTitle();
		}
	}

	private void uninstallGuiTab(GuiModuleComon guiModuleComon) {
		this.container.modules.remove(guiModuleComon);
		this.tile.uninstallGuiTab(guiModuleComon, this.direction);
	}

	protected void uninstallModule() {
		this.sendToServer(-1, -1);
	}

}
