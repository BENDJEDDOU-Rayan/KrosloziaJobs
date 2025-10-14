package me.mamadoutango.krosloziajobs.listeners;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import me.mamadoutango.krosloziajobs.utils.DatabaseManager;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MineurListener implements Listener {

    private final DatabaseManager databaseManager;
    private final ProtocolManager protocolManager;

    public MineurListener(DatabaseManager databaseManager, ProtocolManager protocolManager) {
        this.databaseManager = databaseManager;
        this.protocolManager = protocolManager;
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        switch (e.getBlock().getType()) {
            case COAL_ORE:
            case REDSTONE_ORE:
            case LAPIS_ORE:
                giveXpForMining(e.getPlayer(), 1);
                break;
            case IRON_ORE:
            case QUARTZ_ORE:
            case GOLD_ORE:
                giveXpForMining(e.getPlayer(), 2);
                break;
            case DIAMOND_ORE:
                giveXpForMining(e.getPlayer(), 3);
                break;
            case EMERALD_ORE:
                giveXpForMining(e.getPlayer(), 4);
                break;
        }
    }

    private void giveXpForMining(Player player, int xpAmount) {
        databaseManager.getExecutorService().submit(() -> {
        try (Connection connection = databaseManager.getDbConnection().getConnection();
             PreparedStatement stmt = connection.prepareStatement("UPDATE player_job SET xp = xp + ? WHERE id_player = ? AND id_job = 2")) {
            stmt.setInt(1, xpAmount);
            stmt.setString(2, player.getUniqueId().toString());

            if (stmt.executeUpdate() != 0) {
                PacketContainer gainXpMsg = new PacketContainer(PacketType.Play.Server.CHAT);
                WrappedChatComponent chatComponent = WrappedChatComponent.fromText("§2[§e+§2] §e" + xpAmount + " XP (Mineur)");
                gainXpMsg.getChatComponents().write(0, chatComponent);
                gainXpMsg.getBytes().write(0, (byte) 2);
                protocolManager.sendServerPacket(player, gainXpMsg);
            }
            manageLevelUp(player, connection);
        } catch (Exception e) {
            Bukkit.getLogger().severe("[KrosloziaJobs] Error while updating xp (Job Mineur): " + e.getMessage());
        }
        });
    }

    public void manageLevelUp(Player player, Connection connection) throws SQLException {
        try(PreparedStatement stmt = connection.prepareStatement("SELECT id_player, xp, level FROM player_job WHERE id_player = ? AND id_job = 2")) {
            stmt.setString(1, player.getUniqueId().toString());
            try (ResultSet resultSet = stmt.executeQuery()) {
                if(resultSet.next()) {
                    int level = resultSet.getInt("level");
                    int xp = resultSet.getInt("xp");
                    if(xp >= 40 * (level + 1) * (level + 1)) {
                        level++;
                        try (PreparedStatement updateStmt = connection.prepareStatement("UPDATE player_job SET level = level + 1 WHERE id_player = ? AND id_job = 2")) {
                            updateStmt.setString(1, player.getUniqueId().toString());
                            updateStmt.executeUpdate();
                        }
                        player.sendMessage("§eMétier §7» §aNiv. §e" + level + " §aatteint ! §e(Mineur)");
                        player.sendTitle("§aNiv. §e" + level + " §aatteint !", "§e§l⚒ §eMineur");
                        player.playSound(player.getLocation(), Sound.LEVEL_UP, 1, 0.5f);
                    }
                }
            }
        }
    }
}
