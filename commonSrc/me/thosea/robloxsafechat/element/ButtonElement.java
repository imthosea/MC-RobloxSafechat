package me.thosea.robloxsafechat.element;

import net.minecraft.network.chat.Component;

public abstract class ButtonElement extends SafechatElement {
	protected ButtonElement(Component text) {
		super(text, /*isGroup*/ false);
	}
}