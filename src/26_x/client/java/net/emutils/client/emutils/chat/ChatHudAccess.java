package net.emutils.client.emutils.chat;

import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public interface ChatHudAccess {
	@Nullable
	Component emutils$getMessageAt(double mouseX, double mouseY);

	void emutils$refreshDisplayedMessages();

	/** Rebuilds the lines shown for the search typed in the chat screen, scrolled to the newest (#287). */
	void emutils$refreshSearch();

	/** How many messages the search shows. */
	int emutils$searchMatches();

	boolean emutils$hasMessages();
}
