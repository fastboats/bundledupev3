package autismdevelopment.exploitaddon.modules;

import autismdevelopment.exploitaddon.Addon;
import autismdevelopment.exploitaddon.utils.IModuleCredits;
import meteordevelopment.meteorclient.systems.modules.Module;

public class AxTradeDupe extends Module {
    public AxTradeDupe() {
        super(Addon.AutismInc_Exploits, "axtrade-dupe", "Adds a button to the sign GUI that automatically does the axtrade dupe.");
        ((IModuleCredits) this).setCredits("cw1");
    }
}
