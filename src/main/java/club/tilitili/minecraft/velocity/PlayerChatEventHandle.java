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

	@Subscribe
	public void onPlayerChatEvent(PlayerChatEvent event) {
		String currentServerName = event.getPlayer().getCurrentServer().orElseThrow().getServer().getServerInfo().getName();
		String playerName = event.getPlayer().getUsername();
		String message = event.getMessage();
		logger.info("[" + currentServerName + "]<" + playerName + "> " + message);
	}
}
