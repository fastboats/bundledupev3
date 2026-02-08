package autismdevelopment.exploitaddon.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.command.CommandSource;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.util.crash.CrashException;

public class KickCommand extends Command {
    public KickCommand() {
        super("kick", "Kick or disconnect yourself from the server", new String[]{"disconnect", "quit"});
    }

    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        // .kick disconnect — cleanly disconnect with a message
        builder.then(literal("disconnect").executes(ctx -> {
            mc.player.networkHandler.onDisconnect(
                new DisconnectS2CPacket(Text.literal("Disconnected via .kick command")));
            return 1;
        }));

        // .kick hurt — send a self-attack packet (server rejects it and kicks)
        builder.then(literal("hurt").executes(ctx -> {
            mc.player.networkHandler.sendPacket(
                PlayerInteractEntityC2SPacket.attack(mc.player, mc.player.isSneaking()));
            return 1;
        }));

        // .kick chat — send malformed chat message with invalid formatting codes
        builder.then(literal("chat").executes(ctx -> {
            ChatUtils.sendPlayerMsg("\u00a70\u00a71\u00a7");
            return 1;
        }));

        // .kick crash — trigger a crash exception
        builder.then(literal("crash").executes(ctx -> {
            CrashException.create();
            return 1;
        }));
    }
}
