package jeresources.jei.dungeon;

import jeresources.entry.DungeonEntry;
import jeresources.registry.DungeonRegistry;
import jeresources.util.TranslationHelper;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.IRecipeCategoryExtension;
import net.minecraft.network.chat.FormattedText;

public class DungeonWrapper implements IRecipeCategoryExtension<DungeonEntry> {
    @Override
    public void createRecipeExtras(DungeonEntry entry, IRecipeExtrasBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
        builder.addText(FormattedText.of(TranslationHelper.translateAndFormat(entry.getName())), 200, 100).setPosition(50, 7);
        builder.addText(FormattedText.of(DungeonRegistry.getInstance().getNumStacks(entry)), 200, 100).setPosition(50, 20);
    }
}
