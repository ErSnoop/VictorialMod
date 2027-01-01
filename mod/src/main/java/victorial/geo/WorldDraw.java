package victorial.geo;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class WorldDraw {
    private static final int VERDE = 0xFF80FF80, AZUL = 0xFF3060FF, ROJO = 0xFFFF2020, AMARILLO = 0xFFFFE030;

    public static void draw() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);

        if (Config.get().hitboxes) {
            // con prueba de profundidad, como F3+B: no se ven a traves de paredes
            for (Player p : mc.level.players()) {
                if (p == mc.player || p.isInvisible() || p.isSpectator()) continue;
                int color = switch (Config.get().bando(p.getScoreboardName())) {
                    case NACION -> VERDE;
                    case ALIADO -> AZUL;
                    case ENEMIGO -> ROJO;
                    case NINGUNO -> 0;
                };
                if (color == 0) continue;
                Vec3 offset = p.getPosition(pt).subtract(p.position());
                Gizmos.cuboid(p.getBoundingBox().move(offset), GizmoStyle.stroke(color, Config.get().grosor));
            }
        }

        long now = System.currentTimeMillis();
        Pings.ACTIVOS.values().removeIf(g -> g.expira() < now);
        String dim = mc.level.dimension().identifier().toString();
        Vec3 ojos = mc.player.getEyePosition(pt);
        for (Pings.Ping g : Pings.ACTIVOS.values()) {
            if (!g.dim().equals(dim)) continue;
            int color = g.enemigo() ? ROJO : AMARILLO;
            double dist = ojos.distanceTo(g.pos());
            // el texto crece con la distancia para seguir siendo legible
            float escala = (float) Math.max(0.5, dist * 0.06);
            Vec3 arriba = g.pos().add(0, 3, 0);
            String texto = (g.enemigo() ? "ENEMIGO " + g.objetivo() : g.autor()) + " [" + (int) dist + "m]";
            Gizmos.line(g.pos(), arriba, color, 3f).setAlwaysOnTop();
            Gizmos.billboardText(texto, arriba.add(0, escala * 0.3, 0),
                    TextGizmo.Style.forColorAndCentered(color).withScale(escala)).setAlwaysOnTop();
        }
    }
}
