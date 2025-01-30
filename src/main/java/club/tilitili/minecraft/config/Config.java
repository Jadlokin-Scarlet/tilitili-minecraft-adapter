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

	public Config(Path dataDirectory) {
		this.dataDirectory = dataDirectory;
		this.loadConfig();
	}

	public void loadConfig() {
		if (Files.notExists(dataDirectory)) {
			try {
				Files.createDirectory(dataDirectory);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
		final Path config = dataDirectory.resolve("config.yml");
		if (Files.notExists(config)) {
			try (InputStream stream = this.getClass().getClassLoader().getResourceAsStream("config.yml")) {
				Files.copy(stream, config);

			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
		final YamlConfigurationLoader loader = YamlConfigurationLoader.builder().path(config).build();
		final CommentedConfigurationNode node;
		try {
			node = loader.load();
		} catch (ConfigurateException e) {
			throw new RuntimeException(e);
		}
		this.httpPort = node.node("httpPort").getInt(8080);
		this.hookUrl = node.node("hookUrl").getString();
		this.whitelistGroup = node.node("whitelistGroup").getString();
	}

	public Integer getHttpPort() {
		return httpPort;
	}

	public String getHookUrl() {
		return hookUrl;
	}

	public boolean hasHookUrl() {
		return hookUrl != null && !"http://report.hookUrl.com".equals(hookUrl);
	}

	public String getWhitelistGroup() {
		return whitelistGroup;
	}
}
