package com.tomevoll.routerreborn.blocks.property;

import java.util.List;
import java.util.Optional;

import net.minecraft.world.level.block.state.properties.Property;

/**
 * Connection state of one conduit side: 0 = none, 1 = cable, 2 = input, 3 = output (see TileConduit.CONNECTOR_*).
 */
public class ConnectionInfo extends Property<Integer> {

	private static final List<Integer> VALUES = List.of(0, 1, 2, 3);

	public static ConnectionInfo create(String name) {
		return new ConnectionInfo(name);
	}

	protected ConnectionInfo(String name) {
		super(name, Integer.class);
	}

	@Override
	public int generateHashCode() {
		return 31 * super.generateHashCode() + VALUES.hashCode();
	}

	@Override
	public boolean equals(Object o) {
		return this == o || (o instanceof ConnectionInfo && super.equals(o));
	}

	@Override
	public List<Integer> getPossibleValues() {
		return VALUES;
	}

	@Override
	public String getName(Integer value) {
		return value.toString();
	}

	@Override
	public Optional<Integer> getValue(String value) {
		return switch (value) {
		case "0", "1", "2", "3" -> Optional.of(Integer.valueOf(value));
		default -> Optional.empty();
		};
	}

	@Override
	public int getInternalIndex(Integer value) {
		return value >= 0 && value <= 3 ? value : -1;
	}
}
