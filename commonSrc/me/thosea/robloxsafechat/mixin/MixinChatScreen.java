package me.thosea.robloxsafechat.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import me.thosea.robloxsafechat.RobloxSafechat;
import me.thosea.robloxsafechat.element.GroupElement;
import me.thosea.robloxsafechat.element.chat.ChatGroupElement;
import me.thosea.robloxsafechat.element.setting.RootSettingsGroupElement;
import me.thosea.robloxsafechat.other.ChatScreenContext;
import me.thosea.robloxsafechat.vcommon.config.ConfigHandler;
import me.thosea.robloxsafechat.vcommon.config.SafechatConfig;
import me.thosea.robloxsafechat.vcommon.msg.MessageHandler;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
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

	// parameters changed between 26.3 and 26.4
	@Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
	private void afterExtract(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
		if(safechat$ctx == null) return;
		float scale = SafechatConfig.INSTANCE.scale.get();
		var button = safechat$ctx.openedButton();
		safechat$ctx.root().update(
				(int) (button.getX() - (80 * scale)),
				(int) (button.getY() - (20 * scale)),
				graphics.mouseX, graphics.mouseY
		);
		safechat$ctx.root().render(graphics);
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void onMouseClicked(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if(safechat$chatsButton.mouseClicked(event, /*double*/ false)) {
			cir.setReturnValue(true);
		} else if(safechat$settingsButton.mouseClicked(event, /*double*/ false)) {
			cir.setReturnValue(true);
		} else if(safechat$ctx != null) {
			if(!safechat$ctx.root().mouseClicked(event)) {
				safechat$ctx = null;
			}
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "resize", at = @At("HEAD"))
	private void onResize(CallbackInfo ci) {
		safechat$ctx = null;
	}

	@SuppressWarnings("ALL")
	private class SafechatImageButton extends ImageButton {
		// 26.3-RenderPipelines.GUI_TEXTURED
		// 26.4-GuiPipeline.TEXTURED
		static final Object texturePiepline;
		static final MethodHandle blitSprite;

		static {
			Object pipeline;
			MethodHandle sprite;
			try {
				Class<?> guiPipeline = Class.forName("net.minecraft.client.gui.GuiPipeline");
				pipeline = guiPipeline.getField("TEXTURED").get(null);
				sprite = MethodHandles.publicLookup().findVirtual(
						GuiGraphicsExtractor.class, "blitSprite",
						MethodType.methodType(
								void.class, guiPipeline, Identifier.class,
								int.class, int.class, int.class, int.class));
			} catch(Exception _) {
				try {
					Class<?> renderPipelines = Class.forName("net.minecraft.client.renderer.RenderPipelines");
					Class<?> renderPipeline = Class.forName("com.mojang.renderpearl.api.pipeline.RenderPipeline");
					pipeline = renderPipelines.getField("GUI_TEXTURED").get(null);
					sprite = MethodHandles.publicLookup().findVirtual(
							GuiGraphicsExtractor.class, "blitSprite",
							MethodType.methodType(
									void.class, renderPipeline, Identifier.class,
									int.class, int.class, int.class, int.class));
				} catch(Exception _) {
					throw new AssertionError("could not find gui texture pipeline");
				}
			}
			texturePiepline = pipeline;
			blitSprite = sprite;
		}

		final Supplier<GroupElement> getRoot;
		final BooleanSupplier getIsError;
		final Identifier normal;
		final Identifier hovered;
		final Identifier selected;
		final Identifier error;
		SafechatImageButton(
				int xOff,
				Supplier<GroupElement> getRoot,
				BooleanSupplier getIsError,
				Identifier normal,
				Identifier hovered,
				Identifier selected,
				Identifier error
		) {
			super(
					MixinChatScreen.this.width - xOff, MixinChatScreen.this.height - 14, // x/y
					12, 12, // width/height
					/*(ignored)*/ new WidgetSprites(normal, normal, normal, normal),
					_ -> {}, Component.empty()
			);
			this.getRoot = getRoot;
			this.getIsError = getIsError;
			this.normal = normal;
			this.hovered = hovered;
			this.selected = selected;
			this.error = error;
		}

		@Override
		public void onPress(InputWithModifiers input) {
			if(selected()) {
				safechat$ctx = null;
			} else {
				safechat$ctx = new ChatScreenContext(this, getRoot.get());
			}
		}

		// 26.3
		/* @Override */
		public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
			extractContents(graphics);
		}

		// 26.4
		/* @Override */
		public void extractContents(GuiGraphicsExtractor graphics) {
			Identifier icon;
			if(getIsError.getAsBoolean()) {
				icon = error;
			} else if(selected()) {
				icon = selected;
			} else if(this.isHovered()) {
				icon = hovered;
			} else {
				icon = normal;
			}
			try {
				blitSprite.invoke(graphics, texturePiepline, icon, getX(), getY(), this.width, this.height);
			} catch(Throwable e) {
				throw new RuntimeException(e);
			}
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