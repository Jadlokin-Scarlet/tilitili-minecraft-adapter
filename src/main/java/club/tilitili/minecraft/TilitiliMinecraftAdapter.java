package club.tilitili.minecraft;

import club.tilitili.minecraft.controller.Controller;
import club.tilitili.minecraft.velocity.PlayerChatEventHandle;
import com.google.inject.Inject;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.slf4j.Logger;

import java.nio.charset.StandardCharsets;

@Plugin(
		id = "tilitili-minecraft-adapter",
		name = "tilitili-minecraft-adapter",
		version = "1.0-SNAPSHOT"
)
public class TilitiliMinecraftAdapter {

	@Inject
	private Logger logger;
	@Inject
	public ProxyServer proxyServer;
	private PlayerChatEventHandle playerChatEventHandle;

	@Subscribe
	public void onProxyInitialization(ProxyInitializeEvent event) {
		this.playerChatEventHandle = new PlayerChatEventHandle(this);
		new Controller(this);
	}

	public Logger getLogger() {
		return logger;
	}

	@Subscribe
	public void onPlayerChatEvent(PlayerChatEvent event) {
		String currentServerName = event.getPlayer().getCurrentServer().orElseThrow().getServer().getServerInfo().getName();
		String playerName = event.getPlayer().getUsername();
		String message = event.getMessage();
		logger.info("[" + currentServerName + "]<" + playerName + "> " + message);
	}

	private final ChannelIdentifier channelIdentifier = MinecraftChannelIdentifier.create("minecraft", "execute");
	public Object exec(String playerName, String command) {
		logger.info("[" + playerName + "] " + command);
		RegisteredServer server = proxyServer.getPlayer(playerName).orElseThrow().getCurrentServer().orElseThrow().getServer();
		server.sendMessage(MiniMessage.miniMessage().deserialize(command));
//		boolean success = server.sendPluginMessage(channelIdentifier, command.getBytes(StandardCharsets.UTF_8));
		return null;
	}
}
