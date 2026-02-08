package autismdevelopment.exploitaddon.hud;

import autismdevelopment.exploitaddon.Addon;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;

// Simple HUD element that displays "Example element" text (placeholder/branding)
public class AutismHUD extends HudElement {
    public static final HudElementInfo<AutismHUD> INFO =
        new HudElementInfo<>(Addon.HUD_GROUP, "Autism Inc.", "Autism Inc. HUD", AutismHUD::new);

    public AutismHUD() {
        super(INFO);
    }

    @Override
    public void render(HudRenderer renderer) {
        setSize(renderer.textWidth("Example element", true), renderer.textHeight(true));
        renderer.text("Example element", this.x, this.y, Color.WHITE, true);
    }
}
