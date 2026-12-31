package jeresources.jei.plant;

import jeresources.compatibility.CompatBase;
import jeresources.entry.PlantEntry;
import jeresources.util.PlantHelper;
import jeresources.util.RenderHelper;
import mezz.jei.api.recipe.category.extensions.IRecipeCategoryExtension;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.WeakHashMap;

public class PlantWrapper implements IRecipeCategoryExtension<PlantEntry> {
    @Override
    public void drawInfo(PlantEntry recipe, int recipeWidth, int recipeHeight, @NotNull GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        RenderHelper.renderBlock(guiGraphics, getFarmland(recipe), 30, 30, -10, 20F, 20F);
        RenderHelper.renderBlock(guiGraphics, getBlockState(recipe), 30, 12, 10, 20F, 20F);
    }

    private static final int TICKS = 500; // .5s
    private final Map<PlantEntry, PlantPreview> previews = new WeakHashMap<>();

    private static class PlantPreview {
        private BlockState state;
        private final Property<?> ageProperty;
        private long timer = -1;

        private PlantPreview(BlockState state, Property<?> ageProperty) {
            this.state = state;
            this.ageProperty = ageProperty;
        }
    }

    private static PlantPreview createPreview(PlantEntry recipe) {
        BlockState state;
        if (recipe.getPlantState() != null) state = recipe.getPlantState();
        else if (recipe.getPlant() != null) state = PlantHelper.getPlant(recipe.getPlant(), CompatBase.getLevel(), BlockPos.ZERO);
        else state = Block.byItem(recipe.getPlantItemStack().getItem()).defaultBlockState();

        Property<?> ageProperty = recipe.getAgeProperty();
        if (ageProperty == null || !state.hasProperty(ageProperty))
            ageProperty = state.getProperties().stream().filter(property -> property.getName().equals("age")).findAny().orElse(null);
        return new PlantPreview(state, ageProperty);
    }

    private BlockState getBlockState(PlantEntry recipe) {
        PlantPreview preview = previews.computeIfAbsent(recipe, PlantWrapper::createPreview);
        if (preview.ageProperty != null) {
            long now = System.currentTimeMillis();
            if (preview.timer == -1) preview.timer = now + TICKS;
            else if (now > preview.timer) {
                preview.state = preview.state.cycle(preview.ageProperty);
                preview.timer = now + TICKS;
            }
        }
        return preview.state;
    }

    private BlockState getFarmland(PlantEntry recipe) {
        if (recipe.getSoil() != null) {
            return recipe.getSoil();
        }

        return Blocks.FARMLAND.defaultBlockState();
    }
}
