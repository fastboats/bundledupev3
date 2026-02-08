package autismdevelopment.exploitaddon.mixin;

import net.minecraft.client.gui.screen.ReconfiguringScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Ensures the disconnect button is always enabled on the reconfiguring screen
// (Vanilla Minecraft disables it during server reconfiguration)
@Mixin(ReconfiguringScreen.class)
public class ReconfiguringScreenMixin {
    @Shadow
    private ButtonWidget disconnectButton;

    @Inject(method = "init", at = @At("TAIL"))
    private void enableButton(CallbackInfo ci) {
        if (this.disconnectButton != null) {
            this.disconnectButton.active = true;
        }
    }
}
