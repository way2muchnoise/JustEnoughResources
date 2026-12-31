package jeresources.compatibility.api;

import com.mojang.datafixers.util.Pair;
import jeresources.api.IDungeonRegistry;
import jeresources.entry.DungeonEntry;
import jeresources.registry.DungeonRegistry;
import jeresources.util.LogHelper;
import jeresources.util.LootTableFetcher;
import jeresources.util.LootTableHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class DungeonRegistryImpl implements IDungeonRegistry {
    private static List<Pair<String, String>> categoryMapping = new LinkedList<>();
    private record ContainerRegistration(ItemStack container, ResourceKey<LootTable> table) {}
    private static Map<String, ContainerRegistration> rawRegisters = new HashMap<>();
    private record DirectRegistration(String category, ItemStack container, LootTable table) {}
    private static List<DirectRegistration> directRegisters = new LinkedList<>();

    protected DungeonRegistryImpl() {

    }

    @Override
    public void registerCategory(@NotNull String category, @NotNull String localization) {
        categoryMapping.add(new Pair<>(category, localization));
    }

    @Override
    public void registerChest(@NotNull String category, @NotNull ResourceKey<LootTable> tableLocation) {
        rawRegisters.put(category, new ContainerRegistration(ItemStack.EMPTY, tableLocation));
    }

    @Override
    public void registerChest(@NotNull String category, @NotNull LootTable lootTable) {
        registerContainer(category, ItemStack.EMPTY, lootTable);
    }

    @Override
    public void registerContainer(@NotNull String category, @NotNull ItemStack container, @NotNull ResourceKey<LootTable> tableLocation) {
        rawRegisters.put(category, new ContainerRegistration(container.copy(), tableLocation));
    }

    @Override
    public void registerContainer(@NotNull String category, @NotNull ItemStack container, @NotNull LootTable lootTable) {
        directRegisters.add(new DirectRegistration(category, container.copy(), lootTable));
    }

    protected static void commit() {
        categoryMapping.forEach(t -> DungeonRegistry.addCategoryMapping(t.getFirst(), t.getSecond()));
        directRegisters.forEach(registration -> {
            try {
                DungeonRegistry.getInstance().registerDungeonEntry(new DungeonEntry(registration.category(), registration.container(), registration.table()));
            } catch (Exception e) {
                LogHelper.debug("Bad dungeon chest registry for category %s", registration.category());
            }
        });
        LootTableFetcher lootTableFetcher = LootTableHelper.getLootTableFetcher();
        rawRegisters.entrySet().stream()
            .map(entry -> {
                try {
                    return new DungeonEntry(entry.getKey(), entry.getValue().container(), lootTableFetcher.getLootTable(entry.getValue().table()));
                } catch (Exception e) {
                    LogHelper.debug("Bad dungeon chest registry for category %s", entry.getKey());
                    return null;
                }
            }).forEach(entry -> DungeonRegistry.getInstance().registerDungeonEntry(entry));
    }
}
