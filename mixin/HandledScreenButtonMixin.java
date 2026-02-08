package autismdevelopment.exploitaddon.mixin;

import autismdevelopment.exploitaddon.modules.CMILibDupe;
import autismdevelopment.exploitaddon.modules.ImagineFunDupe;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Items;
import net.minecraft.math.BlockPos;
import net.minecraft.math.Direction;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenButtonMixin extends Screen {
    @Shadow
    protected int backgroundWidth;  // field_2776 = typically 176

    @Shadow
    protected int x;  // field_2800 = left edge x position

    protected HandledScreenButtonMixin(Text title) {
        super(title);
    }

    // Injects dupe buttons into container GUIs when the respective modules are active
    @Inject(at = @At("TAIL"), method = "init")
    public void init(CallbackInfo ci) {
        CMILibDupe cmilibModule = Modules.get().get(CMILibDupe.class);
        ImagineFunDupe imaginefunModule = Modules.get().get(ImagineFunDupe.class);
        int rightEdge = this.backgroundWidth + 176;
        int buttonX = rightEdge - 100;
        int buttonY = this.x - 22;

        // CMILib Dupe: sends a SWAP click + block break action
        if (cmilibModule != null && cmilibModule.isActive()) {
            addDrawableChild(ButtonWidget.builder(
                Text.of("CMILib Dupe"),
                button -> {
                    // Swap the configured slot with slot 40 (offhand)
                    MeteorClient.mc.interactionManager.clickSlot(
                        MeteorClient.mc.player.currentScreenHandler.syncId,
                        cmilibModule.getSlot(), 40,
                        SlotActionType.SWAP, MeteorClient.mc.player);
                    // Send a block break action at origin facing up
                    MeteorClient.mc.player.networkHandler.sendPacket(
                        new PlayerActionC2SPacket(
                            PlayerActionC2SPacket.Action.START_DESTROY_BLOCK,
                            BlockPos.ORIGIN, Direction.UP));
                }
            ).position(buttonX, buttonY).size(100, 20).build());
        }

        // ImagineFun Dupe: only on 9x1 GenericContainerScreens (1-row containers)
        if (imaginefunModule != null && imaginefunModule.isActive() && (this instanceof GenericContainerScreen)) {
            GenericContainerScreen genericScreen = (GenericContainerScreen) this;
            GenericContainerScreenHandler handler = genericScreen.getScreenHandler();

            // Only activate on 1-row containers (9 slots = 1 row)
            if (handler.getRows() != 1) return;

            addDrawableChild(ButtonWidget.builder(
                Text.of("ImagineFun Dupe"),
                button -> {
                    // Click on slot 2 if slot 1 is a barrier (skip), else slot 1
                    int targetSlot = handler.getSlots().get(1).getStack().getItem() == Items.BARRIER ? 2 : 1;
                    MeteorClient.mc.interactionManager.clickSlot(
                        handler.syncId, targetSlot, 0,
                        SlotActionType.PICKUP, MeteorClient.mc.player);
                    // Close the screen and run the sell command
                    MeteorClient.mc.player.networkHandler.sendPacket(
                        new CloseHandledScreenC2SPacket(handler.syncId));
                    MeteorClient.mc.player.networkHandler.sendPacket(
                        new ChatMessageC2SPacket("ah sell 500000"));
                }
            ).position(buttonX, buttonY).size(100, 20).build());
        }
    }
}
