package club.tilitili.minecraft.config;

import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
	private final Path dataDirectory;
	private Integer httpPort;
	private String hookUrl;
	private String whitelistGroup;
	private boolean luckpermEnable;

	public Config(Path dataDirectory) {
		this.dataDirectory = dataDirectory;
		this.loadConfig();
	}

	public void loadConfig() {
		CommentedConfigurationNode node = this.getNode();
		this.httpPort = node.node("http.port").getInt(8080);
		this.hookUrl = node.node("re-http.url").getString();
		this.luckpermEnable = node.node("luckperms.enable").getBoolean(false);
		this.whitelistGroup = node.node("luckperms.whitelistGroup").getString();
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
		// 刷新example
		final Path exampleConfig = dataDirectory.resolve("config.yml.example");
		try {
			Files.deleteIfExists(exampleConfig);
			try (InputStream stream = this.getClass().getClassLoader().getResourceAsStream("config.yml.example")) {
				Files.copy(stream, exampleConfig);
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		// 如果第一次运行config.yml不存在则生成
		final Path config = dataDirectory.resolve("config.yml");
		if (Files.notExists(config)) {
			try (InputStream stream = this.getClass().getClassLoader().getResourceAsStream("config.yml")) {
				Files.copy(stream, config);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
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
		return hookUrl != null && !"https://report.hookUrl.com".equals(hookUrl);
	}

	public String getWhitelistGroup() {
		return whitelistGroup;
	}
}
