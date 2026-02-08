package autismdevelopment.exploitaddon.utils;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.LogoDrawer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;

// Custom logo drawer that replaces the Minecraft logo with the addon's logo
public class AutismLogoDrawer extends LogoDrawer {
    public static final Identifier LOGO_TEXTURE = Identifier.of("addon", "textures/logo.png");
    private final boolean ignoreAlpha;

    public AutismLogoDrawer(boolean ignoreAlpha) {
        super(ignoreAlpha);
        this.ignoreAlpha = ignoreAlpha;
    }

    @Override
    public void draw(DrawContext context, int screenWidth, float alpha) {
        draw(context, screenWidth, alpha, 30);
    }

    public void draw(DrawContext context, int screenWidth, float alpha, int y) {
        int x = (screenWidth / 2) - 128;
        float effectiveAlpha = this.ignoreAlpha ? 1.0f : alpha;
        int color = ColorHelper.withAlpha(effectiveAlpha);
        context.drawTexture(RenderLayer.GUI_TEXTURED, LOGO_TEXTURE, x, y, 0.0f, 0.0f, 256, 64, 256, 64, color);
    }
}
