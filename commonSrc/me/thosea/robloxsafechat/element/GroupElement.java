package me.thosea.robloxsafechat.element;

import me.thosea.robloxsafechat.utils.SafechatButton;
import me.thosea.robloxsafechat.utils.WindowUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public abstract class GroupElement extends SafechatElement {
	protected final List<SafechatElement> list = new ArrayList<>();
	private boolean expanded;

	protected GroupElement(Component text) {
		super(text, /*isGroup*/ true);
	}

	@Override
	protected boolean onClick() {
		return true;
	}

	// from JDK 21:
	private static int ceilDiv(int x, int y) {
		final int q = x / y;
		// if the signs are the same and modulo not zero, round up
		if((x ^ y) >= 0 && (q * y != x)) {
			return q + 1;
		}
		return q;
	}

	@Override
	public void update(int x, int y, int mouseX, int mouseY) {
		super.update(x, y, mouseX, mouseY);

		if(!isSelected()) {
			return;
		}

		int buttonWidth = SafechatButton.width();
		int buttonHeight = SafechatButton.height();

		if(button != null) {
			x -= buttonWidth;
			y += (list.size() / 2) * buttonHeight;
			// -1 because last entry doesn't count
			int high = list.size() * buttonHeight - buttonHeight;
			// height-14 = top of chat bar, -1 cause Y starts at the top of a button
			int low = WindowUtils.getScreenHeight() - 14 - buttonHeight;
			int offset = y % buttonHeight; // replacement for the super hacky renderY
			if(y < high) y = ceilDiv(high, buttonHeight) * buttonHeight + offset;
			if(y > low) y = Math.floorDiv(low, buttonHeight) * buttonHeight + offset;
			// after 2 hours of trying junk, this got good enough alignment
			// ...any CSS enjoyers?
		}

		boolean stillExpanded = super.isSelected(); /* isHovered */
		for(SafechatElement element : listView()) {
			element.update(x, y, mouseX, mouseY);
			y -= buttonHeight;
			if(!stillExpanded && element.isSelected()) {
				stillExpanded = true;
			}
		}
		expanded = stillExpanded;
	}

	@Override
	public boolean isSelected() {
		return super.isSelected() || expanded;
	}

	@Override
	public void render(GuiGraphics graphics) {
		super.render(graphics);
		if(isSelected()) {
			for(SafechatElement element : listView()) {
				element.render(graphics);
			}
		}
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int clickType) {
		if(super.mouseClicked(mouseX, mouseY, clickType)) {
			return true;
		} else if(isSelected()) {
			for(SafechatElement element : listView()) {
				if(element.mouseClicked(mouseX, mouseY, clickType)) {
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public void refresh() {
		super.refresh();
		for(SafechatElement element : listView()) {
			element.refresh();
		}
	}

	protected List<SafechatElement> listView() {
		return list;
	}
}