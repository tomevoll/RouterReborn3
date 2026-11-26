package com.tomevoll.routerreborn.items;

/** Pulls items from the inventory on the upgrade's side into the chest (once a second). */
public class ItemChestUpgradeExtract extends ItemChestUpgradeEject {

	public ItemChestUpgradeExtract(Properties properties) {
		super(properties);
	}

	@Override
	protected boolean push() {
		return false;
	}
}
