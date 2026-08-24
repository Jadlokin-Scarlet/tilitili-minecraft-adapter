package club.tilitili.minecraft.config;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import org.slf4j.event.Level;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
	private final TilitiliMinecraftAdapter plugin;
	private final Path dataDirectory;
	private Integer httpPort;
	private String hookUrl;
	private String whitelistGroup;
	private boolean luckpermEnable;
	private String whitelistApiUrl;
	private String whitelistApiKey;
	private Level logLevel;

	public Config(TilitiliMinecraftAdapter plugin, Path dataDirectory) {
		this.plugin = plugin;
		this.dataDirectory = dataDirectory;
		this.loadConfig();
	}

	public void loadConfig() {
		CommentedConfigurationNode node = this.getNode();
		this.logLevel = Level.valueOf(node.node("log").node("level").getString(Level.INFO.toString()).toUpperCase());

		this.httpPort = node.node("http").node("port").getInt(8080);
//		plugin.info("tilitili-minecraft-adapter load config http port: " + this.httpPort);
		this.hookUrl = node.node("re-http").node("url").getString();
//		plugin.info("tilitili-minecraft-adapter load config hook url: " + this.hookUrl);
		this.luckpermEnable = node.node("luckperms").node("enable").getBoolean(false);
//		plugin.info("tilitili-minecraft-adapter load config luckperms enable: " + this.luckpermEnable);
		this.whitelistGroup = node.node("luckperms").node("whitelistGroup").getString();
//		plugin.info("tilitili-minecraft-adapter load config luckperms whitelist group: " + this.whitelistGroup);

		this.whitelistApiUrl = node.node("whitelist-api").node("url").getString("");
		this.whitelistApiKey = node.node("whitelist-api").node("api-key").getString("");
		Object rawUrl = node.node("whitelist-api").node("url").raw();
		Object rawApiKey = node.node("whitelist-api").node("api-key").raw();
		if (rawUrl != null && !(rawUrl instanceof String)) {
			plugin.getLogger().warn("[whitelist-api] config `url` 类型非法（应为字符串），按未配置处理");
			this.whitelistApiUrl = "";
		}
		if (rawApiKey != null && !(rawApiKey instanceof String)) {
			plugin.getLogger().warn("[whitelist-api] 配置 `api-key` 类型非法（应为字符串），按未配置处理");
			this.whitelistApiKey = "";
		}
	}

	private CommentedConfigurationNode getNode() {
		// 初始化目录
		if (Files.notExists(dataDirectory)) {
			try {
				Files.createDirectory(dataDirectory);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
		final Path config = dataDirectory.resolve("config.yml");
		try (InputStream stream = this.getClass().getClassLoader().getResourceAsStream("config.yml")) {
			// 刷新example
			final Path exampleConfig = dataDirectory.resolve("config.yml.example");
			Files.deleteIfExists(exampleConfig);
			Files.copy(stream, exampleConfig);
			// 如果第一次运行config.yml不存在则生成
			if (Files.notExists(config)) {
				try (InputStream streamMore = this.getClass().getClassLoader().getResourceAsStream("config.yml")) {
					Files.copy(streamMore, config);
				}
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		// 加载config.yml
		final YamlConfigurationLoader loader = YamlConfigurationLoader.builder().path(config).build();
		final CommentedConfigurationNode node;
		try {
			node = loader.load();
		} catch (ConfigurateException e) {
			throw new RuntimeException(e);
		}
		return node;
	}


	public boolean isLuckpermEnable() {
		return luckpermEnable;
	}

	public Integer getHttpPort() {
		return httpPort;
	}

	public String getHookUrl() {
		return hookUrl;
	}

	public boolean hasHookUrl() {
		plugin.getLogger().debug("check hook url {}", hookUrl);
		return hookUrl != null && !"https://report.hookUrl.com".equals(hookUrl);
	}

	public String getWhitelistGroup() {
		return whitelistGroup;
	}

	public Level getLogLevel() {
		return logLevel;
	}

	public String getWhitelistApiUrl() {
		return whitelistApiUrl;
	}

	public String getWhitelistApiKey() {
		return whitelistApiKey;
	}

	public boolean hasWhitelistApiUrl() {
		if (whitelistApiUrl == null || whitelistApiUrl.isEmpty()) {
			return false;
		}
		URI uri;
		try {
			uri = new URI(whitelistApiUrl);
		} catch (URISyntaxException e) {
			return false;
		}
		String scheme = uri.getScheme();
		if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
			return false;
		}
		return uri.getPath() != null && !uri.getPath().isEmpty();
	}

	public boolean isWhitelistApiReady() {
		return hasWhitelistApiUrl() && whitelistApiKey != null && !whitelistApiKey.isEmpty();
	}


	@Override
	public String toString() {
		return "Config{" +
				"hookUrl='" + hookUrl + '\'' +
				", whitelistGroup='" + whitelistGroup + '\'' +
				", luckpermEnable=" + luckpermEnable +
				", whitelistApiUrl='" + whitelistApiUrl + '\'' +
				", whitelistApiKey='" + (whitelistApiKey == null || whitelistApiKey.isEmpty() ? "" : "******") + '\'' +
				", logLevel=" + logLevel +
				", httpPort=" + httpPort +
				", dataDirectory=" + dataDirectory +
				'}';
	}
}
