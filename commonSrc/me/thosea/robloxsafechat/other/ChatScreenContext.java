package me.thosea.robloxsafechat.other;

import me.thosea.robloxsafechat.element.GroupElement;
import me.thosea.robloxsafechat.vcommon.config.SafechatConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.ChatScreen;

public record ChatScreenContext(ImageButton openedButton, GroupElement root) {
	public static void send(String text) {
		Minecraft client = Minecraft.getInstance();
		if(client.player == null) return;
		if(!(client.gui.screen() instanceof ChatScreen chat)) return;

		if(SafechatConfig.INSTANCE.instantlySend.get()) {
			if(text.startsWith("/")) {
				client.player.connection.sendCommand(text.substring(1));
			} else {
				client.player.connection.sendChat(text);
			}
		} else {
			chat.insertText(text, /*overwrite*/ false);
		}
	}
}