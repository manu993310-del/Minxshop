package com.minxsmp.shop;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class MinxShop extends JavaPlugin implements Listener, CommandExecutor {

    private static Economy econ = null;
    private final Map<Material, Double> sellPrices = new HashMap<>();
    private final Map<String, List<ItemStack>> categories = new LinkedHashMap<>();
    private final Map<UUID, String> currentCategory = new HashMap<>();
    private final Map<UUID, Integer> currentPage = new HashMap<>();

    @Override
    public void onEnable() {
        if (!setupEconomy()) {
            getLogger().severe("Vault not found! Disabling MinxShop.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        setupSellPrices();
        setupCategories();
        getCommand("shop").setExecutor(this);
        getCommand("sell").setExecutor(this);
        getServer().getPluginManager().registerEvents(this, this);
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        econ = rsp.getProvider();
        return econ != null;
    }

    private void setupSellPrices() {
        sellPrices.put(Material.COBBLESTONE, 1.0);
        sellPrices.put(Material.STONE, 2.0);
        sellPrices.put(Material.DIRT, 1.0);
        sellPrices.put(Material.SAND, 2.0);
        sellPrices.put(Material.OAK_LOG, 5.0);
        sellPrices.put(Material.SPRUCE_LOG, 5.0);
        sellPrices.put(Material.BIRCH_LOG, 5.0);
        sellPrices.put(Material.IRON_INGOT, 25.0);
        sellPrices.put(Material.GOLD_INGOT, 40.0);
        sellPrices.put(Material.DIAMOND, 250.0);
        sellPrices.put(Material.EMERALD, 300.0);
        sellPrices.put(Material.NETHERITE_INGOT, 5000.0);
        sellPrices.put(Material.ROTTEN_FLESH, 3.0);
        sellPrices.put(Material.BONE, 5.0);
        sellPrices.put(Material.GUNPOWDER, 10.0);
        sellPrices.put(Material.ENDER_PEARL, 20.0);
        sellPrices.put(Material.BLAZE_ROD, 35.0);
        sellPrices.put(Material.SLIME_BALL, 15.0);
    }

    private void setupCategories() {
        // 1. WOOD
        categories.put("Wood", List.of(
                createShopItem(Material.OAK_LOG, "&fOak Log", 10),
                createShopItem(Material.SPRUCE_LOG, "&fSpruce Log", 10),
                createShopItem(Material.BIRCH_LOG, "&fBirch Log", 10),
                createShopItem(Material.JUNGLE_LOG, "&fJungle Log", 12),
                createShopItem(Material.ACACIA_LOG, "&fAcacia Log", 12),
                createShopItem(Material.DARK_OAK_LOG, "&fDark Oak Log", 12),
                createShopItem(Material.MANGROVE_LOG, "&fMangrove Log", 15),
                createShopItem(Material.CHERRY_LOG, "&fCherry Log", 15),
                createShopItem(Material.CRIMSON_STEM, "&cCrimson Stem", 20),
                createShopItem(Material.WARPED_STEM, "&3Warped Stem", 20),
                createShopItem(Material.OAK_PLANKS, "&fOak Planks", 4),
                createShopItem(Material.SPRUCE_PLANKS, "&fSpruce Planks", 4),
                createShopItem(Material.BIRCH_PLANKS, "&fBirch Planks", 4),
                createShopItem(Material.DARK_OAK_PLANKS, "&fDark Oak Planks", 4)
        ));

        // 2. BLOCKS
        categories.put("Blocks", List.of(
                createShopItem(Material.COBBLESTONE, "&fCobblestone", 2),
                createShopItem(Material.STONE, "&fStone", 4),
                createShopItem(Material.STONE_BRICKS, "&fStone Bricks", 6),
                createShopItem(Material.DIRT, "&fDirt", 2),
                createShopItem(Material.GRASS_BLOCK, "&aGrass Block", 5),
                createShopItem(Material.SAND, "&fSand", 3),
                createShopItem(Material.RED_SAND, "&cRed Sand", 4),
                createShopItem(Material.GRAVEL, "&7Gravel", 3),
                createShopItem(Material.GLASS, "&fGlass", 5),
                createShopItem(Material.WHITE_CONCRETE, "&fWhite Concrete", 8),
                createShopItem(Material.BLACK_CONCRETE, "&8Black Concrete", 8),
                createShopItem(Material.TERRACOTTA, "&6Terracotta", 6),
                createShopItem(Material.QUARTZ_BLOCK, "&fQuartz Block", 25),
                createShopItem(Material.OBSIDIAN, "&5Obsidian", 100)
        ));

        // 3. REDSTONE
        categories.put("Redstone", List.of(
                createShopItem(Material.REDSTONE, "&cRedstone Dust", 10),
                createShopItem(Material.REDSTONE_BLOCK, "&cRedstone Block", 90),
                createShopItem(Material.REDSTONE_TORCH, "&cRedstone Torch", 15),
                createShopItem(Material.REPEATER, "&fRepeater", 30),
                createShopItem(Material.COMPARATOR, "&fComparator", 40),
                createShopItem(Material.PISTON, "&fPiston", 50),
                createShopItem(Material.STICKY_PISTON, "&aSticky Piston", 80),
                createShopItem(Material.OBSERVER, "&fObserver", 60),
                createShopItem(Material.HOPPER, "&7Hopper", 150),
                createShopItem(Material.DROPPER, "&7Dropper", 30),
                createShopItem(Material.DISPENSER, "&7Dispenser", 40),
                createShopItem(Material.SLIME_BLOCK, "&aSlime Block", 200),
                createShopItem(Material.HONEY_BLOCK, "&6Honey Block", 200)
        ));

        // 4. ORES & BLOCKS
        categories.put("Ores & Blocks", List.of(
                createShopItem(Material.COAL, "&8Coal", 15),
                createShopItem(Material.COAL_BLOCK, "&8Coal Block", 135),
                createShopItem(Material.IRON_INGOT, "&fIron Ingot", 50),
                createShopItem(Material.IRON_BLOCK, "&fIron Block", 450),
                createShopItem(Material.GOLD_INGOT, "&6Gold Ingot", 80),
                createShopItem(Material.GOLD_BLOCK, "&6Gold Block", 720),
                createShopItem(Material.DIAMOND, "&bDiamond", 500),
                createShopItem(Material.DIAMOND_BLOCK, "&bDiamond Block", 4500),
                createShopItem(Material.EMERALD, "&aEmerald", 600),
                createShopItem(Material.EMERALD_BLOCK, "&aEmerald Block", 5400),
                createShopItem(Material.NETHERITE_INGOT, "&8Netherite Ingot", 15000),
                createShopItem(Material.NETHERITE_BLOCK, "&8Netherite Block", 135000)
        ));

        // 5. MOB DROPS (No Nether Star)
        categories.put("Mob Drops", List.of(
                createShopItem(Material.ROTTEN_FLESH, "&fRotten Flesh", 10),
                createShopItem(Material.BONE, "&fBone", 15),
                createShopItem(Material.STRING, "&fString", 12),
                createShopItem(Material.SPIDER_EYE, "&cSpider Eye", 15),
                createShopItem(Material.GUNPOWDER, "&7Gunpowder", 25),
                createShopItem(Material.ENDER_PEARL, "&3Ender Pearl", 50),
                createShopItem(Material.BLAZE_ROD, "&6Blaze Rod", 80),
                createShopItem(Material.SLIME_BALL, "&aSlimeball", 40),
                createShopItem(Material.MAGMA_CREAM, "&6Magma Cream", 45),
                createShopItem(Material.GHAST_TEAR, "&fGhast Tear", 150),
                createShopItem(Material.PHANTOM_MEMBRANE, "&7Phantom Membrane", 100),
                createShopItem(Material.LEATHER, "&6Leather", 20)
        ));

        // 6. DECORATION
        categories.put("Decoration", List.of(
                createShopItem(Material.LANTERN, "&6Lantern", 20),
                createShopItem(Material.SOUL_LANTERN, "&bSoul Lantern", 25),
                createShopItem(Material.SEA_LANTERN, "&bSea Lantern", 50),
                createShopItem(Material.GLOWSTONE, "&eGlowstone", 30),
                createShopItem(Material.SHROOMLIGHT, "&6Shroomlight", 40),
                createShopItem(Material.BOOKSHELF, "&6Bookshelf", 40),
                createShopItem(Material.WHITE_WOOL, "&fWhite Wool", 10),
                createShopItem(Material.PAINTING, "&ePainting", 15),
                createShopItem(Material.ITEM_FRAME, "&6Item Frame", 15),
                createShopItem(Material.GLOW_ITEM_FRAME, "&bGlow Item Frame", 30),
                createShopItem(Material.FLOWER_POT, "&cFlower Pot", 10),
                createShopItem(Material.CANDLE, "&fCandle", 12)
        ));

        // 7. FOOD
        categories.put("Food", List.of(
                createShopItem(Material.COOKED_BEEF, "&6Steak", 10),
                createShopItem(Material.COOKED_PORKCHOP, "&dCooked Porkchop", 10),
                createShopItem(Material.GOLDEN_CARROT, "&eGolden Carrot", 25),
                createShopItem(Material.GOLDEN_APPLE, "&6Golden Apple", 250),
                createShopItem(Material.BREAD, "&fBread", 8),
                createShopItem(Material.BAKED_POTATO, "&eBaked Potato", 6),
                createShopItem(Material.CAKE, "&fCake", 50)
        ));

        // 8. PVP & STUFF
        categories.put("PvP & Stuff", List.of(
                createEnchantedItem(Material.DIAMOND_HELMET, "&bPvP Helmet", 5000, Map.of(Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1)),
                createEnchantedItem(Material.DIAMOND_CHESTPLATE, "&bPvP Chestplate", 8000, Map.of(Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1)),
                createEnchantedItem(Material.DIAMOND_LEGGINGS, "&bPvP Leggings", 7000, Map.of(Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1)),
                createEnchantedItem(Material.DIAMOND_BOOTS, "&bPvP Boots", 5000, Map.of(Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1)),
                createEnchantedItem(Material.DIAMOND_SWORD, "&bPvP Sword", 6000, Map.of(Enchantment.SHARPNESS, 4, Enchantment.LOOTING, 2, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1)),
                createShopItem(Material.TOTEM_OF_UNDYING, "&eTotem of Undying", 100000),
                createShopItem(Material.MACE, "&6Heavy Mace", 10000000),
                createShopItem(Material.ELYTRA, "&dWings Elytra", 10000000),
                createShopItem(Material.END_CRYSTAL, "&dEnd Crystal", 5000),
                createShopItem(Material.RESPAWN_ANCHOR, "&5Respawn Anchor", 8000)
        ));

        // 9. MISCELLANEOUS
        categories.put("Miscellaneous", List.of(
                createShopItem(Material.ENDER_CHEST, "&5Ender Chest", 1000),
                createShopItem(Material.WATER_BUCKET, "&bWater Bucket", 100),
                createShopItem(Material.LAVA_BUCKET, "&6Lava Bucket", 200),
                createShopItem(Material.POWDER_SNOW_BUCKET, "&fPowder Snow (Ice) Bucket", 250),
                createShopItem(Material.POTION, "&bWater Bottle", 50),
                createShopItem(Material.ICE, "&bIce", 30),
                createShopItem(Material.PACKED_ICE, "&bPacked Ice", 80),
                createShopItem(Material.BLUE_ICE, "&3Blue Ice", 150),
                createShopItem(Material.EXPERIENCE_BOTTLE, "&aXP Bottle", 100),
                createShopItem(Material.NAME_TAG, "&eName Tag", 500),
                createShopItem(Material.SADDLE, "&6Saddle", 400),
                createShopItem(Material.SHULKER_BOX, "&dShulker Box", 25000),
                createShopItem(Material.LEAD, "&eLead", 150)
        ));

        // 10. SPAWNERS (1 Million each)
        categories.put("Spawners", List.of(
                createShopItem(Material.SPAWNER, "&aZombie Spawner", 1000000),
                createShopItem(Material.SPAWNER, "&fSkeleton Spawner", 1000000),
                createShopItem(Material.SPAWNER, "&cSpider Spawner", 1000000),
                createShopItem(Material.SPAWNER, "&2Creeper Spawner", 1000000),
                createShopItem(Material.SPAWNER, "&6Blaze Spawner", 1000000),
                createShopItem(Material.SPAWNER, "&bIron Golem Spawner", 1000000)
        ));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;

        if (command.getName().equalsIgnoreCase("shop")) {
            openMainShop(player);
        } else if (command.getName().equalsIgnoreCase("sell")) {
            openSellGUI(player);
        }
        return true;
    }

    // --- MAIN SHOP (27 SLOTS) ---
    public void openMainShop(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_GRAY + "» " + ChatColor.GOLD + "" + ChatColor.BOLD + "MINX SHOP");

        ItemStack glass = createItem(Material.WHITE_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; i++) inv.setItem(i, glass);

        // Row 1: Main Categories (Slots 1-7)
        inv.setItem(1, createItem(Material.OAK_LOG, "&6&lWood", List.of("&7Logs, Planks & Wood items")));
        inv.setItem(2, createItem(Material.GRASS_BLOCK, "&a&lBlocks", List.of("&7Building blocks & stones")));
        inv.setItem(3, createItem(Material.REDSTONE, "&c&lRedstone", List.of("&7Pistons, Hoppers & Redstone")));
        inv.setItem(4, createItem(Material.DIAMOND_BLOCK, "&b&lOres & Blocks", List.of("&7Iron, Diamond, Gold & Blocks")));
        inv.setItem(5, createItem(Material.BLAZE_ROD, "&e&lMob Drops", List.of("&7Mob loot (No Nether Star)")));
        inv.setItem(6, createItem(Material.LANTERN, "&d&lDecoration", List.of("&7Lanterns, Flowers & Decor")));
        inv.setItem(7, createItem(Material.GOLDEN_APPLE, "&6&lFood", List.of("&7Golden Apples, Steak & Food")));

        // Row 2: PvP & Miscellaneous (Slots 12 & 14)
        inv.setItem(12, createItem(Material.NETHERITE_SWORD, "&4&lPvP & Stuff", List.of("&7Prot 4 Armor, Mace, Elytra, Totems")));
        inv.setItem(14, createItem(Material.ENDER_CHEST, "&3&lMiscellaneous", List.of("&7Ender Chest, Buckets, Ice & Special items")));

        // Row 3: Spawners ekdum neeche beech mein (Slot 22)
        inv.setItem(22, createItem(Material.SPAWNER, "&5&lSpawners", List.of("&7All Spawners ($1,000,000 each)")));

        // Bottom Right Corner Close Button (Slot 26)
        inv.setItem(26, createItem(Material.BARRIER, "&c&lClose Menu", List.of("&7Click to exit shop")));

        player.openInventory(inv);
    }

    // --- CATEGORY SHOP WITH PAGINATION ---
    public void openCategory(Player player, String category, int page) {
        List<ItemStack> items = categories.getOrDefault(category, List.of());
        int itemsPerPage = 7; // Slots 10 to 16
        int maxPages = Math.max(1, (int) Math.ceil((double) items.size() / itemsPerPage));
        page = Math.max(0, Math.min(page, maxPages - 1));

        currentCategory.put(player.getUniqueId(), category);
        currentPage.put(player.getUniqueId(), page);

        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_GRAY + "Shop » " + ChatColor.BOLD + category + " (" + (page + 1) + "/" + maxPages + ")");
        ItemStack glass = createItem(Material.WHITE_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; i++) inv.setItem(i, glass);

        int start = page * itemsPerPage;
        for (int i = 0; i < itemsPerPage && (start + i) < items.size(); i++) {
            inv.setItem(10 + i, items.get(start + i));
        }

        // Previous Page (Slot 18) & Next Page (Slot 25) & Back Button (Slot 26)
        if (page > 0) {
            inv.setItem(18, createItem(Material.ARROW, "&e« Previous Page", List.of("&7Go to page " + page)));
        }
        if (page < maxPages - 1) {
            inv.setItem(25, createItem(Material.ARROW, "&aNext Page »", List.of("&7Go to page " + (page + 2))));
        }
        inv.setItem(26, createItem(Material.BARRIER, "&c« Back to Shop", List.of("&7Return to main categories")));

        player.openInventory(inv);
    }

    // --- QUANTITY BUY MENU (1, 16, 32, 64) ---
    public void openBuyMenu(Player player, ItemStack targetItem, double unitPrice) {
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_GRAY + "Buy Amount");
        ItemStack glass = createItem(Material.WHITE_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; i++) inv.setItem(i, glass);

        int[] amounts = {1, 16, 32, 64};
        int[] slots = {10, 12, 14, 16};

        for (int i = 0; i < amounts.length; i++) {
            int amt = amounts[i];
            if (amt > targetItem.getMaxStackSize()) continue;
            ItemStack display = targetItem.clone();
            display.setAmount(amt);
            ItemMeta meta = display.getItemMeta();
            meta.setLore(List.of(
                    ChatColor.GRAY + "Amount: " + ChatColor.YELLOW + amt,
                    ChatColor.GRAY + "Total Price: " + ChatColor.GREEN + "$" + (long) (unitPrice * amt),
                    ChatColor.YELLOW + "Click to Buy!"
            ));
            display.setItemMeta(meta);
            inv.setItem(slots[i], display);
        }

        inv.setItem(26, createItem(Material.BARRIER, "&c« Back", List.of("&7Cancel purchase")));
        player.openInventory(inv);
    }

    // --- SELL GUI (/sell) ---
    public void openSellGUI(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_GREEN + "" + ChatColor.BOLD + "SELL ITEMS (Close to Sell)");
        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;
        String title = e.getView().getTitle();

        if (title.contains("MINX SHOP")) {
            e.setCancelled(true);
            ItemStack clicked = e.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.WHITE_STAINED_GLASS_PANE) return;

            if (clicked.getType() == Material.BARRIER) {
                player.closeInventory();
                return;
            }
            String catName = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
            openCategory(player, catName, 0);
        }
        else if (title.startsWith(ChatColor.DARK_GRAY + "Shop » ")) {
            e.setCancelled(true);
            ItemStack clicked = e.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.WHITE_STAINED_GLASS_PANE) return;

            String cat = currentCategory.getOrDefault(player.getUniqueId(), "Wood");
            int page = currentPage.getOrDefault(player.getUniqueId(), 0);

            if (clicked.getType() == Material.BARRIER) {
                openMainShop(player);
                return;
            }
            if (clicked.getType() == Material.ARROW) {
                String name = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
                if (name.contains("Next")) openCategory(player, cat, page + 1);
                else openCategory(player, cat, page - 1);
                return;
            }

            double price = extractPrice(clicked);
            if (price > 0) {
                if (e.isRightClick() && clicked.getMaxStackSize() > 1) {
                    openBuyMenu(player, clicked, price);
                } else {
                    processPurchase(player, clicked, 1, price);
                }
            }
        }
        else if (title.equals(ChatColor.DARK_GRAY + "Buy Amount")) {
            e.setCancelled(true);
            ItemStack clicked = e.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.WHITE_STAINED_GLASS_PANE) return;

            if (clicked.getType() == Material.BARRIER) {
                String cat = currentCategory.getOrDefault(player.getUniqueId(), "Wood");
                int page = currentPage.getOrDefault(player.getUniqueId(), 0);
                openCategory(player, cat, page);
                return;
            }
            double totalPrice = extractPrice(clicked);
            if (totalPrice > 0) {
                processPurchase(player, clicked, clicked.getAmount(), totalPrice);
            }
        }
    }

    @EventHandler
    public void onSellClose(InventoryCloseEvent e) {
        if (!e.getView().getTitle().contains("SELL ITEMS")) return;
        Player player = (Player) e.getPlayer();
        double totalEarned = 0;

        for (ItemStack item : e.getInventory().getContents()) {
            if (item == null || item.getType() == Material.AIR) continue;
            if (sellPrices.containsKey(item.getType())) {
                totalEarned += sellPrices.get(item.getType()) * item.getAmount();
            } else {
                player.getInventory().addItem(item);
            }
        }

        if (totalEarned > 0) {
            econ.depositPlayer(player, totalEarned);
            player.sendMessage(ChatColor.GREEN + "✔ Sold items for " + ChatColor.GOLD + "$" + (long) totalEarned + ChatColor.GREEN + "!");
        }
    }

    // Spawner place karne par sahi mob set karne ke liye
    @EventHandler
    public void onSpawnerPlace(BlockPlaceEvent e) {
        ItemStack item = e.getItemInHand();
        if (item.getType() == Material.SPAWNER && item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
            String name = ChatColor.stripColor(item.getItemMeta().getDisplayName()).toUpperCase();
            if (e.getBlockPlaced().getState() instanceof CreatureSpawner spawner) {
                if (name.contains("ZOMBIE")) spawner.setSpawnedType(EntityType.ZOMBIE);
                else if (name.contains("SKELETON")) spawner.setSpawnedType(EntityType.SKELETON);
                else if (name.contains("SPIDER")) spawner.setSpawnedType(EntityType.SPIDER);
                else if (name.contains("CREEPER")) spawner.setSpawnedType(EntityType.CREEPER);
                else if (name.contains("BLAZE")) spawner.setSpawnedType(EntityType.BLAZE);
                else if (name.contains("IRON GOLEM")) spawner.setSpawnedType(EntityType.IRON_GOLEM);
                spawner.update();
            }
        }
    }

    private void processPurchase(Player player, ItemStack displayItem, int amount, double totalCost) {
        if (econ.getBalance(player) < totalCost) {
            player.sendMessage(ChatColor.RED + "✘ आपके पास पर्याप्त पैसे नहीं हैं! (Need: $" + (long) totalCost + ")");
            return;
        }
        econ.withdrawPlayer(player, totalCost);
        ItemStack giveItem = displayItem.clone();
        giveItem.setAmount(amount);
        ItemMeta meta = giveItem.getItemMeta();
        meta.setLore(null);
        giveItem.setItemMeta(meta);

        player.getInventory().addItem(giveItem);
        player.sendMessage(ChatColor.GREEN + "✔ खरीदा गया: " + ChatColor.YELLOW + amount + "x " + ChatColor.stripColor(meta.getDisplayName()) + ChatColor.GRAY + " ($" + (long) totalCost + ")");
    }

    private double extractPrice(ItemStack item) {
        if (!item.hasItemMeta() || !item.getItemMeta().hasLore()) return -1;
        for (String line : item.getItemMeta().getLore()) {
            String stripped = ChatColor.stripColor(line);
            if (stripped.contains("$")) {
                String num = stripped.replaceAll("[^0-9]", "");
                if (!num.isEmpty()) return Double.parseDouble(num);
            }
        }
        return -1;
    }

    private ItemStack createItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
        if (lore != null) {
            List<String> colored = new ArrayList<>();
            for (String l : lore) colored.add(ChatColor.translateAlternateColorCodes('&', l));
            meta.setLore(colored);
        }
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createShopItem(Material mat, String name, long price) {
        return createItem(mat, name, List.of(
                "&7Price: &a$" + price,
                "&eLeft-Click: &7Buy 1",
                "&eRight-Click: &7Buy 16 / 32 / 64"
        ));
    }

    private ItemStack createEnchantedItem(Material mat, String name, long price, Map<Enchantment, Integer> enchants) {
        ItemStack item = createShopItem(mat, name, price);
        ItemMeta meta = item.getItemMeta();
        for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
            meta.addEnchant(entry.getKey(), entry.getValue(), true);
        }
        item.setItemMeta(meta);
        return item;
    }
}
