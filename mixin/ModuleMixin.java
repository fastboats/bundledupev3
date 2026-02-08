package autismdevelopment.exploitaddon.mixin;

import autismdevelopment.exploitaddon.utils.IModuleCredits;
import meteordevelopment.meteorclient.systems.modules.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

// Adds a "credits" field to every Meteor Module so addon modules can display author info
@Mixin(value = Module.class, remap = false)
public abstract class ModuleMixin implements IModuleCredits {
    @Unique
    private String credits = null;

    @Override
    public String getCredits() {
        return this.credits;
    }

    @Override
    public void setCredits(String credits) {
        this.credits = credits;
    }
}
