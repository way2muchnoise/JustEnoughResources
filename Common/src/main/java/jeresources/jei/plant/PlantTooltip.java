package jeresources.jei.plant;

import jeresources.api.conditionals.Conditional;
import jeresources.api.drop.PlantDrop;
import jeresources.entry.PlantEntry;
import mezz.jei.api.gui.ingredient.IRecipeSlotTooltipCallback;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class PlantTooltip implements IRecipeSlotTooltipCallback {
    private final PlantEntry entry;

    public PlantTooltip(PlantEntry entry) {
        this.entry = entry;
    }

    @Override
    public void onTooltip(IRecipeSlotView recipeSlotView, @NotNull List<Component> tooltip) {
        if (recipeSlotView.isEmpty()) return; // Do nothing for an empty slot
        if (recipeSlotView.getRole() != RecipeIngredientRole.INPUT) {
            recipeSlotView.getDisplayedItemStack().ifPresent(stack -> {
                for (PlantDrop drop : entry.getDrops(stack)) {
                    tooltip.add(getChanceString(drop));
                    for (Conditional condition : drop.getConditions())
                        tooltip.add(condition.toStringTextComponent());
                }
            });
        }
    }

    public float getChance(ItemStack itemStack) {
        PlantDrop drop = entry.getDrop(itemStack);
        return drop == null ? 0 : getChance(drop);
    }

    private float getChance(PlantDrop drop) {
        return switch (drop.getDropKind()) {
            case chance, rangeChance -> drop.getChance();
            case weight -> entry.getTotalWeight() == 0 ? 0 : (float) drop.getWeight() / entry.getTotalWeight();
            case minMax -> Float.NaN;
        };
    }

    public int[] getMinMax(ItemStack itemStack) {
        PlantDrop drop = entry.getDrop(itemStack);
        return drop == null ? new int[]{0, 0} : new int[]{drop.getMinDrop(), drop.getMaxDrop()};
    }

    private Component getChanceString(PlantDrop drop) {
        float chance = getChance(drop);
        String amount = drop.getMinDrop() + (drop.getMinDrop() == drop.getMaxDrop() ? "" : " - " + drop.getMaxDrop());
        if (drop.getDropKind() == PlantDrop.DropKind.rangeChance) {
            String probability = String.format("%2.2f", chance * 100).replace(",", ".") + "%";
            return Component.literal(chance >= 1 ? amount : amount + " (" + probability + ")");
        }
        if (Float.isNaN(chance))
            return Component.literal(amount);
        return Component.literal(String.format("%2.2f", chance * 100).replace(",", ".") + "%");
    }
}
