package me.thosea.robloxsafechat.element.setting;

import me.thosea.robloxsafechat.element.GroupElement;
import me.thosea.robloxsafechat.element.SafechatElement;
import me.thosea.robloxsafechat.other.ReadErrorMessage;
import me.thosea.robloxsafechat.vcommon.SafechatConstants;
import me.thosea.robloxsafechat.vcommon.config.ConfigHandler;
import me.thosea.robloxsafechat.vcommon.config.SafechatConfig;
import me.thosea.robloxsafechat.vcommon.entry.SafechatGroup;
import me.thosea.robloxsafechat.vcommon.msg.MessageHandler;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class RootSettingsGroupElement extends GroupElement {
	public RootSettingsGroupElement() {
		super(null);

		var config = SafechatConfig.INSTANCE;
		list.add(new GroupElement(Component.translatable("config_preset", config.selectedPreset.get())) {
			{
				List<SafechatGroup> presets = MessageHandler.getPresets();
				if(presets.isEmpty()) {
					list.add(new SettingsButtonElement(Component.translatable("config_preset_none"), () -> {}));
				} else {
					for(SafechatGroup preset : presets) {
						String name = preset.text();
						String displayName = name.equals(config.selectedPreset.get())
								? "> " + name
								: name;
						list.add(new SettingsButtonElement(Component.literal(displayName), () -> {
							config.selectedPreset.load(name);
							ConfigHandler.write();
						}));
					}
				}
			}
		});

		list.add(new SettingsButtonElement(config.scale));
		list.add(new SettingsButtonElement(config.instantlySend));
		list.add(new SettingsButtonElement(config.closeAfterSend));
		list.add(new SettingsButtonElement(config.textScaleThreshold));

		list.add(new GroupElement(Component.translatable("config_group_settings")) {
			{
				list.add(new SettingsButtonElement(config.groupsAreAlsoTexts));
				list.add(new SettingsButtonElement(config.showArrowsNextToGroups));
				list.add(new SettingsButtonElement(config.flipGroups));
			}
		});
		list.add(new GroupElement(Component.translatable("config_opacity_settings")) {
			{
				list.add(new SettingsButtonElement(config.opacityMultiplier));
				list.add(new SettingsButtonElement(config.chatFieldFillAffectsOpacity));
				list.add(new SettingsButtonElement(config.mouseAffectsOpacity));
			}
		});

		list.add(new SettingsButtonElement(Component.translatable("config_tg_website"), () -> {
			Minecraft minecraft = Minecraft.getInstance();
			Screen parent = minecraft.screen;
			Minecraft.getInstance().setScreen(new ConfirmLinkScreen(
					result -> minecraft.setScreen(parent),
					"https://tinygames.teamcelestial.org/projects/mc-safechat/home",
					/*trusted*/ true
			));
		}));
		list.add(new SettingsButtonElement(Component.translatable("config_open_folder"), () -> {
			Util.getPlatform().openUri(SafechatConstants.CONFIG_FILE.toUri());
		}));
		list.add(new SettingsButtonElement(Component.translatable("config_open_msg_folder"), () -> {
			Util.getPlatform().openUri(SafechatConstants.PRESETS_FOLDER.toUri());
		}));
		list.add(new SettingsButtonElement(Component.translatable("config_reload"), () -> {
			ConfigHandler.reload();
			MessageHandler.reload();
			ReadErrorMessage.maybeSend();
		}));
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int clickType) {
		if(super.mouseClicked(mouseX, mouseY, clickType)) {
			list.forEach(SafechatElement::refresh);
			return true;
		} else {
			return false;
		}
	}
}