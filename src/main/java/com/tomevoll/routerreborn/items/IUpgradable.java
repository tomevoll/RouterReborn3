package com.tomevoll.routerreborn.items;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;

public interface IUpgradable {

	enum UPGRADEINSTALLSTATE {
		INSTALL_ALREADY_INSTALLED, INSTALL_OK, NOT_EXTRACT_MODE, NOT_VALID
	}

	UPGRADEINSTALLSTATE onUpgradeUsed(Item item, @Nullable Direction side);
}
