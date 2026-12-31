package jeresources.jei.dungeon;

import jeresources.entry.DungeonEntry;
import jeresources.registry.DungeonRegistry;
import jeresources.util.Font;
import jeresources.util.TranslationHelper;
import mezz.jei.api.recipe.category.extensions.IRecipeCategoryExtension;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;

public class DungeonWrapper implements IRecipeCategoryExtension<DungeonEntry> {
    @Override
    public void drawInfo(DungeonEntry entry, int recipeWidth, int recipeHeight, @NotNull GuiGraphics guiGraphics, double mouseX, double mouseY) {
        Font.normal.print(guiGraphics, TranslationHelper.translateAndFormat(entry.getName()), 60, 7);
        Font.small.print(guiGraphics, DungeonRegistry.getInstance().getNumStacks(entry), 60, 20);
    }
}
