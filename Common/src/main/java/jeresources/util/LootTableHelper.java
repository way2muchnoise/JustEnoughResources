package jeresources.util;

import jeresources.api.drop.LootDrop;
import jeresources.api.util.LootFunctionHelper;
import jeresources.compatibility.CompatBase;
import jeresources.config.Settings;
import jeresources.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.*;
import java.util.function.Supplier;

public class LootTableHelper {
    private static final Map<DyeColor, ResourceKey<LootTable>> sheepColors = new HashMap<>();

    static {
        sheepColors.put(DyeColor.WHITE,BuiltInLootTables.SHEEP_WHITE);
        sheepColors.put(DyeColor.ORANGE, BuiltInLootTables.SHEEP_ORANGE);
        sheepColors.put(DyeColor.MAGENTA, BuiltInLootTables.SHEEP_MAGENTA);
        sheepColors.put(DyeColor.LIGHT_BLUE, BuiltInLootTables.SHEEP_LIGHT_BLUE);
        sheepColors.put(DyeColor.YELLOW, BuiltInLootTables.SHEEP_YELLOW);
        sheepColors.put(DyeColor.LIME, BuiltInLootTables.SHEEP_LIME);
        sheepColors.put(DyeColor.PINK, BuiltInLootTables.SHEEP_PINK);
        sheepColors.put(DyeColor.GRAY, BuiltInLootTables.SHEEP_GRAY);
        sheepColors.put(DyeColor.LIGHT_GRAY, BuiltInLootTables.SHEEP_LIGHT_GRAY);
        sheepColors.put(DyeColor.CYAN, BuiltInLootTables.SHEEP_CYAN);
        sheepColors.put(DyeColor.PURPLE, BuiltInLootTables.SHEEP_PURPLE);
        sheepColors.put(DyeColor.BLUE, BuiltInLootTables.SHEEP_BLUE);
        sheepColors.put(DyeColor.BROWN, BuiltInLootTables.SHEEP_BROWN);
        sheepColors.put(DyeColor.GREEN, BuiltInLootTables.SHEEP_GREEN);
        sheepColors.put(DyeColor.RED, BuiltInLootTables.SHEEP_RED);
        sheepColors.put(DyeColor.BLACK, BuiltInLootTables.SHEEP_BLACK);
    }

    public static List<LootPool> getPools(LootTable table) {
        return Services.PLATFORM.getLootTableHelper().getPools(table);
    }

    public static List<LootPoolEntryContainer> getLootEntries(LootPool pool) {
        return Services.PLATFORM.getLootTableHelper().getLootEntries(pool);
    }

    public static List<LootItemCondition> getLootConditions(LootPool pool) {
        return Services.PLATFORM.getLootTableHelper().getLootConditions(pool);
    }

    public static List<LootDrop> toDrops(LootTable table) {
        List<LootDrop> drops = new ArrayList<>();
        collectDrops(table, getLootTableFetcher(), 1, List.of(), List.of(),
                Collections.newSetFromMap(new IdentityHashMap<>()), drops);
        return drops;
    }

    private static void collectDrops(LootTable table, LootTableFetcher fetcher, float chance,
            List<LootItemCondition> conditions, List<LootItemFunction> functions,
            Set<LootTable> activeTables, List<LootDrop> drops) {
        if (!activeTables.add(table)) return;
        try {
            for (LootPool pool : getPools(table)) {
                List<LootPoolEntryContainer> entries = getLootEntries(pool);
                int totalWeight = entries.stream()
                        .filter(entry -> entry instanceof LootPoolSingletonContainer)
                        .map(entry -> (LootPoolSingletonContainer) entry)
                        .mapToInt(entry -> Math.max(0, entry.weight)).sum();
                if (totalWeight == 0) continue;

                List<LootItemCondition> poolConditions = combine(conditions, getLootConditions(pool));
                List<LootItemFunction> poolFunctions = combine(pool.functions, combine(table.functions, functions));
                for (LootPoolEntryContainer entry : entries) {
                    if (!(entry instanceof LootPoolSingletonContainer singleton) || singleton.weight <= 0) continue;
                    float entryChance = chance * singleton.weight / totalWeight;
                    List<LootItemCondition> entryConditions = combine(poolConditions, singleton.conditions);
                    List<LootItemFunction> entryFunctions = combine(singleton.functions, poolFunctions);
                    if (singleton instanceof LootItem item) {
                        drops.add(new LootDrop(item.item.value(), entryChance, entryConditions, entryFunctions));
                    } else if (singleton instanceof NestedLootTable nested) {
                        collectDrops(resolveNested(nested, fetcher), fetcher, entryChance,
                                entryConditions, entryFunctions, activeTables, drops);
                    }
                }
            }
        } finally {
            activeTables.remove(table);
        }
    }

