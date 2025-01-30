package club.tilitili.minecraft.component;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.types.InheritanceNode;
import org.slf4j.Logger;

import java.util.UUID;

public class LuckpermHandle {
	private final TilitiliMinecraftAdapter plugin;
	private final String whitelistGroup;
	private final Logger logger;

	private LuckPerms luckPerms;

	public LuckpermHandle(TilitiliMinecraftAdapter plugin) {
		this.logger = plugin.getLogger();
		this.whitelistGroup = plugin.getConfig().getWhitelistGroup();
		this.plugin = plugin;
		this.loadLuckperm();
	}

	public void loadLuckperm() {
		if (plugin.getConfig().isLuckpermEnable()) {
			this.luckPerms = LuckPermsProvider.get();
		}
	}

	public boolean addWhitelist(UUID uuid) {
		if (this.whitelistGroup == null) {
			logger.info("whitelistGroup 白名单分组名未配置，加白失败");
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
