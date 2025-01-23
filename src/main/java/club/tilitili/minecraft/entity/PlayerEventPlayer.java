package club.tilitili.minecraft.entity;

import java.util.UUID;

public class PlayerEventPlayer extends BaseDTO {
	private UUID uuid;
	private String displayName;
	private Boolean banned;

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
