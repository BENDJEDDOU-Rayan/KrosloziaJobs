package me.mamadoutango.krosloziajobs.commands;

import me.mamadoutango.krosloziajobs.utils.DatabaseManager;
import me.mamadoutango.krosloziajobs.views.Menu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Jobs implements CommandExecutor {

    private final Plugin plugin;

    private final DatabaseManager dbManager;

    public Jobs(Plugin plugin, DatabaseManager dbManager) {
        this.plugin = plugin;
        this.dbManager = dbManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String s, String[] args) {
        if(sender instanceof Player){
            Player player = (Player) sender;
            if(args.length == 0 ){
                Menu menu = new Menu(player, plugin, dbManager);
                menu.openMenu();
            }
        }
        return false;
    }
}
