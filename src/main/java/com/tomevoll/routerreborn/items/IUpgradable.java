package com.tomevoll.routerreborn.items;

import net.minecraft.world.item.Item;
import net.minecraft.core.Direction;

public interface IUpgradable {

	enum UPGRADEINSTALLSTATE {
		INSTALL_ALREADY_INSTALLED, INSTALL_OK, NOT_EXTRACT_MODE, NOT_VALID

	}

	UPGRADEINSTALLSTATE onUpgradeUsed(Item item, Direction side);
}
