package net.emutils.client.versioned.inject;

import net.minecraft.client.multiplayer.ClientLevel;

/**
 * 26.x's {@code ClientLevel.getOverworldClockTime}. 1.21.11 has a single day clock, the level's day time.
 * Implemented by {@code ClientLevelClockMixin}.
 */
public interface ClientLevelClock {
	default long getOverworldClockTime() {
		return ((ClientLevel) (Object) this).getDayTime();
	}
}
