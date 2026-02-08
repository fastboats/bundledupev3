package autismdevelopment.exploitaddon.mixin;

import autismdevelopment.exploitaddon.utils.AutismLogoDrawer;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.LogoDrawer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Replaces the Minecraft logo on the title screen with a custom "Autism Inc." logo
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Mutable
    @Shadow
    @Final
    private LogoDrawer logoDrawer;

    @Inject(method = "<init>(ZLnet/minecraft/client/gui/LogoDrawer;)V", at = @At("TAIL"))
    private void afterInit(CallbackInfo ci) {
        this.logoDrawer = new AutismLogoDrawer(false);
    }
}
