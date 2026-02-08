package autismdevelopment.exploitaddon.mixin;

import java.util.List;
import meteordevelopment.meteorclient.systems.macros.Macro;
import meteordevelopment.meteorclient.utils.misc.MeteorStarscript;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import org.meteordev.starscript.Script;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Replaces Meteor's default macro execution with a version that supports wait() delays.
// This allows macros to include lines like "wait(1000)" to pause for 1 second between messages.
@Mixin(value = Macro.class, remap = false)
public class MacroMixin {
    @Shadow(remap = false)
    @Final
    private List<Script> scripts;

    @Shadow(remap = false)
    private boolean dirty;

    @Inject(method = "onAction()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void onAction(CallbackInfoReturnable<Boolean> cir) {
        Macro self = (Macro) (Object) this;

        // Recompile scripts if macro messages were edited
        if (this.dirty) {
            this.scripts.clear();
            for (String message : (List<String>) self.messages.get()) {
                Script script = MeteorStarscript.compile(message);
                if (script != null) {
                    this.scripts.add(script);
                }
            }
            this.dirty = false;
        }

        // Run on a separate thread so wait() calls don't freeze the game
        new Thread(() -> {
            try {
                for (Script script : this.scripts) {
                    String message = MeteorStarscript.run(script);
                    if (message != null) {
                        // Special syntax: "wait(1000)" pauses for 1000ms
                        if (message.startsWith("wait(") && message.endsWith(")")) {
                            int waitTime = Integer.parseInt(message.substring(5, message.length() - 1));
                            Thread.sleep(waitTime);
                        } else {
                            ChatUtils.sendPlayerMsg(message, false);
                        }
                    }
                }
            } catch (InterruptedException | NumberFormatException e) {
                e.printStackTrace();
            }
        }).start();

        cir.setReturnValue(true);
    }
}
