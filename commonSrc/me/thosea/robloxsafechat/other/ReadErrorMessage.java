package me.thosea.robloxsafechat.other;

import me.thosea.robloxsafechat.vcommon.PlatformMethods;
import me.thosea.robloxsafechat.vcommon.config.ConfigHandler;
import me.thosea.robloxsafechat.vcommon.msg.MessageHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;

import java.nio.file.Path;

public final class ReadErrorMessage {
	private ReadErrorMessage() {}

	public static void maybeSend() {
		if(!ConfigHandler.isIsReadError() && !MessageHandler.isIsReadError()) return;

		ChatComponent chat = Minecraft.getInstance().gui.hud.getChat();
		var weFailed = Component.translatable("config_chat_error_1");
		var readLog = Component.translatable("config_chat_error_2").withStyle(style -> {
			Path log = PlatformMethods.INSTANCE.getGameFolder().resolve("logs/latest.log");
			return style
					.withUnderlined(true)
					.withColor(ChatFormatting.GREEN)
					.withHoverEvent(new HoverEvent.ShowText(Component.translatable("config_chat_error_2_hover")))
					.withClickEvent(new ClickEvent.OpenFile(log.toAbsolutePath()));
		});
		var couldDeleteToo = Component.translatable("config_chat_error_3");
		chat.addClientSystemMessage(Component.empty().append(weFailed).append(readLog));
		chat.addClientSystemMessage(couldDeleteToo);
	}
}