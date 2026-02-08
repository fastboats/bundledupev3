package autismdevelopment.exploitaddon.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import meteordevelopment.meteorclient.commands.Command;
import net.minecraft.command.CommandSource;      // class_2172
import net.minecraft.screen.slot.SlotActionType; // class_1713
import org.jetbrains.annotations.NotNull;

public class ClickSlot extends Command {
    // Tab-completion suggestions for slot action types (PICKUP, QUICK_MOVE, SWAP, etc.)
    private static final SuggestionProvider<CommandSource> ACTION_TYPE_SUGGESTIONS = (context, builder) -> {
        for (SlotActionType actionType : SlotActionType.values()) {
            builder.suggest(actionType.name().toLowerCase());
        }
        return builder.buildFuture();
    };

    public ClickSlot() {
        super("clickslot", "Click slots", new String[0]);
    }

    // Usage: .clickslot <slot> <button> <n> <clickAction>
    //   slot: inventory slot number
    //   button: mouse button (0=left, 1=right, 2=middle)
    //   n: number of times to repeat
    //   clickAction: PICKUP, QUICK_MOVE, SWAP, CLONE, THROW, QUICK_CRAFT, PICKUP_ALL
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(argument("slot", IntegerArgumentType.integer())
            .then(argument("button", IntegerArgumentType.integer())
                .then(argument("n", IntegerArgumentType.integer())
                    .then(argument("clickAction", StringArgumentType.string())
                        .suggests(ACTION_TYPE_SUGGESTIONS)
                        .executes(context -> {
                            int slot = context.getArgument("slot", Integer.class);
                            int button = context.getArgument("button", Integer.class);
                            int n = context.getArgument("n", Integer.class);
                            String clickAction = context.getArgument("clickAction", String.class).toLowerCase();
                            SlotActionType slotAction = getSlotActionType(clickAction);

                            for (int i = 0; i < n; i++) {
                                mc.interactionManager.clickSlot(
                                    mc.player.currentScreenHandler.syncId,
                                    slot, button, slotAction, mc.player);
                            }
                            info("Sent click packet");
                            return 1;
                        })))));
    }

    @NotNull
    private static SlotActionType getSlotActionType(String clickAction) {
        try {
            return SlotActionType.valueOf(clickAction.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            return SlotActionType.PICKUP; // default fallback
        }
    }
}