    private static LootTable resolveNested(NestedLootTable nested, LootTableFetcher fetcher) {
        return nested.contents.map(fetcher::getLootTable, table -> table);
    }

    private static <T> List<T> combine(List<T> first, List<T> second) {
        List<T> combined = new ArrayList<>(first);
        combined.addAll(second);
        return combined;
    }

    public record StackRange(int min, int max) {}

    public static StackRange getStackRange(LootTable table) {
        return getStackRange(table, getLootTableFetcher(), Collections.newSetFromMap(new IdentityHashMap<>()));
    }

    private static StackRange getStackRange(LootTable table, LootTableFetcher fetcher, Set<LootTable> activeTables) {
        if (!activeTables.add(table)) return new StackRange(0, 0);
        int min = 0;
        int max = 0;
        try {
            for (LootPool pool : getPools(table)) {
                int minPerRoll = Integer.MAX_VALUE;
                int maxPerRoll = 0;
                boolean unconditional = false;
                for (LootPoolEntryContainer entry : getLootEntries(pool)) {
                    if (entry instanceof LootPoolSingletonContainer singleton && singleton.weight <= 0) continue;
                    StackRange range;
                    if (entry instanceof EmptyLootItem) {
                        range = new StackRange(0, 0);
                    } else if (entry instanceof NestedLootTable nested) {
                        range = getStackRange(resolveNested(nested, fetcher), fetcher, activeTables);
                    } else {
                        range = new StackRange(1, 1);
                    }
                    minPerRoll = Math.min(minPerRoll, range.min());
                    maxPerRoll = Math.max(maxPerRoll, range.max());
                    unconditional |= entry.conditions.isEmpty();
                }
                if (!unconditional || !getLootConditions(pool).isEmpty()) minPerRoll = 0;
                min += minPerRoll * LootFunctionHelper.getMin(Services.PLATFORM.getLootTableHelper().getRolls(pool));
                max += maxPerRoll * (LootFunctionHelper.getMax(Services.PLATFORM.getLootTableHelper().getRolls(pool))
                        + LootFunctionHelper.getMax(Services.PLATFORM.getLootTableHelper().getBonusRolls(pool)));
            }
        } finally {
            activeTables.remove(table);
        }
        return new StackRange(min, max);
    }

    public static List<LootDrop> toDrops(ResourceKey<LootTable> lootTableKey) {
        return toDrops(getLootTableFetcher().getLootTable(lootTableKey));
    }

