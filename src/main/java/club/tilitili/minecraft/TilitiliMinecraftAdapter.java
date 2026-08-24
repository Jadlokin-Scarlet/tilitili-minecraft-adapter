package club.tilitili.minecraft;

import club.tilitili.minecraft.command.CmdHandler;
import club.tilitili.minecraft.component.LuckpermHandle;
import club.tilitili.minecraft.component.WhitelistApiHandle;
import club.tilitili.minecraft.config.Config;
import club.tilitili.minecraft.controller.Controller;
import club.tilitili.minecraft.entity.PlayerEvent;
import club.tilitili.minecraft.entity.PlayerEventPlayer;
import club.tilitili.minecraft.entity.ServerDTO;
import club.tilitili.minecraft.util.ConfigLogger;
import club.tilitili.minecraft.util.Util;
import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import com.google.inject.Inject;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Dependency;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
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
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Plugin(
		id = "tilitili-minecraft-adapter",
		name = "tilitili-minecraft-adapter",
		version = "1.1",
		dependencies = {
				@Dependency(id = "luckperms", optional = true),
		}
)
public class TilitiliMinecraftAdapter {
	public static final int TIME_OUT = 4;

	private final ConfigLogger logger;
	private final ProxyServer proxyServer;
	private final HttpClient httpClient;
	private final Config config;
	private LuckpermHandle luckpermHandle;
	private WhitelistApiHandle whitelistApiHandle;

	public static final MinecraftChannelIdentifier PLAYER_DEATH_IDENTIFIER = MinecraftChannelIdentifier.from("tilitili:PlayerDeath");

	@Inject
	public TilitiliMinecraftAdapter(ProxyServer proxyServer, Logger logger, @DataDirectory Path dataDirectory) {
		this.proxyServer = proxyServer;
		this.config = new Config(this, dataDirectory);
		this.logger = new ConfigLogger(logger, config);
		this.httpClient = HttpClient.newBuilder()
				.connectTimeout(Duration.ofSeconds(TIME_OUT))
				.followRedirects(HttpClient.Redirect.ALWAYS)
				.build();
		this.whitelistApiHandle = new WhitelistApiHandle(this);
		new Controller(this);
		this.proxyServer.getChannelRegistrar().register(PLAYER_DEATH_IDENTIFIER);
	}

	@Subscribe
	public void onProxyInitialization(ProxyInitializeEvent event) {
		luckpermHandle = new LuckpermHandle(this);
		CommandManager commandManager = proxyServer.getCommandManager();
		CommandMeta commandMeta = commandManager.metaBuilder("tma")
				.plugin(this)
				.build();
		CmdHandler cmdHandler = new CmdHandler(this);
		commandManager.register(commandMeta, cmdHandler);
	}


