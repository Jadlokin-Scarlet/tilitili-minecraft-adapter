package club.tilitili.minecraft.entity;

public class PlayerEvent extends BaseDTO {
	private String playerName;
	private String message;
	private String eventType;
	private PlayerEventPlayer player;
	private String serverName;

	public String getPlayerName() {
		return playerName;
	}

	public PlayerEvent setPlayerName(String playerName) {
		this.playerName = playerName;
		return this;
	}

	public String getMessage() {
		return message;
	}

	public PlayerEvent setMessage(String message) {
		this.message = message;
		return this;
	}

	public String getEventType() {
		return eventType;
	}

	public PlayerEvent setEventType(String eventType) {
		this.eventType = eventType;
		return this;
	}

	public PlayerEventPlayer getPlayer() {
		return player;
	}

	public PlayerEvent setPlayer(PlayerEventPlayer player) {
		this.player = player;
		return this;
	}

	public String getServerName() {
		return serverName;
	}

	public PlayerEvent setServerName(String serverName) {
		this.serverName = serverName;
		return this;
	}
}
