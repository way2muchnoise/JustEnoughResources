package jeresources.api.render;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.ToIntFunction;

/**
 * Presentation settings for a plant recipe.
 * @param supportPosition whether the supporting block is below or above the plant
 * @param tint the optional RGB tint calculated from the displayed item; item-only rendering uses the item's own model
 * @param renderer an optional renderer receiving the current animated block states
 */
public record PlantPreviewSettings(SupportPosition supportPosition, @Nullable ToIntFunction<ItemStack> tint, @Nullable IPlantPreviewRenderer renderer) {
    public static final PlantPreviewSettings DEFAULT = new PlantPreviewSettings(SupportPosition.BELOW, null, null);

    public PlantPreviewSettings {
        Objects.requireNonNull(supportPosition);
    }

    public PlantPreviewSettings(SupportPosition supportPosition) {
        this(supportPosition, null, null);
    }

    public enum SupportPosition {
        BELOW,
        ABOVE
    }
}
