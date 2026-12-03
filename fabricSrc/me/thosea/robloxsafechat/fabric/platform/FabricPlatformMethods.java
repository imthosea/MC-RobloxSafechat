package me.thosea.robloxsafechat.fabric.platform;

import me.thosea.robloxsafechat.vcommon.PlatformMethods;
import me.thosea.robloxsafechat.vcommon.SafechatConstants;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@SuppressWarnings("unused")
public final class FabricPlatformMethods implements PlatformMethods {
	@Override
	public Path getConfigFolder() {
		return FabricLoader.getInstance().getConfigDir();
	}

	@Override
	public Path getGameFolder() {
		return FabricLoader.getInstance().getGameDir();
	}

	@Override
	public boolean isOnServer() {
		return FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;
	}

	@Override
	public boolean isDevEnv() {
		return FabricLoader.getInstance().isDevelopmentEnvironment();
	}

	@Override
	public InputStream readFromJar(String name) throws IOException {
		return Files.newInputStream(ownModContainer()
				.findPath(name)
				.orElseThrow(() -> new RuntimeException("File " + name + " not found")));
	}

	private static ModContainer ownModContainer() {
		return FabricLoader.getInstance()
				.getModContainer(SafechatConstants.MOD_ID)
				.orElseThrow(() -> new RuntimeException("RobloxSafechat mod container not found"));
	}
}