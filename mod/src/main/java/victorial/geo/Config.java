package victorial.geo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Config {
    public String nacion = "";
    public String aliados = "";
    public String enemigos = "";
    public boolean hitboxes = true;
    public float grosor = 2.5f;
    public int segundosPing = 10;
    public boolean sonido = true;

    private transient Set<String> setNacion, setAliados, setEnemigos;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("geopolitico.json");
    private static Config instance;

    public enum Bando { NACION, ALIADO, ENEMIGO, NINGUNO }

    public static Config get() {
        if (instance == null) {
            try {
                if (Files.exists(FILE)) instance = GSON.fromJson(Files.readString(FILE), Config.class);
            } catch (Exception e) {
                System.err.println("[Geopolitico] Config ilegible: " + e);
            }
            if (instance == null) instance = new Config();
            instance.refresh();
        }
        return instance;
    }

    /** Acepta nombres separados por saltos de linea, espacios, comas o punto y coma. */
    public static Set<String> parse(String text) {
        Set<String> out = new LinkedHashSet<>();
        if (text == null) return out;
        for (String s : text.split("[\\s,;]+")) {
            if (!s.isEmpty()) out.add(s.toLowerCase(Locale.ROOT));
        }
        return out;
    }

    public void refresh() {
        setNacion = parse(nacion);
        setAliados = parse(aliados);
        setEnemigos = parse(enemigos);
    }

    /** Si un nombre esta repetido, gana enemigo. */
    public Bando bando(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (setEnemigos.contains(n)) return Bando.ENEMIGO;
        if (setNacion.contains(n)) return Bando.NACION;
        if (setAliados.contains(n)) return Bando.ALIADO;
        return Bando.NINGUNO;
    }

    public List<String> destinatarios() {
        Set<String> all = new LinkedHashSet<>(setNacion);
        all.addAll(setAliados);
        all.removeAll(setEnemigos);
        return new ArrayList<>(all);
    }

    public void save() {
        refresh();
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (Exception e) {
            System.err.println("[Geopolitico] No se pudo guardar: " + e);
        }
    }
}
