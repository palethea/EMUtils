package net.emutils.client.emutils.chat;

import java.util.function.Consumer;
import net.emutils.client.emutils.gui.hub.HubIcons;
import net.emutils.client.emutils.gui.ui.UiAnim;
import net.emutils.client.emutils.gui.ui.UiIcons;
import net.emutils.client.emutils.gui.ui.UiShapes;
import net.emutils.client.emutils.gui.ui.UiText;
import net.emutils.client.emutils.gui.ui.UiTextField;
import net.emutils.client.emutils.gui.ui.UiTheme;
import net.emutils.client.emutils.gui.ui.UiWidgets;
import net.emutils.client.emutils.util.EMUtilsTexts;
import net.emutils.client.versioned.VersionedWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * Chat Search in the chat screen (#287, #296): a small search button above the chat input, on the right, that opens
 * into a search card in the look of Inventory Search. It only gets focus from a click or Ctrl + F, never from the
 * arrow keys or Tab, so those stay with the chat input.
 */
public final class ChatSearchBox extends VersionedWidget {
	public static final int SIZE = 16;
	private static final int OPEN_WIDTH = 190;
	private static final int MAX_LENGTH = 100;
	private static final int RADIUS = 6;
	private static final int ICON_SIZE = 9;
	private static final int PADDING = 6;
	private static final int CLOSE_SIZE = 12;
	private static final int CLOSE_MARGIN = 2;
	private static final float OPEN_SECONDS = 0.18F;
	private static final long RECOUNT_MILLIS = 1000L;

	private final UiTextField field = new UiTextField(this, MAX_LENGTH);
	private final UiAnim anim = new UiAnim();
	private final Consumer<Boolean> focusRequest;
	private final int right;
	private final int openWidth;
	private boolean open;
	private int matches;
	private long countedAt;

	/**
	 * @param right the right edge, which stays put as the box opens to the left
	 * @param focusRequest called with whether the box should have the keyboard, instead of the chat input
	 */
	public ChatSearchBox(int right, int y, int screenWidth, boolean open, Consumer<Boolean> focusRequest) {
		super(right - SIZE, y, SIZE, SIZE, Component.translatable(EMUtilsTexts.CHAT_SEARCH_HINT));
		this.right = right;
		this.openWidth = Math.min(OPEN_WIDTH, screenWidth / 2);
		this.focusRequest = focusRequest;
		field.setText(ChatHistory.typed());
		field.select(field.text().length(), field.text().length());
		setOpen(open || !field.text().isEmpty());
		search();
	}

	public boolean isOpen() {
		return open;
	}

	public String text() {
		return field.text();
	}

	/** Sets the search as if it was typed. */
	public void setText(String value) {
		field.setText(value);
		search();
	}

	/** Opens the box, or selects what's in it when it already is, and gives it the keyboard. */
	public void open() {
		setOpen(true);
		focusRequest.accept(true);
		field.select(0, field.text().length());
	}

	/** Clears the search, folds the box back into its button and returns to the chat input. */
	public void close() {
		setText("");
		setOpen(false);
		focusRequest.accept(false);
	}

	/** Back to the chat input after a click elsewhere: a search stays open, an empty box folds up. */
	public void leave() {
		if (field.text().isEmpty()) {
			setOpen(false);
		}
		focusRequest.accept(false);
	}

	private void setOpen(boolean open) {
		this.open = open;
		setWidth(open ? openWidth : SIZE);
		setX(right - getWidth());
	}

	private void search() {
		matches = ChatHistory.search(Minecraft.getInstance(), field.text());
		countedAt = System.currentTimeMillis();
	}

	private boolean overClose(double mouseX, double mouseY) {
		return open && mouseX >= right - CLOSE_SIZE - CLOSE_MARGIN * 2 && mouseX < right && mouseY >= getY() && mouseY < getY() + SIZE;
	}

	@Override
	public void setFocused(boolean focused) {
		super.setFocused(focused);
		field.setFocused(focused);
	}

	/** The arrow keys and Tab don't move from the chat input to the box. */
	@Override
	public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent event) {
		return null;
	}

	@Override
	public void onClick(MouseButtonEvent click, boolean doubled) {
		if (!open) {
			open();
		} else if (overClose(click.x(), click.y())) {
			close();
		} else {
			focusRequest.accept(true);
			field.click(Minecraft.getInstance().font, click.x(), click.hasShiftDown());
		}
	}

	/** Clicking in the text makes no sound, like other text boxes. */
	@Override
	public void playDownSound(SoundManager sounds) {
	}

	/** Keys while the box has the keyboard; Escape closes the box and Enter only goes back to the chat input. */
	@Override
	public boolean keyPressed(KeyEvent input) {
		if (input.isEscape()) {
			close();
		} else if (input.isConfirmation()) {
			leave();
		} else {
			field.keyPressed(input, this::search);
		}
		return true;
	}

	@Override
	public boolean charTyped(CharacterEvent input) {
		return field.charTyped(input, this::search);
	}

	@Override
	protected boolean takesTyping() {
		return field.focused();
	}

	@Override
	protected void drawWidget(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		Minecraft client = Minecraft.getInstance();
		Font font = client.font;
		UiTheme theme = UiTheme.current();
		anim.frame();
		float opened = anim.transition("open", open ? 1.0F : 0.0F, OPEN_SECONDS, true);
		float hover = anim.towards("hover", isHovered(), 14.0F);
		int cardWidth = Math.round(SIZE + (openWidth - SIZE) * opened);
		int x = right - cardWidth;
		int y = getY();
		int centerY = y + SIZE / 2;
		int border = field.focused() ? theme.accent() : UiTheme.mix(theme.border(), theme.muted(), hover);
		UiShapes.shadow(context, x, y, cardWidth, SIZE, RADIUS, 6, theme.shadow());
		UiShapes.borderedRect(context, x, y, cardWidth, SIZE, RADIUS, theme.panel(), border);
		// Centered in the button, and at the card's usual padding once open.
		int iconX = x + Math.round((SIZE - ICON_SIZE) / 2.0F + (PADDING - (SIZE - ICON_SIZE) / 2.0F) * opened);
		UiIcons.draw(context, HubIcons.SEARCH, iconX, centerY - ICON_SIZE / 2, ICON_SIZE, UiTheme.mix(theme.muted(), theme.text(), open ? 0.0F : hover));

		if (opened > 0.0F) {
			context.enableScissor(x + 1, y, right - 1, y + SIZE);
			int closeX = right - CLOSE_MARGIN - CLOSE_SIZE;
			float closeHover = anim.towards("close", overClose(mouseX, mouseY), 14.0F);
			UiWidgets.ghostIconButton(context, theme, closeX, y + (SIZE - CLOSE_SIZE) / 2, CLOSE_SIZE, HubIcons.X, UiTheme.fade(UiTheme.mix(theme.muted(), theme.text(), closeHover), opened), closeHover);
			int textRight = closeX - 4;
			if (ChatHistory.searching()) {
				Component count = countLabel();
				int countX = textRight - UiText.width(font, count, UiText.Size.SMALL);
				UiText.drawCentered(context, font, count, UiText.Size.SMALL, countX, centerY, UiTheme.fade(matches == 0 ? theme.warning() : theme.muted(), opened));
				textRight = countX - 5;
			}
			int textX = x + PADDING + ICON_SIZE + 5;
			if (textRight - textX > 8) {
				field.draw(context, font, theme, textX, centerY, textRight - textX, getMessage());
			}
			context.disableScissor();
		} else if (isHovered()) {
			UiWidgets.tooltip(context, font, theme, Component.translatable(EMUtilsTexts.CHAT_SEARCH_TOOLTIP), mouseX, y, context.guiWidth(), context.guiHeight());
		}
	}

	/** How many messages match, counted again each second for new messages. */
	private Component countLabel() {
		if (System.currentTimeMillis() - countedAt > RECOUNT_MILLIS) {
			search();
		}
		return switch (matches) {
			case 0 -> Component.translatable(EMUtilsTexts.CHAT_SEARCH_NO_MATCHES);
			case 1 -> Component.translatable(EMUtilsTexts.CHAT_SEARCH_MATCH);
			default -> Component.translatable(EMUtilsTexts.CHAT_SEARCH_MATCHES, matches);
		};
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		defaultButtonNarrationText(output);
	}
}
