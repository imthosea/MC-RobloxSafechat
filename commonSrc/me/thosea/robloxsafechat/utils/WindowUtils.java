package me.thosea.robloxsafechat.utils;

import net.minecraft.client.Minecraft;

public final class WindowUtils {
	private WindowUtils() {}

	private static final Minecraft minecraft = Minecraft.getInstance();

	public static int getScreenHeight() {
		return minecraft.gui.screen() != null ? minecraft.gui.screen().height : 0;
	}
}