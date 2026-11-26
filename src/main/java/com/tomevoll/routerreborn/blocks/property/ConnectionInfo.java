package com.tomevoll.routerreborn.blocks.property;

import com.google.common.collect.ImmutableSet;

import java.util.Collection;
import java.util.Optional;
import net.minecraft.world.level.block.state.properties.Property;

public class ConnectionInfo extends Property<Integer> {

	public static ConnectionInfo create(String name) {
		return new ConnectionInfo(name);
	}

	private final ImmutableSet<Integer> allowedValues = ImmutableSet.of(0, 1, 2, 3);

	protected ConnectionInfo(String name) {
		super(name, Integer.class);
	}

	@Override
	public int generateHashCode() {
		return 31 * super.generateHashCode() + this.values.hashCode();

	}

	@Override
	public boolean equals(Object p_equals_1_) {
		if (this == p_equals_1_)
			return true;
		else if (p_equals_1_ instanceof ConnectionInfo && super.equals(p_equals_1_)) {
			final ConnectionInfo booleanproperty = (ConnectionInfo) p_equals_1_;
			return this.values.equals(booleanproperty.values);
		} else
			return false;
	}

	@Override
	public Collection<Integer> getPossibleValues() {
		return this.values;
	}

	/**
	 * Get the name for the given value.
	 */
	@Override
	public String getName(Integer value) {
		return value.toString();
	}

	@Override
	public Optional<Integer> getValue(String value) {
		return !"0".equals(value) && !"1".equals(value) && !"2".equals(value) && !"3".equals(value) ? Optional.empty() : Optional.of(Integer.valueOf(value));
	}

}
