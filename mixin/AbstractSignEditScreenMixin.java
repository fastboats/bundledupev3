package autismdevelopment.exploitaddon.mixin;

import autismdevelopment.exploitaddon.modules.AxTradeDupe;
import autismdevelopment.exploitaddon.modules.LoverFellaDupe;
import java.util.LinkedList;
import java.util.Queue;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.math.BlockPos;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSignC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenMixin extends Screen {
    @Unique
    private final Queue<Packet<?>> dupePackets;

    @Shadow
    @Final
    protected SignBlockEntity signBlockEntity;

    protected AbstractSignEditScreenMixin(Text title) {
        super(title);
        this.dupePackets = new LinkedList<>();
    }

    // Injects a dupe button into the sign edit screen when AxTrade or LoverFella module is active
    @Inject(at = @At("TAIL"), method = "init")
    public void init(CallbackInfo ci) {
        if (Modules.get().isActive(AxTradeDupe.class) || Modules.get().isActive(LoverFellaDupe.class)) {
            int doneButtonX = (this.width / 2) - 100;
            int doneButtonY = (this.height / 4) + 144;
            boolean isAxTrade = Modules.get().isActive(AxTradeDupe.class);

            addDrawableChild(ButtonWidget.builder(
                Text.of(isAxTrade ? "AxTrade Dupe" : "Loverfella Dupe"),
                button -> {
                    // Get the sign's position (or origin if null)
                    BlockPos pos = this.signBlockEntity.getPos() != null
                        ? this.signBlockEntity.getPos()
                        : BlockPos.ORIGIN;

                    // Send a sign update with exploit text, then a follow-up packet
                    Packet<?> signPacket = new UpdateSignC2SPacket(
                        pos, true,
                        isAxTrade ? "1" : "1e", "", "", "");
                    this.dupePackets.add(signPacket);
                    this.dupePackets.add(isAxTrade
                        ? new ChatMessageC2SPacket("a")       // AxTrade: send chat "a"
                        : new CloseHandledScreenC2SPacket(0)); // LoverFella: close screen

                    // Flush all queued packets
                    while (!this.dupePackets.isEmpty()) {
                        Packet<?> packet = this.dupePackets.poll();
                        MeteorClient.mc.getNetworkHandler().sendPacket(packet);
                    }
                }
            ).position(doneButtonX, doneButtonY + 24).size(200, 20).build());
        }
    }
}
