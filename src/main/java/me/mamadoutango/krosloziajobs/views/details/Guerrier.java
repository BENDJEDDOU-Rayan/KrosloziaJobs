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

public class Guerrier implements Listener {
    
    private final Inventory guerrier;
    private final Player player;
    private final Plugin plugin;
    private final DatabaseManager dbManager;
    
    public Guerrier(Player player, Plugin plugin, DatabaseManager dbManager) {
        this.player = player;
        this.plugin = plugin;
        this.dbManager = dbManager;
        guerrier = Bukkit.createInventory(null, 54, "Guerrier");
        initializeGuerrier();
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Méthode qui permet de placer les items au guerrier
     */
    private void initializeGuerrier() {
        guerrier.setItem(0, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        guerrier.setItem(1, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        guerrier.setItem(7, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        guerrier.setItem(8, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        guerrier.setItem(9, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        guerrier.setItem(17, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        guerrier.setItem(13, createGuiItem(Material.IRON_SWORD, "§e§l⚔ §eGuerrier", 0, " ", "§eGagner de l'xp métier en", "§etuant d'autres joueurs !"));
        guerrier.setItem(31, createGuiItem(Material.SKULL_ITEM, "§a§lGain", 3, "§eXP de métier par joueur tué : §a15"));
        guerrier.setItem(36, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        guerrier.setItem(44, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        guerrier.setItem(45, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        guerrier.setItem(46, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        guerrier.setItem(49, createGuiItem(Material.BARRIER, "§c§lRetour", 0, ""));
        guerrier.setItem(52, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        guerrier.setItem(53, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
    }
    protected ItemStack createGuiItem(final Material material, final String name, int magicNumber, final String... lore) {
        final ItemStack item = new ItemStack(material, 1, (short) magicNumber);
        final ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(lore));
        item.setItemMeta(meta);
        return item;
    }

    public void openGuerrier() {
        player.openInventory(guerrier);
    }

    public void closeGuerrier() {
        player.closeInventory();
        Menu menu = new Menu(player, plugin, dbManager);
        player.openInventory(menu.getMenu());
    }

    @EventHandler
    public void onInventoryClick(final InventoryClickEvent e) {
        if (!e.getInventory().equals(guerrier)) return;
        e.getClickedInventory();
        e.setCancelled(true);
        final ItemStack clickedItem = e.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        if(e.getClick().equals(ClickType.LEFT) && clickedItem.getItemMeta().getDisplayName().equalsIgnoreCase("§c§lRetour")){
            closeGuerrier();
        }
    }
    
}
