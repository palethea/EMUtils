package net.emutils.client.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * The fields of queued GUI text, which the HUD layout editor copies with a dimmed color. They're private on 26.x
 * and public on 1.21.11; an accessor reads both, and is remapped on obfuscated versions, which reflection by
 * field name isn't (#279).
 */
@Mixin(GuiTextRenderState.class)
public interface GuiTextRenderStateAccessor {
	@Accessor("font")
	Font emutils$font();

	@Accessor("text")
	FormattedCharSequence emutils$text();

	@Accessor("x")
	int emutils$x();

	@Accessor("y")
	int emutils$y();

	@Accessor("color")
	int emutils$color();

	@Accessor("backgroundColor")
	int emutils$backgroundColor();

	@Accessor("dropShadow")
	boolean emutils$dropShadow();
}
