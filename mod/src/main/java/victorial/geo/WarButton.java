package victorial.geo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Botón metálico verde oliva. "activa" marca la pestaña abierta. */
public class WarButton extends AbstractWidget {
    private final Runnable accion;
    private final boolean activa;

    public WarButton(int x, int y, int w, int h, String text, boolean activa, Runnable accion) {
        super(x, y, w, h, Component.literal(text));
        this.activa = activa;
        this.accion = accion;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int x = getX(), y = getY(), r = x + width, b = y + height;
        boolean encima = isHoveredOrFocused();
        g.fill(x, y, r, b, activa ? 0xFFC2B280 : encima ? 0xFF6B7445 : 0xFF474F2E);
        g.fill(x, y, r, y + 1, 0xFF9A9A8A);      // bisel claro
        g.fill(x, y, x + 1, b, 0xFF9A9A8A);
        g.fill(x, b - 1, r, b, 0xFF15170F);      // bisel oscuro
        g.fill(r - 1, y, r, b, 0xFF15170F);
        g.drawCenteredString(Minecraft.getInstance().font, getMessage(), x + width / 2,
                y + (height - 8) / 2, activa ? 0xFF1E2114 : 0xFFEDE6CC);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        accion.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        defaultButtonNarrationText(out);
    }
}
