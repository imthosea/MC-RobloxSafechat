package me.thosea.robloxsafechat.utils;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

import java.util.Objects;

public final class WindowUtils {
	private WindowUtils() {}

	private static final Window window = Minecraft.getInstance().getWindow();

	static {
		Objects.requireNonNull(window);
	}

	public static int getGuiScaledWidth() {
		return window.getGuiScaledWidth();
	}
	public static int getGuiScaledHeight() {
		return window.getGuiScaledHeight();
	}

	@SuppressWarnings("MathClampMigration") // why does Math have the WORST OVERLOADS
	public static int clamp(int value, int min, int max) {
		return Math.min(max, Math.max(value, min));
	}
}