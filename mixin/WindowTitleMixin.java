package autismdevelopment.exploitaddon.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// Changes the window title from "Minecraft <version>" to "Exploit Addon"
@Mixin(MinecraftClient.class)
public abstract class WindowTitleMixin {
    @ModifyVariable(method = "updateWindowTitle", at = @At("STORE"), ordinal = 0)
    private StringBuilder changeTitle(StringBuilder original) {
        return new StringBuilder("Exploit Addon");
    }
}
