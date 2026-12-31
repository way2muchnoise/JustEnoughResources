package jeresources.jei.plant;

import jeresources.api.render.IPlantPreviewRenderer;
import jeresources.api.render.PlantPreviewSettings;
import jeresources.compatibility.CompatBase;
import jeresources.entry.PlantEntry;
import jeresources.util.PlantHelper;
import mezz.jei.api.recipe.category.extensions.IRecipeCategoryExtension;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.NotNull;

public class PlantWrapper implements IRecipeCategoryExtension<PlantEntry> {
    @Override
    public void drawInfo(PlantEntry recipe, int recipeWidth, int recipeHeight, @NotNull GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        PlantPreviewSettings preview = recipe.getPreview();
        ItemStack item = recipe.getPlantItemStack().copy();
        BlockState plant = getBlockState(recipe);
        BlockState support = getFarmland(recipe);
        boolean hanging = preview.supportPosition() == PlantPreviewSettings.SupportPosition.ABOVE;
        int supportY = hanging ? 10 : 30;
        int plantY = hanging ? 30 : 12;
        Integer tint = preview.tint() == null ? null : preview.tint().applyAsInt(item);
        Runnable renderDefault = () -> {
            // The GUI extractor supports item previews on all platforms.
            guiGraphics.item(new ItemStack(support.getBlock()), 22, supportY - 8);
            guiGraphics.item(item, 22, plantY - 8);
        };
        if (preview.renderer() == null) {
            renderDefault.run();
        } else {
            IPlantPreviewRenderer.Context context = new IPlantPreviewRenderer.Context(guiGraphics, item, plant, support, 30, plantY, supportY, tint, mouseX, mouseY);
            preview.renderer().render(context, renderDefault);
        }
    }

    private BlockState state;
    private Property<?> ageProperty;
    private long timer = -1;
    private static final int TICKS = 500; // .5s

    private BlockState getBlockState(PlantEntry recipe) {
        if (this.state == null) {
            if (recipe.getPlantState() != null) this.state = recipe.getPlantState();
            else if (recipe.getPlant() != null) this.state = PlantHelper.getPlant(recipe.getPlant(),CompatBase.getLevel(), BlockPos.ZERO);
            else this.state = Block.byItem(recipe.getPlantItemStack().getItem()).defaultBlockState();

            if (recipe.getAgeProperty() != null) this.ageProperty = recipe.getAgeProperty();
            else this.state.getProperties().stream().filter(p -> p.getName().equals("age")).findAny().ifPresent(property -> this.ageProperty = property);
        }

        if (ageProperty != null) {
            if (timer == -1) timer = System.currentTimeMillis() + TICKS;
            else if (System.currentTimeMillis() > timer) {
                this.state = this.state.cycle(ageProperty);
                this.timer = System.currentTimeMillis() + TICKS;
            }
        }

        return state;
    }

    private BlockState getFarmland(PlantEntry recipe) {
        if (recipe.getSoil() != null) {
            return recipe.getSoil();
        }

        return Blocks.FARMLAND.defaultBlockState();
    }
}
