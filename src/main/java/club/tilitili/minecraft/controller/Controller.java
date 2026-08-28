package club.tilitili.minecraft.controller;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import club.tilitili.minecraft.entity.BaseModel;
import club.tilitili.minecraft.entity.TellRequestDTO;
import club.tilitili.minecraft.util.ConfigLogger;
import club.tilitili.minecraft.util.Util;
import spark.Request;
import spark.Response;
import spark.Spark;

public class Controller {

	public Controller(TilitiliMinecraftAdapter plugin) {
		ConfigLogger logger = plugin.getLogger();
		Spark.port(plugin.getConfig().getHttpPort());
		Spark.post("/v1/chat/broadcast", (request, response) -> {
			try {
				String playerName = request.queryParams("playerName");
				String message = Util.GSONS.fromJson(request.body(), TellRequestDTO.class).getMessage();
				plugin.broadcast(playerName, message);
				return BaseModel.success();
			} catch (Exception e) {
				logger.warn("Error while broadcasting message", e);
				return BaseModel.fail();
			}
		});

		Spark.post("/v1/chat/tell", (request, response) -> {
			try {
				String playerName = request.queryParams("playerName");
				String message = Util.GSONS.fromJson(request.body(), TellRequestDTO.class).getMessage();
				plugin.tell(playerName, message);
				return BaseModel.success();
			} catch (Exception e) {
				logger.warn("Error while tell message", e);
				return BaseModel.fail();
			}
		});

		Spark.get("/v1/server", (Request request, Response response) -> {
			try {
				return BaseModel.success(plugin.getServer());
			} catch (Exception e) {
				logger.warn("Error while get server", e);
				return BaseModel.fail();
			}
		});

		Spark.post("/v1/server/whitelist", (Request request, Response response) -> {
			try {
				String playerName = request.queryParams("playerName");
				boolean enable = Boolean.parseBoolean(request.queryParams("enable"));
				if (plugin.setWhitelist(playerName, enable)) {
					return BaseModel.success();
				} else {
					return BaseModel.fail();
				}
			} catch (Exception e) {
				logger.warn("Error while get server", e);
				return BaseModel.fail();
			}
		});

		Spark.get("/v1/players", (Request request, Response response) -> {
			try {
				return plugin.getPlayers();
			} catch (Exception e) {
				logger.warn("Error while get players", e);
				return BaseModel.fail();
			}
		});

		Spark.get("/v1/players/all", (Request request, Response response) -> {
			try {
				return plugin.getPlayers();
			} catch (Exception e) {
				logger.warn("Error while get all players", e);
				return BaseModel.fail();
			}
		});
	}
}
