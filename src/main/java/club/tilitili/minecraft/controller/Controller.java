package club.tilitili.minecraft.controller;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import spark.Spark;

public class Controller {
	static {
		Spark.port(8080);
	}

	public Controller(TilitiliMinecraftAdapter minecraftAdapter) {
		Spark.post("/v1/chat/", (request, response) -> {
			String serverName = request.queryParams("serverName");
			String command = request.body();
			return minecraftAdapter.exec(serverName, command);
		});
	}
}
