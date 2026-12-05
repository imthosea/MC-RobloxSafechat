package me.thosea.robloxsafechat.element;

import me.thosea.robloxsafechat.utils.SafechatButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public abstract class SafechatElement {
	@Nullable
	protected final SafechatButton button;

	protected SafechatElement(@Nullable Component text, boolean isGroup) {
		this.button = text != null
				? new SafechatButton(text, isGroup, this::onClick)
				: null;
	}

	protected abstract boolean onClick();

	public void update(int x, int y, int mouseX, int mouseY) {
		if(button == null) return;
		button.setX(x);
		button.setY(y);
		button.updateIsHovered(mouseX, mouseY);
	}

	public void render(GuiGraphicsExtractor graphics) {
		if(button != null) button.render(graphics);
	}

	public boolean isSelected() {
		return button == null || button.isHovered();
	}

	public boolean mouseClicked(MouseButtonEvent event) {
		return button != null && button.mouseClicked(event, /*doubleClick*/ false);
	}

	public void refresh() {
		if(button != null) button.refresh();
	}
}