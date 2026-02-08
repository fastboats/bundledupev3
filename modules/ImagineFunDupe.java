package autismdevelopment.exploitaddon.modules;

import autismdevelopment.exploitaddon.Addon;
import autismdevelopment.exploitaddon.utils.IModuleCredits;
import meteordevelopment.meteorclient.systems.modules.Module;

public class ImagineFunDupe extends Module {
    public ImagineFunDupe() {
        super(Addon.AutismInc_Exploits, "imaginefun-dupe", "Adds buttons to the 9x1 GUI that automatically does the ImagineFun dupe.");
        ((IModuleCredits) this).setCredits("cw1");
    }
}
