package autismdevelopment.exploitaddon.modules;

import autismdevelopment.exploitaddon.Addon;
import autismdevelopment.exploitaddon.utils.IModuleCredits;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.vehicle.BoatEntity;          // class_7264
import net.minecraft.entity.vehicle.ChestBoatEntity;      // class_10257 (1.21 split)
import net.minecraft.entity.vehicle.StorageMinecartEntity; // class_1694
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;  // class_2824
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;    // class_2886
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;            // class_2846
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;             // class_2827
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;         // class_2848
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;             // class_2813
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;        // class_2803
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;    // class_2868
import net.minecraft.util.Hand;                  // class_1268
import net.minecraft.util.hit.HitResult;         // class_239
import net.minecraft.util.hit.EntityHitResult;   // class_3966
import net.minecraft.item.ItemStack;             // class_10938
import net.minecraft.screen.slot.SlotActionType; // class_1713
import net.minecraft.client.option.ChatVisibility;        // class_1659
import net.minecraft.client.option.ParticlesMode;         // class_4066
import net.minecraft.network.packet.c2s.common.SyncedClientOptions; // class_8791

public class BundleDupeV3 extends Module {
    private final SettingGroup sgDupe;
    private final SettingGroup sgLag;
    private final Setting<DupeMethod> dupeMethod;
    private final Setting<Integer> timeoutSeconds;
    private final Setting<Integer> interactDelayMillis;
    private final Setting<KickMethod> kickMethod;
    private final Setting<String> customKickCommand;
    private final Setting<LagMethod> lagMethod;
    private final Setting<String> customLagCommand;
    private final Setting<Integer> boatNbtPackets;
    private final Setting<Integer> entityNbtPackets;
    private final Setting<Integer> clickslotPackets;
    private boolean cancelKeepAlive;
    private boolean dupeActivated;
    private boolean waitingForKeepAlive;
    private final ScheduledExecutorService scheduler;

    public enum DupeMethod {
        Timeout,
        Kick
    }

    public enum KickMethod {
        HURT,
        CLIENTSETTINGS,
        UPDATESLOT,
        CUSTOM
    }

    public enum LagMethod {
        Custom,
        BoatNBT,
        Clickslot,
        EntityNBT
    }

    public BundleDupeV3() {
        super(Addon.AutismInc_Exploits, "bundle-dupe-v3", "The only real Bundle Dupe V3 (a.k.a Netty Lag Dupe) When Bundle Dupe V4??");
        this.sgDupe = this.settings.createGroup("Dupe Method");
        this.sgLag = this.settings.createGroup("Lag Method");

        this.dupeMethod = this.sgDupe.add(new EnumSetting.Builder<DupeMethod>()
            .name("Dupe-method")
            .description("Method to dupe.")
            .defaultValue(DupeMethod.Kick)
            .build());

        this.timeoutSeconds = this.sgDupe.add(new IntSetting.Builder()
            .name("timeout-seconds")
            .description("Seconds to wait before timeout kick.")
            .defaultValue(30)
            .min(1).max(120).sliderMax(120)
            .visible(() -> this.dupeMethod.get() == DupeMethod.Timeout)
            .build());

        this.interactDelayMillis = this.sgDupe.add(new IntSetting.Builder()
            .name("interact-delay-(ms)")
            .description("The delay to wait before interacting with the bundle in milliseconds.")
            .defaultValue(650)
            .min(0).sliderMax(1000)
            .visible(() -> this.dupeMethod.get() == DupeMethod.Timeout)
            .build());

        this.kickMethod = this.sgDupe.add(new EnumSetting.Builder<KickMethod>()
            .name("kick-method")
            .description("Method to kick urself from the server.")
            .defaultValue(KickMethod.HURT)
            .visible(() -> this.dupeMethod.get() == DupeMethod.Kick)
            .build());

        this.customKickCommand = this.sgDupe.add(new StringSetting.Builder()
            .name("custom-kick-command")
            .description("Custom Meteor command to execute for kicking (e.g., .kick hurt).")
            .defaultValue(".kick hurt")
            .visible(() -> this.dupeMethod.get() == DupeMethod.Kick && this.kickMethod.get() == KickMethod.CUSTOM)
            .build());

        this.lagMethod = this.sgLag.add(new EnumSetting.Builder<LagMethod>()
            .name("lag-method")
            .description("Method to create lag for the dupe.")
            .defaultValue(LagMethod.Clickslot)
            .build());

        this.customLagCommand = this.sgLag.add(new StringSetting.Builder()
            .name("custom-lag-command")
            .description("Custom Meteor command to execute for lag.")
            .defaultValue(".t custom-lag-module")
            .visible(() -> this.lagMethod.get() == LagMethod.Custom)
            .build());

        this.boatNbtPackets = this.sgLag.add(new IntSetting.Builder()
            .name("boat-nbt-packets")
            .description("Amount of ClientCommand packets to send for boat NBT lag.")
            .defaultValue(200)
            .min(1).sliderMax(1000)
            .visible(() -> this.lagMethod.get() == LagMethod.BoatNBT)
            .build());

        this.entityNbtPackets = this.sgLag.add(new IntSetting.Builder()
            .name("entity-nbt-packets")
            .description("Amount of InteractEntity packets to send for Entity NBT lag.")
            .defaultValue(200)
            .min(1).sliderMax(1000)
            .visible(() -> this.lagMethod.get() == LagMethod.EntityNBT)
            .build());

        this.clickslotPackets = this.sgLag.add(new IntSetting.Builder()
            .name("clickslot-lag-packets (NBT Book in INV)")
            .description("Amount of Clickslot Lag packets to send. (Needs NBT Book in Inv)")
            .defaultValue(200)
            .min(1).sliderMax(1000)
            .visible(() -> this.lagMethod.get() == LagMethod.Clickslot)
            .build());

        this.cancelKeepAlive = false;
        this.dupeActivated = false;
        this.waitingForKeepAlive = false;
        this.scheduler = Executors.newScheduledThreadPool(1);
        ((IModuleCredits) this).setCredits("numernuts, numberz");
    }

