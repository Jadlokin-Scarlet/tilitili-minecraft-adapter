package club.tilitili.minecraft.controller;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import spark.Spark;

public class Controller {
	static {
		Spark.port(25565);
	}

	public Controller(TilitiliMinecraftAdapter minecraftAdapter) {
		Spark.post("/v1/chat/", (request, response) -> {
			String serverName = request.params("serverName");
			String command = request.body();
			return minecraftAdapter.exec(serverName, command);
		});
	}
}
