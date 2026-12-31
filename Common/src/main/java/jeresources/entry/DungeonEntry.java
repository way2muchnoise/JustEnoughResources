package jeresources.entry;

import jeresources.api.drop.LootDrop;
import jeresources.api.util.ItemHelper;
import jeresources.registry.DungeonRegistry;
import jeresources.util.LootTableHelper;
import mezz.jei.api.recipe.IFocus;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DungeonEntry {
    private List<LootDrop> drops;
    private String name;
    private int maxStacks, minStacks;

    public DungeonEntry(String name, LootTable lootTable) {
        this.drops = LootTableHelper.toDrops(lootTable).stream()
                .filter(drop -> drop.item != null && !drop.item.isEmpty())
                .sorted(Comparator.comparingDouble(LootDrop::getSortIndex).reversed()
                        .thenComparing(drop -> drop.item.getDisplayName().getString()))
                .toList();
        this.name = name;
        LootTableHelper.StackRange range = LootTableHelper.getStackRange(lootTable);
        this.minStacks = range.min();
        this.maxStacks = range.max();
    }

    public boolean containsItem(ItemStack itemStack) {
        return drops.stream().anyMatch(drop -> drop.item.is(itemStack.getItem()));
    }

    public String getName() {
        String name = DungeonRegistry.categoryToLocalKeyMap.get(this.name);
        return name == null ? this.name : name;
    }

    public List<ItemStack> getItemStacks(IFocus<ItemStack> focus) {
        return drops.stream().map(drop -> drop.item)
            .filter(stack -> focus == null || ItemStack.isSameItem(ItemHelper.copyStackWithSize(stack, focus.getTypedValue().getIngredient().getCount()), focus.getTypedValue().getIngredient()))
            .collect(Collectors.toList());
    }

    public List<ItemStack> getItemStacks(Stream<IFocus<ItemStack>> focuses) {
        return getItemStacks(focuses.findFirst().orElse(null));
    }

    public int getMaxStacks() {
        return maxStacks;
    }

    public int getMinStacks() {
        return minStacks;
    }

    public LootDrop getChestDrop(ItemStack ingredient) {
        return getChestDrops(ingredient).stream().findFirst().orElse(null);
    }

    public List<LootDrop> getChestDrops(ItemStack ingredient) {
        return drops.stream().filter(drop -> ItemStack.isSameItemSameComponents(drop.item, ingredient)).toList();
    }

    public int amountOfItems(IFocus<ItemStack> focus) {
        return getItemStacks(focus).size();
    }

    public List<ItemStack> getItems(IFocus<ItemStack> focus, int slot, int slots) {
        List<ItemStack> list = getItemStacks(focus).subList(slot, slot + 1);
        for (int n = 1; n < (amountOfItems(focus) / slots) + 1; n++)
            list.add(this.amountOfItems(focus) <= slot + slots * n ? null : getItemStacks(focus).get(slot + slots * n));
        list.removeIf(Objects::isNull);
        return list;
    }

}
