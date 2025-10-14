package me.mamadoutango.krosloziajobs.views;

import me.mamadoutango.krosloziajobs.utils.DatabaseManager;
import me.mamadoutango.krosloziajobs.utils.DbConnection;
import me.mamadoutango.krosloziajobs.views.details.*;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;

import javax.xml.transform.Result;
import java.sql.*;
import java.util.*;

public class Menu implements Listener {

    private final Inventory menu;
    private final Player player;
    private final List<Integer> playerJobList = new ArrayList<>();
    private final Plugin plugin;
    private final DatabaseManager dbManager;
    private boolean hasTwoJob;
    private final StringBuilder sb = new StringBuilder();

    /**
     * Default constructor
     * @param player - Player who check the menu
     * @param plugin - Main class instance
     */
    public Menu(Player player, Plugin plugin, DatabaseManager dbManager) {
        this.player = player;
        this.plugin = plugin;
        this.dbManager = dbManager;
        menu = Bukkit.createInventory(null, 54, "Métiers");
        Bukkit.getPluginManager().registerEvents(this, plugin);
        fetchPlayerStats();
        initializeMenu();
    }

    private void fetchPlayerStats() {
        try (Connection connection = dbManager.getDbConnection().getConnection()) {
            // First check if player has 2 jobs
            try (PreparedStatement stmt = connection.prepareStatement("SELECT id_player, id_job FROM player_job WHERE id_player = ?")) {
                stmt.setString(1, player.getUniqueId().toString());
                try (ResultSet resultSet = stmt.executeQuery()) {
                    while(resultSet.next()) {
                        playerJobList.add(resultSet.getInt("id_job"));
                    }
                    hasTwoJob = playerJobList.size() == 2;
                }
            }
            // Second fetch players jobs stats (xp and level)
            try (PreparedStatement stmt = connection.prepareStatement("SELECT xp, level, title FROM player_job INNER JOIN job ON player_job.id_job = job.id WHERE player_job.id_player = ?")) {
                stmt.setString(1, player.getUniqueId().toString());
                try (ResultSet resultSet = stmt.executeQuery()) {
                    while(resultSet.next()) {
                        sb.append("§6• ")
                                .append(resultSet.getString("title"))
                                .append(" (§eniveau ")
                                .append(resultSet.getInt("level"))
                                .append(" §6┃ §e")
                                .append(resultSet.getInt("xp"))
                                .append(" xp§6)\n");
                    }
                }
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe(String.format("[%s] Error while fetching player jobs stats: " + e.getMessage(), plugin.getDescription().getName()));
        }
    }

    public Inventory getMenu() {
        return menu;
    }

    /**
     * Initialise menu gui by placing every items in slots.
     */
    private void initializeMenu() {
        ItemStack skull = new ItemStack(Material.SKULL_ITEM, 1, (short) SkullType.PLAYER.ordinal());
        SkullMeta meta = (SkullMeta) skull.getItemMeta();
        meta.setOwner(player.getName());
        meta.setDisplayName("§a§l" + player.getName());
        List<String> lore = new ArrayList<>();
        if(sb.length() != 0){
            Collections.addAll(lore, sb.toString().split("\n"));
            meta.setLore(lore);
        } else {
            lore.add("§7§oVous n'exercez pas de métier");
            meta.setLore(lore);
        }
        skull.setItemMeta(meta);
        menu.setItem(0, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, false, ""));
        menu.setItem(1, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, false, ""));
        menu.setItem(4, skull);
        menu.setItem(7, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, false, ""));
        menu.setItem(8, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, false, ""));
        menu.setItem(9, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, false, ""));
        menu.setItem(17, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, false, ""));
        if(playerJobList.contains(1)){
            menu.setItem(20, createGuiItem(Material.IRON_SWORD, "§e§l⚔ §eGuerrier", 0, true, "§8§m---------§7§m--------------§8§m---------", "§7En tant que Guerrier, votre mission", "§7est de dominer le champ de bataille", "§8§m---------§7§m--------------§8§m---------", "§eClic-gauche pour quitter ce métier", "§eClic-droit pour voir les détails", "§aVous exercez ce métier"));
        } else {
            menu.setItem(20, createGuiItem(Material.IRON_SWORD, "§e§l⚔ §eGuerrier", 0, false, "§8§m---------§7§m--------------§8§m---------", "§7En tant que Guerrier, votre mission", "§7est de dominer le champ de bataille", "§8§m---------§7§m--------------§8§m---------", "§eClic-gauche pour exercer ce métier", "§eClic-droit pour voir les détails"));
        }
        if(playerJobList.contains(2)){
            menu.setItem(22, createGuiItem(Material.IRON_PICKAXE, "§e§l⚒ §eMineur", 0, true, "§8§m---------§7§m--------------§8§m---------", "§7En tant que Mineur, votre mission est", "§7d'explorez les profondeurs de la terre", "§7à la recherche de minerais précieux", "§8§m---------§7§m--------------§8§m---------", "§eClic-gauche pour quitter ce métier", "§eClic-droit pour voir les détails", "§aVous exercez ce métier"));
        } else {
            menu.setItem(22, createGuiItem(Material.IRON_PICKAXE, "§e§l⚒ §eMineur", 0, false, "§8§m---------§7§m--------------§8§m---------", "§7En tant que Mineur, votre mission est", "§7d'explorez les profondeurs de la terre", "§7à la recherche de minerais précieux", "§8§m---------§7§m--------------§8§m---------", "§eClic-gauche pour exercer ce métier", "§eClic-droit pour voir les détails"));
        }
        if(playerJobList.contains(3)){
            menu.setItem(24, createGuiItem(Material.IRON_AXE, "§e§l⚒ §eBûcheron", 0, true, "§8§m---------§7§m--------------§8§m---------", "§7En tant que Bûcheron, votre mission est de", "§7dompter la forêt et d'exploiter ses ressources", "§8§m---------§7§m--------------§8§m---------", "§eClic-gauche pour quitter ce métier", "§eClic-droit pour voir les détails", "§aVous exercez ce métier"));
        } else {
            menu.setItem(24, createGuiItem(Material.IRON_AXE, "§e§l⚒ §eBûcheron", 0, false, "§8§m---------§7§m--------------§8§m---------", "§7En tant que Bûcheron, votre mission est de", "§7dompter la forêt et d'exploiter ses ressources", "§8§m---------§7§m--------------§8§m---------", "§eClic-gauche pour exercer ce métier", "§eClic-droit pour voir les détails"));
        }
        if(playerJobList.contains(4)){
            menu.setItem(29, createGuiItem(Material.BRICK, "§e§l⚒ §eConstructeur", 0, true, "§8§m---------§7§m--------------§8§m---------", "§7En tant que Constructeur vous", "§7façonnez le monde de vos mains", "§8§m---------§7§m--------------§8§m---------", "§eClic-gauche pour quitter ce métier", "§eClic-droit pour voir les détails", "§aVous exercez ce métier"));
        } else {
            menu.setItem(29, createGuiItem(Material.BRICK, "§e§l⚒ §eConstructeur", 0, false, "§8§m---------§7§m--------------§8§m---------", "§7En tant que Constructeur vous", "§7façonnez le monde de vos mains", "§8§m---------§7§m--------------§8§m---------", "§eClic-gauche pour exercer ce métier", "§eClic-droit pour voir les détails"));
        }
        if(playerJobList.contains(5)){
            menu.setItem(31, createGuiItem(Material.RAW_FISH, "§e§l⚒ §ePêcheur", 0, true, "§8§m---------§7§m--------------§8§m---------", "§7En tant que Pêcheur, votre mission est de", "§7dompter les eaux et de capturer leurs trésors", "§8§m---------§7§m--------------§8§m---------", "§eClic-gauche pour quitter ce métier", "§eClic-droit pour voir les détails", "§aVous exercez ce métier"));
        } else {
            menu.setItem(31, createGuiItem(Material.RAW_FISH, "§e§l⚒ §ePêcheur", 0, false, "§8§m---------§7§m--------------§8§m---------", "§7En tant que Pêcheur, votre mission est de", "§7dompter les eaux et de capturer leurs trésors", "§8§m---------§7§m--------------§8§m---------", "§eClic-gauche pour exercer ce métier", "§eClic-droit pour voir les détails"));
        }
        if(playerJobList.contains(6)){
            menu.setItem(33, createGuiItem(Material.IRON_HOE, "§e§l⚒ §eAgriculteur", 0, true, "§8§m---------§7§m--------------§8§m---------", "§7En tant qu'Agriculteur, votre mission est de cultiver", "§7la terre et de récolter ses précieuses ressources", "§8§m---------§7§m--------------§8§m---------", "§eClic-gauche pour quitter ce métier", "§eClic-droit pour voir les détails", "§aVous exercez ce métier"));
        } else {
            menu.setItem(33, createGuiItem(Material.IRON_HOE, "§e§l⚒ §eAgriculteur", 0, false, "§8§m---------§7§m--------------§8§m---------", "§7En tant qu'Agriculteur, votre mission est de cultiver", "§7la terre et de récolter ses précieuses ressources", "§8§m---------§7§m--------------§8§m---------", "§eClic-gauche pour exercer ce métier", "§eClic-droit pour voir les détails"));
        }
        menu.setItem(36, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, false, ""));
        menu.setItem(44, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, false, ""));
        menu.setItem(45, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, false, ""));
        menu.setItem(46, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, false, ""));
        menu.setItem(49, createGuiItem(Material.BARRIER, "§c§lFermer", 0, false, ""));
        menu.setItem(52, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, false, ""));
        menu.setItem(53, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, false, ""));
        player.updateInventory();
    }

    /**
     * Easily create ItemStack
     * @param material - Item Material (E.G Material.DIAMOND_SWORD)
     * @param name - Item display name
     * @param magicNumber - Variant of the item (available to some items)
     * @param enchantEffect - Toggle enchantment effect
     * @param lore - Lore of the item
     * @return the new ItemStack
     */
    protected ItemStack createGuiItem(final Material material, final String name, int magicNumber, boolean enchantEffect, final String... lore) {
        final ItemStack item = new ItemStack(material, 1, (short) magicNumber);
        final ItemMeta meta = item.getItemMeta();
        if(enchantEffect){
            meta.addEnchant(Enchantment.DAMAGE_ALL, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(lore));
        item.setItemMeta(meta);
        return item;
    }

    /**
     * Open menu
     */
    public void openMenu() {
        player.openInventory(menu);
    }

    /**
     * Close menu
     */
    public void closeMenu() {
        player.closeInventory();
    }

    /**
     * Handle clicking on a item in the menu
     * @param e Click Event object
     */
    @EventHandler
    public void onInventoryClick(final InventoryClickEvent e) {
        if (!e.getInventory().equals(menu)) return;
        e.getClickedInventory();
        e.setCancelled(true);
        final ItemStack clickedItem = e.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        /* Gérer le clique droit (voir les détails d'un métier) */
        if(e.getClick().equals(ClickType.RIGHT)){
            switch(clickedItem.getItemMeta().getDisplayName()){
                case "§e§l⚔ §eGuerrier":
                    closeMenu();
                    Guerrier guerrier = new Guerrier(player, plugin, dbManager);
                    guerrier.openGuerrier();
                    break;
                case "§e§l⚒ §eMineur":
                    closeMenu();
                    Mineur mineur = new Mineur(player, plugin, dbManager);
                    mineur.openMineur();
                    break;
                case "§e§l⚒ §eBûcheron":
                    closeMenu();
                    Bucheron bucheron = new Bucheron(player, plugin, dbManager);
                    bucheron.openBucheron();
                    break;
                case "§e§l⚒ §eConstructeur":
                    closeMenu();
                    Constructeur constructeur = new Constructeur(player, plugin, dbManager);
                    constructeur.openConstructeur();
                    break;
                case "§e§l⚒ §ePêcheur":
                    closeMenu();
                    Pecheur pecheur = new Pecheur(player, plugin, dbManager);
                    pecheur.openExplorateur();
                    break;
                case "§e§l⚒ §eAgriculteur":
                    closeMenu();
                    Agriculteur agriculteur = new Agriculteur(player, plugin, dbManager);
                    agriculteur.openAlchimiste();
                    break;
            }
        }
        /* Handle left-click ( join/quit job) */
        if(e.getClick().equals(ClickType.LEFT)){
            Confirm confirm;
            switch(clickedItem.getItemMeta().getDisplayName()){
                case "§e§l⚔ §eGuerrier":
                    closeMenu();
                    if(playerJobList.contains(1)){
                        confirm = new Confirm(player, plugin, createGuiItem(Material.IRON_SWORD, "§e§l⚔ §eGuerrier", 0, true, "", "§c§l§nATTENTION !", "", "§cAbandonner un métier entraînera", "§cune perte irréversible de toute la", "§cprogression actuelle !"), 1, playerJobList.contains(1), hasTwoJob, dbManager);
                    } else {
                        confirm = new Confirm(player, plugin, createGuiItem(Material.IRON_SWORD, "§e§l⚔ §eGuerrier", 0, false, ""), 1, playerJobList.contains(1), hasTwoJob, dbManager);
                    }
                    confirm.openConfirm();
                    break;
                case "§e§l⚒ §eMineur":
                    closeMenu();
                    if(playerJobList.contains(2)){
                        confirm = new Confirm(player, plugin, createGuiItem(Material.IRON_PICKAXE, "§e§l⚒ §eMineur",  0, true, "", "§c§l§nATTENTION !", "", "§cAbandonner un métier entraînera", "§cune perte irréversible de toute la", "§cprogression actuelle !"), 2, playerJobList.contains(2), hasTwoJob, dbManager);
                    } else {
                        confirm = new Confirm(player, plugin, createGuiItem(Material.IRON_PICKAXE, "§e§l⚒ §eMineur", 0, false, ""), 2, playerJobList.contains(2), hasTwoJob, dbManager);
                    }
                    confirm.openConfirm();
                    break;
                case "§e§l⚒ §eBûcheron":
                    closeMenu();
                    if(playerJobList.contains(3)){
                        confirm = new Confirm(player, plugin, createGuiItem(Material.IRON_AXE, "§e§l⚒ §eBûcheron", 0, true, "", "§c§l§nATTENTION !", "", "§cAbandonner un métier entraînera", "§cune perte irréversible de toute la", "§cprogression actuelle !"), 3, playerJobList.contains(3), hasTwoJob, dbManager);
                    } else {
                        confirm = new Confirm(player, plugin, createGuiItem(Material.IRON_AXE, "§e§l⚒ §eBûcheron", 0, false, ""), 3, playerJobList.contains(3), hasTwoJob, dbManager);
                    }
                    confirm.openConfirm();
                    break;
                case "§e§l⚒ §eConstructeur":
                    closeMenu();
                    if(playerJobList.contains(4)){
                        confirm = new Confirm(player, plugin, createGuiItem(Material.BRICK, "§e§l⚒ §eConstructeur", 0, true, "", "§c§l§nATTENTION !", "", "§cAbandonner un métier entraînera", "§cune perte irréversible de toute la", "§cprogression actuelle !"), 4, playerJobList.contains(4), hasTwoJob, dbManager);
                    } else {
                        confirm = new Confirm(player, plugin, createGuiItem(Material.BRICK, "§e§l⚒ §eConstructeur", 0, false, ""), 4, playerJobList.contains(4), hasTwoJob, dbManager);
                    }
                    confirm.openConfirm();
                    break;
                case "§e§l⚒ §ePêcheur":
                    closeMenu();
                    if(playerJobList.contains(5)){
                        confirm = new Confirm(player, plugin, createGuiItem(Material.RAW_FISH, "§e§l⚒ §ePêcheur", 0, true, "", "§c§l§nATTENTION !", "", "§cAbandonner un métier entraînera", "§cune perte irréversible de toute la", "§cprogression actuelle !"), 5, playerJobList.contains(5), hasTwoJob, dbManager);
                    } else {
                        confirm = new Confirm(player, plugin, createGuiItem(Material.RAW_FISH, "§e§l⚒ §ePêcheur", 0, false, ""), 5, playerJobList.contains(5), hasTwoJob, dbManager);
                    }
                    confirm.openConfirm();
                    break;
                case "§e§l⚒ §eAgriculteur":
                    closeMenu();
                    if(playerJobList.contains(6)){
                        confirm = new Confirm(player, plugin, createGuiItem(Material.IRON_HOE, "§e§l⚒ §eAgriculteur", 0, true, "", "§c§l§nATTENTION !", "", "§cAbandonner un métier entraînera", "§cune perte irréversible de toute la", "§cprogression actuelle !"), 6, playerJobList.contains(6), hasTwoJob, dbManager);
                    } else {
                        confirm = new Confirm(player, plugin, createGuiItem(Material.IRON_HOE, "§e§l⚒ §eAgriculteur", 0, false, ""), 6, playerJobList.contains(6), hasTwoJob, dbManager);
                    }
                    confirm.openConfirm();
                    break;
                case "§c§lFermer":
                    closeMenu();
                    break;
            }
        }
    }

    /**
     * Cancel the ability to drag items off the menu
     */
    @EventHandler
    public void onInventoryClick(final InventoryDragEvent e) {
        if (e.getInventory().equals(menu)) {
            e.setCancelled(true);
        }
    }

}
