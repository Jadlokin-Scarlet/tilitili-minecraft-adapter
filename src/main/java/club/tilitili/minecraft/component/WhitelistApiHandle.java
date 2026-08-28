package club.tilitili.minecraft.component;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import club.tilitili.minecraft.util.ConfigLogger;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class WhitelistApiHandle {
	private final TilitiliMinecraftAdapter plugin;
	private final ConfigLogger logger;
	private final HttpClient httpClient;

	public WhitelistApiHandle(TilitiliMinecraftAdapter plugin) {
		this.plugin = plugin;
		this.logger = plugin.getLogger();
		this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(TilitiliMinecraftAdapter.TIME_OUT)).followRedirects(HttpClient.Redirect.ALWAYS).build();
	}

	/**
	 * playerName 采用 URL query 拼接：{baseUrl}?playerName={playerName}
	 * 若 baseUrl 已带 query，则追加 &playerName=...
	 */
	private String buildAddWhitelistUrl(String playerName, String api) {
		String baseUrl = plugin.getConfig().getWhitelistApiUrl() + "/api/whitelist/" + api;
		String encoded = URLEncoder.encode(playerName, StandardCharsets.UTF_8);
		return baseUrl.contains("?") ? baseUrl + "&name=" + encoded : baseUrl + "?name=" + encoded;
	}

	public boolean addWhitelist(String playerName) {
		String url = buildAddWhitelistUrl(playerName, "add");
		return sendWhitelistRequest(url, playerName);
	}

	public boolean removeWhitelist(String playerName) {
		String url = buildAddWhitelistUrl(playerName, "remove");
		return sendWhitelistRequest(url, playerName);
	}

	/**
	 * 抽出的共用 HTTP 请求工具方法：构建 POST 请求、发送、解析 result 字段并判断是否成功。
	 */
	private boolean sendWhitelistRequest(String url, String playerName) {
		String apiKey = plugin.getConfig().getWhitelistApiKey();
		HttpRequest httpPost = HttpRequest.newBuilder()
				.uri(URI.create(url))
				.timeout(Duration.ofSeconds(TilitiliMinecraftAdapter.TIME_OUT))
				.header("Content-Type", "application/json")
				.header("Authorization", "Bearer " + apiKey)
				.POST(HttpRequest.BodyPublishers.noBody())
				.build();
		try {
			HttpResponse<String> httpResponse = httpClient.send(httpPost, HttpResponse.BodyHandlers.ofString());
			int statusCode = httpResponse.statusCode();
			String responseBody = httpResponse.body();
			String result = parseResultField(responseBody);
			logger.debug("[WhitelistApiHandle] setWhitelist response url={} playerName={} statusCode={} result={}", url, playerName, statusCode, result);
			if (statusCode >= 200 && statusCode < 300
					&& ("success".equals(result) || "already_in_whitelist".equals(result))) {
				logger.debug("[WhitelistApiHandle] setWhitelist success url={} playerName={} statusCode={} result={}", url, playerName, statusCode, result);
				return true;
			}
			logger.debug("[WhitelistApiHandle] setWhitelist failed url={} playerName={} statusCode={} result={}", url, playerName, statusCode, result);
			return false;
		} catch (IOException | InterruptedException e) {
			if (e instanceof InterruptedException) {
				Thread.currentThread().interrupt();
			}
			logger.warn(String.format("[WhitelistApiHandle] setWhitelist got an Exception url=%s playerName=%s", url, playerName), e);
			return false;
		}
	}

	/**
	 * 解析接口响应的 result 字段。
	 * 成功：success；已存在白名单（幂等成功）：already_in_whitelist；非法用户名等：failed。
	 * 响应体为空或 JSON 解析失败时返回 null（按失败处理）。
	 */
	private String parseResultField(String responseBody) {
		if (responseBody == null || responseBody.isEmpty()) {
			return null;
		}
		try {
			return com.google.gson.JsonParser.parseString(responseBody).getAsJsonObject().get("result").getAsString();
		} catch (Exception e) {
			logger.debug("[WhitelistApiHandle] parse response result failed body={}", responseBody);
			return null;
		}
	}
}