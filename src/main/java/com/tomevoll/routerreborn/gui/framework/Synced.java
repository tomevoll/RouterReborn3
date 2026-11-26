package com.tomevoll.routerreborn.gui.framework;

import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * A value that a {@link GuiModule} keeps in sync between server and client.
 * <p>
 * Server side, {@link #get()} reads the live value through the getter and the framework sends it to the client
 * whenever it changes. Client side, {@link #get()} returns the last value received and {@link #set(Object)} sends the
 * new value to the server, which applies it through the setter (if one was given).
 */
public final class Synced<T> {
	final StreamCodec<? super RegistryFriendlyByteBuf, T>	codec;
	private final Supplier<T>						getter;
	private final @Nullable Consumer<T>				setter;
	private final BiPredicate<T, T>					equality;

	GuiModule										owner;
	int												key;
	boolean											clientSide;
	T												clientValue;
	@Nullable T										lastSent;
	boolean											sentOnce;

	Synced(StreamCodec<? super RegistryFriendlyByteBuf, T> codec, Supplier<T> getter, @Nullable Consumer<T> setter, T initial, @Nullable BiPredicate<T, T> equality) {
		this.codec = codec;
		this.getter = getter;
		this.setter = setter;
		this.clientValue = initial;
		this.equality = equality != null ? equality : Objects::equals;
	}

	/** Current value: live on the server, last received on the client. */
	public T get() {
		return this.clientSide ? this.clientValue : this.getter.get();
	}

	/**
	 * Change the value. On the client this updates the local copy right away and asks the server to apply it; on the
	 * server it calls the setter directly.
	 */
	public void set(T value) {
		if (this.clientSide) {
			this.clientValue = value;
			this.owner.menu().sendSyncedToServer(this, value);
		} else
			this.applyFromClient(value);
	}

	void applyFromClient(T value) {
		if (this.setter != null)
			this.setter.accept(value);
	}

	boolean changedSinceLastSend() {
		final T now = this.getter.get();
		return !this.sentOnce || !this.equality.test(now, this.lastSent);
	}

	void markSent() {
		this.lastSent = this.getter.get();
		this.sentOnce = true;
	}
}
