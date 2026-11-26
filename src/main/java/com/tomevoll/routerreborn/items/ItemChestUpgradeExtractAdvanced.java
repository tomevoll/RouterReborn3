package com.tomevoll.routerreborn.items;

/** Advanced eject in the other direction: pulls from the chosen face of the neighbour into the chest. */
public class ItemChestUpgradeExtractAdvanced extends ItemChestUpgradeAdvancedEject {

	public ItemChestUpgradeExtractAdvanced(Properties properties) {
		super(properties);
	}

	@Override
	protected boolean push() {
		return false;
	}
}
