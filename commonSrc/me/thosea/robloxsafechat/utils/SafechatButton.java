package me.thosea.robloxsafechat.utils;

import me.thosea.robloxsafechat.vcommon.config.SafechatConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class SafechatButton extends Button.Plain {
	private static final float BASE_WIDTH = 100;
	private static final float BASE_HEIGHT = 20;

	public static int width() {return (int) (BASE_WIDTH * SafechatConfig.INSTANCE.scale.get());}
	public static int height() {return (int) (BASE_HEIGHT * SafechatConfig.INSTANCE.scale.get());}

	private final boolean isGroup;
	private final BooleanSupplier onPress;

	private Component text;
	private float textScale;

	private boolean isNameTooltip;

	public SafechatButton(Component text, boolean isGroup, BooleanSupplier onPress) {
		super(
				0, 0, // x/y set at render
				1, 1,  // width/height set at render
				Component.empty(),
				ignored -> {},
				Supplier::get // narration
		);
		this.text = text;
		this.onPress = onPress;
		this.isGroup = isGroup;
		this.setMessage(text);
		refresh();
	}

	@Override
	public void setMessage(Component msg) {
		this.text = msg;
		setTooltip(null);
	}
	@Override
	public void setTooltip(@Nullable Tooltip tooltip) {
		this.isNameTooltip = false;
		super.setTooltip(tooltip);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if(!isValidClickButton(event.buttonInfo())) {
			return true; // nothing
		} else if(!isMouseOver(event.x(), event.y())) {
			return false;
		}
		playDownSound(Minecraft.getInstance().getSoundManager());
		return onPress.getAsBoolean();
	}

	public void refresh() {
		setWidth(SafechatButton.width());
		setHeight(SafechatButton.height());

		if(SafechatConfig.INSTANCE.showArrowsNextToGroups.get() && this.isGroup) {
			super.setMessage(Component.literal("< ").append(text));
		} else {
			super.setMessage(text);
		}

		float scale = SafechatConfig.INSTANCE.scale.get();
		float width = (float) Minecraft.getInstance().font.width(getMessage());
		// 4 for the border pixels that cover our text
		float biggerBy = width / (SafechatButton.BASE_WIDTH - 4);
		this.textScale = biggerBy <= 1f ? scale : scale * (1f / biggerBy);

		Tooltip tooltip = this.tooltip.get();
		if(tooltip == null || isNameTooltip) {
			float textScaleThreshold = SafechatConfig.INSTANCE.textScaleThreshold.get();
			if(textScaleThreshold < 1f && biggerBy >= textScaleThreshold) {
				super.setTooltip(Tooltip.create(text));
				isNameTooltip = true;
			} else {
				setTooltip(null);
			}
		}
	}

	public void render(GuiGraphicsExtractor graphics) {
		// for 26.3 & 26.4 compat
		handleCursor(graphics);
		extractDefaultSprite(graphics);
		this.extractString(graphics);
		tooltip.refreshTooltipForNextRenderPass(
				graphics, graphics.mouseX, graphics.mouseY,
				isHovered(), isFocused(), getRectangle()
		);
	}

	public void updateIsHovered(int mouseX, int mouseY) {
		// usually isHovered is only set at render
		this.isHovered = mouseX >= getX()
				&& mouseY >= getY()
				&& mouseX < getX() + getWidth()
				&& mouseY < getY() + getHeight();
	}

	private void extractString(GuiGraphicsExtractor graphics) {
		Font font = Minecraft.getInstance().font;
		int color = ARGB.white(getAlpha());
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(getX() + (width * 0.5f), getY() + (height * 0.5f));
		pose.scale(textScale, textScale);
		graphics.centeredText(font, getMessage(), /*x*/ 0, /*y*/ -4, color);
		pose.popMatrix();
	}
}