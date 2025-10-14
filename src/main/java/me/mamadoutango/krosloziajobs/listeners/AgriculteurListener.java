package me.mamadoutango.krosloziajobs.listeners;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import me.mamadoutango.krosloziajobs.utils.DatabaseManager;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AgriculteurListener implements Listener {

    private final DatabaseManager databaseManager;
    private final ProtocolManager protocolManager;

    public AgriculteurListener(DatabaseManager databaseManager, ProtocolManager protocolManager) {
        this.databaseManager = databaseManager;
        this.protocolManager = protocolManager;
    }

    @EventHandler
    public void onBreakCrop(BlockBreakEvent e) {
        switch(e.getBlock().getType()) {
            case NETHER_WARTS:
            case POTATO:
            case CARROT:
            case WHEAT:
                databaseManager.getExecutorService().submit(() -> {
                    Connection connection = null;
                    PreparedStatement preparedStatement = null;
                    PreparedStatement selectStatement = null;
                    ResultSet resultSelect = null;
                    try {
                        // Update player xp job in the database
                        connection = databaseManager.getDbConnection().getConnection();
                        String query = "UPDATE player_job SET xp = xp + 2 WHERE id_player = ? AND id_job = 6";
                        preparedStatement = connection.prepareStatement(query);
                        preparedStatement.setString(1, e.getPlayer().getUniqueId().toString());
                        int result = preparedStatement.executeUpdate();
                        if (result != 0) {
                            PacketContainer gainXpMsg = new PacketContainer(PacketType.Play.Server.CHAT);
                            WrappedChatComponent chatComponent = WrappedChatComponent.fromText("§2[§e+§2] §e2 XP (Agriculteur)");
                            gainXpMsg.getChatComponents().write(0, chatComponent);
                            gainXpMsg.getBytes().write(0, (byte) 2);
                            protocolManager.sendServerPacket(e.getPlayer(), gainXpMsg);
                        }
                        // Check if player has enough xp to level up
                        manageLevelUp(e.getPlayer(), connection);
                    } catch (SQLException exception) {
                        exception.printStackTrace();

                    } finally {
                        if (preparedStatement != null) {
                            try {
                                preparedStatement.close();
                            } catch (SQLException e1) {
                                e1.printStackTrace();
                            }
                        }
                        if (connection != null) {
                            try {
                                connection.close();
                            } catch (SQLException e1) {
                                e1.printStackTrace();
                            }
                        }
                    }
                });
                break;
            case PUMPKIN:
            case MELON_BLOCK:
                databaseManager.getExecutorService().submit(() -> {
                    Connection connection = null;
                    PreparedStatement preparedStatement = null;
                    PreparedStatement selectStatement = null;
                    ResultSet resultSelect = null;
                    try {
                        // Update player xp job in the database
                        connection = databaseManager.getDbConnection().getConnection();
                        String query = "UPDATE player_job SET xp = xp + 4 WHERE id_player = ? AND id_job = 6";
                        preparedStatement = connection.prepareStatement(query);
                        preparedStatement.setString(1, e.getPlayer().getUniqueId().toString());
                        int result = preparedStatement.executeUpdate();
                        if (result != 0) {
                            PacketContainer gainXpMsg = new PacketContainer(PacketType.Play.Server.CHAT);
                            WrappedChatComponent chatComponent = WrappedChatComponent.fromText("§2[§e+§2] §e4 XP (Agriculteur)");
                            gainXpMsg.getChatComponents().write(0, chatComponent);
                            gainXpMsg.getBytes().write(0, (byte) 2);
                            protocolManager.sendServerPacket(e.getPlayer(), gainXpMsg);
                        }
                        // Check if player has enough xp to level up
                        manageLevelUp(e.getPlayer(), connection);
                    } catch (SQLException exception) {
                        exception.printStackTrace();

                    } finally {
                        if (preparedStatement != null) {
                            try {
                                preparedStatement.close();
                            } catch (SQLException e1) {
                                e1.printStackTrace();
                            }
                        }
                        if (connection != null) {
                            try {
                                connection.close();
                            } catch (SQLException e1) {
                                e1.printStackTrace();
                            }
                        }
                    }
                });
                break;
            case SUGAR_CANE_BLOCK:
                databaseManager.getExecutorService().submit(() -> {
                    Connection connection = null;
                    PreparedStatement preparedStatement = null;
                    PreparedStatement selectStatement = null;
                    ResultSet resultSelect = null;
                    try {
                        // Update player xp job in the database
                        connection = databaseManager.getDbConnection().getConnection();
                        String query = "UPDATE player_job SET xp = xp + 1 WHERE id_player = ? AND id_job = 6";
                        preparedStatement = connection.prepareStatement(query);
                        preparedStatement.setString(1, e.getPlayer().getUniqueId().toString());
                        int result = preparedStatement.executeUpdate();
                        if (result != 0) {
                            PacketContainer gainXpMsg = new PacketContainer(PacketType.Play.Server.CHAT);
                            WrappedChatComponent chatComponent = WrappedChatComponent.fromText("§2[§e+§2] §e1 XP (Agriculteur)");
                            gainXpMsg.getChatComponents().write(0, chatComponent);
                            gainXpMsg.getBytes().write(0, (byte) 2);
                            protocolManager.sendServerPacket(e.getPlayer(), gainXpMsg);
                        }
                        // Check if player has enough xp to level up
                        manageLevelUp(e.getPlayer(), connection);
                    } catch (SQLException exception) {
                        exception.printStackTrace();

                    } finally {
                        if (preparedStatement != null) {
                            try {
                                preparedStatement.close();
                            } catch (SQLException e1) {
                                e1.printStackTrace();
                            }
                        }
                        if (connection != null) {
                            try {
                                connection.close();
                            } catch (SQLException e1) {
                                e1.printStackTrace();
                            }
                        }
                    }
                });
                break;
            case COCOA:
                databaseManager.getExecutorService().submit(() -> {
                    Connection connection = null;
                    PreparedStatement preparedStatement = null;
                    PreparedStatement selectStatement = null;
                    ResultSet resultSelect = null;
                    try {
                        // Update player xp job in the database
                        connection = databaseManager.getDbConnection().getConnection();
                        String query = "UPDATE player_job SET xp = xp + 5 WHERE id_player = ? AND id_job = 6";
                        preparedStatement = connection.prepareStatement(query);
                        preparedStatement.setString(1, e.getPlayer().getUniqueId().toString());
                        int result = preparedStatement.executeUpdate();
                        if (result != 0) {
                            PacketContainer gainXpMsg = new PacketContainer(PacketType.Play.Server.CHAT);
                            WrappedChatComponent chatComponent = WrappedChatComponent.fromText("§2[§e+§2] §e5 XP (Agriculteur)");
                            gainXpMsg.getChatComponents().write(0, chatComponent);
                            gainXpMsg.getBytes().write(0, (byte) 2);
                            protocolManager.sendServerPacket(e.getPlayer(), gainXpMsg);
                        }
                        // Check if player has enough xp to level up
                        manageLevelUp(e.getPlayer(), connection);
                    } catch (SQLException exception) {
                        exception.printStackTrace();

                    } finally {
                        if (preparedStatement != null) {
                            try {
                                preparedStatement.close();
                            } catch (SQLException e1) {
                                e1.printStackTrace();
                            }
                        }
                        if (connection != null) {
                            try {
                                connection.close();
                            } catch (SQLException e1) {
                                e1.printStackTrace();
                            }
                        }
                    }
                });
                break;
        }
    }

    public void manageLevelUp(Player player, Connection connection) throws SQLException {
        PreparedStatement selectStatement = null;
        PreparedStatement updateLevelStatement = null;
        ResultSet resultSelect = null;
        try{
            String querySelect = "SELECT id_player, xp, level FROM player_job WHERE id_player = ? AND id_job = 6";
            selectStatement = connection.prepareStatement(querySelect);
            selectStatement.setString(1, player.getUniqueId().toString());
            resultSelect = selectStatement.executeQuery();

            int level = 0;
            int xp = 0;

            if(resultSelect.next()){
                level = resultSelect.getInt("level");
                xp = resultSelect.getInt("xp");
                if(xp >= 25 * (level + 1) * (level + 1)){
                    String queryUpdateLevel = "UPDATE player_job SET level = level + 1 WHERE id_player = ? AND id_job = 6";
                    updateLevelStatement = connection.prepareStatement(queryUpdateLevel);
                    updateLevelStatement.setString(1, player.getUniqueId().toString());
                    int result = updateLevelStatement.executeUpdate();
                    level++;
                    player.sendMessage("§eMétier §7» §aNiv. §e" + level + " §aatteint ! §e(Agriculteur)");
                    player.sendTitle("§aNiv. §e" + level + " §aatteint !", "§e§l⚒ §eAgriculteur");
                    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1, 0.5f);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (resultSelect != null) resultSelect.close();
            if (selectStatement != null) selectStatement.close();
        }
    }


}
