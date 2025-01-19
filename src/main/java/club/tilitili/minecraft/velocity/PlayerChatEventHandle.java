package club.tilitili.minecraft.velocity;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;

import org.slf4j.Logger;

public class PlayerChatEventHandle {
	private final Logger logger;
	public PlayerChatEventHandle(TilitiliMinecraftAdapter plugin) {
		this.logger = plugin.getLogger();
	}

}
