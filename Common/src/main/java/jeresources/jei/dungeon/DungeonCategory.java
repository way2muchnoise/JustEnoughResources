package jeresources.jei.dungeon;

import jeresources.config.Settings;
import jeresources.entry.DungeonEntry;
import jeresources.jei.BlankJEIRecipeCategory;
import jeresources.jei.JEIConfig;
import jeresources.reference.Resources;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;


public class DungeonCategory extends BlankJEIRecipeCategory<DungeonEntry> {
    protected static final int Y_FIRST_ITEM = 44;
    protected static final int X_FIRST_ITEM = 6;
    protected static int SPACING_Y;
    protected static int SPACING_X;
    protected static int ITEMS_PER_PAGE;

    public static void reloadSettings() {
        ITEMS_PER_PAGE = Settings.ITEMS_PER_COLUMN * Settings.ITEMS_PER_ROW * 2;
        SPACING_X = 166 / (Settings.ITEMS_PER_ROW * 2);
        SPACING_Y = 80 / Settings.ITEMS_PER_COLUMN;
    }

    public DungeonCategory() {
        super(JEIConfig.getJeiHelpers().getGuiHelper().createDrawable(Resources.Gui.Jei.TABS, 16, 0, 16, 16), new DungeonWrapper());
        reloadSettings();
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("jer.dungeon.title");
    }

    @Override
    public @NotNull IDrawable getJERBackground() {
        return Resources.Gui.Jei.DUNGEON;
    }

    @Override
    public @NotNull IRecipeType<DungeonEntry> getRecipeType() {
        return JEIConfig.DUNGEON_TYPE;
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull DungeonEntry recipe, @NotNull IFocusGroup focuses) {
        ItemStack container = recipe.getContainer();
        if (container.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 16, 9).addItemStack(new ItemStack(Items.CHEST));
        } else {
            builder.addSlot(RecipeIngredientRole.INPUT, 16, 9).addItemStack(container);
        }

        int x = X_FIRST_ITEM;
        int y = Y_FIRST_ITEM;
        int slots = Math.min(recipe.amountOfItems(focuses.getFocuses(VanillaTypes.ITEM_STACK, RecipeIngredientRole.OUTPUT).findFirst().orElse(null)), ITEMS_PER_PAGE);
        for (int i = 0; i < slots; i++) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, x, y)
                .addRichTooltipCallback(new DungeonTooltip(recipe))
                .addItemStacks(recipe.getItems(focuses.getFocuses(VanillaTypes.ITEM_STACK, RecipeIngredientRole.OUTPUT).findFirst().orElse(null), i, slots));
            x += SPACING_X;

            if (x >= X_FIRST_ITEM + SPACING_X * Settings.ITEMS_PER_ROW * 2) {
                x = X_FIRST_ITEM;
                y += SPACING_Y;
            }
        }
    }
}