	@Subscribe
	public void onPlayerChatEvent(PlayerChatEvent event) {
		String currentServerName = event.getPlayer().getCurrentServer().orElseThrow().getServer().getServerInfo().getName();
		String playerName = event.getPlayer().getUsername();
		// []
//		this.info("player: %s".formatted(Util.GSONS_WITHOUT_ERROR.toJson(event.getPlayer().getPlayerSettings())));
		// {"settings":{"locale":"zh_cn","viewDistance":12,"chatVisibility":0,"chatColors":true,"difficulty":0,"skinParts":127,"mainHand":1,"textFilteringEnabled":false,"clientListingAllowed":true,"particleStatus":0},"parts":{"bitmask":127},"locale":"zh_CN"}
//		this.info("player: %s".formatted(Util.GSONS_WITHOUT_ERROR.toJson(event.getPlayer().getGameProfile())));
		// {"id":"4053f6a4-b240-371b-b6a9-94d4fd2072ac","undashedId":"4053f6a4b240371bb6a994d4fd2072ac","name":"baize","properties":[{"name":"textures","value":"ewogICJ0aW1lc3RhbXAiIDogMTc0MTMyNzI2MDI0OSwKICAicHJvZmlsZUlkIiA6ICIwNDVjODM0YWYzMmY0Y2JjODVlN2MyMzIyNWFkZGY1OCIsCiAgInByb2ZpbGVOYW1lIiA6ICJiYWl6ZSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS81NzhkNGRlMTdkNmM2NTc3NTM1ZmNmZjc5M2Y5N2RhMTNhN2VkZDg0ZjZhMGU5MWFmY2JmN2MwYjRmZDk1MGZhIgogICAgfSwKICAgICJDQVBFIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS8yMzQwYzBlMDNkZDI0YTExYjE1YThiMzNjMmE3ZTllMzJhYmIyMDUxYjI0ODFkMGJhN2RlZmQ2MzVjYTdhOTMzIgogICAgfQogIH0KfQ\u003d\u003d","signature":"YY5yt0tkRz7URZB4fVGAiq8wvKzGCgupOTETDvS817yEsAstOWp6DJIBmNjbp/HVC6tniZ4ZNgCI8a98TXN8ww5wbT+D8N1kKX6CCvoh4g0TSkOdWpCOQzHk0uP7Dq+XaVtnuVcelGPJqE5eGcwJsQVmGbSayKzSHDRwpWw9bI6xphwzyK4IjEahwzZ1jfnJBz84HA4UsX+5dMxQIAXb1HloAklg5/UNT7JZibv2qiy8H4l3K8E35VdOz3bcrcDdlGGe78utcoswBmbucktnhFfna7fzYj+XJivSdZwxB1fP6UKXWCyKVqKpLNwBAqRUYUg8navt/LVNQB6ljgz/zqgcSEpu1axacdFoiwWY2I+fMKrFr8YwDj+CfkNtc88qW/0u4zCgxuIUsM0qkjuA6ElsVa/pErwbViPdI4TR5eyYxAbnxc4bniXBI//XzOrQ2w0VuEIMhpO7pQ3Hp3WfbuyEaig0TW1fWdOLuKxWzU+zgkNdCcsQi8RAXObPrWMJ93R4XHc2bsKYRf+zDYjdbuBGlvX4HFzDTS7wYzENdysdIws7nWlKJdIU5k0IDCssFVm8/Asw4e211LKczGOWdoU2Z+1dLxb65B/l4WW4s5oBmBbk1vu5A/ujMpi7CunCx7SSJKHaD1gdm/pxevx+wb3Wt9gpxFyMCc7X1MkHOsc\u003d"}]}
//		this.info("player: %s".formatted(Util.GSONS_WITHOUT_ERROR.toJson(event.getPlayer().getGameProfileProperties())));
		String message = event.getMessage();
		logger.debug("[" + currentServerName + "]<" + playerName + "> " + message);
		PlayerEvent playerEvent = new PlayerEvent().setEventType("PlayerChat").setPlayerName(playerName).setMessage(message);
		playerEvent.setPlayer(new PlayerEventPlayer(event.getPlayer()));
		this.sendPlayerEvent(playerEvent);
	}
	@Subscribe
	public void onPlayerJoin(PostLoginEvent event) {
		String playerName = event.getPlayer().getUsername();
//		this.info(playerName + "> join game");
		String joinMessage = String.format("%s joined the game", playerName);
		PlayerEvent playerEvent = new PlayerEvent().setEventType("PlayerJoin").setPlayerName(playerName).setJoinMessage(joinMessage);
		playerEvent.setPlayer(new PlayerEventPlayer(event.getPlayer()));
		this.sendPlayerEvent(playerEvent);
	}
	@Subscribe
	public void onPlayerQuit(DisconnectEvent event) {
		String playerName = event.getPlayer().getUsername();
//		this.info(playerName + "> leave game");
		String quitMessage = String.format("%s left the game", playerName);
		PlayerEvent playerEvent = new PlayerEvent().setEventType("PlayerQuit").setPlayerName(playerName).setQuitMessage(quitMessage);
		playerEvent.setPlayer(new PlayerEventPlayer(event.getPlayer()));
		this.sendPlayerEvent(playerEvent);
	}
	@Subscribe
	public void onPluginMessageFromBackend(PluginMessageEvent event) {
		// only attempt parsing the data if the source is a backend server
		if (!(event.getSource() instanceof ServerConnection backend)) {
			return;
		}

		if (PLAYER_DEATH_IDENTIFIER.equals(event.getIdentifier())) {
			event.setResult(PluginMessageEvent.ForwardResult.handled());

			ByteArrayDataInput in = ByteStreams.newDataInput(event.getData());
			String playerName = in.readLine();
			String deathMessage = in.readLine();
			logger.info("[onPluginMessageFromBackend] get death message player={} message={}", playerName, deathMessage);
			// handle packet data
			Player player = this.proxyServer.getPlayer(playerName).orElseThrow();
			PlayerEvent playerEvent = new PlayerEvent().setEventType("PlayerDeath").setPlayerName(playerName).setQuitMessage(deathMessage);
			playerEvent.setPlayer(new PlayerEventPlayer(player));
			this.sendPlayerEvent(playerEvent);
		}
	}



