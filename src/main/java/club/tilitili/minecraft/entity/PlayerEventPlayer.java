package club.tilitili.minecraft.entity;

import com.velocitypowered.api.proxy.Player;

import java.util.UUID;

public class PlayerEventPlayer extends BaseDTO {
	private Boolean op;
	private UUID uuid;
	private String displayName;
	private Boolean banned;
	private Boolean bannedTest;

	public PlayerEventPlayer(Player player) {
		this.displayName = player.getUsername();
		this.uuid = player.getUniqueId();
		this.banned = false;
		this.bannedTest = player.hasPermission("minecraft.command.ban");
		this.op = player.hasPermission("minecraft.command.op");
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

	public boolean isOp() {
		return op;
	}

	public PlayerEventPlayer setOp(boolean op) {
		this.op = op;
		return this;
	}

	public Boolean getBannedTest() {
		return bannedTest;
	}

	public PlayerEventPlayer setBannedTest(Boolean bannedTest) {
		this.bannedTest = bannedTest;
		return this;
	}
}
