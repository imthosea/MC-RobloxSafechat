package me.thosea.robloxsafechat.utils;

import com.mojang.blaze3d.vertex.PoseStack;
import me.thosea.robloxsafechat.vcommon.config.SafechatConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.MenuTooltipPositioner;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class SafechatButton extends Button {
	private static final float BASE_WIDTH = 100;
	private static final float BASE_HEIGHT = 20;

	public static int width() {return (int) (BASE_WIDTH * SafechatConfig.INSTANCE.scale.get());}
	public static int height() {return (int) (BASE_HEIGHT * SafechatConfig.INSTANCE.scale.get());}

	private final boolean isGroup;
	private final BooleanSupplier onPress;

	private Component text;
	private float textScale;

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
	public boolean mouseClicked(double mouseX, double mouseY, int clickType) {
		if(clickType != 0) {
			return true; // nothing
		} else if(/*super.*/!clicked(mouseX, mouseY)) {
			return false;
		}
		playDownSound(Minecraft.getInstance().getSoundManager());
		return onPress.getAsBoolean();
	}

	public void refresh() {
		this.width = SafechatButton.width();
		this.height = SafechatButton.height();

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

		if(getTooltip() == null || getTooltip().message == this.text) {
			float textScaleThreshold = SafechatConfig.INSTANCE.textScaleThreshold.get();
			if(textScaleThreshold < 1f && biggerBy >= textScaleThreshold) {
				setTooltip(Tooltip.create(this.text));
			} else {
				setTooltip(null);
			}
		}
	}

	public void render(GuiGraphics graphics) {
		this.renderWidget(graphics, 0, 0, 0f);
		Screen screen = Minecraft.getInstance().screen;
		if(isHovered && screen != null && getTooltip() != null) {
			screen.setTooltipForNextRenderPass(getTooltip(), new MenuTooltipPositioner(this), this.isFocused());
		}
	}

	public void updateIsHovered(double mouseX, double mouseY) {
		// usually isHovered is only set at render
		this.isHovered = mouseX >= getX()
				&& mouseY >= getY()
				&& mouseX < getX() + getWidth()
				&& mouseY < getY() + getHeight();
	}

	@Override
	public void renderString(GuiGraphics graphics, Font font, int color) {
		PoseStack pose = graphics.pose();
		pose.pushPose();
		pose.translate(getX() + (width * 0.5f), getY() + (height * 0.5f), 0);
		pose.scale(textScale, textScale, 1);
		graphics.drawCenteredString(font, getMessage(), /*x*/ 0, /*y*/ -4, color);
		pose.popPose();
	}
}