    @Override
    public void onActivate() {
        // Validate vehicle requirement for BoatNBT lag method
        if (this.lagMethod.get() == LagMethod.BoatNBT) {
            if (this.mc.player == null) return;
            Entity vehicle = this.mc.player.getVehicle();
            boolean isValidVehicle = (vehicle instanceof BoatEntity)
                || (vehicle instanceof ChestBoatEntity)
                || (vehicle instanceof StorageMinecartEntity);
            if (!isValidVehicle) {
                error("You must be sitting in a Chest Boat or Minecart with Chest for this Lag Method!");
                toggle();
                return;
            }
        }

        // Validate crosshair target for EntityNBT lag method
        if (this.lagMethod.get() == LagMethod.EntityNBT) {
            if (this.mc.crosshairTarget == null || this.mc.crosshairTarget.getType() != HitResult.Type.ENTITY) {
                error("You must be looking at a Chest Boat or Minecart with Chest for this Lag Method!");
                toggle();
                return;
            }
            Entity target = ((EntityHitResult) this.mc.crosshairTarget).getEntity();
            boolean isValidTarget = (target instanceof BoatEntity)
                || (target instanceof ChestBoatEntity)
                || (target instanceof StorageMinecartEntity);
            if (!isValidTarget) {
                error("Target is not a Chest Boat or Minecart with Chest!");
                toggle();
                return;
            }
        }

        this.dupeActivated = true;
        switch (this.dupeMethod.get()) {
            case Timeout:
                executeTimeoutDupe();
                break;
            case Kick:
                executeKickDupe();
                break;
        }
    }

    @Override
    public void onDeactivate() {
        this.cancelKeepAlive = false;
        this.dupeActivated = false;
        this.waitingForKeepAlive = false;
    }

    @EventHandler
    private void onGameLeft(GameLeftEvent event) {
        toggle();
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        // Cancel all player movement packets while dupe is active
        if (this.dupeActivated && (event.packet instanceof PlayerMoveC2SPacket)) {
            event.cancel();
        }

        // Handle KeepAlive packets for the timeout method
        if (event.packet instanceof KeepAliveC2SPacket) {
            if (this.waitingForKeepAlive) {
                // First KeepAlive after activation — let it through, then start the timer
                this.waitingForKeepAlive = false;
                this.cancelKeepAlive = true;
                ChatUtils.info("KeepAlive sent - Starting timeout countdown for " + this.timeoutSeconds.get() + " seconds...");

                this.scheduler.schedule(() -> {
                    if (isActive()) {
                        this.scheduler.schedule(() -> {
                            sendInteractItem();
                            executeLagMethod();
                            ChatUtils.info("Timeout Dupe executed!");
                            toggle();
                        }, this.interactDelayMillis.get(), TimeUnit.MILLISECONDS);
                    }
                }, this.timeoutSeconds.get(), TimeUnit.SECONDS);
                return;
            }
            // Block all subsequent KeepAlive packets so the server thinks we timed out
            if (this.cancelKeepAlive) {
                event.cancel();
            }
        }
    }

    private void executeTimeoutDupe() {
        ChatUtils.info("Timeout Dupe activated - Waiting for next KeepAlive packet...");
        this.waitingForKeepAlive = true;
    }

