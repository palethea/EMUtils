package net.emutils.client.emutils.inventory;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.emutils.client.EMUtilsClient;
import net.emutils.client.emutils.config.EMUtilsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import org.jspecify.annotations.Nullable;

/**
 * Tells server menus from real storage (#307). Servers build menus out of chests whose items are buttons, and nothing
 * tells the client that they can't be taken. In order:
 * <ol>
 * <li>filler items without a name, which only menus have: a menu;</li>
 * <li>what the server did with your last click on one of its items: it put the item back (a menu) or let you have it;</li>
 * <li>vanilla's own title, or a storage block you just right-clicked: storage;</li>
 * <li>what was learned about a screen with the same title earlier on this server;</li>
 * <li>anything else, which a command, an item or an NPC opened: a menu, until a click shows otherwise.</li>
 * </ol>
 */
public final class ServerMenus {
	private static final long BLOCK_USE_NANOS = 3_000_000_000L;
	/** How long the server has to put an item back, on top of the connection's delay. */
	private static final int CLICK_SETTLE_TICKS = 20;
	private static final int MILLIS_PER_TICK = 50;

	private enum Kind {
		STORAGE,
		MENU
	}

	/** Titles learned from clicks, until you leave the server. */
	private static final Map<String, Kind> LEARNED = new HashMap<>();
	private static @Nullable AbstractContainerMenu handler;
	private static @Nullable Kind kind;
	private static boolean looksLikeStorage;
	private static String titleKey = "";
	private static long storageUsedAt;
	private static boolean storageUsed;
	private static @Nullable PendingClick pending;
	private static ItemStack beforeClick = ItemStack.EMPTY;
	private static ItemStack carriedBeforeClick = ItemStack.EMPTY;
	private static boolean judgeSingleplayer;

	private ServerMenus() {
	}

	/** Whether this container screen is a server's menu, where items can't be moved. */
	public static boolean isMenu(Minecraft client, AbstractContainerScreen<?> screen) {
		EMUtilsConfig config = EMUtilsClient.config();
		if (client.player == null || config == null || !config.hideButtonsInMenus() || client.hasSingleplayerServer() && !judgeSingleplayer) {
			return false;
		}
		if (screen.getMenu() != handler) {
			open(screen);
		}
		if (kind != Kind.MENU && hasFiller(screen.getMenu(), client.player.getInventory())) {
			kind = Kind.MENU;
		}
		if (kind != null) {
			return kind == Kind.MENU;
		}
		return !looksLikeStorage && LEARNED.get(titleKey) != Kind.STORAGE;
	}

	private static void open(AbstractContainerScreen<?> screen) {
		handler = screen.getMenu();
		kind = null;
		pending = null;
		titleKey = titleKey(screen.getTitle());
		looksLikeStorage = isVanillaTitle(screen.getTitle()) || storageUsed && System.nanoTime() - storageUsedAt < BLOCK_USE_NANOS;
		storageUsed = false;
	}

	/** Titles that only differ in a page number or in color are the same screen. */
	private static String titleKey(Component title) {
		return title.getString().replaceAll("§.", "").replaceAll("\\d+", "#").trim().toLowerCase(Locale.ROOT);
	}

	/** The title of a chest, barrel or the like that nobody renamed; vanilla sends it as a translation. */
	private static boolean isVanillaTitle(Component title) {
		return title.getContents() instanceof TranslatableContents contents
			&& (contents.getKey().startsWith("container.") || contents.getKey().startsWith("entity.minecraft."));
	}

	/** Menus fill their empty slots with glass panes whose name is blank or whose tooltip is hidden. */
	private static boolean hasFiller(AbstractContainerMenu menu, Inventory inventory) {
		for (Slot slot : menu.slots) {
			if (slot.container == inventory || !slot.hasItem()) {
				continue;
			}
			ItemStack stack = slot.getItem();
			TooltipDisplay display = stack.get(DataComponents.TOOLTIP_DISPLAY);
			if (display != null && display.hideTooltip()) {
				return true;
			}
			Component name = stack.get(DataComponents.CUSTOM_NAME);
			if (name != null && name.getString().replaceAll("§.", "").isBlank()) {
				return true;
			}
		}
		return false;
	}

