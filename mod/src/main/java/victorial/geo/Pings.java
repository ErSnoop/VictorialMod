package victorial.geo;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.io.*;
import java.util.*;

public class Pings {
    public record Ping(String autor, String dim, Vec3 pos, boolean enemigo, String objetivo, long expira) {}

    private static final double ALCANCE = 256;
    /** Un ping por jugador: el nuevo sustituye al anterior. */
    public static final Map<String, Ping> ACTIVOS = new HashMap<>();
    private static long ultimo;

    public static void crear(Minecraft mc) {
        if (mc.player == null || mc.level == null || System.currentTimeMillis() - ultimo < 1000) return;

        Vec3 ojos = mc.player.getEyePosition();
        Vec3 mira = mc.player.getViewVector(1f);
        HitResult bloque = mc.player.pick(ALCANCE, 1f, false);
        double max = bloque.getType() == HitResult.Type.MISS ? ALCANCE : bloque.getLocation().distanceTo(ojos);
        Vec3 fin = ojos.add(mira.scale(max));
        AABB zona = mc.player.getBoundingBox().expandTowards(mira.scale(max)).inflate(1);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(mc.player, ojos, fin, zona,
                e -> e instanceof Player && !e.isSpectator() && !e.isInvisible(), max * max);

        Vec3 pos;
        String objetivo = "";
        boolean enemigo = false;
        if (hit != null) {
            String name = hit.getEntity().getScoreboardName();
            pos = hit.getEntity().position();
            if (Config.get().bando(name) == Config.Bando.ENEMIGO) {
                enemigo = true;
                objetivo = name;
            }
        } else if (bloque.getType() != HitResult.Type.MISS) {
            pos = bloque.getLocation();
        } else {
            return;
        }

        ultimo = System.currentTimeMillis();
        String yo = mc.player.getScoreboardName();
        String dim = mc.level.dimension().identifier().toString();
        recibir(mc, yo, dim, pos, enemigo, objetivo);

        if (!ClientPlayNetworking.canSend(Payload.Send.TYPE)) {
            mc.player.displayClientMessage(Component.literal("El servidor no tiene el plugin: solo tú ves el ping"), true);
            return;
        }
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeUTF(dim);
            out.writeDouble(pos.x);
            out.writeDouble(pos.y);
            out.writeDouble(pos.z);
            out.writeBoolean(enemigo);
            out.writeUTF(objetivo);
            List<String> dest = Config.get().destinatarios();
            int n = Math.min(dest.size(), 500);
            out.writeInt(n);
            for (int i = 0; i < n; i++) out.writeUTF(dest.get(i));
            ClientPlayNetworking.send(new Payload.Send(bytes.toByteArray()));
        } catch (IOException e) {
            System.err.println("[Geopolitico] " + e);
        }
    }

    public static void leer(Minecraft mc, byte[] data) {
        if (mc.player == null) return;
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(data));
            String autor = in.readUTF();
            String dim = in.readUTF();
            Vec3 pos = new Vec3(in.readDouble(), in.readDouble(), in.readDouble());
            boolean enemigo = in.readBoolean();
            String objetivo = in.readUTF();
            Config.Bando b = Config.get().bando(autor);
            // solo se aceptan pings de tu nacion y de tus aliados
            if (b == Config.Bando.NACION || b == Config.Bando.ALIADO) {
                recibir(mc, autor, dim, pos, enemigo, objetivo);
            }
        } catch (IOException e) {
            System.err.println("[Geopolitico] " + e);
        }
    }

    private static void recibir(Minecraft mc, String autor, String dim, Vec3 pos, boolean enemigo, String objetivo) {
        ACTIVOS.put(autor, new Ping(autor, dim, pos, enemigo, objetivo, System.currentTimeMillis() + Config.get().segundosPing * 1000L));
        if (Config.get().sonido) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING, enemigo ? 0.7f : 1.6f));
        if (enemigo) {
            mc.player.displayClientMessage(Component.literal("§c⚠ " + autor + " marcó al enemigo " + objetivo
                    + " en " + (int) Math.floor(pos.x) + " " + (int) Math.floor(pos.y) + " " + (int) Math.floor(pos.z)), false);
        }
    }
}
