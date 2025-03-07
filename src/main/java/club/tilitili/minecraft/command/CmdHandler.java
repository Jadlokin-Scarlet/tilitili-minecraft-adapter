package club.tilitili.minecraft.command;

import club.tilitili.minecraft.TilitiliMinecraftAdapter;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class CmdHandler implements SimpleCommand {
	private final TilitiliMinecraftAdapter plugin;

	public CmdHandler(TilitiliMinecraftAdapter plugin) {
		this.plugin = plugin;
	}

	@Override
	public void execute(final Invocation invocation) {
		CommandSource source = invocation.source();
		// Get the arguments after the command alias
		plugin.reload();
		source.sendMessage(Component.text("reload!", NamedTextColor.AQUA));
	}
}
