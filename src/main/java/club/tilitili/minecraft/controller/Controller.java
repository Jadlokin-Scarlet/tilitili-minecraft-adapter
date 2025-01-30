package club.tilitili.minecraft.controller;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import club.tilitili.minecraft.entity.BaseModel;
import club.tilitili.minecraft.entity.TellRequestDTO;
import club.tilitili.minecraft.util.Util;
import org.slf4j.Logger;
import spark.Request;
import spark.Response;
import spark.Spark;

public class Controller {
	private final Logger logger;

	public Controller(TilitiliMinecraftAdapter minecraftAdapter) {
		this.logger = minecraftAdapter.getLogger();
		Spark.port(minecraftAdapter.getConfig().getHttpPort());
		Spark.post("/v1/chat/broadcast", (request, response) -> {
			try {
				String playerName = request.queryParams("playerName");
				String message = Util.GSONS.fromJson(request.body(), TellRequestDTO.class).getMessage();
				minecraftAdapter.broadcast(playerName, message);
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
				minecraftAdapter.tell(playerName, message);
				return BaseModel.success();
			} catch (Exception e) {
				logger.warn("Error while tell message", e);
				return BaseModel.fail();
			}
		});

		Spark.get("/v1/server", (Request request, Response response) -> {
			try {
				return BaseModel.success(minecraftAdapter.getServer());
			} catch (Exception e) {
				logger.warn("Error while get server", e);
				return BaseModel.fail();
			}
		});

		Spark.post("/v1/server/whitelist", (Request request, Response response) -> {
			try {
				String playerName = request.queryParams("playerName");
				if (minecraftAdapter.addWhitelist(playerName)) {
					return BaseModel.success();
				} else {
					return BaseModel.fail();
				}
			} catch (Exception e) {
				logger.warn("Error while get server", e);
				return BaseModel.fail();
			}
		});
	}
}
