package autismdevelopment.exploitaddon;

import autismdevelopment.exploitaddon.commands.ClickSlot;
import autismdevelopment.exploitaddon.commands.GetVersionCommand;
import autismdevelopment.exploitaddon.commands.KickCommand;
import autismdevelopment.exploitaddon.hud.AutismHUD;
import autismdevelopment.exploitaddon.modules.AxTradeDupe;
import autismdevelopment.exploitaddon.modules.BundleDupeV3;
import autismdevelopment.exploitaddon.modules.CMILibDupe;
import autismdevelopment.exploitaddon.modules.ImagineFunDupe;
import autismdevelopment.exploitaddon.modules.LoverFellaDupe;
import autismdevelopment.exploitaddon.modules.PacketDelay;
import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.commands.Commands;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import org.slf4j.Logger;

public class Addon extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();
    public static final Category AutismInc_Exploits = new Category("Autism Inc Exploits");
    public static final HudGroup HUD_GROUP = new HudGroup("Example");
    public static final ModMetadata MODMETADATA = FabricLoader.getInstance()
        .getModContainer("exploit-addon-public").orElseThrow().getMetadata();

    @Override
    public void onInitialize() {
        LOG.info("Initializing Meteor Exploits Addon");

        // Register modules
        Modules.get().add(new PacketDelay());
        Modules.get().add(new AxTradeDupe());
        Modules.get().add(new LoverFellaDupe());
        Modules.get().add(new CMILibDupe());
        Modules.get().add(new ImagineFunDupe());
        Modules.get().add(new BundleDupeV3());

        // Register commands
        Commands.add(new ClickSlot());
        Commands.add(new KickCommand());
        Commands.add(new GetVersionCommand());

        // Register HUD elements
        Hud.get().register(AutismHUD.INFO);
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(AutismInc_Exploits);
    }

    @Override
    public String getPackage() {
        return "autismdevelopment.exploitaddon";
    }
}
