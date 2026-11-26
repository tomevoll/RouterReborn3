package com.tomevoll.routerreborn;

import net.minecraftforge.common.ForgeConfigSpec;

/** Client-only settings (config/routerreborn-client.toml). */
public final class ClientConfig {
	private static final ForgeConfigSpec.Builder		BUILDER			= new ForgeConfigSpec.Builder();

	/** Storage terminal rows: 0 = auto (as many as fit the window), otherwise a fixed count. */
	public static final ForgeConfigSpec.IntValue		TERMINAL_ROWS	= BUILDER
			.comment("Storage terminal grid rows: 0 = auto (fill the window), otherwise 3..12 [default:0]")
			.defineInRange("TerminalRows", 0, 0, 12);

	public static final ForgeConfigSpec					SPEC			= BUILDER.build();

	private ClientConfig() {
	}
}
