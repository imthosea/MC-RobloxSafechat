package me.thosea.robloxsafechat;

import me.thosea.robloxsafechat.vcommon.SafechatConstants;
import me.thosea.robloxsafechat.vcommon.config.ConfigHandler;
import me.thosea.robloxsafechat.vcommon.msg.MessageHandler;
import net.minecraft.resources.ResourceLocation;

public final class RobloxSafechat {
	private RobloxSafechat() {}

	public static final ResourceLocation CHAT_NORMAL = id("textures/gui/sprites/chat/normal.png");
	public static final ResourceLocation CHAT_HOVER = id("textures/gui/sprites/chat/hover.png");
	public static final ResourceLocation CHAT_SELECTED = id("textures/gui/sprites/chat/selected.png");
	public static final ResourceLocation CHAT_ERROR = id("textures/gui/sprites/chat/error.png");

	public static final ResourceLocation SETTINGS_NORMAL = id("textures/gui/sprites/settings/normal.png");
	public static final ResourceLocation SETTINGS_HOVER = id("textures/gui/sprites/settings/hover.png");
	public static final ResourceLocation SETTINGS_SELECTED = id("textures/gui/sprites/settings/selected.png");
	public static final ResourceLocation SETTINGS_ERROR = id("textures/gui/sprites/settings/error.png");

	private static ResourceLocation id(String name) {
		return new ResourceLocation(SafechatConstants.MOD_ID, name);
	}

	@SuppressWarnings("unused") // intellij being weird
	public static void init() {
		ConfigHandler.reload();
		MessageHandler.reload();
	}
}