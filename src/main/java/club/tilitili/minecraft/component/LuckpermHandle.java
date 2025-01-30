package club.tilitili.minecraft.component;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.types.InheritanceNode;
import org.slf4j.Logger;

import java.util.UUID;

public class LuckpermHandle {
	private final LuckPerms luckPerms;
	private final String whitelistGroup;
	private final Logger logger;

	public LuckpermHandle(TilitiliMinecraftAdapter plugin) {
		this.logger = plugin.getLogger();
		this.luckPerms = LuckPermsProvider.get();
		this.whitelistGroup = plugin.getConfig().getWhitelistGroup();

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
