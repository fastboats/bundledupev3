package autismdevelopment.exploitaddon.modules;

import autismdevelopment.exploitaddon.Addon;
import autismdevelopment.exploitaddon.utils.IModuleCredits;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;

public class CMILibDupe extends Module {
    private final SettingGroup sgGeneral;
    private final Setting<Integer> slot;

    public CMILibDupe() {
        super(Addon.AutismInc_Exploits, "CMILib-dupe", "Adds a button to the Container GUIs that automatically does the CMILib dupe.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.slot = this.sgGeneral.add(new IntSetting.Builder()
            .name("slot")
            .description("slot to swap to")
            .min(1).sliderRange(1, 89).defaultValue(40)
            .build());
        ((IModuleCredits) this).setCredits("gusci, numberz, doggo");
    }

    public int getSlot() {
        return this.slot.get();
    }
}
