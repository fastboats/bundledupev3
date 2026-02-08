package autismdevelopment.exploitaddon.mixin.accessor;

import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.client.network.ServerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// Provides access to the private serverInfo field in ClientCommonNetworkHandler
@Mixin(ClientCommonNetworkHandler.class)
public interface ClientCommonNetworkHandlerAccessor {
    @Accessor("serverInfo")
    ServerInfo getServerInfo();
}
