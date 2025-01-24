package club.tilitili.minecraft.controller;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import club.tilitili.minecraft.config.Config;
import club.tilitili.minecraft.entity.BaseModel;
import org.slf4j.Logger;
import spark.Request;
import spark.Response;
import spark.Spark;

public class Controller {
	static {
		Spark.port(Config.httpPort);
	}
	private final Logger logger;

	public Controller(TilitiliMinecraftAdapter minecraftAdapter) {
		this.logger = minecraftAdapter.getLogger();
		Spark.post("/v1/chat/broadcast", (request, response) -> {
			try {
				String playerName = request.queryParams("playerName");
				String message = request.params("message");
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
				String message = request.params("message");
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
	}
}
