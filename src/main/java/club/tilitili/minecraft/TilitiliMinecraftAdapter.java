package club.tilitili.minecraft;

import club.tilitili.minecraft.config.Config;
import club.tilitili.minecraft.controller.Controller;
import club.tilitili.minecraft.entity.PlayerEvent;
import club.tilitili.minecraft.entity.PlayerEventPlayer;
import club.tilitili.minecraft.entity.ServerDTO;
import com.google.inject.Inject;
import com.velocitypowered.api.event.player.*;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.slf4j.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

@Plugin(
		id = "tilitili-minecraft-adapter",
		name = "tilitili-minecraft-adapter",
		version = "1.0-SNAPSHOT"
)
public class TilitiliMinecraftAdapter {
	private static final int TIME_OUT = 4;

	@Inject
	private Logger logger;
	@Inject
	private ProxyServer proxyServer;

	private HttpClient httpClient;

	@Subscribe
	public void onProxyInitialization(ProxyInitializeEvent event) {
		new Controller(this);
		httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(TIME_OUT)).followRedirects(HttpClient.Redirect.ALWAYS).build();
	}

	public Logger getLogger() {
		return logger;
	}

	@Subscribe
	public void onPlayerChatEvent(PlayerChatEvent event) {
		String currentServerName = event.getPlayer().getCurrentServer().orElseThrow().getServer().getServerInfo().getName();
		String playerName = event.getPlayer().getUsername();
		UUID uuid = event.getPlayer().getUniqueId();
		String message = event.getMessage();
		logger.debug("[" + currentServerName + "]<" + playerName + "> " + message);
		PlayerEvent playerEvent = new PlayerEvent().setEventType("PlayerChat").setPlayerName(playerName).setMessage(message).setServerName(currentServerName);
		playerEvent.setPlayer(new PlayerEventPlayer().setDisplayName(playerName).setUuid(uuid).setBanned(false));
		this.sendPlayerEvent(playerEvent);
	}
	@Subscribe
	public void onPlayerChatEvent(PlayerChooseInitialServerEvent event) {
		String currentServerName = event.getPlayer().getCurrentServer().orElseThrow().getServer().getServerInfo().getName();
		String playerName = event.getPlayer().getUsername();
//		UUID uuid = event.getPlayer().getUniqueId();
		logger.debug("[" + currentServerName + "]<" + playerName + "> join game");
//		PlayerEvent playerEvent = new PlayerEvent().setEventType("PlayerChat").setPlayerName(playerName).setMessage(message).setServerName(currentServerName);
//		playerEvent.setPlayer(new PlayerEventPlayer().setDisplayName(playerName).setUuid(uuid).setBanned(false));
//		this.sendPlayerEvent(playerEvent);
	}
	@Subscribe
	public void ServerPostConnectEvent(ServerPostConnectEvent event) {
		String currentServerName = event.getPlayer().getCurrentServer().orElseThrow().getServer().getServerInfo().getName();
		String playerName = event.getPlayer().getUsername();
//		UUID uuid = event.getPlayer().getUniqueId();
		logger.debug("[" + currentServerName + "]<" + playerName + "> join game 2");
//		PlayerEvent playerEvent = new PlayerEvent().setEventType("PlayerChat").setPlayerName(playerName).setMessage(message).setServerName(currentServerName);
//		playerEvent.setPlayer(new PlayerEventPlayer().setDisplayName(playerName).setUuid(uuid).setBanned(false));
//		this.sendPlayerEvent(playerEvent);
	}
	@Subscribe
	public void KickedFromServerEvent(KickedFromServerEvent event) {
		String currentServerName = event.getPlayer().getCurrentServer().orElseThrow().getServer().getServerInfo().getName();
		String playerName = event.getPlayer().getUsername();
//		UUID uuid = event.getPlayer().getUniqueId();
		logger.debug("[" + currentServerName + "]<" + playerName + "> leave game");
//		PlayerEvent playerEvent = new PlayerEvent().setEventType("PlayerChat").setPlayerName(playerName).setMessage(message).setServerName(currentServerName);
//		playerEvent.setPlayer(new PlayerEventPlayer().setDisplayName(playerName).setUuid(uuid).setBanned(false));
//		this.sendPlayerEvent(playerEvent);
	}
	@Subscribe
	public void ServerPreConnectEvent(ServerPreConnectEvent event) {
		String currentServerName = event.getPlayer().getCurrentServer().orElseThrow().getServer().getServerInfo().getName();
		String playerName = event.getPlayer().getUsername();
//		UUID uuid = event.getPlayer().getUniqueId();
		logger.debug("[" + currentServerName + "]<" + playerName + "> join game 3");
//		PlayerEvent playerEvent = new PlayerEvent().setEventType("PlayerChat").setPlayerName(playerName).setMessage(message).setServerName(currentServerName);
//		playerEvent.setPlayer(new PlayerEventPlayer().setDisplayName(playerName).setUuid(uuid).setBanned(false));
//		this.sendPlayerEvent(playerEvent);
	}



	private void sendPlayerEvent(PlayerEvent playerEvent) {
		String req = playerEvent.toString();
		HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
				.uri(URI.create(Config.hookUrl))
				.timeout(httpClient.connectTimeout().orElseThrow());
		requestBuilder.POST(HttpRequest.BodyPublishers.ofString(req))
				.header("Content-Type", "application/json");
		HttpRequest httpPost = requestBuilder.build();
		try  {
			HttpResponse<String> httpResponse = httpClient.send(httpPost, HttpResponse.BodyHandlers.ofString());
			logger.debug("[sendPlayerEvent] got result url={} params={} resp={}", Config.hookUrl, req, httpResponse);
		} catch (IOException | InterruptedException e) {
			logger.warn(String.format("[sendPlayerEvent] got an Exception url=%s params=%s", Config.hookUrl, req), e);
		}
	}

	public void broadcast(String playerName, String message) {
		logger.debug("[" + playerName + "] " + message);
		RegisteredServer server = proxyServer.getPlayer(playerName).orElseThrow().getCurrentServer().orElseThrow().getServer();
		server.sendMessage(MiniMessage.miniMessage().deserialize(message));
	}
	public void tell(String playerName, String message) {
		logger.debug("[" + playerName + "] " + message);
		Player player = proxyServer.getPlayer(playerName).orElseThrow();
		player.sendMessage(MiniMessage.miniMessage().deserialize(message));
	}

	public ServerDTO getServer() {
		return new ServerDTO().setName("velocity server");
	}
}
