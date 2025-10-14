package me.mamadoutango.krosloziajobs.utils;

import org.bukkit.plugin.Plugin;

import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DatabaseManager {

    private final DbConnection dbConnection;

    private final ExecutorService executorService;

    public DatabaseManager(Plugin plugin) {
        this.dbConnection = new DbConnection(new DbCredentials(plugin));
        executorService = Executors.newFixedThreadPool(plugin.getConfig().getInt("hikaricp-threadpool-size"));
    }

    public ExecutorService getExecutorService() {
        return executorService;
    }

    public DbConnection getDbConnection() {
        return dbConnection;
    }

    public void close() {
        try {
            dbConnection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
