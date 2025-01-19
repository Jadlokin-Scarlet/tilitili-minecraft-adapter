package club.tilitili.minecraft.velocity;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChatEvent;

import org.slf4j.Logger;

public class PlayerChatEventHandle {
	private final Logger logger;
	public PlayerChatEventHandle(TilitiliMinecraftAdapter plugin) {
		this.logger = plugin.getLogger();
	}

}
