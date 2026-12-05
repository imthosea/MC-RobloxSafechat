package me.thosea.robloxsafechat.forge.platform;

import me.thosea.robloxsafechat.vcommon.PlatformMethods;
import me.thosea.robloxsafechat.vcommon.SafechatConstants;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

@SuppressWarnings("unused")
public final class ForgePlatformMethods implements PlatformMethods {
	@Override
	public Path getConfigFolder() {
		return FMLPaths.CONFIGDIR.get();
	}

	@Override
	public Path getGameFolder() {
		return FMLPaths.GAMEDIR.get();
	}

	@Override
	public boolean isOnServer() {
		return FMLLoader.getCurrent().getDist() == Dist.DEDICATED_SERVER;
	}

	@Override
	public boolean isDevEnv() {
		return !FMLLoader.getCurrent().isProduction();
	}

	@SuppressWarnings("UnstableApiUsage")
	@Override
	public InputStream readFromJar(String name) throws IOException {
		return FMLLoader.getCurrent().getLoadingModList()
				.getModFileById(SafechatConstants.MOD_ID)
				.getFile()
				.getContents()
				.openFile(name);
	}
}