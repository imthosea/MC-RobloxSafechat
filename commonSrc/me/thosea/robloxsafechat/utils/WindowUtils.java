package me.thosea.robloxsafechat.utils;

import net.minecraft.client.Minecraft;

public final class WindowUtils {
	private WindowUtils() {}

	private static final Minecraft minecraft = Minecraft.getInstance();

	public static int getScreenHeight() {
		return minecraft.screen != null ? minecraft.screen.height : 0;
	}
}