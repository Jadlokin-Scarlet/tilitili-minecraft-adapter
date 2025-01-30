package club.tilitili.minecraft.command;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import com.mojang.brigadier.context.CommandContext;
import com.velocitypowered.api.command.CommandSource;
import net.kyori.adventure.text.Component;

public class CmdHandler {
	private final TilitiliMinecraftAdapter plugin;

	public CmdHandler(TilitiliMinecraftAdapter plugin) {
		this.plugin = plugin;
	}

	public int reload(CommandContext<CommandSource> commandSourceCommandContext) {
		plugin.reload();
		commandSourceCommandContext.getSource().sendMessage(Component.text("reload end"));
		return 1;
	}
}
