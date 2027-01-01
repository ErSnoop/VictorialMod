package victorial.geo;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final String[] NOMBRES = {"Nación", "Aliados", "Enemigos"};
    private static final int[] COLORES = {0xFF80FF80, 0xFF5080FF, 0xFFFF4040};

    private final Config c = Config.get();
    private final String[] listas = {c.nacion, c.aliados, c.enemigos};
    private boolean ajustes;
    private int px, py, pw, ph;

    public MenuScreen() {
        super(Component.literal("Victorial Utils"));
    }

    @Override
    protected void init() {
        pw = Math.min(420, width - 16);
        ph = Math.min(240, height - 16);
        px = (width - pw) / 2;
        py = (height - ph) / 2;

        boton(px + 10, py + 28, 90, "Bandos", !ajustes, () -> cambiar(false));
        boton(px + 104, py + 28, 90, "Ajustes", ajustes, () -> cambiar(true));
        boton(px + pw - 130, py + ph - 26, 120, "Guardar y cerrar", false, this::onClose);

        if (ajustes) initAjustes();
        else initBandos();
    }

    private void initBandos() {
        int w = (pw - 36) / 3;
        for (int i = 0; i < 3; i++) {
            final int n = i;
            MultiLineEditBox box = MultiLineEditBox.builder()
                    .setX(px + 10 + i * (w + 8)).setY(py + 72)
                    .setPlaceholder(Component.literal("Pega aquí la lista"))
                    .build(font, w, ph - 106, Component.literal(NOMBRES[i]));
            box.setCharacterLimit(20000);
            box.setValue(listas[i]);
            box.setValueListener(s -> listas[n] = s);
            addRenderableWidget(box);
        }
    }

    private void initAjustes() {
        int x = px + pw / 2 - 100, y = py + 60;
        opcion(x, y, "Hitboxes: " + siNo(c.hitboxes), () -> c.hitboxes = !c.hitboxes);
        opcion(x, y + 26, "Grosor de línea: " + (c.grosor <= 1.5f ? "fino" : c.grosor >= 4f ? "grueso" : "normal"),
                () -> c.grosor = c.grosor <= 1.5f ? 2.5f : c.grosor >= 4f ? 1.5f : 4f);
        opcion(x, y + 52, "Duración del ping: " + c.segundosPing + " s",
                () -> c.segundosPing = c.segundosPing >= 20 ? 5 : c.segundosPing + 5);
        opcion(x, y + 78, "Sonido del ping: " + siNo(c.sonido), () -> c.sonido = !c.sonido);
    }

    private static String siNo(boolean b) {
        return b ? "sí" : "no";
    }

    private void opcion(int x, int y, String text, Runnable r) {
        boton(x, y, 200, text, false, () -> {
            r.run();
            rebuildWidgets();
        });
    }

    private void boton(int x, int y, int w, String text, boolean activa, Runnable r) {
        addRenderableWidget(new WarButton(x, y, w, 20, text, activa, r));
    }

    private void cambiar(boolean a) {
        ajustes = a;
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // marco de acero, panel oliva y barra de título
        g.fill(px - 3, py - 3, px + pw + 3, py + ph + 3, 0xFF15170F);
        g.fill(px - 2, py - 2, px + pw + 2, py + ph + 2, 0xFF8C8C7E);
        g.fill(px, py, px + pw, py + ph, 0xF22E331F);
        g.fill(px, py, px + pw, py + 22, 0xFF1E2114);
        g.fill(px, py + 22, px + pw, py + 23, 0xFFC2B280);
        remache(g, px + 4, py + 4);
        remache(g, px + pw - 8, py + 4);
        remache(g, px + 4, py + ph - 8);
        g.drawCenteredString(font, "✠ VICTORIAL UTILS ✠", px + pw / 2, py + 8, 0xFFC2B280);

        if (!ajustes) {
            int w = (pw - 36) / 3;
            for (int i = 0; i < 3; i++) {
                int x = px + 10 + i * (w + 8);
                g.fill(x, py + 54, x + w, py + 70, 0xFF1E2114);
                g.fill(x, py + 68, x + w, py + 70, COLORES[i]);
                g.drawCenteredString(font, NOMBRES[i] + " (" + Config.parse(listas[i]).size() + ")",
                        x + w / 2, py + 57, COLORES[i]);
            }
        }
        super.render(g, mouseX, mouseY, delta);
    }

    private void remache(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + 4, y + 4, 0xFF8C8C7E);
        g.fill(x + 1, y + 1, x + 4, y + 4, 0xFF55554A);
    }

    /** Se llama con el botón y con ESC: siempre guarda. */
    @Override
    public void removed() {
        c.nacion = listas[0];
        c.aliados = listas[1];
        c.enemigos = listas[2];
        c.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
