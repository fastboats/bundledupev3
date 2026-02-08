package autismdevelopment.exploitaddon.mixin;

import autismdevelopment.exploitaddon.mixin.accessor.ClientCommonNetworkHandlerAccessor;
import autismdevelopment.exploitaddon.utils.ServerVersionHolder;
import java.util.Objects;
import net.minecraft.client.network.ClientConfigurationNetworkHandler;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.network.packet.s2c.config.SelectKnownPacksS2CPacket;
import net.minecraft.resource.KnownPack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConfigurationNetworkHandler.class)
public abstract class ClientConfigurationNetworkHandlerMixin {

    // Intercepts the "select known packs" packet during server configuration phase
    // to extract the server's Minecraft version from the "core" data pack
    @Inject(method = "onSelectKnownPacks", at = @At("HEAD"))
    private void onSelectKnownPacks(SelectKnownPacksS2CPacket packet, CallbackInfo ci) {
        ServerInfo serverInfo = ((ClientCommonNetworkHandlerAccessor) this).getServerInfo();
        String server = (serverInfo != null) ? serverInfo.name : "nil";

        for (KnownPack knownPack : packet.knownPacks()) {
            System.out.println("Found known pack: " + knownPack);
            if (knownPack.isVanilla() && Objects.equals(knownPack.namespace(), "core")) {
                System.out.println("Got version: " + knownPack.version() + " server: " + server);
                ServerVersionHolder.version = knownPack.version();
                ServerVersionHolder.server = server;
            }
        }
    }
}
