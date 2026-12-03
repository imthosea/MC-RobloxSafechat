package me.thosea.robloxsafechat;

import me.thosea.robloxsafechat.vcommon.SafechatConstants;
import me.thosea.robloxsafechat.vcommon.config.ConfigHandler;
import me.thosea.robloxsafechat.vcommon.msg.MessageHandler;
import net.minecraft.resources.ResourceLocation;

public final class RobloxSafechat {
	private RobloxSafechat() {}

	public static final ResourceLocation CHAT_NORMAL = id("chat/normal");
	public static final ResourceLocation CHAT_HOVER = id("chat/hover");
	public static final ResourceLocation CHAT_SELECTED = id("chat/selected");
	public static final ResourceLocation CHAT_ERROR = id("chat/error");

	public static final ResourceLocation SETTINGS_NORMAL = id("settings/normal");
	public static final ResourceLocation SETTINGS_HOVER = id("settings/hover");
	public static final ResourceLocation SETTINGS_SELECTED = id("settings/selected");
	public static final ResourceLocation SETTINGS_ERROR = id("settings/error");

	private static ResourceLocation id(String name) {
		return ResourceLocation.fromNamespaceAndPath(SafechatConstants.MOD_ID, name);
	}

	@SuppressWarnings("unused") // intellij being weird
	public static void init() {
		ConfigHandler.reload();
		MessageHandler.reload();
	}
}