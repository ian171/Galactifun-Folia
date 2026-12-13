package io.github.addoncommunity.galactifun.util;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.zip.GZIPOutputStream;
import javax.net.ssl.HttpsURLConnection;

/**
 * Simplified bStats Metrics implementation
 * Based on bStats Metrics class
 *
 * @author Galactifun Team
 */
public class Metrics {

    private static final String METRICS_VERSION = "3.0.0";
    private final Plugin plugin;
    private final int serviceId;

    public Metrics(Plugin plugin, int serviceId) {
        this.plugin = plugin;
        this.serviceId = serviceId;

        // Start metrics submission
        if (isMetricsEnabled()) {
            startSubmitting();
        }
    }

    private boolean isMetricsEnabled() {
        // Check if metrics are enabled in bStats config
        File bStatsFolder = new File(plugin.getDataFolder().getParentFile(), "bStats");
        File configFile = new File(bStatsFolder, "config.yml");

        if (!configFile.exists()) {
            return true; // Default to enabled
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(configFile);
        return config.getBoolean("enabled", true);
    }

    private void startSubmitting() {
        // Submit metrics every 30 minutes
        long delay = 5 * 60 * 20L; // 5 minutes
        long period = 30 * 60 * 20L; // 30 minutes

        io.github.addoncommunity.galactifun.util.FoliaScheduler.runAsyncTimer(plugin, this::submitData, delay, period);
    }

    private void submitData() {
        try {
            String serverUUID = getServerUUID();
            int playerCount = Bukkit.getOnlinePlayers().size();
            int onlineMode = Bukkit.getOnlineMode() ? 1 : 0;
            String bukkitVersion = Bukkit.getVersion();
            String javaVersion = System.getProperty("java.version");
            String osName = System.getProperty("os.name");
            String osArch = System.getProperty("os.arch");
            String osVersion = System.getProperty("os.version");
            int coreCount = Runtime.getRuntime().availableProcessors();

            // Build JSON
            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append("\"serverUUID\":\"").append(serverUUID).append("\",");
            json.append("\"playerAmount\":").append(playerCount).append(",");
            json.append("\"onlineMode\":").append(onlineMode).append(",");
            json.append("\"bukkitVersion\":\"").append(bukkitVersion).append("\",");
            json.append("\"javaVersion\":\"").append(javaVersion).append("\",");
            json.append("\"osName\":\"").append(osName).append("\",");
            json.append("\"osArch\":\"").append(osArch).append("\",");
            json.append("\"osVersion\":\"").append(osVersion).append("\",");
            json.append("\"coreCount\":").append(coreCount).append(",");
            json.append("\"pluginVersion\":\"").append(plugin.getDescription().getVersion()).append("\"");
            json.append("}");

            sendData(json.toString());
        } catch (Exception e) {
            // Silently ignore metrics errors
        }
    }

    private void sendData(String json) {
        try {
            // Compress the data
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            try (GZIPOutputStream gzip = new GZIPOutputStream(outputStream)) {
                gzip.write(json.getBytes(StandardCharsets.UTF_8));
            }
            byte[] compressed = outputStream.toByteArray();

            // Send the data
            HttpsURLConnection connection = (HttpsURLConnection) new URL(
                "https://bStats.org/api/v2/data/" + serviceId
            ).openConnection();

            connection.setRequestMethod("POST");
            connection.addRequestProperty("Accept", "application/json");
            connection.addRequestProperty("Connection", "close");
            connection.addRequestProperty("Content-Encoding", "gzip");
            connection.addRequestProperty("Content-Length", String.valueOf(compressed.length));
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("User-Agent", "Metrics-Service/1");
            connection.setDoOutput(true);

            try (DataOutputStream outputStream2 = new DataOutputStream(connection.getOutputStream())) {
                outputStream2.write(compressed);
            }

            StringBuilder builder = new StringBuilder();
            try (BufferedReader bufferedReader = new BufferedReader(
                new InputStreamReader(connection.getInputStream())
            )) {
                String line;
                while ((line = bufferedReader.readLine()) != null) {
                    builder.append(line);
                }
            }

            connection.disconnect();
        } catch (Exception e) {
            // Silently ignore metrics errors
        }
    }

    private String getServerUUID() {
        File bStatsFolder = new File(plugin.getDataFolder().getParentFile(), "bStats");
        File uuidFile = new File(bStatsFolder, "serverUuid");

        if (!bStatsFolder.exists()) {
            bStatsFolder.mkdirs();
        }

        if (uuidFile.exists()) {
            try {
                YamlConfiguration config = YamlConfiguration.loadConfiguration(uuidFile);
                return config.getString("serverUuid", UUID.randomUUID().toString());
            } catch (Exception e) {
                return UUID.randomUUID().toString();
            }
        } else {
            try {
                String uuid = UUID.randomUUID().toString();
                YamlConfiguration config = new YamlConfiguration();
                config.set("serverUuid", uuid);
                config.save(uuidFile);
                return uuid;
            } catch (Exception e) {
                return UUID.randomUUID().toString();
            }
        }
    }
}
