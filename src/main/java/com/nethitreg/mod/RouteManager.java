package com.nethitreg.mod;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.Minecraft;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

public class RouteManager {
    public static final List<RelayNode> NODES = new ArrayList<>();
    public static RelayNode active;
    public static boolean qosEnabled = true;
    private static final ExecutorService POOL = Executors.newFixedThreadPool(4);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static File file;

    public static void init() {
        file = new File(Minecraft.getMinecraft().mcDataDir, "config/nethitreg.json");
        NODES.clear();
        RelayNode direct = new RelayNode("Direct Connection", "", 0, "", "");
        NODES.add(direct);
        active = direct;
        if (file.exists()) {
            try (Reader r = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                List<RelayNode> list = GSON.fromJson(r, new TypeToken<List<RelayNode>>(){}.getType());
                if (list != null) for (RelayNode n : list) if (!n.isDirect()) NODES.add(n);
            } catch (Exception ignored) {}
        }
    }

    public static void save() {
        try {
            file.getParentFile().mkdirs();
            List<RelayNode> list = new ArrayList<>();
            for (RelayNode n : NODES) if (!n.isDirect()) list.add(n);
            try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                GSON.toJson(list, w);
            }
        } catch (Exception ignored) {}
    }

    public static void pingAll() {
        for (RelayNode n : NODES) {
            if (n.isDirect()) continue;
            n.ping = -1;
            POOL.submit(() -> {
                long t = System.nanoTime();
                try (Socket s = new Socket()) {
                    s.connect(new InetSocketAddress(n.host, n.port), 1500);
                    n.ping = (System.nanoTime() - t) / 1000000L;
                } catch (Exception e) { n.ping = -2; }
            });
        }
    }
}
