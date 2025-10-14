package me.mamadoutango.krosloziajobs.listeners;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import me.mamadoutango.krosloziajobs.utils.DatabaseManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ConstructeurListener implements Listener {

    private final DatabaseManager databaseManager;
    private final ProtocolManager protocolManager;
    private final Material[] hoeList = {Material.DIAMOND_HOE, Material.GOLD_HOE, Material.IRON_HOE, Material.STONE_HOE, Material.WOOD_HOE};

    public ConstructeurListener(DatabaseManager databaseManager, ProtocolManager protocolManager) {
        this.databaseManager = databaseManager;
        this.protocolManager = protocolManager;
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e){
        Player player = e.getPlayer();
        for(Material mat : hoeList) {
            if(player.getItemInHand().getType() == mat) {
                return;
            }
        }

        try(Connection connection = databaseManager.getDbConnection().getConnection();
            PreparedStatement stmt = connection.prepareStatement("UPDATE player_job SET xp = xp + 1 WHERE id_player = ? AND id_job = 4")) {
            stmt.setString(1, e.getPlayer().getUniqueId().toString());
            if(stmt.executeUpdate() != 0) {
                PacketContainer gainXpMsg = new PacketContainer(PacketType.Play.Server.CHAT);
                WrappedChatComponent chatComponent = WrappedChatComponent.fromText("§2[§e+§2] §e2 XP (Constructeur)");
                gainXpMsg.getChatComponents().write(0, chatComponent);
                gainXpMsg.getBytes().write(0, (byte) 2);
                protocolManager.sendServerPacket(player, gainXpMsg);
            }
            manageLevelUp(e.getPlayer(), connection);
        } catch (SQLException exception) {
            Bukkit.getLogger().severe("[KrosloziaJobs] Error while updating xp (Job Constructeur): " + exception.getMessage());
        }
    }

    public void manageLevelUp(Player player, Connection connection) throws SQLException {
        try(PreparedStatement stmt = connection.prepareStatement("SELECT id_player, xp, level FROM player_job WHERE id_player = ? AND id_job = 4")) {
            stmt.setString(1, player.getUniqueId().toString());
            try(ResultSet resultSet = stmt.executeQuery()) {
                if(resultSet.next()) {
                    int level = resultSet.getInt("level");
                    int xp = resultSet.getInt("xp");
                    if(xp >= 25 * (level + 1) * (level + 1)){
                        level++;
                        try (PreparedStatement updateStmt = connection.prepareStatement("UPDATE player_job SET level = level + 1 WHERE id_player = ? AND id_job = 4")) {
                            updateStmt.setString(1, player.getUniqueId().toString());
                            updateStmt.executeUpdate();
                        }
                        player.sendMessage("§eMétier §7» §aNiv. §e" + level + " §aatteint ! §e(Constructeur)");
                        player.sendTitle("§aNiv. §e" + level + " §aatteint !", "§e§l⚒ §eConstructeur");
                        player.playSound(player.getLocation(), Sound.LEVEL_UP, 1, 0.5f);
                    }
                }
            }
        }
    }
}
