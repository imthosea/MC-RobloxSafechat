package me.thosea.robloxsafechat.forge.platform;

import me.thosea.robloxsafechat.RobloxSafechat;
import me.thosea.robloxsafechat.vcommon.PlatformMethods;
import me.thosea.robloxsafechat.vcommon.SafechatConstants;
import net.minecraftforge.fml.common.Mod;

@Mod(SafechatConstants.MOD_ID)
public final class ForgeRobloxSafechat {
	public ForgeRobloxSafechat() {
		if(PlatformMethods.INSTANCE.isOnServer()) return;
		RobloxSafechat.init();
	}
}