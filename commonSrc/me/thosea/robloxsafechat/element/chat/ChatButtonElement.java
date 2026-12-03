package me.thosea.robloxsafechat.element.chat;

import me.thosea.robloxsafechat.element.ButtonElement;
import me.thosea.robloxsafechat.other.ChatScreenContext;
import me.thosea.robloxsafechat.vcommon.config.SafechatConfig;
import me.thosea.robloxsafechat.vcommon.entry.SafechatEntry;
import net.minecraft.network.chat.Component;

public final class ChatButtonElement extends ButtonElement {
	private final SafechatEntry chat;

	public ChatButtonElement(SafechatEntry chat) {
		super(Component.literal(chat.text()));
		this.chat = chat;
	}
	@Override
	protected boolean onClick() {
		ChatScreenContext.send(chat.text());
		return !SafechatConfig.INSTANCE.closeAfterSend.get();
	}
}