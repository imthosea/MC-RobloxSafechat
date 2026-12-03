package me.thosea.robloxsafechat.element.setting;

import me.thosea.robloxsafechat.element.ButtonElement;
import me.thosea.robloxsafechat.vcommon.config.ConfigButtonSetter;
import me.thosea.robloxsafechat.vcommon.config.ConfigHandler;
import me.thosea.robloxsafechat.vcommon.config.ConfigOption;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SettingsButtonElement extends ButtonElement {
	@Nullable
	private final ConfigOption<Object> option;
	private final ConfigButtonSetter setter;

	@Nullable
	private final Runnable onPress;

	// normal options
	public <T> SettingsButtonElement(@NotNull ConfigOption<T> option) {
		super(Component.empty());
		this.option = (ConfigOption<Object>) option;
		this.setter = new ConfigButtonSetter() {
			@Override
			public void setText(String id, Object... params) {
				assert button != null;
				button.setMessage(Component.translatable(id, params));
			}
			@Override
			public void setTooltip(String id) {
				assert button != null;
				button.setTooltip(Tooltip.create(Component.translatable(id)));
			}
			@Override
			public void setTextTooltip(String textId, String tooltipId) {
				assert button != null;
				var text = Component.translatable(textId);
				var tooltip = Component.translatable(tooltipId);
				button.setMessage(text);
				button.setTooltip(Tooltip.create(text.copy().append("\n\n").append(tooltip)));
			}
		};
		this.onPress = null;
		option.getUpdater().accept(option.get(), setter);
		refresh();
	}

	// preset
	public SettingsButtonElement(Component name, @NotNull Runnable onPress) {
		super(name);
		this.option = null;
		this.setter = null;
		this.onPress = onPress;
	}

	@Override
	protected boolean onClick() {
		if(option != null) {
			var next = option.getType().nextValue(option.get());
			option.load(next);
			option.getUpdater().accept(next, setter);
			ConfigHandler.write();
			return true;
		} else if(onPress != null) {
			onPress.run();
			return false;
		} else {
			throw new AssertionError();
		}
	}
}