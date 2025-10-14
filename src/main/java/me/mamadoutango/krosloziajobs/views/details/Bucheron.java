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

public class Bucheron implements Listener {

    private final Inventory bucheron;
    private final Player player;
    private final Plugin plugin;
    private final DatabaseManager dbManager;

    public Bucheron(Player player, Plugin plugin, DatabaseManager dbManager) {
        this.player = player;
        this.plugin = plugin;
        this.dbManager = dbManager;
        bucheron = Bukkit.createInventory(null, 54, "Bucheron");
        initializeBucheron();
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Méthode qui permet de placer les items au bucheron
     */
    private void initializeBucheron() {
        bucheron.setItem(0, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        bucheron.setItem(1, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        bucheron.setItem(7, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        bucheron.setItem(8, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        bucheron.setItem(9, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        bucheron.setItem(17, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        bucheron.setItem(4, createGuiItem(Material.IRON_AXE, "§e§l⚒ §eBucheron", 0, " ", "§eGagner de l'xp métier", "§een cassant du bois !"));
        bucheron.setItem(21, createGuiItem(Material.LOG, "§eBois de chêne", 0, "§eXP de métier par bois cassé : §a2"));
        bucheron.setItem(22, createGuiItem(Material.LOG, "§eBois de sapin", 1, "§eXP de métier par bois cassé : §a2"));
        bucheron.setItem(23, createGuiItem(Material.LOG, "§eBois de bouleau", 2, "§eXP de métier par bois cassé : §a2"));
        bucheron.setItem(36, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));

        bucheron.setItem(30, createGuiItem(Material.LOG, "§eBois d'acajou", 3, "§eXP de métier par bois cassé : §a2"));
        bucheron.setItem(31, createGuiItem(Material.LOG_2, "§eBois d'acacia", 0, "§eXP de métier par bois cassé : §a2"));
        bucheron.setItem(32, createGuiItem(Material.LOG_2, "§eBois de chêne noir", 0, "§eXP de métier par bois cassé : §a2"));
        bucheron.setItem(44, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        bucheron.setItem(45, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        bucheron.setItem(46, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        bucheron.setItem(49, createGuiItem(Material.BARRIER, "§c§lRetour", 0, ""));
        bucheron.setItem(52, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        bucheron.setItem(53, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
    }
    protected ItemStack createGuiItem(final Material material, final String name, int magicNumber, final String... lore) {
        final ItemStack item = new ItemStack(material, 1, (short) magicNumber);
        final ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(lore));
        item.setItemMeta(meta);
        return item;
    }

    public void openBucheron() {
        player.openInventory(bucheron);
    }

    public void closeBucheron() {
        player.closeInventory();
        Menu menu = new Menu(player, plugin, dbManager);
        player.openInventory(menu.getMenu());
    }

    @EventHandler
    public void onInventoryClick(final InventoryClickEvent e) {
        if (!e.getInventory().equals(bucheron)) return;
        e.getClickedInventory();
        e.setCancelled(true);
        final ItemStack clickedItem = e.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        if(e.getClick().equals(ClickType.LEFT) && clickedItem.getItemMeta().getDisplayName().equalsIgnoreCase("§c§lRetour")){
            closeBucheron();
        }
    }

}
