package com.tomevoll.routerreborn.gui.block;

import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.container.GuiScreenBase;
import com.tomevoll.routerreborn.gui.widget.FlatButton;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;

public abstract class GuiModuleClient extends GuiModuleComon {

	protected List<Button>	buttons			= new ArrayList<Button>();
	protected boolean		canShiftClick	= true;
	protected boolean		hasPlayerSlots	= true;
	protected Minecraft		mc;
	protected GuiScreenBase	screen;

	public GuiModuleClient(Direction side) {
		super(side);

	}

	protected void addButton(Button button) {
		this.buttons.add(button);
		this.screen.registerButton(button);

	}

	public abstract ItemStack GetItem();

	@Override
	public void hide(GuiContainerBase container) {
		super.hide(container);
		if (this.hasPlayerSlots)
			container.hidePlayerSlots();
		for (final Button b : this.buttons)
			b.visible = false;
	}

	@Override
	public void init(GuiContainerBase container, AbstractGuiTile tile, Inventory inv) {
		super.init(container, tile, inv);
		this.mc = Minecraft.getInstance();
	}

	public void initScreen(GuiScreenBase screen) {
		this.screen = screen;
		if (this.canUninstall) {
			final int	x		= (screen.width - screen.getXSize()) / 2;
			final int	y		= (screen.height - screen.getYSize()) / 2;

			final int	top		= y + 21;
			final int	left	= x + 169;									// screen.getGuiLeft() + screen.width - 7;

			this.addButton(new FlatButton(left, top, 5, 5, -1, -1, "Uninstall", button -> {
				this.uninstallModule();
				screen.removeModule(this, this.direction);
			}));
		}
	}

	protected void setAllowShiftClick(boolean val) {
		this.canShiftClick = val;
	}

	protected void setShowPlayerSlots(boolean val) {
		this.hasPlayerSlots = val;
	}

	@Override
	public void showTitle(GuiContainerBase container) {
		super.showTitle(container);
		if (this.hasPlayerSlots)
			container.showPlayerSlots();
		for (final Button b : this.buttons)
			b.visible = true;

	}

}
