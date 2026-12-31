package jeresources.entry;

import jeresources.api.drop.PlantDrop;
import jeresources.util.PlantHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.ArrayList;
import java.util.List;

public class PlantEntry {
    private VegetationBlock plant;
    private ItemStack plantStack;
    private final List<PlantDrop> drops = new ArrayList<>();
    private int totalWeight = 0;
    private int weightMultiplier = 1;
    private BlockState soil = null;
    private BlockState plantState = null;
    private Property<?> ageProperty = null;

    public static PlantEntry registerGrass() {
        List<PlantDrop> seeds = PlantHelper.getSeeds();
        PlantEntry grass = new PlantEntry(new ItemStack(Blocks.TALL_GRASS, 1), seeds.toArray(new PlantDrop[seeds.size()]));
        grass.weightMultiplier = 8;
        grass.totalWeight *= grass.weightMultiplier;
        return grass;
    }

    public BlockState getSoil() {
        return soil;
    }

    public BlockState getPlantState() {
        return plantState;
    }

    public Property<?> getAgeProperty() {
        return ageProperty;
    }

    public void setSoil(BlockState soil) {
        this.soil = soil;
    }

    public void setPlantState(BlockState plantState) {
        this.plantState = plantState;
    }

    public void setAgeProperty(Property<?> ageProperty) {
        this.ageProperty = ageProperty;
    }

    public PlantEntry(ItemStack itemStack, VegetationBlock plant, PlantDrop... drops) {
        this.plantStack = itemStack;
        this.plant = plant;
        for (PlantDrop entry : drops) {
            add(entry);
        }
    }

    public PlantEntry(ItemStack itemStack, PlantDrop... drops) {
        this(itemStack, null, drops);
    }

    public <T extends VegetationBlock> PlantEntry(T plant, PlantDrop... drops) {
        this(new ItemStack(plant), plant, drops);
    }

    public void add(PlantDrop entry) {
        if (entry == null || entry.getDrop() == null || entry.getDrop().isEmpty()) return;
        if (entry.getDropKind() == PlantDrop.DropKind.weight) {
            totalWeight += entry.getWeight() * weightMultiplier;
            for (int i = 0; i < drops.size(); i++) {
                PlantDrop existing = drops.get(i);
                if (existing.getDropKind() == PlantDrop.DropKind.weight && ItemStack.isSameItemSameComponents(existing.getDrop(), entry.getDrop())) {
                    drops.set(i, new PlantDrop(existing.getDrop(), existing.getWeight() + entry.getWeight()));
                    return;
                }
            }
        }
        drops.add(entry);
    }

    public VegetationBlock getPlant() {
        return this.plant;
    }

    public ItemStack getPlantItemStack() {
        return this.plantStack;
    }

    public List<PlantDrop> getDrops() {
        return new ArrayList<>(drops);
    }

    public List<ItemStack> getLootDropStacks() {
        List<ItemStack> stacks = new ArrayList<>();
        for (PlantDrop drop : drops) {
            ItemStack stack = drop.getDrop();
            if (stacks.stream().noneMatch(existing -> ItemStack.isSameItemSameComponents(existing, stack)))
                stacks.add(stack);
        }
        return stacks;
    }

    /**
     * @param itemStack an exact displayed item
     * @return all independent harvest entries associated with that item
     */
    public List<PlantDrop> getDrops(ItemStack itemStack) {
        return drops.stream().filter(drop -> ItemStack.isSameItemSameComponents(drop.getDrop(), itemStack)).toList();
    }

    public PlantDrop getDrop(ItemStack itemStack) {
        return getDrops(itemStack).stream().findFirst().orElse(null);
    }

    public int getTotalWeight() {
        return totalWeight;
    }
}
