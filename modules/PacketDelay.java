package autismdevelopment.exploitaddon.modules;

import autismdevelopment.exploitaddon.Addon;
import autismdevelopment.exploitaddon.utils.IModuleCredits;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.Set;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.settings.PacketListSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.network.PacketUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.packet.Packet;

public class PacketDelay extends Module {
    private final SettingGroup sgGeneral;
    private final Setting<Set<Class<? extends Packet<?>>>> c2sPackets;
    private final Queue<Packet<?>> delayedPackets;

    public PacketDelay() {
        super(Addon.AutismInc_Exploits, "packet-delay", "Allows you to delay certain packets.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.c2sPackets = this.sgGeneral.add(new PacketListSetting.Builder()
            .name("C2S-packets")
            .description("Client-to-server packets to delay.")
            .filter(packetClass -> PacketUtils.getC2SPackets().contains(packetClass))
            .build());
        this.delayedPackets = new ArrayDeque<>();
        ((IModuleCredits) this).setCredits("numberz");
    }

    @Override
    public void onDeactivate() {
        // When disabled, flush all queued packets to the server
        if (this.mc.getNetworkHandler() == null) {
            this.delayedPackets.clear();
            return;
        }
        while (!this.delayedPackets.isEmpty()) {
            Packet<?> packet = this.delayedPackets.poll();
            this.mc.getNetworkHandler().getConnection().send(packet);
        }
    }

    @EventHandler(priority = 201)
    private void onSendPacket(PacketEvent.Send event) {
        // If this packet type is in the delay list, queue it instead of sending
        if (this.c2sPackets.get().contains(event.packet.getClass())) {
            this.delayedPackets.add(event.packet);
            event.cancel();
        }
    }
}
