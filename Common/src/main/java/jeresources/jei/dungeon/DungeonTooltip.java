package jeresources.jei.dungeon;

import jeresources.entry.DungeonEntry;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotRichTooltipCallback;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;


public class DungeonTooltip implements IRecipeSlotRichTooltipCallback {
    private final DungeonEntry entry;

    public DungeonTooltip(DungeonEntry entry) {
        this.entry = entry;
    }

    @Override
    public void onRichTooltip(IRecipeSlotView recipeSlotView, ITooltipBuilder tooltip) {
        if (recipeSlotView.isEmpty()) return; // Do nothing for an empty slot
        recipeSlotView.getDisplayedItemStack().ifPresent(stack -> entry.getChestDrops(stack).forEach(drop -> {
            tooltip.add(drop.toStringTextComponent());
            tooltip.addAll(drop.getTooltipText());
        }));
    }
}