    private void executeKickDupe() {
        ChatUtils.info("Executing Kick Dupe...");
        executeLagMethod();
        sendInteractItem();

        // Kick ourselves from the server using the chosen method
        switch (this.kickMethod.get()) {
            case HURT:
                // Send a fake damage packet for our own player
                this.mc.getNetworkHandler().sendPacket(
                    PlayerInteractEntityC2SPacket.attack(this.mc.player, false));
                break;
            case CLIENTSETTINGS:
                // Send invalid client settings (viewDistance = -2) to trigger a kick
                SyncedClientOptions badSettings = new SyncedClientOptions(
                    this.mc.options.language,
                    -2,  // invalid view distance
                    ChatVisibility.FULL,
                    this.mc.options.getChatColors().getValue(),
                    127,  // all skin parts
                    this.mc.options.getMainArm().getValue(),
                    false, false,
                    this.mc.options.getParticles().getValue()
                );
                this.mc.getNetworkHandler().sendPacket(new ClientSettingsC2SPacket(badSettings));
                break;
            case UPDATESLOT:
                // Send invalid slot update (slot -1) to trigger a kick
                this.mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(-1));
                break;
            case CUSTOM:
                executeCommand(this.customKickCommand.get());
                break;
        }

        executeLagMethod();
        ChatUtils.info("Kick Dupe executed!");

        // Toggle off after a short delay
        this.scheduler.schedule(() -> {
            if (isActive()) {
                toggle();
            }
        }, 100L, TimeUnit.MILLISECONDS);
    }

    // Sends a "use item" packet (right-click with main hand) — this interacts with the bundle
    private void sendInteractItem() {
        if (this.mc.player == null) return;
        PlayerInteractItemC2SPacket packet = new PlayerInteractItemC2SPacket(
            Hand.MAIN_HAND, 0, this.mc.player.getYaw(), this.mc.player.getPitch());
        if (this.mc.getNetworkHandler() != null) {
            this.mc.getNetworkHandler().sendPacket(packet);
        }
    }

    private void executeLagMethod() {
        switch (this.lagMethod.get()) {
            case Custom:
                executeCommand(this.customLagCommand.get());
                break;
            case BoatNBT:
                sendBoatNbtPackets();
                break;
            case Clickslot:
                sendClickslotPackets();
                break;
            case EntityNBT:
                sendEntityNbtPackets();
                break;
        }
    }

    // Floods the server with ClientCommand (open inventory) packets while riding a storage entity
    // Each packet forces the server to serialize the entity's NBT, causing lag
    private void sendBoatNbtPackets() {
        if (this.mc.getNetworkHandler() == null) return;
        for (int i = 0; i < this.boatNbtPackets.get(); i++) {
            ClientCommandC2SPacket packet = new ClientCommandC2SPacket(
                this.mc.player, ClientCommandC2SPacket.Mode.OPEN_INVENTORY);
            this.mc.getNetworkHandler().sendPacket(packet);
        }
        info("Sent " + this.boatNbtPackets.get() + " Boat NBT packets.");
    }

    // Floods the server with InteractEntity packets targeting a storage entity
    // Each interaction forces NBT serialization on the server side
    private void sendEntityNbtPackets() {
        if (this.mc.getNetworkHandler() == null) return;
        EntityHitResult hitResult = (EntityHitResult) this.mc.crosshairTarget;
        if (hitResult == null || hitResult.getType() != HitResult.Type.ENTITY) {
            error("You must be looking at an entity (Chest Boat, Minecart with Chest)!");
            return;
        }
        Entity entity = hitResult.getEntity();
        for (int i = 0; i < this.entityNbtPackets.get(); i++) {
            PlayerInteractEntityC2SPacket packet =
                PlayerInteractEntityC2SPacket.interact(entity, true, Hand.MAIN_HAND);
            this.mc.getNetworkHandler().sendPacket(packet);
        }
        info("Sent " + this.entityNbtPackets.get() + " Interact packets.");
    }

    // Floods the server with empty ClickSlot packets
    // Works best with a high-NBT item (like a written book) in inventory
    private void sendClickslotPackets() {
        if (this.mc.getNetworkHandler() == null) return;
        for (int i = 0; i < this.clickslotPackets.get(); i++) {
            ClickSlotC2SPacket packet = new ClickSlotC2SPacket(
                0, 0, (short) 0, (byte) 0,
                SlotActionType.PICKUP, new Int2ObjectOpenHashMap<>(), ItemStack.EMPTY);
            this.mc.getNetworkHandler().sendPacket(packet);
        }
        info("Sent " + this.clickslotPackets.get() + " Clickslot packets.");
    }

    private void executeCommand(String command) {
        if (command == null || command.isEmpty()) return;
        ChatUtils.sendPlayerMsg(command);
    }
}
