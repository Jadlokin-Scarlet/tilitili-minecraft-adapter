package club.tilitili.minecraft.component;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import club.tilitili.minecraft.util.ConfigLogger;
import com.velocitypowered.api.proxy.Player;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.types.InheritanceNode;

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

	public boolean addWhitelist(Player player) {
		if (this.whitelistGroup == null) {
			logger.warn("whitelistGroup 白名单分组名未配置，加白失败");
			return false;
		}
		User user = luckPerms.getPlayerAdapter(Player.class).getUser(player);
//		if (user == null) {
//			logger.warn("未查找到玩家，请检查输入或玩家可能不在线");
//			return false;
//		}
		logger.debug("node list {}", user.getPrimaryGroup());
		logger.debug("node list {}", user.data());
		logger.debug("node list {}", user.getNodes());
		luckPerms.getGroupManager().loadAllGroups();
		luckPerms.getGroupManager().getLoadedGroups().forEach(group -> {
			logger.debug("group list {}", group.getName());
		});
		Group whiteGroup = luckPerms.getGroupManager().getGroup(this.whitelistGroup);
		if (whiteGroup == null) {
			logger.warn("未查找到组{}，请检查配置", this.whitelistGroup);
			return false;
		}
		InheritanceNode parentNode = InheritanceNode.builder(this.whitelistGroup).build();
		user.data().clear(node -> node instanceof InheritanceNode);
		user.data().add(parentNode);
//		user.data().add(Node.builder(this.whitelistGroup).build());
		luckPerms.getUserManager().saveUser(user);
		return true;
	}


}
