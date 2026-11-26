package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.Synced;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractTileMachine;

import net.minecraft.world.Container;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

/**
 * Shared synced values for machine tabs (energy and progress). Sent as full ints through {@link Synced}, not vanilla
 * data slots (those are truncated to 16 bits).
 */
public final class MachineSync {
	/** Energy and progress of a machine; progress values are -1/0 when idle (see AbstractTileMachine). */
	public record Values(Synced<Integer> energy, Synced<Integer> capacity, Synced<Integer> progress, Synced<Integer> totalProgress) {
	}

	private MachineSync() {
	}

	public static Values sync(ModuleSetup s) {
		return new Values(
				s.syncInt(() -> energy(s, false)),
				s.syncInt(() -> energy(s, true)),
				s.syncInt(() -> s.host() instanceof AbstractTileMachine m ? m.getProgress() : 0),
				s.syncInt(() -> s.host() instanceof AbstractTileMachine m ? m.getTotalProgress() : 0));
	}

	private static int energy(ModuleSetup s, boolean capacity) {
		if (!(s.host() instanceof ICapabilityProvider p))
			return 0;
		return p.getCapability(ForgeCapabilities.ENERGY).map(e -> capacity ? e.getMaxEnergyStored() : e.getEnergyStored()).orElse(0);
	}

	/** The host as a vanilla container (machines and chests are their own inventory). */
	public static Container container(ModuleSetup s) {
		return (Container) s.host();
	}

}
