package com.tomevoll.routerreborn.gui.block.modules;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tomevoll.routerreborn.gui.block.GuiModuleClient;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.container.GuiScreenBase;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.TextComponent;

public class ModuleTextClient extends GuiModuleClient {

	private ItemStack	icon	= ItemStack.EMPTY;
	private String		ID		= "";
	private String		text	= "";

	public ModuleTextClient(ItemStack icon, String text, String id, Direction side) {
		super(side);
		this.direction = side;
		this.ID = id;
		this.text = text;
		this.icon = icon;
	}

	@SuppressWarnings("deprecation")
	@Override
	public void drawBackground(MatrixStack matrix, GuiScreenBase guiScreenBase, GuiContainerBase container) {
		super.drawBackground(matrix, guiScreenBase, container);
		final int		x	= (this.screen.width - this.screen.getXSize()) / 2;
		final int		y	= (this.screen.height - this.screen.getYSize()) / 2;

		final Minecraft	mc	= Minecraft.getInstance();

		mc.font.drawWordWrap(new TextComponent(this.text), x + 8, y + 28, 160, 0);
		RenderSystem._enableAlphaTest();
	}

	@Override
	public ItemStack GetItem() {
		return this.icon;
	}

	@Override
	public String getModuleID() {
		return this.ID;
	}

	@Override
	public void onNetworkMessage(int id, int value, String text) {
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
		this.setAllowShiftClick(false);
	}

}
