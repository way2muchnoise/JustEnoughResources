package jeresources.api.render;

import jeresources.api.drop.LootDrop;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.List;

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
     * A displayed item and the registered loot entry that owns its slot.
     * @param slot the numbered recipe output slot
     * @param entry the corresponding loot entry
     * @param stack the exact currently displayed item variant
     */
    record DisplayedDrop(int slot, LootDrop entry, ItemStack stack) {
        public DisplayedDrop {
            stack = stack.copy();
        }
    }

    /**
     * @param graphics the GUI rendering context
     * @param entity the preview entity
     * @param displayedDrops the displayed output items and their registered loot entries
     * @param mouseX the local mouse X coordinate
     * @param mouseY the local mouse Y coordinate
     */
    record Context(GuiGraphicsExtractor graphics, LivingEntity entity, List<DisplayedDrop> displayedDrops, double mouseX, double mouseY) {
        public Context {
            displayedDrops = List.copyOf(displayedDrops);
        }
    }
}
