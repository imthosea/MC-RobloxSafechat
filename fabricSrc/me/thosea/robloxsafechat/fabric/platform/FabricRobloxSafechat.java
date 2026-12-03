package me.thosea.robloxsafechat.fabric.platform;

import me.thosea.robloxsafechat.RobloxSafechat;
import net.fabricmc.api.ClientModInitializer;

@SuppressWarnings("unused")
public final class FabricRobloxSafechat implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		RobloxSafechat.init();
	}
}