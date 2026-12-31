package jeresources.api.render;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

@FunctionalInterface
public interface IPlantPreviewRenderer {
    /**
     * Draws the preview of a plant, optionally delegating to JER's renderer.
     * @param context the current preview data, including the animated plant state
     * @param renderDefault the default renderer, callable synchronously during this invocation
     */
    void render(Context context, Runnable renderDefault);

    /**
     * The current frame of a plant preview.
     * @param graphics the GUI rendering context
     * @param item the registered source item, including its components
     * @param plant the current growth stage
     * @param support the supporting block state
     * @param x the center of the preview
     * @param plantY the vertical position of the plant
     * @param supportY the vertical position of its support
     * @param tint the optional RGB model tint
     * @param mouseX the local mouse X coordinate
     * @param mouseY the local mouse Y coordinate
     */
    record Context(GuiGraphicsExtractor graphics, ItemStack item, BlockState plant, BlockState support, int x, int plantY, int supportY, @Nullable Integer tint, double mouseX, double mouseY) {}
}
