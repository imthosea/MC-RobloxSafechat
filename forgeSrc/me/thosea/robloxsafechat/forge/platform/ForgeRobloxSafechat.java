package me.thosea.robloxsafechat.forge.platform;

import me.thosea.robloxsafechat.RobloxSafechat;
import me.thosea.robloxsafechat.vcommon.SafechatConstants;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = SafechatConstants.MOD_ID, dist = Dist.CLIENT)
public final class ForgeRobloxSafechat {
	public ForgeRobloxSafechat() {
		RobloxSafechat.init();
	}
}