package net.emutils.client.versioned;

import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.jspecify.annotations.Nullable;

/** Chat lines, which carry where they came from since 26.1. Every supported version provides this class. */
public final class VersionedChat {
	private VersionedChat() {
	}

	/** The same chat line showing different text. */
	public static GuiMessage withContent(GuiMessage line, Component content) {
		return new GuiMessage(line.addedTime(), content, line.signature(), line.source(), line.tag());
	}

	/** A chat line the client adds itself. */
	public static GuiMessage clientMessage(int addedTime, Component content, @Nullable MessageSignature signature, @Nullable GuiMessageTag tag) {
		return new GuiMessage(addedTime, content, signature, GuiMessageSource.SYSTEM_CLIENT, tag);
	}
}
