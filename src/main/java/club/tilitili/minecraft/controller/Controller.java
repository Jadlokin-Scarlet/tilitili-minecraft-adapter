package club.tilitili.minecraft.controller;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import spark.Spark;

public class Controller {
	static {
		Spark.port(8080);
	}

	public Controller(TilitiliMinecraftAdapter minecraftAdapter) {
		Spark.post("/v1/chat/", (request, response) -> {
			String playerName = request.queryParams("playerName");
			String command = request.body();
			return minecraftAdapter.exec(playerName, command);
		});
	}
}
