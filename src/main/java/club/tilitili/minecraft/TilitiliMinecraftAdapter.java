package club.tilitili.minecraft;

import club.tilitili.minecraft.component.LuckpermHandle;
import club.tilitili.minecraft.config.Config;
import club.tilitili.minecraft.controller.Controller;
import club.tilitili.minecraft.entity.PlayerEvent;
import club.tilitili.minecraft.entity.PlayerEventPlayer;
import club.tilitili.minecraft.entity.ServerDTO;
import club.tilitili.minecraft.util.Util;
import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.plugin.Dependency;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.slf4j.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Plugin(
		id = "tilitili-minecraft-adapter",
		name = "tilitili-minecraft-adapter",
		version = "1.0-SNAPSHOT",
		dependencies = {
				@Dependency(id = "luckperms", optional = true),
		}
)
public class TilitiliMinecraftAdapter {
	private static final int TIME_OUT = 4;

	private final Logger logger;
	private final ProxyServer proxyServer;
	private final HttpClient httpClient;
	private final Config config;
	private final LuckpermHandle luckpermHandle;

	@Inject
	public TilitiliMinecraftAdapter(ProxyServer proxyServer, Logger logger, @DataDirectory Path dataDirectory) {
		this.proxyServer = proxyServer;
		this.logger = logger;
		this.config = new Config(dataDirectory);
		this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(TIME_OUT)).followRedirects(HttpClient.Redirect.ALWAYS).build();
		new Controller(this);
		luckpermHandle = new LuckpermHandle(this);
	}


	@Subscribe
	public void onPlayerChatEvent(PlayerChatEvent event) {
		String currentServerName = event.getPlayer().getCurrentServer().orElseThrow().getServer().getServerInfo().getName();
		String playerName = event.getPlayer().getUsername();
		logger.info("player: %s".formatted(Util.GSONS_WITHOUT_ERROR.toJson(event.getPlayer().getPlayerSettings())));
		logger.info("player: %s".formatted(Util.GSONS_WITHOUT_ERROR.toJson(event.getPlayer().getGameProfile())));
		logger.info("player: %s".formatted(Util.GSONS_WITHOUT_ERROR.toJson(event.getPlayer().getGameProfileProperties())));
		UUID uuid = event.getPlayer().getUniqueId();
		String message = event.getMessage();
		logger.debug("[" + currentServerName + "]<" + playerName + "> " + message);
		PlayerEvent playerEvent = new PlayerEvent().setEventType("PlayerChat").setPlayerName(playerName).setMessage(message);
		playerEvent.setPlayer(new PlayerEventPlayer().setDisplayName(playerName).setUuid(uuid).setBanned(false));
		this.sendPlayerEvent(playerEvent);
	}
	@Subscribe
	public void onPlayerJoin(PostLoginEvent event) {
		String playerName = event.getPlayer().getUsername();
		UUID uuid = event.getPlayer().getUniqueId();
//		logger.debug(playerName + "> join game");
		String joinMessage = String.format("%s joined the game", playerName);
		PlayerEvent playerEvent = new PlayerEvent().setEventType("PlayerJoin").setPlayerName(playerName).setJoinMessage(joinMessage);
		playerEvent.setPlayer(new PlayerEventPlayer().setDisplayName(playerName).setUuid(uuid).setBanned(false));
		this.sendPlayerEvent(playerEvent);
	}
	@Subscribe
	public void onPlayerQuit(DisconnectEvent event) {
		String playerName = event.getPlayer().getUsername();
		UUID uuid = event.getPlayer().getUniqueId();
//		logger.debug(playerName + "> leave game");
		String quitMessage = String.format("%s left the game", playerName);
		PlayerEvent playerEvent = new PlayerEvent().setEventType("PlayerQuit").setPlayerName(playerName).setQuitMessage(quitMessage);
		playerEvent.setPlayer(new PlayerEventPlayer().setDisplayName(playerName).setUuid(uuid).setBanned(false));
		this.sendPlayerEvent(playerEvent);
	}



	private void sendPlayerEvent(PlayerEvent playerEvent) {
		if (!config.hasHookUrl()) {
			return;
		}
		String req = playerEvent.toString();
		HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
				.uri(URI.create(config.getHookUrl()))
				.timeout(httpClient.connectTimeout().orElseThrow());
		requestBuilder.POST(HttpRequest.BodyPublishers.ofString(req))
				.header("Content-Type", "application/json");
		HttpRequest httpPost = requestBuilder.build();
		try  {
			HttpResponse<String> httpResponse = httpClient.send(httpPost, HttpResponse.BodyHandlers.ofString());
			logger.debug("[sendPlayerEvent] got result url={} params={} resp={}", config.getHookUrl(), req, httpResponse);
		} catch (IOException | InterruptedException e) {
			logger.warn(String.format("[sendPlayerEvent] got an Exception url=%s params=%s", config.getHookUrl(), req), e);
		}
	}

	public void broadcast(String playerName, String message) {
		logger.info("send message to %s : %s".formatted(playerName, message));
		RegisteredServer server = Util.timeoutGet(() -> {
			Optional<Player> player = proxyServer.getPlayer(playerName);
			if (player.isPresent()) {
				Optional<ServerConnection> currentServer = player.get().getCurrentServer();
				if (currentServer.isPresent()) {
					return currentServer.get().getServer();
				}
			}
			return null;
		}, 5);
		logger.info("send message to %s in %s : %s".formatted(playerName, server.getServerInfo().getName(), message));
		server.sendMessage(MiniMessage.miniMessage().deserialize(message));
	}
	public void tell(String playerName, String message) {
		logger.debug("[" + playerName + "] " + message);
		Player player = proxyServer.getPlayer(playerName).orElseThrow();
		player.sendMessage(MiniMessage.miniMessage().deserialize(message));
	}
	public boolean addWhitelist(String playerName) {
		logger.debug("[" + playerName + "] add white list");
		Player player = proxyServer.getPlayer(playerName).orElseThrow();
		return luckpermHandle.addWhitelist(player.getUniqueId());
	}

	public void reload() {
		config.loadConfig();
		luckpermHandle.loadLuckperm();
	}

	public ServerDTO getServer() {
		return new ServerDTO().setName("velocity server");
	}

	public Logger getLogger() {
		return logger;
	}

	public Config getConfig() {
		return config;
	}
}
