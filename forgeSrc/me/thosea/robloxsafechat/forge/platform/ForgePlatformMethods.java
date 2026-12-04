package me.thosea.robloxsafechat.forge.platform;

import me.thosea.robloxsafechat.vcommon.PlatformMethods;
import me.thosea.robloxsafechat.vcommon.SafechatConstants;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.loading.LoadingModList;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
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
		return FMLLoader.getDist() == Dist.DEDICATED_SERVER;
	}

	@Override
	public boolean isDevEnv() {
		return !FMLLoader.isProduction();
	}

	@Override
	public InputStream readFromJar(String name) throws IOException {
		return Files.newInputStream(LoadingModList.get()
				.getModFileById(SafechatConstants.MOD_ID)
				.getFile()
				.findResource(name));
	}
}