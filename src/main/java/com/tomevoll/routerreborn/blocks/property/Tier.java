package com.tomevoll.routerreborn.blocks.property;

import java.util.List;
import java.util.Optional;

import net.minecraft.world.level.block.state.properties.Property;

/** Barrel tier, 1..3. */
public class Tier extends Property<Integer> {

	private static final List<Integer> VALUES = List.of(1, 2, 3);

	public static Tier create(String name) {
		return new Tier(name);
	}

	public Tier(String name) {
		super(name, Integer.class);
	}

	@Override
	public int generateHashCode() {
		return 31 * super.generateHashCode() + VALUES.hashCode();
	}

	@Override
	public boolean equals(Object o) {
		return this == o || (o instanceof Tier && super.equals(o));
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
		case "1", "2", "3" -> Optional.of(Integer.valueOf(value));
		default -> Optional.empty();
		};
	}

	@Override
	public int getInternalIndex(Integer value) {
		return value >= 1 && value <= 3 ? value - 1 : -1;
	}
}
