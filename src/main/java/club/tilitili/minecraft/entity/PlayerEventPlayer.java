package club.tilitili.minecraft.entity;

import com.velocitypowered.api.proxy.Player;

import java.util.UUID;

public class PlayerEventPlayer extends BaseDTO {
	private UUID uuid;
	private String displayName;
	private Boolean banned;

	public PlayerEventPlayer(Player player) {
		this.displayName = player.getUsername();
		this.uuid = player.getUniqueId();
		this.banned = false;
	}

	public UUID getUuid() {
		return uuid;
	}

	public PlayerEventPlayer setUuid(UUID uuid) {
		this.uuid = uuid;
		return this;
	}

	public String getDisplayName() {
		return displayName;
	}

	public PlayerEventPlayer setDisplayName(String displayName) {
		this.displayName = displayName;
		return this;
	}

	public Boolean getBanned() {
		return banned;
	}

	public PlayerEventPlayer setBanned(Boolean banned) {
		this.banned = banned;
		return this;
	}
}
