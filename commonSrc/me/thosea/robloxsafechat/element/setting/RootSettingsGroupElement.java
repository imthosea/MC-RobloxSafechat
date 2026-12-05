package me.thosea.robloxsafechat.element.setting;

import com.mojang.blaze3d.Blaze3D;
import me.thosea.robloxsafechat.element.GroupElement;
import me.thosea.robloxsafechat.element.SafechatElement;
import me.thosea.robloxsafechat.other.ReadErrorMessage;
import me.thosea.robloxsafechat.vcommon.SafechatConstants;
import me.thosea.robloxsafechat.vcommon.config.ConfigHandler;
import me.thosea.robloxsafechat.vcommon.config.SafechatConfig;
import me.thosea.robloxsafechat.vcommon.entry.SafechatGroup;
import me.thosea.robloxsafechat.vcommon.msg.MessageHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class RootSettingsGroupElement extends GroupElement {
	public RootSettingsGroupElement() {
		super(null);

		var config = SafechatConfig.INSTANCE;
		list.add(new GroupElement(Component.translatable("config_preset", config.selectedPreset.get())) {
			{
				var presets = MessageHandler.getAllPresets();
				if(presets.isEmpty()) {
					list.add(new SettingsButtonElement(Component.translatable("config_preset_none"), () -> {}));
				} else for(SafechatGroup preset : presets) {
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

		list.add(new SettingsButtonElement(Component.translatable("config_tg_website"), () -> {
			Minecraft minecraft = Minecraft.getInstance();
			Screen parent = minecraft.gui.screen();
			minecraft.gui.setScreen(new ConfirmLinkScreen(
					confirm -> {
						if(confirm) Blaze3D.openUri(SafechatConstants.ONLINE_URI);
						minecraft.gui.setScreen(parent);
					},
					SafechatConstants.ONLINE_URI,
					/*trusted*/ true
			));
		}));
		list.add(new SettingsButtonElement(Component.translatable("config_open_folder"), () -> {
			Blaze3D.openUri(SafechatConstants.DATA_FOLDER.toUri());
		}));
		list.add(new SettingsButtonElement(Component.translatable("config_open_presets_folder"), () -> {
			Blaze3D.openUri(SafechatConstants.PRESETS_FOLDER.toUri());
		}));
		list.add(new SettingsButtonElement(Component.translatable("config_reload"), () -> {
			ConfigHandler.reload();
			MessageHandler.reload();
			ReadErrorMessage.maybeSend();
		}));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event) {
		if(super.mouseClicked(event)) {
			list.forEach(SafechatElement::refresh);
			return true;
		} else {
			return false;
		}
	}
}