package jeresources.jei.dungeon;

import jeresources.entry.DungeonEntry;
import mezz.jei.api.gui.ingredient.IRecipeSlotTooltipCallback;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import net.minecraft.network.chat.Component;

import java.util.List;

public class DungeonTooltip implements IRecipeSlotTooltipCallback {
    private final DungeonEntry entry;

    public DungeonTooltip(DungeonEntry entry) {
        this.entry = entry;
    }

    @Override
    public void onTooltip(IRecipeSlotView recipeSlotView, List<Component> tooltip) {
        if (recipeSlotView.isEmpty()) return; // Do nothing for an empty slot
        recipeSlotView.getDisplayedItemStack().ifPresent(stack -> entry.getChestDrops(stack).forEach(drop -> {
            tooltip.add(drop.toStringTextComponent());
            tooltip.addAll(drop.getTooltipText());
        }));
    }
}
