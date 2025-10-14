package me.mamadoutango.krosloziajobs.utils;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.Plugin;

public class DbCredentials {

    private final String HOST;
    private final String USERNAME;
    private final String PASSWORD;
    private final String DBNAME;
    private final int PORT;

    public DbCredentials(Plugin plugin) {
        FileConfiguration config = plugin.getConfig();
        HOST = config.getString("database.host");
        USERNAME = config.getString("database.username");
        PASSWORD = config.getString("database.password");
        DBNAME = config.getString("database.name");
        PORT = config.getInt("database.port");
    }

    public String toURI() {
        final StringBuilder sb = new StringBuilder();

        sb.append("jdbc:mysql://")
                .append(HOST)
                .append(":")
                .append(PORT)
                .append("/")
                .append(DBNAME);

        return sb.toString();
    }

    public String getUsername() {
        return USERNAME;
    }

    public String getPassword() {
        return PASSWORD;
    }
}
