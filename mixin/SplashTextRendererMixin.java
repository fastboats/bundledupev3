package autismdevelopment.exploitaddon.mixin;

import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Replaces the random splash text on the title screen with "Happy Exploiting!"
@Mixin(SplashTextRenderer.class)
public abstract class SplashTextRendererMixin {
    @Mutable
    @Shadow
    @Final
    private Text splashText;

    @Inject(method = "render", at = @At("TAIL"))
    void onRender(CallbackInfo ci) {
        this.splashText = Text.literal("Happy Exploiting!");
    }
}
