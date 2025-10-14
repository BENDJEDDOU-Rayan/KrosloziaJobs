package me.mamadoutango.krosloziajobs.views.details;

import me.mamadoutango.krosloziajobs.utils.DatabaseManager;
import me.mamadoutango.krosloziajobs.views.Menu;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.Arrays;

public class Pecheur implements Listener {

    private final Inventory explorateur;
    private final Player player;
    private final Plugin plugin;
    private final DatabaseManager dbManager;

    public Pecheur(Player player, Plugin plugin, DatabaseManager dbManager) {
        this.player = player;
        this.plugin = plugin;
        this.dbManager = dbManager;
        explorateur = Bukkit.createInventory(null, 54, "Pêcheur");
        initializeExplorateur();
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Méthode qui permet de placer les items au explorateur
     */
    private void initializeExplorateur() {
        explorateur.setItem(0, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        explorateur.setItem(1, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        explorateur.setItem(7, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        explorateur.setItem(8, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        explorateur.setItem(9, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        explorateur.setItem(17, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        explorateur.setItem(13, createGuiItem(Material.RAW_FISH, "§e§l⚒ §ePêcheur", 0, " ", "§eGagner de l'xp métier", "§een pêchant !"));
        explorateur.setItem(31, createGuiItem(Material.FISHING_ROD, "§ePêcher", 0, "§eXP de métier par prise : §a5"));
        explorateur.setItem(36, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        explorateur.setItem(44, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        explorateur.setItem(45, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        explorateur.setItem(46, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        explorateur.setItem(49, createGuiItem(Material.BARRIER, "§c§lRetour", 0, ""));
        explorateur.setItem(52, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        explorateur.setItem(53, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
    }
    protected ItemStack createGuiItem(final Material material, final String name, int magicNumber, final String... lore) {
        final ItemStack item = new ItemStack(material, 1, (short) magicNumber);
        final ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(lore));
        item.setItemMeta(meta);
        return item;
    }

    public void openExplorateur() {
        player.openInventory(explorateur);
    }

    public void closeExplorateur() {
        player.closeInventory();
        Menu menu = new Menu(player, plugin, dbManager);
        player.openInventory(menu.getMenu());
    }

    @EventHandler
    public void onInventoryClick(final InventoryClickEvent e) {
        if (!e.getInventory().equals(explorateur)) return;
        e.getClickedInventory();
        e.setCancelled(true);
        final ItemStack clickedItem = e.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        if(e.getClick().equals(ClickType.LEFT) && clickedItem.getItemMeta().getDisplayName().equalsIgnoreCase("§c§lRetour")){
            closeExplorateur();
        }
    }

}
