package autismdevelopment.exploitaddon.modules;

import autismdevelopment.exploitaddon.Addon;
import autismdevelopment.exploitaddon.utils.IModuleCredits;
import meteordevelopment.meteorclient.systems.modules.Module;

public class LoverFellaDupe extends Module {
    public LoverFellaDupe() {
        super(Addon.AutismInc_Exploits, "lf-dupe", "Adds buttons to the sign GUI that automatically does the loverfella dupe.");
        ((IModuleCredits) this).setCredits("numberz");
    }
}
