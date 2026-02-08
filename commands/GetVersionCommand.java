package autismdevelopment.exploitaddon.commands;

import autismdevelopment.exploitaddon.utils.ServerVersionHolder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import net.minecraft.command.CommandSource;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class GetVersionCommand extends Command {
    public GetVersionCommand() {
        super("ver", "Gets the Version of the server ur currently connected to.", new String[0]);
    }

    // Displays: "Current Server Version: <version> (<server name>)"
    // The version text is gold, clickable (copies to clipboard), and shows a hover tooltip
    // The server name is shown in gray
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(context -> {
            String version = ServerVersionHolder.version;
            String server = ServerVersionHolder.server;

            info(Text.literal("Current Server Version: ")
                .append(Text.literal(version)
                    .setStyle(Style.EMPTY
                        .withColor(Formatting.GOLD)
                        .withClickEvent(new ClickEvent.CopyToClipboard(version))
                        .withHoverEvent(new HoverEvent.ShowText(Text.literal("Click to Copy")))))
                .append(Text.literal(" (" + server + ")")
                    .setStyle(Style.EMPTY.withColor(Formatting.GRAY))));
            return 1;
        });
    }
}
