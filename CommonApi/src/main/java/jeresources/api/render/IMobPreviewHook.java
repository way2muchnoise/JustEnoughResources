package jeresources.api.render;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

/**
 * Customizes a mob's model preview while retaining the other recipe information.
 */
@FunctionalInterface
public interface IMobPreviewHook {
    /**
     * Draws the preview, or wraps the next registered renderer to prepare and restore visual state.
     * @param context the current entity, graphics, and visible drop variants
     * @param renderNext the next renderer; call synchronously at most once to retain the default rendering
     */
    void render(Context context, Runnable renderNext);

    /**
     * @param graphics the GUI rendering context
     * @param entity the preview entity
     * @param displayedDrops the exact visible item in each numbered output slot
     * @param mouseX the local mouse X coordinate
     * @param mouseY the local mouse Y coordinate
     */
    record Context(GuiGraphicsExtractor graphics, LivingEntity entity, Map<Integer, ItemStack> displayedDrops, double mouseX, double mouseY) {
        public Context {
            displayedDrops = Map.copyOf(displayedDrops);
        }
    }
}
