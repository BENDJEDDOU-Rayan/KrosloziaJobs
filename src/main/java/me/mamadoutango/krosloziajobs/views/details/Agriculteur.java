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

public class Agriculteur implements Listener {

    private final Inventory alchimiste;
    private final Player player;
    private final Plugin plugin;
    private final DatabaseManager dbManager;

    public Agriculteur(Player player, Plugin plugin, DatabaseManager dbManager) {
        this.player = player;
        this.plugin = plugin;
        this.dbManager = dbManager;
        alchimiste = Bukkit.createInventory(null, 54, "Alchimiste");
        initializeAlchimiste();
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Méthode qui permet de placer les items au alchimiste
     */
    private void initializeAlchimiste() {
        alchimiste.setItem(0, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        alchimiste.setItem(1, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        alchimiste.setItem(7, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        alchimiste.setItem(8, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        alchimiste.setItem(9, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        alchimiste.setItem(17, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        alchimiste.setItem(4, createGuiItem(Material.IRON_HOE, "§e§l⚒ §eAgriculteur", 0, " ", "§eGagner de l'xp métier en", "§ecultivant les terres !"));
        alchimiste.setItem(20, createGuiItem(Material.SUGAR_CANE, "§eCanne à sucre", 0, "§eXP de métier par canne à sucre récoltée : §a1"));
        alchimiste.setItem(21, createGuiItem(Material.MELON_BLOCK, "§ePastèque", 3, "§eXP de métier par bloc de pastèque récoltée : §a4"));
        alchimiste.setItem(22, createGuiItem(Material.INK_SACK, "§eFèves de cacao", 3, "§eXP de métier par fève récoltée : §a5"));
        alchimiste.setItem(23, createGuiItem(Material.WHEAT, "§eBlé", 0, "§eXP de métier par blé récolté : §a2"));
        alchimiste.setItem(24, createGuiItem(Material.PUMPKIN, "§eCitrouille", 0, "§eXP de métier par citrouille récoltée : §a4"));
        alchimiste.setItem(30, createGuiItem(Material.NETHER_STALK, "§eVerrues du Nether", 0, "§eXP de métier par verrue récoltée : §a2"));
        alchimiste.setItem(31, createGuiItem(Material.POTATO_ITEM, "§ePomme de terre", 0, "§eXP de métier par pdt récoltée : §a2"));
        alchimiste.setItem(32, createGuiItem(Material.CARROT_ITEM, "§eCarotte", 0, "§eXP de métier par carotte récoltée : §a2"));
        alchimiste.setItem(36, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        alchimiste.setItem(44, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        alchimiste.setItem(45, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        alchimiste.setItem(46, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        alchimiste.setItem(49, createGuiItem(Material.BARRIER, "§c§lRetour", 0, ""));
        alchimiste.setItem(52, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        alchimiste.setItem(53, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
    }
    protected ItemStack createGuiItem(final Material material, final String name, int magicNumber, final String... lore) {
        final ItemStack item = new ItemStack(material, 1, (short) magicNumber);
        final ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(lore));
        item.setItemMeta(meta);
        return item;
    }

    public void openAlchimiste() {
        player.openInventory(alchimiste);
    }

    public void closeAlchimiste() {
        player.closeInventory();
        Menu menu = new Menu(player, plugin, dbManager);
        player.openInventory(menu.getMenu());
    }

    @EventHandler
    public void onInventoryClick(final InventoryClickEvent e) {
        if (!e.getInventory().equals(alchimiste)) return;
        e.getClickedInventory();
        e.setCancelled(true);
        final ItemStack clickedItem = e.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        if(e.getClick().equals(ClickType.LEFT) && clickedItem.getItemMeta().getDisplayName().equalsIgnoreCase("§c§lRetour")){
            closeAlchimiste();
        }
    }

}
