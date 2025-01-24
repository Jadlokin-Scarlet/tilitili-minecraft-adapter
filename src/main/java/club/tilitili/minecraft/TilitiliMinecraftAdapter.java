package club.tilitili.minecraft;

import club.tilitili.minecraft.config.Config;
import club.tilitili.minecraft.controller.Controller;
import club.tilitili.minecraft.entity.PlayerEvent;
import club.tilitili.minecraft.entity.PlayerEventPlayer;
import club.tilitili.minecraft.entity.ServerDTO;
import club.tilitili.minecraft.util.Util;
import com.google.common.base.Supplier;
import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.inject.Inject;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.event.player.*;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Plugin;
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
import java.time.Duration;
import java.util.Optional;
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

//	private final Gson playerGson = new GsonBuilder().addSerializationExclusionStrategy(new ExclusionStrategy() {
//		@Override
//		public boolean shouldSkipField(FieldAttributes field) {
//			if (field.getDeclaringClass() == Player.class && field.getName().equals("other")) {
//				return true;
//			}
//			if (field.getDeclaringClass() == MySubClass.class && field.getName().equals("otherVerboseInfo")) {
//				return true;
//			}
//			return false;
//		}
//
//		@Override
//		public boolean shouldSkipClass(Class<?> clazz) {
//			return false;
//		}
//	};)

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
		logger.info("player: %s".formatted(Util.GSONS_WITH_ERROR.toJson(event.getPlayer().getPlayerSettings())));
		logger.info("player: %s".formatted(Util.GSONS_WITH_ERROR.toJson(event.getPlayer().getGameProfile())));
		logger.info("player: %s".formatted(Util.GSONS_WITH_ERROR.toJson(event.getPlayer().getGameProfileProperties())));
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

	public ServerDTO getServer() {
		return new ServerDTO().setName("velocity server");
	}
}