    public static List<ResourceKey<LootTable>> getAllChestLootTablesResourceKeys() {
        ArrayList<ResourceKey<LootTable>> chestTables = new ArrayList<>();

        chestTables.add(BuiltInLootTables.END_CITY_TREASURE);
        chestTables.add(BuiltInLootTables.SIMPLE_DUNGEON);
        chestTables.add(BuiltInLootTables.VILLAGE_WEAPONSMITH);
        chestTables.add(BuiltInLootTables.VILLAGE_TOOLSMITH);
        chestTables.add(BuiltInLootTables.VILLAGE_ARMORER);
        chestTables.add(BuiltInLootTables.VILLAGE_CARTOGRAPHER);
        chestTables.add(BuiltInLootTables.VILLAGE_MASON);
        chestTables.add(BuiltInLootTables.VILLAGE_SHEPHERD);
        chestTables.add(BuiltInLootTables.VILLAGE_BUTCHER);
        chestTables.add(BuiltInLootTables.VILLAGE_FLETCHER);
        chestTables.add(BuiltInLootTables.VILLAGE_FISHER);
        chestTables.add(BuiltInLootTables.VILLAGE_TANNERY);
        chestTables.add(BuiltInLootTables.VILLAGE_TEMPLE);
        chestTables.add(BuiltInLootTables.VILLAGE_DESERT_HOUSE);
        chestTables.add(BuiltInLootTables.VILLAGE_PLAINS_HOUSE);
        chestTables.add(BuiltInLootTables.VILLAGE_TAIGA_HOUSE);
        chestTables.add(BuiltInLootTables.VILLAGE_SNOWY_HOUSE);
        chestTables.add(BuiltInLootTables.VILLAGE_SAVANNA_HOUSE);
        chestTables.add(BuiltInLootTables.ABANDONED_MINESHAFT);
        chestTables.add(BuiltInLootTables.NETHER_BRIDGE);
        chestTables.add(BuiltInLootTables.STRONGHOLD_LIBRARY);
        chestTables.add(BuiltInLootTables.STRONGHOLD_CROSSING);
        chestTables.add(BuiltInLootTables.STRONGHOLD_CORRIDOR);
        chestTables.add(BuiltInLootTables.DESERT_PYRAMID);
        chestTables.add(BuiltInLootTables.JUNGLE_TEMPLE);
        chestTables.add(BuiltInLootTables.IGLOO_CHEST);
        chestTables.add(BuiltInLootTables.WOODLAND_MANSION);
        chestTables.add(BuiltInLootTables.UNDERWATER_RUIN_SMALL);
        chestTables.add(BuiltInLootTables.UNDERWATER_RUIN_BIG);
        chestTables.add(BuiltInLootTables.BURIED_TREASURE);
        chestTables.add(BuiltInLootTables.SHIPWRECK_MAP);
        chestTables.add(BuiltInLootTables.SHIPWRECK_SUPPLY);
        chestTables.add(BuiltInLootTables.SHIPWRECK_TREASURE);
        chestTables.add(BuiltInLootTables.PILLAGER_OUTPOST);
        chestTables.add(BuiltInLootTables.BASTION_TREASURE);
        chestTables.add(BuiltInLootTables.BASTION_OTHER);
        chestTables.add(BuiltInLootTables.BASTION_BRIDGE);
        chestTables.add(BuiltInLootTables.BASTION_HOGLIN_STABLE);
        chestTables.add(BuiltInLootTables.RUINED_PORTAL);
        chestTables.add(BuiltInLootTables.ANCIENT_CITY);
        chestTables.add(BuiltInLootTables.ANCIENT_CITY_ICE_BOX);

        return chestTables;
    }

    public static Map<ResourceKey<LootTable>, Supplier<LivingEntity>> getAllMobLootTables() {
        MobTableBuilder mobTableBuilder = new MobTableBuilder();

        for (Map.Entry<DyeColor, ResourceKey<LootTable>> entry : sheepColors.entrySet()) {
            ResourceKey<LootTable> lootTableList = entry.getValue();
            DyeColor dyeColor = entry.getKey();
            mobTableBuilder.addSheep(lootTableList, EntityType.SHEEP, dyeColor);
        }

        for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
            if (entityType.getCategory() != MobCategory.MISC && entityType != EntityType.SHEEP) {
                mobTableBuilder.add(entityType.getDefaultLootTable(), entityType);
            }
        }

        return mobTableBuilder.getMobTables();
    }

    private static LootTableFetcher lootTableFetcher;

    public static LootTableFetcher getLootTableFetcher() {
        Level level = CompatBase.getServerLevel().orElseGet(CompatBase::getLevel);
        if (level.getServer() == null) {
            if (lootTableFetcher == null) {
                lootTableFetcher = new LootTableFetcher();

                if(Settings.disableLootManagerReloading) {
                    return lootTableFetcher;
                }


//                ReloadableResourceManager reloadableResourceManager = new ReloadableResourceManager(PackType.SERVER_DATA);
//                List<PackResources> packs = new LinkedList<>();
//                packs.add(new ServerPacksSource(null).getVanillaPack());
//                Services.PLATFORM.getModsList().getMods().forEach(mod -> packs.addAll(mod.getPackResources()));
//                reloadableResourceManager.registerReloadListener(lootTableFetcher);
//                ReloadInstance reloadInstance = reloadableResourceManager.createReload(Util.backgroundExecutor(), Minecraft.getInstance(), CompletableFuture.completedFuture(Unit.INSTANCE), packs);
//                Minecraft.getInstance().managedBlock(reloadInstance::isDone);
            }
            return lootTableFetcher;
        }
        return new LootTableFetcher(level.getServer().reloadableRegistries());
    }
}
