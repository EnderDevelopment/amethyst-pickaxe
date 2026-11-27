package com.zentira.amethystpickaxe;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public final class Main extends JavaPlugin implements Listener {

    private NamespacedKey amethystPickaxeKey;
    private Random random;

    @Override
    public void onEnable() {
        amethystPickaxeKey = new NamespacedKey(this, "amethyst_pickaxe");
        random = new Random();
        getCommand("amethystkazma").setExecutor((sender, command, label, args) -> {
            if (!(sender instanceof Player)) {
                sender.sendMessage(Component.text("This command can only be used by players.").color(NamedTextColor.RED));
                return true;
            }

            Player targetPlayer = (args.length > 0) ? Bukkit.getPlayer(args[0]) : (Player) sender;
            if (targetPlayer == null) {
                sender.sendMessage(Component.text("Oyuncu bulunamadı!").color(NamedTextColor.RED));
                return true;
            }

            ItemStack pickaxe = createAmethystPickaxe();
            targetPlayer.getInventory().addItem(pickaxe);
            sender.sendMessage(Component.text("ZENTIRA ").color(NamedTextColor.DARK_GRAY)
                .append(Component.text("» ").color(NamedTextColor.GRAY))
                .append(Component.text("Ametist Kazma ").color(NamedTextColor.LIGHT_PURPLE))
                .append(Component.text(targetPlayer.getName()).color(NamedTextColor.DARK_PURPLE))
                .append(Component.text(" adlı oyuncuya verildi!").color(NamedTextColor.LIGHT_PURPLE)));
            return true;
        });
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    private ItemStack createAmethystPickaxe() {
        ItemStack pickaxe = new ItemStack(Material.DIAMOND_PICKAXE);
        ItemMeta meta = pickaxe.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("&d&lᴀᴍᴇᴛɪ̇sᴛ ᴋᴀᴢᴍᴀ");
            List<String> lore = Arrays.asList(
                "&7Özel ametist enerjisiyle güçlendirilmiş kazma.",
                "&d• &fBlok kırarken ametist rezonansı tetikler."
            );
            meta.setLore(lore);
            meta.setCustomModelData(1001);
            PersistentDataContainer container = meta.getPersistentDataContainer();
            container.set(amethystPickaxeKey, PersistentDataType.INTEGER, 1);
            pickaxe.setItemMeta(meta);
        }
        return pickaxe;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        if (itemInHand.getType() != Material.DIAMOND_PICKAXE) {
            return;
        }

        ItemMeta meta = itemInHand.getItemMeta();
        if (meta == null) {
            return;
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();
        if (!container.has(amethystPickaxeKey, PersistentDataType.INTEGER)) {
            return;
        }

        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 1.2f);
        if (random.nextDouble() < 0.15) {
            player.getWorld().dropItemNaturally(event.getBlock().getLocation(), new ItemStack(Material.AMETHYST_SHARD));
            player.sendActionBar(Component.text("✦ Ametist rezonansı tetiklendi! (+1 Ametist Parçası)").color(NamedTextColor.LIGHT_PURPLE));
        }
    }
}