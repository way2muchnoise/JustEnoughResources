package jeresources.registry;

import jeresources.api.drop.PlantDrop;
import jeresources.entry.PlantEntry;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class PlantRegistry {
    private final List<PlantEntry> registry = new ArrayList<>();
    private static PlantRegistry instance;

    public static PlantRegistry getInstance() {
        if (instance == null)
            return instance = new PlantRegistry();
        return instance;
    }

    public PlantRegistry() {
        registerPlant(PlantEntry.registerGrass());
    }

    public boolean registerPlant(PlantEntry entry) {
        ItemStack stack = entry.getPlantItemStack();
        if (stack == null || stack.isEmpty() || registry.stream().anyMatch(existing -> ItemStack.isSameItemSameComponents(existing.getPlantItemStack(), stack)))
            return false;
        registry.add(entry);
        return true;
    }

    public List<PlantEntry> getAllPlants() {
        return new ArrayList<>(registry);
    }

    public void addDrops(ItemStack itemStack, PlantDrop[] drops) {
        for (PlantEntry entry : registry) {
            if (ItemStack.isSameItemSameComponents(entry.getPlantItemStack(), itemStack)) {
                for (PlantDrop drop : drops)
                    entry.add(drop);
                return;
            }
        }
    }

    public void clear() {
        registry.clear();
    }
}
