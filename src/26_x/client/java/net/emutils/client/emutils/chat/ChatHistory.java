package net.emutils.client.emutils.chat;

import java.util.Locale;
import net.emutils.client.EMUtilsClient;
import net.emutils.client.emutils.compat.MinecraftClientCompat;
import net.emutils.client.emutils.config.EMUtilsConfig;
import net.emutils.client.emutils.util.EMUtilsTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * Chat history (#287): how many messages chat keeps, keeping chat when you leave a world or server, and the chat
 * screen's search, which shows only the messages with what's typed in it.
 */
public final class ChatHistory {
	/** Wrapped lines chat keeps per message it keeps; vanilla keeps as many lines as messages. */
	private static final int LINES_PER_MESSAGE = 4;

	private static String query = "";
	/** What's typed in the search box, kept while the chat screen is rebuilt, as when the window is resized. */
	private static String typed = "";
	/** Chat was kept when the last world or server was left, so the next one gets a line saying where it starts. */
	private static boolean keptOnLeave;

	private ChatHistory() {
	}

	public static int messageLimit() {
		EMUtilsConfig config = EMUtilsClient.config();
		return config == null ? EMUtilsConfig.CHAT_HISTORY_MIN : config.effectiveChatHistoryLength();
	}

	public static int lineLimit() {
		int messages = messageLimit();
		return messages <= EMUtilsConfig.CHAT_HISTORY_MIN ? messages : messages * LINES_PER_MESSAGE;
	}

	/** Whether leaving a world or server keeps chat; when it does, the next one is marked in chat. */
	public static boolean keepOnLeave() {
		EMUtilsConfig config = EMUtilsClient.config();
		boolean keep = config != null && config.chatFeaturesEnabled() && config.keepChatAcrossServers();
		keptOnLeave = keep;
		return keep;
	}

	public static void onJoin(Minecraft client) {
		if (!keptOnLeave) {
			return;
		}
		keptOnLeave = false;
		var chat = MinecraftClientCompat.chat(client);
		if (chat instanceof ChatHudAccess access && access.emutils$hasMessages()) {
			chat.addClientSystemMessage(Component.translatable(EMUtilsTexts.CHAT_JOINED, worldName(client)).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		}
	}

	private static String worldName(Minecraft client) {
		ServerData server = client.getCurrentServer();
		if (server != null) {
			return server.name == null || server.name.isBlank() ? server.ip : server.name;
		}
		var singleplayer = client.getSingleplayerServer();
		return singleplayer != null ? singleplayer.getWorldData().getLevelName() : "";
	}

	public static boolean searchEnabled() {
		EMUtilsConfig config = EMUtilsClient.config();
		return config != null && config.chatFeaturesEnabled() && config.chatSearch();
	}

	public static boolean searching() {
		return !query.isEmpty();
	}

	public static String typed() {
		return typed;
	}

	/** Whether chat shows this message: every message, unless a search is typed. */
	public static boolean shows(GuiMessage message) {
		return query.isEmpty() || message.content().getString().toLowerCase(Locale.ROOT).contains(query);
	}

	/** Searches chat for {@code text}, or shows it all again when it's empty; returns how many messages match. */
	public static int search(Minecraft client, @Nullable String text) {
		typed = text == null ? "" : text;
		String next = typed.strip().toLowerCase(Locale.ROOT);
		var chat = MinecraftClientCompat.chat(client);
		if (!(chat instanceof ChatHudAccess access)) {
			query = next;
			return 0;
		}
		if (!next.equals(query)) {
			query = next;
			access.emutils$refreshSearch();
		}
		return access.emutils$searchMatches();
	}
}
