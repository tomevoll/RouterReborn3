package com.tomevoll.routerreborn.gui.block.modules.client;

import com.tomevoll.routerreborn.gui.block.modules.ModuleInOutSide;
import com.tomevoll.routerreborn.gui.widget.FlatButton;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Direction;

public class InOutSideView extends SideSelectView {
	private final ModuleInOutSide	m;
	private FlatButton				inoutBtn;
	private FlatButton				slotAddBtn;
	private FlatButton				slotRemBtn;
	private int						shownMode	= -2;

	public InOutSideView(ModuleInOutSide module) {
		super(module);
		this.m = module;
	}

	@Override
	protected void init() {
		this.shownMode = -2;
		this.addSideButtons(d -> this.m.inOutSide.set(d.get3DDataValue()));
		this.inoutBtn = this.add(new FlatButton(0, 0, 15, 15, 6, 0, "Extract", b -> this.m.inOutMode.set(this.m.inOutMode.get() == 1 ? 0 : 1)), 12, 29);
		this.add(new FlatButton(0, 0, 15, 15, 3, 0, "Slot/Side mode", b -> this.m.slotMode.set(!this.m.slotMode.get())), 96, 45);
		this.slotAddBtn = this.add(new FlatButton(0, 0, 15, 15, 4, 0, "+1", b -> this.changeSlot(1)), 78, 29);
		this.slotRemBtn = this.add(new FlatButton(0, 0, 15, 15, 5, 0, "-1", b -> this.changeSlot(-1)), 78, 61);
	}

	private void changeSlot(int delta) {
		this.m.slot.set(Math.max(0, this.m.slot.get() + delta));
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		super.drawBackground(g, mouseX, mouseY, partialTick);
		drawFrame(g, 8, 27, 32, 66);

		final boolean slotMode = this.m.slotMode.get();
		final int mode = this.m.inOutMode.get();
		final int s = this.m.inOutSide.get();
		this.updateSideButtons(slotMode || s < 0 || s > 5 ? null : Direction.from3DDataValue(s), !slotMode);
		this.slotAddBtn.setEnabled(slotMode);
		this.slotRemBtn.setEnabled(slotMode && this.m.slot.get() > 0);

		if (mode != this.shownMode) {
			this.shownMode = mode;
			this.inoutBtn.setImageIndex(mode, 0);
			this.inoutBtn.setMessageString(mode == 1 ? "Extract" : "Output");
		}

		g.text(this.font(), "" + this.m.slot.get(), 82, 48, slotMode ? 0xFFFFFFFF : 0xFFA6A6A6, true);
	}
}
