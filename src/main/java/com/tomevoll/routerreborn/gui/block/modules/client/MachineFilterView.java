package com.tomevoll.routerreborn.gui.block.modules.client;

import java.util.List;
import java.util.Objects;

import com.tomevoll.routerreborn.gui.block.modules.ModuleMachineFilter;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.widget.FlatButton;
import com.tomevoll.routerreborn.gui.widget.GuiList;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class MachineFilterView extends ModuleView {
	private final ModuleMachineFilter	m;
	private GuiList						lst;
	private FlatButton					btnUp;
	private FlatButton					btnDown;
	private FlatButton					btnWhitelist;
	private FlatButton					btnVisit;
	private String						shownAvailable;
	private String						shownSelected;
	private int							shownFlags	= -1;

	public MachineFilterView(ModuleMachineFilter module) {
		super(module);
		this.m = module;
	}

	@Override
	protected void init() {
		this.shownAvailable = null;
		this.shownSelected = null;
		this.shownFlags = -1;
		this.lst = this.add(new GuiList(0, 0, 120, 50, (GuiList.IMultiListSelected) this::onSelect), 10, 27);
		this.btnUp = this.add(new FlatButton(0, 0, 10, 10, 4, 0, "Up", b -> this.lst.scrollUp()), 131, 27);
		this.btnDown = this.add(new FlatButton(0, 0, 10, 10, 5, 0, "Down", b -> this.lst.scrollDown()), 131, 67);
		this.btnWhitelist = this.add(new FlatButton(0, 0, 17, 17, 7, 0, "Whitelist", b -> this.m.blackList.set(!this.m.blackList.get())), 153, 61);
		this.btnVisit = this.add(new FlatButton(0, 0, 17, 17, 9, 0, "Visit Near", b -> this.m.visitNear.set(!this.m.visitNear.get())), 153, 41);
	}

	private void onSelect(List<GuiList.ListItem> selection) {
		final StringBuilder sb = new StringBuilder();
		for (final GuiList.ListItem itm : selection)
			sb.append(itm.realname).append(':');
		this.shownSelected = sb.toString();
		this.m.selected.set(this.shownSelected);
	}

	private void refresh() {
		final String available = this.m.available.get();
		final String selected = this.m.selected.get();
		final boolean rebuild = !Objects.equals(available, this.shownAvailable);
		if (rebuild) {
			this.shownAvailable = available;
			this.lst.lst.clear();
			for (final String rName : available.split(":")) {
				if (rName.isEmpty())
					continue;
				String lName = Component.translatable(rName.replace('|', ':')).getString();
				if (lName.isEmpty())
					lName = "NaN name";
				this.lst.add(lName, rName);
			}
		}
		if (rebuild || !Objects.equals(selected, this.shownSelected)) {
			this.shownSelected = selected;
			this.lst.unselectAll();
			for (final String rName : selected.split(":"))
				if (!rName.isEmpty())
					this.lst.selectFromText(rName);
		}
		final boolean black = this.m.blackList.get(), near = this.m.visitNear.get();
		final int flags = (black ? 1 : 0) | (near ? 2 : 0);
		if (flags != this.shownFlags) {
			this.shownFlags = flags;
			this.btnWhitelist.setImageIndex(black ? 8 : 7, 0);
			this.btnWhitelist.setMessageString(black ? "Blacklist" : "Whitelist");
			this.btnVisit.setImageIndex(near ? 9 : 0, near ? 0 : 1);
			this.btnVisit.setMessageString(near ? "Visit Near" : "Visit All");
		}
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		this.refresh();
		this.btnUp.setEnabled(this.lst.canScollUp);
		this.btnDown.setEnabled(this.lst.canScrollDown);
	}
}
