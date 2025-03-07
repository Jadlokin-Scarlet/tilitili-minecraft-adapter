package club.tilitili.minecraft.component;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import club.tilitili.minecraft.util.ConfigLogger;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.types.InheritanceNode;

import java.util.UUID;

public class LuckpermHandle {
	private final TilitiliMinecraftAdapter plugin;
	private final ConfigLogger logger;
	private final String whitelistGroup;

	private LuckPerms luckPerms;

	public LuckpermHandle(TilitiliMinecraftAdapter plugin) {
		this.whitelistGroup = plugin.getConfig().getWhitelistGroup();
		this.plugin = plugin;
		this.logger = plugin.getLogger();
		this.loadLuckperm();
	}

	public void loadLuckperm() {
		if (plugin.getConfig().isLuckpermEnable()) {
			this.luckPerms = LuckPermsProvider.get();
		}
	}

	public boolean addWhitelist(UUID uuid) {
		if (this.whitelistGroup == null) {
			logger.warn("whitelistGroup 白名单分组名未配置，加白失败");
			return false;
		}
		User user = luckPerms.getUserManager().loadUser(uuid).join();
		InheritanceNode parentNode = InheritanceNode.builder(this.whitelistGroup).build();
//		user.data().clear(node -> node instanceof InheritanceNode);
		user.data().add(parentNode);
		luckPerms.getUserManager().saveUser(user);
		return true;
	}


}
