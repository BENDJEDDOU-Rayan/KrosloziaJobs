package me.mamadoutango.krosloziajobs;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import me.mamadoutango.krosloziajobs.commands.Jobs;
import me.mamadoutango.krosloziajobs.listeners.*;
import me.mamadoutango.krosloziajobs.utils.DatabaseManager;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.*;

public class KrosloziaJobs extends JavaPlugin {

    private DatabaseManager dbManager;

    private ProtocolManager protocolManager;

    @Override
    public void onEnable() {
        initConfig();
        initDatabases();
        initTables();
        registerCommands();
        registerListeners();
    }

    @Override
    public void onDisable() {
        dbManager.close();
    }

    /**
     * Handle the initialization of the config file
     */
    private void initConfig() {
        saveDefaultConfig();
        FileConfiguration config = getConfig();
        config.addDefault("database.host", "127.0.0.1");
        config.addDefault("database.name", "test");
        config.addDefault("database.username", "test");
        config.addDefault("database.password", "test");
        config.addDefault("database.port", 3306);
        config.addDefault("hikaricp-threadpool-size", 4);
        saveConfig();
    }

    /**
     * Handle the initialization of the database manager and ProtocolLib
     */
    private void initDatabases() {
        dbManager = new DatabaseManager(this);
        protocolManager = ProtocolLibrary.getProtocolManager();
    }

    /**
     * Check if jobs tables exists in database, if not, create them.
     */
    private void initTables() {
        try (Connection connection = dbManager.getDbConnection().getConnection()) {
            try (PreparedStatement stmt = connection.prepareStatement("CREATE TABLE IF NOT EXISTS job (id INT(2) PRIMARY KEY AUTO_INCREMENT, title VARCHAR(20) NOT NULL, description VARCHAR(120))")) {
                stmt.execute();
                Bukkit.getLogger().info(String.format("[%s] table \"" + "job" + "\" successfully checked/created!", getDescription().getName()));
                }
            try (PreparedStatement stmt = connection.prepareStatement("CREATE TABLE IF NOT EXISTS player_job (id_player VARCHAR(36) PRIMARY KEY, id_job INT(2), xp INT(10) DEFAULT 0, level INT(4) DEFAULT 0)")) {
                stmt.execute();
                Bukkit.getLogger().info(String.format("[%s] table \"" + "player_job" + "\" successfully checked/created!", getDescription().getName()));
            }
            insertDefaultJobs(connection);
        } catch (SQLException e) {
            Bukkit.getLogger().severe(String.format("[%s] Error while initializing tables:" + e.getMessage(), getDescription().getName()));
        }
    }

    /**
     * Handle the registrations of all commands
     */
    private void registerCommands() {
        this.getCommand("jobs").setExecutor(new Jobs(this, dbManager));
    }

    /**
     * Handle the registrations of all listeners
     */
    private void registerListeners() {
        Bukkit.getPluginManager().registerEvents(new MineurListener(dbManager, protocolManager), this);
        Bukkit.getPluginManager().registerEvents(new GuerrierListener(dbManager, protocolManager), this);
        Bukkit.getPluginManager().registerEvents(new BucheronListener(dbManager, protocolManager), this);
        Bukkit.getPluginManager().registerEvents(new ConstructeurListener(dbManager, protocolManager), this);
        Bukkit.getPluginManager().registerEvents(new PecheurListener(dbManager, protocolManager), this);
        Bukkit.getPluginManager().registerEvents(new AgriculteurListener(dbManager, protocolManager), this);
    }

    /**
     * Check if all default jobs are in database, if not, adding them
     * @param connection Database session
     */
    private void insertDefaultJobs(Connection connection) {
        try (PreparedStatement checkStmt = connection.prepareStatement("SELECT COUNT(*) FROM job")) {
            ResultSet resultSet = checkStmt.executeQuery();

            if(resultSet.next() && resultSet.getInt(1) > 1) {
                Bukkit.getLogger().info(String.format("[%s] All defaults jobs are in the database, skipping insertion part!", getDescription().getName()));
                return;
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe(String.format("[%s] Error while checking if default jobs already exists: " + e.getMessage(), getDescription().getName()));
        }

        try(PreparedStatement stmt = connection.prepareStatement("INSERT INTO job (title, description) VALUS (?, ?)")) {
            stmt.setString(1, "Guerrier");
            stmt.setString(2, "En tant que Guerrier, votre mission est de dominer le champ de bataille");
            stmt.addBatch();

            stmt.setString(1, "Mineur");
            stmt.setString(2, "En tant que Mineur, votre mission est d'explorez les profondeurs de la terre à la recherche de minerais précieux.");
            stmt.addBatch();

            stmt.setString(1, "Bûcheron");
            stmt.setString(2, "En tant que Bûcheron, votre mission est de dompter la forêt et d'exploiter ses ressources");
            stmt.addBatch();

            stmt.setString(1, "Constructeur");
            stmt.setString(2, "En tant que Constructeur vous façonnez le monde de vos mains");
            stmt.addBatch();

            stmt.setString(1, "Pêcheur");
            stmt.setString(2, "En tant que Pêcheur, votre mission est de dompter les eaux et de capturer leurs trésors.");
            stmt.addBatch();

            stmt.setString(1, "Agriculteur");
            stmt.setString(2, "En tant qu'Agriculteur, votre mission est de cultiver la terre et de récolter ses précieuses ressources.");
            stmt.addBatch();

            stmt.executeBatch();
            Bukkit.getLogger().severe(String.format("[%s] All defaults jobs successfully inserted!", getDescription().getName()));
        } catch (SQLException e) {
            Bukkit.getLogger().severe(String.format("[%s] Error while inserting defaults jobs in db: " + e.getMessage(), getDescription().getName()));
        }
    }
}
