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
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.Arrays;

public class Constructeur implements Listener {

    private final Inventory constructeur;
    private final Player player;
    private final Plugin plugin;
    private final DatabaseManager dbManager;

    private final Material[] blocs = {Material.GRASS,
    Material.GLASS, Material.ANVIL, Material.STONE_SLAB2,
    Material.BIRCH_WOOD_STAIRS, Material.OBSIDIAN, Material.GLOWSTONE,
    Material.SAND, Material.ENCHANTMENT_TABLE, Material.LOG, Material.BOOKSHELF,
    Material.STONE, Material.COBBLESTONE, Material.TNT, Material.BEACON, Material.PISTON_STICKY_BASE};
    private int blocIndex = 0; // Index pour suivre l'élément actuel dans le tableau blocs
    private BukkitTask materialRotationTask; // Tâche pour la rotation des matériaux

    public Constructeur(Player player, Plugin plugin, DatabaseManager dbManager) {
        this.player = player;
        this.plugin = plugin;
        this.dbManager = dbManager;
        constructeur = Bukkit.createInventory(null, 54, "Constructeur");
        initializeConstructeur();
        Bukkit.getPluginManager().registerEvents(this, plugin);
        startMaterialRotation(); // Démarrer la rotation des matériaux
    }

    /**
     * Méthode qui permet de placer les items au constructeur
     */
    private void initializeConstructeur() {
        constructeur.setItem(0, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        constructeur.setItem(1, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        constructeur.setItem(7, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        constructeur.setItem(8, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        constructeur.setItem(9, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        constructeur.setItem(17, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        constructeur.setItem(13, createGuiItem(Material.BRICK, "§e§l⚒ §eConstructeur", 0, " ", "§eGagner de l'xp métier en", "§eposant des blocs !"));
        constructeur.setItem(31, createGuiItem(Material.GRASS, "§aN'importe quel bloc", 3, "§eXP de métier par bloc posé : §a5"));
        constructeur.setItem(36, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        constructeur.setItem(44, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        constructeur.setItem(45, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        constructeur.setItem(46, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        constructeur.setItem(49, createGuiItem(Material.BARRIER, "§c§lRetour", 0, ""));
        constructeur.setItem(52, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
        constructeur.setItem(53, createGuiItem(Material.STAINED_GLASS_PANE, " ", 15, ""));
    }

    protected ItemStack createGuiItem(final Material material, final String name, int magicNumber, final String... lore) {
        final ItemStack item = new ItemStack(material, 1, (short) magicNumber);
        final ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(lore));
        item.setItemMeta(meta);
        return item;
    }

    private void startMaterialRotation() {
        materialRotationTask = new BukkitRunnable() {
            @Override
            public void run() {
                Material currentMaterial = blocs[blocIndex];
                constructeur.setItem(31, createGuiItem(currentMaterial, "§aN'importe quel bloc", 0, "§eXP de métier par bloc posé : §a5"));
                blocIndex = (blocIndex + 1) % blocs.length; // Passer à l'élément suivant, revenir au début si nécessaire
            }
        }.runTaskTimer(plugin, 0, 20); // 20 ticks = 1 seconde
    }

    public void openConstructeur() {
        player.openInventory(constructeur);
    }

    public void closeConstructeur() {
        player.closeInventory();
        if (materialRotationTask != null) {
            materialRotationTask.cancel(); // Annuler la tâche de rotation des matériaux
        }
        Menu menu = new Menu(player, plugin, dbManager);
        player.openInventory(menu.getMenu());
    }

    @EventHandler
    public void onInventoryClick(final InventoryClickEvent e) {
        if (!e.getInventory().equals(constructeur)) return;
        e.setCancelled(true);
        final ItemStack clickedItem = e.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        if (e.getClick().equals(ClickType.LEFT) && clickedItem.getItemMeta().getDisplayName().equalsIgnoreCase("§c§lRetour")) {
            closeConstructeur();
        }
    }

    @EventHandler
    public void onInventoryClose(final InventoryCloseEvent e) {
        if (e.getInventory().equals(constructeur)) {
            if (materialRotationTask != null) {
                materialRotationTask.cancel(); // Annuler la tâche de rotation des matériaux si l'inventaire est fermé
            }
        }
    }
}
