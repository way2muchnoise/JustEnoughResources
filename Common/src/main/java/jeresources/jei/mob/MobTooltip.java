package jeresources.jei.mob;

import jeresources.api.drop.LootDrop;
import jeresources.entry.MobEntry;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotRichTooltipCallback;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class MobTooltip implements IRecipeSlotRichTooltipCallback {
    private final MobEntry entry;

    public MobTooltip(MobEntry entry) {
        this.entry = entry;
    }

    @Override
    public void onRichTooltip(IRecipeSlotView recipeSlotView, ITooltipBuilder tooltip) {
        if (recipeSlotView.isEmpty()) return; // Do nothing for an empty slot
        LootDrop lootDrop = this.entry.getDrops().get(Integer.parseInt(recipeSlotView.getSlotName().orElse("0")));
        tooltip.add(lootDrop.toStringTextComponent());
        recipeSlotView.getDisplayedItemStack().ifPresent(stack -> {
            boolean smelted = lootDrop.canBeCooked() && ItemStack.isSameItemSameComponents(stack, lootDrop.smeltedItem);
            tooltip.addAll(lootDrop.getTooltipText(smelted));
        });
    }

    public List<Component> getToolTip(ItemStack stack) {
        for (LootDrop item : this.entry.getDrops()) {
            if (ItemStack.isSameItemSameComponents(stack, item.item))
                return item.getTooltipText();
            if (item.canBeCooked() && ItemStack.isSameItemSameComponents(stack, item.smeltedItem))
                return item.getTooltipText(true);
        }
        return null;
    }
}