	/** Notes a right-click on a block, as the screen that opens next is probably that block's. */
	public static void onBlockUsed(BlockPos pos) {
		Minecraft client = Minecraft.getInstance();
		BlockEntity block = client.level == null ? null : client.level.getBlockEntity(pos);
		storageUsed = block instanceof Container || block instanceof EnderChestBlockEntity;
		storageUsedAt = System.nanoTime();
	}

	/** Before a click on a container is carried out. */
	public static void beforeClick(int slotId, ContainerInput input, Player player) {
		AbstractContainerMenu menu = player.containerMenu;
		Slot slot = slot(menu, slotId);
		if (pending != null && (slotId == pending.slotId()
			|| input == ContainerInput.QUICK_CRAFT
			|| input == ContainerInput.PICKUP_ALL
			|| input == ContainerInput.QUICK_MOVE && slot != null && slot.container == player.getInventory())) {
			// You may have changed that slot yourself now, so it no longer shows what the server did.
			pending = null;
		}
		beforeClick = slot == null ? ItemStack.EMPTY : slot.getItem().copy();
		carriedBeforeClick = menu.getCarried().copy();
	}

	/** After a click was carried out on this side; the server may still undo it. */
	public static void afterClick(int slotId, Player player) {
		AbstractContainerMenu menu = player.containerMenu;
		Slot slot = slot(menu, slotId);
		if (pending != null || menu != handler || slot == null || slot.container == player.getInventory() || ItemStack.matches(slot.getItem(), beforeClick)) {
			return;
		}
		pending = new PendingClick(menu, slotId, beforeClick, carriedBeforeClick, slot.getItem().copy());
	}

	private static @Nullable Slot slot(AbstractContainerMenu menu, int slotId) {
		return slotId >= 0 && slotId < menu.slots.size() ? menu.slots.get(slotId) : null;
	}

	public static void tick(Minecraft client) {
		if (pending == null) {
			return;
		}
		if (client.player == null || client.player.containerMenu != pending.menu) {
			pending = null;
			return;
		}
		ItemStack now = pending.menu.slots.get(pending.slotId).getItem();
		if (!ItemStack.matches(now, pending.after)) {
			boolean undone = ItemStack.matches(now, pending.before) && ItemStack.matches(client.player.containerMenu.getCarried(), pending.carriedBefore);
			// A hopper or another player can also change a real chest's slot, but not a menu's.
			if (undone || !looksLikeStorage) {
				learn(Kind.MENU);
			}
			pending = null;
		} else if (++pending.ticks > CLICK_SETTLE_TICKS + 2 * latencyTicks(client)) {
			learn(Kind.STORAGE);
			pending = null;
		}
	}

	private static int latencyTicks(Minecraft client) {
		PlayerInfo info = client.player == null ? null : client.player.connection.getPlayerInfo(client.player.getUUID());
		return info == null ? 0 : Math.max(0, info.getLatency()) / MILLIS_PER_TICK;
	}

	private static void learn(Kind learned) {
		if (kind != Kind.MENU) {
			kind = learned;
		}
		// A chest in someone's claim is called "Chest" too, so titles only count for screens that aren't clearly storage.
		if (!looksLikeStorage) {
			LEARNED.put(titleKey, kind);
		}
	}

	public static void clear() {
		LEARNED.clear();
		handler = null;
		kind = null;
		pending = null;
		storageUsed = false;
	}

	/** Judges screens in singleplayer too, where every container is real, for the UI snapshot checks. */
	public static void judgeSingleplayerForSnapshot(boolean judge) {
		clear();
		judgeSingleplayer = judge;
	}

	private static final class PendingClick {
		private final AbstractContainerMenu menu;
		private final int slotId;
		private final ItemStack before;
		private final ItemStack carriedBefore;
		private final ItemStack after;
		private int ticks;

		private PendingClick(AbstractContainerMenu menu, int slotId, ItemStack before, ItemStack carriedBefore, ItemStack after) {
			this.menu = menu;
			this.slotId = slotId;
			this.before = before;
			this.carriedBefore = carriedBefore;
			this.after = after;
		}

		private int slotId() {
			return slotId;
		}
	}
}