	private void sendPlayerEvent(PlayerEvent playerEvent) {
		if (!config.hasHookUrl()) {
			logger.debug("hook url no found");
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
		if (playerName == null) {
			proxyServer.sendMessage(MiniMessage.miniMessage().deserialize(message));
		} else {
			logger.debug("send message to %s : %s".formatted(playerName, message));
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
			logger.debug("send message to %s in %s : %s".formatted(playerName, server.getServerInfo().getName(), message));
			server.sendMessage(MiniMessage.miniMessage().deserialize(message));
		}
	}
	public void tell(String playerName, String message) {
		logger.debug("[" + playerName + "] " + message);
		Player player = proxyServer.getPlayer(playerName).orElseThrow();
		player.sendMessage(MiniMessage.miniMessage().deserialize(message));
	}
	public boolean addWhitelist(String playerName) {
		// 入口统一参数校验：任一非法立即拦截，不执行任何渠道
		if (playerName == null || playerName.isEmpty() || playerName.contains(" ") || playerName.contains("/") || playerName.length() > 16) {
			logger.debug("[addWhitelist] playerName 非法，取消加白 playerName={}", playerName);
			return false;
		}

		// 渠道一：外部 Whitelist API（配置完整时执行；url 缺失或 api-key 缺失时跳过该渠道，不影响另一渠道）
		boolean apiExecuted = false;
		boolean apiResult = false;
		if (config.isWhitelistApiReady()) {
			apiExecuted = true;
			apiResult = whitelistApiHandle.addWhitelist(playerName);
		} else {
			logger.debug("[addWhitelist] whitelist-api 渠道跳过（url 未配置或 api-key 缺失）playerName={}", playerName);
		}

		// 渠道二：LuckPerms 渠道（启用且 handle 就绪且玩家在线时执行；否则标记为"未执行"）
		boolean lpExecuted = false;
		boolean lpResult = false;
		if (config.isLuckpermEnable() && luckpermHandle != null) {
			Player player = proxyServer.getPlayer(playerName).orElse(null);
			if (player != null) {
				lpExecuted = true;
				try {
					lpResult = luckpermHandle.addWhitelist(player);
				} catch (Exception e) {
					logger.warn(String.format("[addWhitelist] luckperms 渠道执行异常 playerName=%s", playerName), e);
					lpResult = false;
				}
			} else {
				logger.debug("[addWhitelist] 玩家不在线，LuckPerms 渠道标记为未执行 playerName={}", playerName);
			}
		} else {
			logger.debug("[addWhitelist] luckperms 未启用或未初始化，渠道标记为未执行 playerName={}", playerName);
		}

		// 结果聚合：默认"任一渠道成功即整体成功"；全未执行或全部失败时返回失败
		boolean aggregated = (apiExecuted && apiResult) || (lpExecuted && lpResult);
		logger.debug("[addWhitelist] 双渠道聚合结果 aggregated={} apiExecuted={} apiResult={} lpExecuted={} lpResult={} playerName={}",
				aggregated, apiExecuted, apiResult, lpExecuted, lpResult, playerName);
		return aggregated;
	}

	public void reload() {
		this.config.loadConfig();
		this.logger.info("reload config {}", this.config.toString());
		this.luckpermHandle.loadLuckperm();
	}

	public ServerDTO getServer() {
		return new ServerDTO().setName("velocity server");
	}

	public Config getConfig() {
		return this.config;
	}

	public ConfigLogger getLogger() {
		return this.logger;
	}

	public List<PlayerEventPlayer> getPlayers() {
		return this.proxyServer.getAllPlayers().stream().map(PlayerEventPlayer::new).collect(Collectors.toList());
	}
}
