package me.thosea.robloxsafechat.element.chat;

import com.google.common.collect.Lists;
import me.thosea.robloxsafechat.element.GroupElement;
import me.thosea.robloxsafechat.element.SafechatElement;
import me.thosea.robloxsafechat.other.ChatScreenContext;
import me.thosea.robloxsafechat.vcommon.config.SafechatConfig;
import me.thosea.robloxsafechat.vcommon.entry.SafechatChat;
import me.thosea.robloxsafechat.vcommon.entry.SafechatEntry;
import me.thosea.robloxsafechat.vcommon.entry.SafechatGroup;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class ChatGroupElement extends GroupElement {
	private final SafechatGroup group;
	private final List<SafechatElement> reversed = Lists.reverse(/*super.*/list);

	public ChatGroupElement(SafechatGroup group, boolean isRoot) {
		super(!isRoot ? Component.literal(group.text()) : null);
		this.group = group;
		for(SafechatEntry entry : group.entries()) {
			if(entry instanceof SafechatChat subChat) {
				list.add(new ChatButtonElement(subChat));
			} else if(entry instanceof SafechatGroup subGroup) {
				list.add(new ChatGroupElement(subGroup, false));
			} else {
				throw new AssertionError("unknown entry " + entry);
			}
		}
	}

	@Override
	protected List<SafechatElement> listView() {
		return SafechatConfig.INSTANCE.flipGroups.get() ? reversed : list;
	}

	@Override
	protected boolean onClick() {
		if(SafechatConfig.INSTANCE.groupsAreAlsoTexts.get()) {
			ChatScreenContext.send(group.text());
			return !SafechatConfig.INSTANCE.closeAfterSend.get();
		}
		return true;
	}
}