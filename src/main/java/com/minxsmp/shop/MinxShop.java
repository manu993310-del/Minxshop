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

    // Category item slots inside a 54-slot GUI (28 items per page)
    private static final int[] ITEM_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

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
        getCommand("sellall").setExecutor(this);
        getServer().getPluginManager().registerEvents(this, this);
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        econ = rsp.getProvider();
        return econ != null;
    }

    private void addShopAndSell(List<ItemStack> list, Material mat, String name, long buyPrice, double sellPrice) {
        list.add(createShopItem(mat, name, buyPrice, sellPrice));
        if (sellPrice > 0) {
            sellPrices.put(mat, sellPrice);
        }
    }

    private void setupSellPrices() {
        // Extra sellable items not directly in shop
        sellPrices.put(Material.WHEAT, 4.0);
        sellPrices.put(Material.CARROT, 3.0);
        sellPrices.put(Material.POTATO, 3.0);
        sellPrices.put(Material.SUGAR_CANE, 5.0);
        sellPrices.put(Material.CACTUS, 4.0);
        sellPrices.put(Material.MELON_SLICE, 2.0);
        sellPrices.put(Material.PUMPKIN, 6.0);
        sellPrices.put(Material.BAMBOO, 2.0);
    }

    private void setupCategories() {
        // 1. WOOD (All Logs, Stripped Logs, Planks)
        List<ItemStack> wood = new ArrayList<>();
        addShopAndSell(wood, Material.OAK_LOG, "&fOak Log", 10, 4);
        addShopAndSell(wood, Material.SPRUCE_LOG, "&fSpruce Log", 10, 4);
        addShopAndSell(wood, Material.BIRCH_LOG, "&fBirch Log", 10, 4);
        addShopAndSell(wood, Material.JUNGLE_LOG, "&fJungle Log", 12, 5);
        addShopAndSell(wood, Material.ACACIA_LOG, "&fAcacia Log", 12, 5);
        addShopAndSell(wood, Material.DARK_OAK_LOG, "&fDark Oak Log", 12, 5);
        addShopAndSell(wood, Material.MANGROVE_LOG, "&fMangrove Log", 15, 6);
        addShopAndSell(wood, Material.CHERRY_LOG, "&dCherry Log", 15, 6);
        addShopAndSell(wood, Material.CRIMSON_STEM, "&cCrimson Stem", 20, 8);
        addShopAndSell(wood, Material.WARPED_STEM, "&3Warped Stem", 20, 8);
        addShopAndSell(wood, Material.OAK_PLANKS, "&fOak Planks", 4, 1);
        addShopAndSell(wood, Material.SPRUCE_PLANKS, "&fSpruce Planks", 4, 1);
        addShopAndSell(wood, Material.BIRCH_PLANKS, "&fBirch Planks", 4, 1);
        addShopAndSell(wood, Material.DARK_OAK_PLANKS, "&fDark Oak Planks", 4, 1);
        addShopAndSell(wood, Material.CHERRY_PLANKS, "&dCherry Planks", 5, 1.5);
        addShopAndSell(wood, Material.BAMBOO_PLANKS, "&eBamboo Planks", 5, 1.5);
        addShopAndSell(wood, Material.STRIPPED_OAK_LOG, "&fStripped Oak Log", 12, 4);
        addShopAndSell(wood, Material.STRIPPED_SPRUCE_LOG, "&fStripped Spruce Log", 12, 4);
        addShopAndSell(wood, Material.STRIPPED_DARK_OAK_LOG, "&fStripped Dark Oak Log", 14, 5);
        addShopAndSell(wood, Material.STRIPPED_CHERRY_LOG, "&dStripped Cherry Log", 16, 6);
        categories.put("Wood", wood);

        // 2. BLOCKS (Huge PlumSMP Building Block Collection - 50+ Blocks across multiple pages)
        List<ItemStack> blocks = new ArrayList<>();
        addShopAndSell(blocks, Material.COBBLESTONE, "&fCobblestone", 2, 0.5);
        addShopAndSell(blocks, Material.STONE, "&fStone", 4, 1);
        addShopAndSell(blocks, Material.SMOOTH_STONE, "&fSmooth Stone", 6, 1.5);
        addShopAndSell(blocks, Material.STONE_BRICKS, "&fStone Bricks", 6, 1.5);
        addShopAndSell(blocks, Material.MOSSY_STONE_BRICKS, "&aMossy Stone Bricks", 8, 2);
        addShopAndSell(blocks, Material.DEEPSLATE, "&8Deepslate", 4, 1);
        addShopAndSell(blocks, Material.COBBLED_DEEPSLATE, "&8Cobbled Deepslate", 3, 0.8);
        addShopAndSell(blocks, Material.DEEPSLATE_BRICKS, "&8Deepslate Bricks", 8, 2);
        addShopAndSell(blocks, Material.TUFF, "&7Tuff", 5, 1);
        addShopAndSell(blocks, Material.TUFF_BRICKS, "&7Tuff Bricks", 8, 2);
        addShopAndSell(blocks, Material.GRANITE, "&cGranite", 4, 1);
        addShopAndSell(blocks, Material.DIORITE, "&fDiorite", 4, 1);
        addShopAndSell(blocks, Material.ANDESITE, "&7Andesite", 4, 1);
        addShopAndSell(blocks, Material.DIRT, "&6Dirt", 2, 0.5);
        addShopAndSell(blocks, Material.GRASS_BLOCK, "&aGrass Block", 5, 1.5);
        addShopAndSell(blocks, Material.MOSS_BLOCK, "&aMoss Block", 8, 2);
        addShopAndSell(blocks, Material.SAND, "&eSand", 3, 0.8);
        addShopAndSell(blocks, Material.RED_SAND, "&cRed Sand", 4, 1);
        addShopAndSell(blocks, Material.SANDSTONE, "&eSandstone", 6, 1.5);
        addShopAndSell(blocks, Material.GRAVEL, "&7Gravel", 3, 0.8);
        addShopAndSell(blocks, Material.CLAY, "&7Clay Block", 10, 3);
        addShopAndSell(blocks, Material.BRICKS, "&cBricks", 12, 3);
        addShopAndSell(blocks, Material.TERRACOTTA, "&6Terracotta", 8, 2);
        addShopAndSell(blocks, Material.WHITE_TERRACOTTA, "&fWhite Terracotta", 10, 2.5);
        addShopAndSell(blocks, Material.BLACK_TERRACOTTA, "&8Black Terracotta", 10, 2.5);
        addShopAndSell(blocks, Material.GLASS, "&fGlass", 5, 1);
        addShopAndSell(blocks, Material.TINTED_GLASS, "&8Tinted Glass", 25, 5);
        addShopAndSell(blocks, Material.WHITE_CONCRETE, "&fWhite Concrete", 8, 2);
        addShopAndSell(blocks, Material.BLACK_CONCRETE, "&8Black Concrete", 8, 2);
        addShopAndSell(blocks, Material.GRAY_CONCRETE, "&7Gray Concrete", 8, 2);
        addShopAndSell(blocks, Material.LIGHT_BLUE_CONCRETE, "&bLight Blue Concrete", 8, 2);
        addShopAndSell(blocks, Material.RED_CONCRETE, "&cRed Concrete", 8, 2);
        addShopAndSell(blocks, Material.YELLOW_CONCRETE, "&eYellow Concrete", 8, 2);
        addShopAndSell(blocks, Material.LIME_CONCRETE, "&aLime Concrete", 8, 2);
        addShopAndSell(blocks, Material.QUARTZ_BLOCK, "&fQuartz Block", 25, 8);
        addShopAndSell(blocks, Material.SMOOTH_QUARTZ, "&fSmooth Quartz", 30, 9);
        addShopAndSell(blocks, Material.QUARTZ_PILLAR, "&fQuartz Pillar", 30, 9);
        addShopAndSell(blocks, Material.NETHERRACK, "&cNetherrack", 2, 0.5);
        addShopAndSell(blocks, Material.NETHER_BRICKS, "&4Nether Bricks", 10, 2.5);
        addShopAndSell(blocks, Material.SOUL_SAND, "&8Soul Sand", 12, 3);
        addShopAndSell(blocks, Material.BLACKSTONE, "&8Blackstone", 8, 2);
        addShopAndSell(blocks, Material.POLISHED_BLACKSTONE_BRICKS, "&8Polished Blackstone Bricks", 12, 3);
        addShopAndSell(blocks, Material.BASALT, "&7Basalt", 8, 2);
        addShopAndSell(blocks, Material.END_STONE, "&eEnd Stone", 15, 4);
        addShopAndSell(blocks, Material.END_STONE_BRICKS, "&eEnd Stone Bricks", 20, 5);
        addShopAndSell(blocks, Material.PURPUR_BLOCK, "&dPurpur Block", 25, 6);
        addShopAndSell(blocks, Material.PRISMARINE, "&3Prismarine", 20, 5);
        addShopAndSell(blocks, Material.DARK_PRISMARINE, "&3Dark Prismarine", 30, 8);
        addShopAndSell(blocks, Material.OBSIDIAN, "&5Obsidian", 100, 30);
        addShopAndSell(blocks, Material.CRYING_OBSIDIAN, "&5Crying Obsidian", 250, 75);
        categories.put("Blocks", blocks);

        // 3. REDSTONE
        List<ItemStack> redstone = new ArrayList<>();
        addShopAndSell(redstone, Material.REDSTONE, "&cRedstone Dust", 10, 3);
        addShopAndSell(redstone, Material.REDSTONE_BLOCK, "&cRedstone Block", 90, 27);
        addShopAndSell(redstone, Material.REDSTONE_TORCH, "&cRedstone Torch", 15, 4);
        addShopAndSell(redstone, Material.REPEATER, "&fRepeater", 30, 8);
        addShopAndSell(redstone, Material.COMPARATOR, "&fComparator", 40, 10);
        addShopAndSell(redstone, Material.PISTON, "&fPiston", 50, 15);
        addShopAndSell(redstone, Material.STICKY_PISTON, "&aSticky Piston", 80, 25);
        addShopAndSell(redstone, Material.OBSERVER, "&fObserver", 60, 18);
        addShopAndSell(redstone, Material.HOPPER, "&7Hopper", 150, 45);
        addShopAndSell(redstone, Material.DROPPER, "&7Dropper", 30, 8);
        addShopAndSell(redstone, Material.DISPENSER, "&7Dispenser", 40, 12);
        addShopAndSell(redstone, Material.CRAFTER, "&6Crafter", 80, 20);
        addShopAndSell(redstone, Material.SLIME_BLOCK, "&aSlime Block", 200, 60);
        addShopAndSell(redstone, Material.HONEY_BLOCK, "&6Honey Block", 200, 60);
        addShopAndSell(redstone, Material.REDSTONE_LAMP, "&eRedstone Lamp", 45, 12);
        addShopAndSell(redstone, Material.TARGET, "&cTarget Block", 50, 15);
        addShopAndSell(redstone, Material.DAYLIGHT_DETECTOR, "&eDaylight Detector", 60, 15);
        addShopAndSell(redstone, Material.LEVER, "&7Lever", 5, 1);
        addShopAndSell(redstone, Material.STONE_BUTTON, "&7Stone Button", 5, 1);
        addShopAndSell(redstone, Material.TRIPWIRE_HOOK, "&7Tripwire Hook", 15, 4);
        categories.put("Redstone", redstone);

        // 4. ORES & BLOCKS
        List<ItemStack> ores = new ArrayList<>();
        addShopAndSell(ores, Material.COAL, "&8Coal", 15, 5);
        addShopAndSell(ores, Material.COAL_BLOCK, "&8Coal Block", 135, 45);
        addShopAndSell(ores, Material.COPPER_INGOT, "&6Copper Ingot", 20, 6);
        addShopAndSell(ores, Material.COPPER_BLOCK, "&6Copper Block", 180, 54);
        addShopAndSell(ores, Material.IRON_INGOT, "&fIron Ingot", 50, 20);
        addShopAndSell(ores, Material.IRON_BLOCK, "&fIron Block", 450, 180);
        addShopAndSell(ores, Material.GOLD_INGOT, "&6Gold Ingot", 80, 35);
        addShopAndSell(ores, Material.GOLD_BLOCK, "&6Gold Block", 720, 315);
        addShopAndSell(ores, Material.LAPIS_LAZULI, "&9Lapis Lazuli", 25, 8);
        addShopAndSell(ores, Material.LAPIS_BLOCK, "&9Lapis Block", 225, 72);
        addShopAndSell(ores, Material.DIAMOND, "&bDiamond", 500, 250);
        addShopAndSell(ores, Material.DIAMOND_BLOCK, "&bDiamond Block", 4500, 2250);
        addShopAndSell(ores, Material.EMERALD, "&aEmerald", 600, 300);
        addShopAndSell(ores, Material.EMERALD_BLOCK, "&aEmerald Block", 5400, 2700);
        addShopAndSell(ores, Material.NETHERITE_SCRAP, "&8Netherite Scrap", 3500, 1200);
        addShopAndSell(ores, Material.NETHERITE_INGOT, "&8Netherite Ingot", 15000, 5000);
        addShopAndSell(ores, Material.NETHERITE_BLOCK, "&8Netherite Block", 135000, 45000);
        categories.put("Ores & Blocks", ores);

        // 5. MOB DROPS (No Nether Star)
        List<ItemStack> mobs = new ArrayList<>();
        addShopAndSell(mobs, Material.ROTTEN_FLESH, "&fRotten Flesh", 10, 3);
        addShopAndSell(mobs, Material.BONE, "&fBone", 15, 5);
        addShopAndSell(mobs, Material.BONE_BLOCK, "&fBone Block", 45, 15);
        addShopAndSell(mobs, Material.STRING, "&fString", 12, 4);
        addShopAndSell(mobs, Material.SPIDER_EYE, "&cSpider Eye", 15, 5);
        addShopAndSell(mobs, Material.GUNPOWDER, "&7Gunpowder", 25, 10);
        addShopAndSell(mobs, Material.ENDER_PEARL, "&3Ender Pearl", 50, 20);
        addShopAndSell(mobs, Material.BLAZE_ROD, "&6Blaze Rod", 80, 35);
        addShopAndSell(mobs, Material.SLIME_BALL, "&aSlimeball", 40, 15);
        addShopAndSell(mobs, Material.MAGMA_CREAM, "&6Magma Cream", 45, 18);
        addShopAndSell(mobs, Material.GHAST_TEAR, "&fGhast Tear", 150, 60);
        addShopAndSell(mobs, Material.PHANTOM_MEMBRANE, "&7Phantom Membrane", 100, 40);
        addShopAndSell(mobs, Material.LEATHER, "&6Leather", 20, 7);
        addShopAndSell(mobs, Material.FEATHER, "&fFeather", 10, 3);
        addShopAndSell(mobs, Material.INK_SAC, "&8Ink Sac", 15, 5);
        addShopAndSell(mobs, Material.GLOW_INK_SAC, "&bGlow Ink Sac", 30, 10);
        addShopAndSell(mobs, Material.PRISMARINE_SHARD, "&3Prismarine Shard", 25, 8);
        addShopAndSell(mobs, Material.PRISMARINE_CRYSTALS, "&bPrismarine Crystals", 30, 10);
        addShopAndSell(mobs, Material.BREEZE_ROD, "&bBreeze Rod", 120, 45);
        categories.put("Mob Drops", mobs);

        // 6. DECORATION
        List<ItemStack> decor = new ArrayList<>();
        addShopAndSell(decor, Material.LANTERN, "&6Lantern", 20, 5);
        addShopAndSell(decor, Material.SOUL_LANTERN, "&bSoul Lantern", 25, 6);
        addShopAndSell(decor, Material.SEA_LANTERN, "&bSea Lantern", 50, 15);
        addShopAndSell(decor, Material.GLOWSTONE, "&eGlowstone", 30, 10);
        addShopAndSell(decor, Material.SHROOMLIGHT, "&6Shroomlight", 40, 12);
        addShopAndSell(decor, Material.END_ROD, "&fEnd Rod", 60, 15);
        addShopAndSell(decor, Material.BOOKSHELF, "&6Bookshelf", 40, 10);
        addShopAndSell(decor, Material.CHISELED_BOOKSHELF, "&6Chiseled Bookshelf", 50, 12);
        addShopAndSell(decor, Material.WHITE_WOOL, "&fWhite Wool", 10, 3);
        addShopAndSell(decor, Material.RED_WOOL, "&cRed Wool", 12, 3);
        addShopAndSell(decor, Material.BLUE_WOOL, "&9Blue Wool", 12, 3);
        addShopAndSell(decor, Material.YELLOW_WOOL, "&eYellow Wool", 12, 3);
        addShopAndSell(decor, Material.BLACK_WOOL, "&8Black Wool", 12, 3);
        addShopAndSell(decor, Material.PAINTING, "&ePainting", 15, 4);
        addShopAndSell(decor, Material.ITEM_FRAME, "&6Item Frame", 15, 4);
        addShopAndSell(decor, Material.GLOW_ITEM_FRAME, "&bGlow Item Frame", 30, 8);
        addShopAndSell(decor, Material.ARMOR_STAND, "&6Armor Stand", 25, 6);
        addShopAndSell(decor, Material.FLOWER_POT, "&cFlower Pot", 10, 2);
        addShopAndSell(decor, Material.CANDLE, "&fCandle", 12, 3);
        addShopAndSell(decor, Material.CHERRY_LEAVES, "&dCherry Leaves", 8, 2);
        addShopAndSell(decor, Material.OAK_LEAVES, "&aOak Leaves", 6, 1.5);
        addShopAndSell(decor, Material.FLOWERING_AZALEA_LEAVES, "&dAzalea Leaves", 10, 2.5);
        categories.put("Decoration", decor);

        // 7. FOOD
        List<ItemStack> food = new ArrayList<>();
        addShopAndSell(food, Material.COOKED_BEEF, "&6Steak", 12, 4);
        addShopAndSell(food, Material.COOKED_PORKCHOP, "&dCooked Porkchop", 12, 4);
        addShopAndSell(food, Material.COOKED_CHICKEN, "&fCooked Chicken", 10, 3);
        addShopAndSell(food, Material.GOLDEN_CARROT, "&eGolden Carrot", 30, 10);
        addShopAndSell(food, Material.GOLDEN_APPLE, "&6Golden Apple", 250, 80);
        addShopAndSell(food, Material.BREAD, "&fBread", 8, 2);
        addShopAndSell(food, Material.BAKED_POTATO, "&eBaked Potato", 6, 2);
        addShopAndSell(food, Material.PUMPKIN_PIE, "&6Pumpkin Pie", 15, 4);
        addShopAndSell(food, Material.CAKE, "&fCake", 50, 15);
        addShopAndSell(food, Material.APPLE, "&cApple", 10, 3);
        categories.put("Food", food);

        // 8. PVP & STUFF
        List<ItemStack> pvp = new ArrayList<>();
        pvp.add(createEnchantedItem(Material.DIAMOND_HELMET, "&bPvP Helmet", 5000, Map.of(Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1)));
        pvp.add(createEnchantedItem(Material.DIAMOND_CHESTPLATE, "&bPvP Chestplate", 8000, Map.of(Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1)));
        pvp.add(createEnchantedItem(Material.DIAMOND_LEGGINGS, "&bPvP Leggings", 7000, Map.of(Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1)));
        pvp.add(createEnchantedItem(Material.DIAMOND_BOOTS, "&bPvP Boots", 5000, Map.of(Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1)));
        pvp.add(createEnchantedItem(Material.DIAMOND_SWORD, "&bPvP Sword", 6000, Map.of(Enchantment.SHARPNESS, 4, Enchantment.LOOTING, 2, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1)));
        pvp.add(createShopItem(Material.TOTEM_OF_UNDYING, "&eTotem of Undying", 100000, 0));
        pvp.add(createShopItem(Material.MACE, "&6Heavy Mace", 10000000, 0));
        pvp.add(createShopItem(Material.ELYTRA, "&dWings Elytra", 10000000, 0));
        pvp.add(createShopItem(Material.END_CRYSTAL, "&dEnd Crystal", 5000, 1000));
        pvp.add(createShopItem(Material.RESPAWN_ANCHOR, "&5Respawn Anchor", 8000, 2000));
        pvp.add(createShopItem(Material.SHIELD, "&fShield", 500, 100));
        pvp.add(createShopItem(Material.COBWEB, "&fCobweb", 300, 50));
        pvp.add(createShopItem(Material.FIREWORK_ROCKET, "&cFirework Rocket", 50, 10));
        categories.put("PvP & Stuff", pvp);

        // 9. MISCELLANEOUS (PlumSMP Special Utility Chest Items)
        List<ItemStack> misc = new ArrayList<>();
        addShopAndSell(misc, Material.ENDER_CHEST, "&5Ender Chest", 1000, 250);
        addShopAndSell(misc, Material.SHULKER_BOX, "&dShulker Box", 25000, 8000);
        addShopAndSell(misc, Material.WATER_BUCKET, "&bWater Bucket", 100, 25);
        addShopAndSell(misc, Material.LAVA_BUCKET, "&6Lava Bucket", 200, 50);
        addShopAndSell(misc, Material.POWDER_SNOW_BUCKET, "&fPowder Snow (Ice) Bucket", 250, 60);
        addShopAndSell(misc, Material.MILK_BUCKET, "&fMilk Bucket", 120, 30);
        addShopAndSell(misc, Material.POTION, "&bWater Bottle", 50, 10);
        addShopAndSell(misc, Material.ICE, "&bIce", 30, 8);
        addShopAndSell(misc, Material.PACKED_ICE, "&bPacked Ice", 80, 20);
        addShopAndSell(misc, Material.BLUE_ICE, "&3Blue Ice", 150, 40);
        addShopAndSell(misc, Material.EXPERIENCE_BOTTLE, "&aXP Bottle", 100, 30);
        addShopAndSell(misc, Material.NAME_TAG, "&eName Tag", 500, 150);
        addShopAndSell(misc, Material.SADDLE, "&6Saddle", 400, 100);
        addShopAndSell(misc, Material.LEAD, "&eLead", 150, 40);
        addShopAndSell(misc, Material.ANVIL, "&7Anvil", 800, 200);
        addShopAndSell(misc, Material.ENCHANTING_TABLE, "&5Enchanting Table", 2500, 600);
        addShopAndSell(misc, Material.BEACON, "&bBeacon", 50000, 15000);
        addShopAndSell(misc, Material.CONDUIT, "&3Conduit", 35000, 10000);
        addShopAndSell(misc, Material.HEART_OF_THE_SEA, "&bHeart of the Sea", 15000, 5000);
        addShopAndSell(misc, Material.WIND_CHARGE, "&bWind Charge", 250, 60);
        categories.put("Miscellaneous", misc);

        // 10. SPAWNERS (1 Million each)
        List<ItemStack> spawners = new ArrayList<>();
        spawners.add(createShopItem(Material.SPAWNER, "&aZombie Spawner", 1000000, 0));
        spawners.add(createShopItem(Material.SPAWNER, "&fSkeleton Spawner", 1000000, 0));
        spawners.add(createShopItem(Material.SPAWNER, "&cSpider Spawner", 1000000, 0));
        spawners.add(createShopItem(Material.SPAWNER, "&2Creeper Spawner", 1000000, 0));
        spawners.add(createShopItem(Material.SPAWNER, "&6Blaze Spawner", 1000000, 0));
        spawners.add(createShopItem(Material.SPAWNER, "&bIron Golem Spawner", 1000000, 0));
        spawners.add(createShopItem(Material.SPAWNER, "&dPig Spawner", 1000000, 0));
        spawners.add(createShopItem(Material.SPAWNER, "&fCow Spawner", 1000000, 0));
        categories.put("Spawners", spawners);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;

        if (command.getName().equalsIgnoreCase("shop")) {
            openMainShop(player);
        } else if (command.getName().equalsIgnoreCase("sell")) {
            openSellGUI(player);
        } else if (command.getName().equalsIgnoreCase("sellall")) {
            sellAllInventory(player);
        }
        return true;
    }

    // --- MAIN SHOP (36 SLOTS / 4 ROWS - PLUMSMP LAYOUT) ---
    public void openMainShop(Player player) {
        Inventory inv = Bukkit.createInventory(null, 36, ChatColor.DARK_GRAY + "» " + ChatColor.GOLD + "" + ChatColor.BOLD + "MINX SHOP");

        ItemStack glass = createItem(Material.WHITE_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 36; i++) inv.setItem(i, glass);

        // Row 2: Main Categories (Slots 10-16)
        inv.setItem(10, createItem(Material.OAK_LOG, "&6&lWood", List.of("&7All Logs, Planks & Wood items")));
        inv.setItem(11, createItem(Material.GRASS_BLOCK, "&a&lBlocks", List.of("&750+ Building blocks & stones")));
        inv.setItem(12, createItem(Material.REDSTONE, "&c&lRedstone", List.of("&7Pistons, Hoppers & Redstone")));
        inv.setItem(13, createItem(Material.DIAMOND_BLOCK, "&b&lOres & Blocks", List.of("&7Iron, Diamond, Gold & Blocks")));
        inv.setItem(14, createItem(Material.BLAZE_ROD, "&e&lMob Drops", List.of("&7Mob loot (No Nether Star)")));
        inv.setItem(15, createItem(Material.LANTERN, "&d&lDecoration", List.of("&7Lanterns, Wool & Decor")));
        inv.setItem(16, createItem(Material.GOLDEN_APPLE, "&6&lFood", List.of("&7Golden Apples, Steak & Food")));

        // Row 3: PvP & Miscellaneous (Slots 21 & 23)
        inv.setItem(21, createItem(Material.NETHERITE_SWORD, "&4&lPvP & Stuff", List.of("&7Prot 4 Armor, Mace, Elytra, Totems")));
        inv.setItem(23, createItem(Material.ENDER_CHEST, "&3&lMiscellaneous", List.of("&7Ender Chest, Buckets, Ice & Special items")));

        // Row 4: Spawners ekdum neeche beech mein (Slot 31)
        inv.setItem(31, createItem(Material.SPAWNER, "&5&lSpawners", List.of("&7All Spawners ($1,000,000 each)")));

        // Bottom Right Corner Close Button (Slot 35)
        inv.setItem(35, createItem(Material.BARRIER, "&c&lClose Menu", List.of("&7Click to exit shop")));

        player.openInventory(inv);
    }

    // --- CATEGORY SHOP (54 SLOTS WITH PAGINATION) ---
    public void openCategory(Player player, String category, int page) {
        List<ItemStack> items = categories.getOrDefault(category, List.of());
        int itemsPerPage = ITEM_SLOTS.length; // 28 items per page
        int maxPages = Math.max(1, (int) Math.ceil((double) items.size() / itemsPerPage));
        page = Math.max(0, Math.min(page, maxPages - 1));

        currentCategory.put(player.getUniqueId(), category);
        currentPage.put(player.getUniqueId(), page);

        Inventory inv = Bukkit.createInventory(null, 54, ChatColor.DARK_GRAY + "Shop » " + ChatColor.BOLD + category + " (" + (page + 1) + "/" + maxPages + ")");
        ItemStack glass = createItem(Material.WHITE_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 54; i++) inv.setItem(i, glass);

        int start = page * itemsPerPage;
        for (int i = 0; i < itemsPerPage && (start + i) < items.size(); i++) {
            inv.setItem(ITEM_SLOTS[i], items.get(start + i));
        }

        // Bottom Navigation Bar (Slots 45-53)
        if (page > 0) {
            inv.setItem(48, createItem(Material.ARROW, "&e« Previous Page", List.of("&7Go to page " + page)));
        }
        inv.setItem(49, createItem(Material.NETHER_STAR, "&6Page " + (page + 1) + " of " + maxPages, List.of("&7Category: &f" + category)));
        if (page < maxPages - 1) {
            inv.setItem(50, createItem(Material.ARROW, "&aNext Page »", List.of("&7Go to page " + (page + 2))));
        }

        // Bottom Right Corner Back Button (Slot 53)
        inv.setItem(53, createItem(Material.BARRIER, "&c« Back to Shop", List.of("&7Return to main categories")));

        player.openInventory(inv);
    }

    // --- QUANTITY BUY MENU (1, 8, 16, 32, 64) ---
    public void openBuyMenu(Player player, ItemStack targetItem, double unitPrice) {
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_GRAY + "Buy Amount");
        ItemStack glass = createItem(Material.WHITE_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; i++) inv.setItem(i, glass);

        int[] amounts = {1, 8, 16, 32, 64};
        int[] slots = {11, 12, 13, 14, 15};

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
        Inventory inv = Bukkit.createInventory(null, 36, ChatColor.DARK_GREEN + "" + ChatColor.BOLD + "SELL ITEMS (Close to Sell)");
        player.openInventory(inv);
    }

    private void sellAllInventory(Player player) {
        double totalEarned = 0;
        int totalItems = 0;
        ItemStack[] contents = player.getInventory().getStorageContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            if (item == null || item.getType() == Material.AIR) continue;
            if (sellPrices.containsKey(item.getType())) {
                totalEarned += sellPrices.get(item.getType()) * item.getAmount();
                totalItems += item.getAmount();
                contents[i] = null;
            }
        }
        player.getInventory().setStorageContents(contents);

        if (totalEarned > 0) {
            econ.depositPlayer(player, totalEarned);
            player.sendMessage(ChatColor.GREEN + "✔ Sold " + ChatColor.YELLOW + totalItems + " items " + ChatColor.GREEN + "for " + ChatColor.GOLD + "$" + (long) totalEarned + ChatColor.GREEN + "!");
        } else {
            player.sendMessage(ChatColor.RED + "✘ आपकी इन्वेंटरी में बेचने लायक कोई सामान नहीं है!");
        }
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
            if (clicked == null || clicked.getType() == Material.WHITE_STAINED_GLASS_PANE || clicked.getType() == Material.NETHER_STAR) return;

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

            double price = extractBuyPrice(clicked);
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
            double totalPrice = extractTotalPrice(clicked);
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
                else if (name.contains("PIG")) spawner.setSpawnedType(EntityType.PIG);
                else if (name.contains("COW")) spawner.setSpawnedType(EntityType.COW);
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

    private double extractBuyPrice(ItemStack item) {
        if (!item.hasItemMeta() || !item.getItemMeta().hasLore()) return -1;
        for (String line : item.getItemMeta().getLore()) {
            String stripped = ChatColor.stripColor(line);
            if (stripped.startsWith("Buy Price:")) {
                String num = stripped.replaceAll("[^0-9]", "");
                if (!num.isEmpty()) return Double.parseDouble(num);
            }
        }
        return -1;
    }

    private double extractTotalPrice(ItemStack item) {
        if (!item.hasItemMeta() || !item.getItemMeta().hasLore()) return -1;
        for (String line : item.getItemMeta().getLore()) {
            String stripped = ChatColor.stripColor(line);
            if (stripped.startsWith("Total Price:")) {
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

    private ItemStack createShopItem(Material mat, String name, long buyPrice, double sellPrice) {
        List<String> lore = new ArrayList<>();
        lore.add("&7Buy Price: &a$" + buyPrice);
        if (sellPrice > 0) {
            lore.add("&7Sell Price: &c$" + sellPrice);
        }
        lore.add("");
        lore.add("&eLeft-Click: &7Buy 1");
        lore.add("&eRight-Click: &7Buy 8 / 16 / 32 / 64");
        return createItem(mat, name, lore);
    }

    private ItemStack createEnchantedItem(Material mat, String name, long price, Map<Enchantment, Integer> enchants) {
        ItemStack item = createShopItem(mat, name, price, 0);
        ItemMeta meta = item.getItemMeta();
        for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
            meta.addEnchant(entry.getKey(), entry.getValue(), true);
        }
        item.setItemMeta(meta);
        return item;
    }
}
