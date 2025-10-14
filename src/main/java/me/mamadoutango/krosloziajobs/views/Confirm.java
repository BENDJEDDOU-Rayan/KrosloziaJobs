package me.mamadoutango.krosloziajobs.views;

import me.mamadoutango.krosloziajobs.utils.DatabaseManager;
import me.mamadoutango.krosloziajobs.utils.DbConnection;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.UUID;

public class Confirm implements Listener {

    private final Inventory confirm;
    private final Player player;
    private final Plugin plugin;
    private final ItemStack job;
    private final int job_id;
    private final boolean isAlreadyIn;
    private final boolean hasTwoJob;
    private final DatabaseManager dbManager;

    public Confirm(Player player, Plugin plugin, ItemStack job, int job_id, boolean isAlreadyIn, boolean hasTwoJob, DatabaseManager dbManager) {
        this.hasTwoJob = hasTwoJob;
        this.isAlreadyIn = isAlreadyIn;
        this.job_id = job_id;
        this.player = player;
        this.plugin = plugin;
        this.job = job;
        confirm = Bukkit.createInventory(null, 54, "Confirmation");
        initializeConfirm();
        Bukkit.getPluginManager().registerEvents(this, plugin);
        this.dbManager = dbManager;
    }

    /**
     * Méthode qui permet de placer les items au confirm
     */
    private void initializeConfirm() {
        confirm.setItem(0, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        confirm.setItem(1, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        confirm.setItem(7, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        confirm.setItem(8, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        confirm.setItem(9, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        confirm.setItem(17, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        confirm.setItem(13, job);
        confirm.setItem(30, createGuiItem(Material.WOOL, "§a§lConfirmer", 5, ""));
        confirm.setItem(32, createGuiItem(Material.WOOL, "§c§lAnnuler", 14, ""));
        confirm.setItem(36, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        confirm.setItem(44, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        confirm.setItem(45, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        confirm.setItem(46, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        confirm.setItem(52, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        confirm.setItem(53, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
    }
    protected ItemStack createGuiItem(final Material material, final String name, int magicNumber, final String... lore) {
        final ItemStack item = new ItemStack(material, 1, (short) magicNumber);
        final ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(lore));
        item.setItemMeta(meta);
        return item;
    }

    public void openConfirm() {
        player.openInventory(confirm);
    }

    public void closeConfirm() {
        player.closeInventory();
        Menu menu = new Menu(player, plugin, dbManager);
        player.openInventory(menu.getMenu());
    }

    @EventHandler
    public void onInventoryClick(final InventoryClickEvent e) {
        if (!e.getInventory().equals(confirm)) return;
        e.getClickedInventory();
        e.setCancelled(true);
        final ItemStack clickedItem = e.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        final UUID uuid = player.getUniqueId();
        if(e.getClick().equals(ClickType.LEFT)){
            switch(clickedItem.getItemMeta().getDisplayName()){
                case "§a§lConfirmer":
                    try{
                        if(isAlreadyIn){
                            deletePlayerJob(uuid.toString());
                            break;
                        }
                        if(hasTwoJob){
                            player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1, 1);
                            player.sendMessage("§eMétier §7» §cVous ne pouvez pas exercer plus de deux métiers !");
                            closeConfirm();
                            break;
                        }
                        insertPlayerJob(uuid.toString());

                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                    break;
                case "§c§lAnnuler":
                    closeConfirm();
                    break;
            }
        }
    }

    /**
     * Méthode qui permet de d'insérer un joueur dans la table player_job
     * @param player_id uuid du joueur
     * @throws SQLException erreur si la requête n'aboutie pas
     */
    public void insertPlayerJob(String player_id) throws SQLException {
        final DbConnection dbConnection = dbManager.getDbConnection();
        final Connection connection = dbConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO player_job VALUES (?, ?, 0, 0)");
        preparedStatement.setString(1, player_id);
        preparedStatement.setInt(2, job_id);
        int result = preparedStatement.executeUpdate();
        if(result != 0){
            player.playSound(player.getLocation(), Sound.NOTE_PLING, 1, 1);
            player.sendMessage("§eMétier §7» §aVous exercez désormais ce métier !");
        } else {
            player.sendMessage("§eMétier §7» §cUne erreur est survenue lors de la confirmation. Veuillez signaler cet incident aux administrateurs.");
        }
        connection.close();
        closeConfirm();
    }

    /**
     * Méthode qui permet la suppression d'un joueur dans la table player_job
     * @param player_id uuid du joueur
     * @throws SQLException si la requête n'aboutie pas
     */
    public void deletePlayerJob(String player_id) throws SQLException {
        final DbConnection dbConnection = dbManager.getDbConnection();
        final Connection connection = dbConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM player_job WHERE id_player = ? AND id_job = ?");
        preparedStatement.setString(1, player_id);
        preparedStatement.setInt(2, job_id);
        int result = preparedStatement.executeUpdate();
        if(result != 0){
            player.playSound(player.getLocation(), Sound.NOTE_BASS, 1, 1);
            player.sendMessage("§eMétier §7» §aVous n'exercez plus ce métier !");
        } else {
            player.sendMessage("§eMétier §7» §cUne erreur est survenue lors de la confirmation. Veuillez signaler cet incident aux administrateurs.");
        }
        connection.close();
        closeConfirm();
    }

}
