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

public class Mineur implements Listener {

    private final Inventory mineur;
    private final Player player;
    private final Plugin plugin;
    private final DatabaseManager dbManager;

    public Mineur(Player player, Plugin plugin, DatabaseManager dbManager) {
        this.player = player;
        this.plugin = plugin;
        this.dbManager = dbManager;
        mineur = Bukkit.createInventory(null, 54, "Mineur");
        initializeMineur();
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Méthode qui permet de placer les items au mineur
     */
    private void initializeMineur() {
        mineur.setItem(0, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        mineur.setItem(1, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        mineur.setItem(7, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        mineur.setItem(8, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        mineur.setItem(9, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        mineur.setItem(17, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        mineur.setItem(4, createGuiItem(Material.IRON_PICKAXE, "§e§l⚒ §eMineur", 0,  " ", "§eGagner de l'xp métier en", "§ecassant des minerais !"));
        mineur.setItem(20, createGuiItem(Material.COAL_ORE, "§8§lMinerai de charbon", 0, "§eXP de métier par minerai cassé : §a5"));
        mineur.setItem(21, createGuiItem(Material.IRON_ORE, "§7§lMinerai de fer", 0, "§eXP de métier par minerai cassé : §a5"));
        mineur.setItem(22, createGuiItem(Material.GOLD_ORE, "§e§lMinerai d'or", 0, "§eXP de métier par minerai cassé : §a5"));
        mineur.setItem(23, createGuiItem(Material.DIAMOND_ORE, "§b§lMinerai de diamant", 0, "§eXP de métier par minerai cassé : §a5"));
        mineur.setItem(24, createGuiItem(Material.REDSTONE_ORE, "§4§lMinerai de redstone", 0, "§eXP de métier par minerai cassé : §a5"));
        mineur.setItem(36, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        mineur.setItem(30, createGuiItem(Material.LAPIS_ORE, "§9§lMinerai de lapis-lazuli", 0, "§eXP de métier par minerai cassé : §a5"));
        mineur.setItem(31, createGuiItem(Material.EMERALD_ORE, "§a§lMinerai d'émeraude", 0, "§eXP de métier par minerai cassé : §a10"));
        mineur.setItem(32, createGuiItem(Material.QUARTZ_ORE, "§f§lMinerai de quartz", 0, "§eXP de métier par minerai cassé : §a5"));
        mineur.setItem(44, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        mineur.setItem(45, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        mineur.setItem(46, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        mineur.setItem(49, createGuiItem(Material.BARRIER, "§c§lRetour", 0, ""));
        mineur.setItem(52, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        mineur.setItem(53, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
    }
    protected ItemStack createGuiItem(final Material material, final String name, int magicNumber, final String... lore) {
        final ItemStack item = new ItemStack(material, 1, (short) magicNumber);
        final ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(lore));
        item.setItemMeta(meta);
        return item;
    }

    public void openMineur() {
        player.openInventory(mineur);
    }

    public void closeMineur() {
        player.closeInventory();
        Menu menu = new Menu(player, plugin, dbManager);
        player.openInventory(menu.getMenu());
    }

    @EventHandler
    public void onInventoryClick(final InventoryClickEvent e) {
        if (!e.getInventory().equals(mineur)) return;
        e.getClickedInventory();
        e.setCancelled(true);
        final ItemStack clickedItem = e.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        if(e.getClick().equals(ClickType.LEFT) && clickedItem.getItemMeta().getDisplayName().equalsIgnoreCase("§c§lRetour")){
            closeMineur();
        }
    }

}
