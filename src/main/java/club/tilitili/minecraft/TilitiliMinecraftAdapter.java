package club.tilitili.minecraft;

import club.tilitili.minecraft.velocity.PlayerChatEventHandle;
import com.google.inject.Inject;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Plugin;
import org.slf4j.Logger;

@Plugin(
		id = "tilitili-minecraft-adapter",
		name = "tilitili-minecraft-adapter",
		version = "1.0-SNAPSHOT"
)
public class TilitiliMinecraftAdapter {

	@Inject
	private Logger logger;
	private PlayerChatEventHandle playerChatEventHandle;

	@Subscribe
	public void onProxyInitialization(ProxyInitializeEvent event) {
		this.playerChatEventHandle = new PlayerChatEventHandle(this);
	}

	public Logger getLogger() {
		return logger;
	}
}
