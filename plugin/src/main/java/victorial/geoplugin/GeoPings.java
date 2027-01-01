package victorial.geoplugin;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.*;
import java.util.*;

public class GeoPings extends JavaPlugin implements PluginMessageListener {
    private static final String IN = "geopolitico:ping";
    private static final String OUT = "geopolitico:aviso";
    private final Map<UUID, Long> ultimo = new HashMap<>();

    @Override
    public void onEnable() {
        getServer().getMessenger().registerIncomingPluginChannel(this, IN, this);
        getServer().getMessenger().registerOutgoingPluginChannel(this, OUT);
    }

    @Override
    public void onPluginMessageReceived(String channel, Player sender, byte[] data) {
        if (!channel.equals(IN)) return;
        long now = System.currentTimeMillis();
        if (now - ultimo.getOrDefault(sender.getUniqueId(), 0L) < 900) return;
        ultimo.put(sender.getUniqueId(), now);
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(data));
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeUTF(sender.getName()); // el autor lo pone el servidor: no se puede falsificar
            out.writeUTF(in.readUTF());
            for (int i = 0; i < 3; i++) out.writeDouble(in.readDouble());
            out.writeBoolean(in.readBoolean());
            out.writeUTF(in.readUTF());
            int n = Math.min(in.readInt(), 500);
            Set<String> dest = new HashSet<>();
            for (int i = 0; i < n; i++) dest.add(in.readUTF().toLowerCase(Locale.ROOT));
            byte[] msg = bytes.toByteArray();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (!p.equals(sender) && dest.contains(p.getName().toLowerCase(Locale.ROOT))) {
                    p.sendPluginMessage(this, OUT, msg);
                }
            }
        } catch (IOException e) {
            getLogger().fine("Ping no valido de " + sender.getName());
        }
    }
}
