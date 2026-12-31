package jeresources.api;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.NotNull;

public interface IDungeonRegistry {
    /**
     * Add a new category
     * <code>IDungeonRegistry.registerCategory("chest/chest_type", "localization.string");</code>
     *
     * @param category     the category name
     * @param localization the translation key
     */
    void registerCategory(@NotNull String category, @NotNull String localization);

    /**
     * @param category      can be a localization string directly or a registered category
     * @param tableLocation the {@link ResourceKey} of the loot table
     */
    void registerChest(@NotNull String category, @NotNull ResourceKey<LootTable> tableLocation);

    /**
     * @param category  can be a localization string directly or a registered category
     * @param lootTable the actual {@link LootTable}
     */
    void registerChest(@NotNull String category, @NotNull LootTable lootTable);

    /**
     * Registers loot from a visible, searchable source container.
     * @param category the category or its localization key
     * @param container the exact source item, including its components
     * @param tableLocation the loot table to resolve when recipes are registered
     */
    default void registerContainer(@NotNull String category, @NotNull ItemStack container, @NotNull ResourceKey<LootTable> tableLocation) {
        registerChest(category, tableLocation);
    }

    /**
     * Registers loot from a visible, searchable source container.
     * @param category the category or its localization key
     * @param container the exact source item, including its components
     * @param lootTable the loot table
     */
    default void registerContainer(@NotNull String category, @NotNull ItemStack container, @NotNull LootTable lootTable) {
        registerChest(category, lootTable);
    }
}
