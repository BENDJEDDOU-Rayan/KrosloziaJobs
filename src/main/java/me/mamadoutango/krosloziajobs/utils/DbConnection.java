package me.mamadoutango.krosloziajobs.utils;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import me.mamadoutango.krosloziajobs.KrosloziaJobs;

import java.sql.Connection;
import java.sql.SQLException;

public class DbConnection {
    private final HikariDataSource dataSource;

    public DbConnection(DbCredentials dbCredentials) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(dbCredentials.toURI());
        config.setUsername(dbCredentials.getUsername());
        config.setPassword(dbCredentials.getPassword());
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        config.setDriverClassName("org.mariadb.jdbc.Driver");
        this.dataSource = new HikariDataSource(config);
    }

    /**
     * Close the Database Pool
     * @throws SQLException
     */
    public void close() throws SQLException {
        if (dataSource != null) {
            dataSource.close();
        }
    }

    /**
     * Get the Database Connection pool
     * @return Connection
     * @throws SQLException
     */
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
