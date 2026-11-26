package com.tomevoll.routerreborn.tileentity;

/**
 * Replaces 1.16's ITickableTileEntity: block entities implementing this are ticked on both sides by
 * {@link com.tomevoll.routerreborn.blocks.AbstractGuiBlock#getTicker} (check {@code level.isClientSide()} yourself).
 */
public interface TickableTile {
	void tick();
}
