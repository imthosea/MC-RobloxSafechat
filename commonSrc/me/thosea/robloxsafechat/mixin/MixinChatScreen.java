package me.thosea.robloxsafechat.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import me.thosea.robloxsafechat.RobloxSafechat;
import me.thosea.robloxsafechat.element.GroupElement;
import me.thosea.robloxsafechat.element.chat.ChatGroupElement;
import me.thosea.robloxsafechat.element.setting.RootSettingsGroupElement;
import me.thosea.robloxsafechat.other.ChatScreenContext;
import me.thosea.robloxsafechat.vcommon.config.ConfigHandler;
import me.thosea.robloxsafechat.vcommon.config.SafechatConfig;
import me.thosea.robloxsafechat.vcommon.msg.MessageHandler;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

@Mixin(ChatScreen.class)
public abstract class MixinChatScreen extends Screen {
	@Shadow protected EditBox input;

	private ImageButton safechat$chatsButton;
	private ImageButton safechat$settingsButton;

	private ChatScreenContext safechat$ctx;

	@Inject(method = "init", at = @At("TAIL"))
	private void afterInit(CallbackInfo ci) {
		// 34 for the actual buttons, 8 for some padding
		this.input.setWidth(input.getWidth() - 34 - 8);
		safechat$chatsButton = new SafechatImageButton(
				20,
				() -> new ChatGroupElement(MessageHandler.getSelectedPreset(), /*isRoot*/ true),
				MessageHandler::isIsReadError,
				RobloxSafechat.CHAT_NORMAL,
				RobloxSafechat.CHAT_HOVER,
				RobloxSafechat.CHAT_SELECTED,
				RobloxSafechat.CHAT_ERROR
		);
		safechat$settingsButton = new SafechatImageButton(
				34,
				RootSettingsGroupElement::new,
				ConfigHandler::isIsReadError,
				RobloxSafechat.SETTINGS_NORMAL,
				RobloxSafechat.SETTINGS_HOVER,
				RobloxSafechat.SETTINGS_SELECTED,
				RobloxSafechat.SETTINGS_ERROR
		);

		addRenderableWidget(safechat$chatsButton);
		addRenderableWidget(safechat$settingsButton);
	}

	@Inject(method = "render", at = @At("TAIL"))
	private void afterRender(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		if(safechat$ctx == null) return;
		float scale = SafechatConfig.INSTANCE.scale.get();
		var button = safechat$ctx.openedButton();
		safechat$ctx.root().update(
				(int) (button.getX() - (80 * scale)),
				(int) (button.getY() - (20 * scale)),
				mouseX, mouseY
		);
		safechat$ctx.root().render(graphics);
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void onMouseClicked(double x, double y, int type, CallbackInfoReturnable<Boolean> cir) {
		if(safechat$chatsButton.mouseClicked(x, y, type)) {
			cir.setReturnValue(true);
		} else if(safechat$settingsButton.mouseClicked(x, y, type)) {
			cir.setReturnValue(true);
		} else if(safechat$ctx != null) {
			if(!safechat$ctx.root().mouseClicked((int) x, (int) y, type)) {
				safechat$ctx = null;
			}
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "resize", at = @At("HEAD"))
	private void onResize(CallbackInfo ci) {
		safechat$ctx = null;
	}

	private class SafechatImageButton extends ImageButton {
		final Supplier<GroupElement> getRoot;
		final BooleanSupplier getIsError;
		final ResourceLocation normal;
		final ResourceLocation hovered;
		final ResourceLocation selected;
		final ResourceLocation error;
		@SuppressWarnings("DataFlowIssue")
		SafechatImageButton(
				int xOff,
				Supplier<GroupElement> getRoot,
				BooleanSupplier getIsError,
				ResourceLocation normal,
				ResourceLocation hovered,
				ResourceLocation selected,
				ResourceLocation error
		) {
			super(
					MixinChatScreen.this.width - xOff, MixinChatScreen.this.height - 14, // x/y
					12, 12, // width/height,
					-1, -1, // u/v (ignored, we override rendering)
					null, // icon (ignored, we override rendering)
					button -> {}
			);
			this.getRoot = getRoot;
			this.getIsError = getIsError;
			this.normal = normal;
			this.hovered = hovered;
			this.selected = selected;
			this.error = error;
		}

		@Override
		public void onPress() {
			if(selected()) {
				safechat$ctx = null;
			} else {
				safechat$ctx = new ChatScreenContext(this, getRoot.get());
			}
		}

		@Override
		public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float f) {
			ResourceLocation icon;
			if(getIsError.getAsBoolean()) {
				icon = error;
			} else if(selected()) {
				icon = selected;
			} else if(this.isHovered()) {
				icon = hovered;
			} else {
				icon = normal;
			}
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();
			graphics.blit(icon, getX(), getY(), 0, 0, this.width, this.height, 12, 12);
			RenderSystem.disableBlend();
		}

		private boolean selected() {
			return safechat$ctx != null && safechat$ctx.openedButton() == this;
		}

		// Don't allow arrow keys
		@Override
		public ComponentPath nextFocusPath(FocusNavigationEvent event) {
			return null;
		}
	}

	protected MixinChatScreen(Component name) {super(name);}
}