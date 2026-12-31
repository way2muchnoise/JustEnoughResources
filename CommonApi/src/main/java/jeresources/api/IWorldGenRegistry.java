package jeresources.api;

import jeresources.api.distributions.DistributionBase;
import jeresources.api.drop.LootDrop;
import jeresources.api.restrictions.Restriction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Use to register world generation and block drops
 * Note: This info wil only be used if there is no DIY data present
 */
public interface IWorldGenRegistry {
    /**
     * Register a {@link ItemStack} to be shown in the WorldGen View
     *
     * @param block             the {@link net.minecraft.world.level.block.Block} as an {@link ItemStack}
     * @param deepSlateBlock    the deepslate version of the {@link net.minecraft.world.level.block.Block} as an {@link ItemStack}
     * @param distribution      the {@link DistributionBase} use {@link jeresources.api.distributions.DistributionHelpers} to create it
     * @param restriction       any {@link Restriction}s
     * @param silktouch         true if this block can only be harvested with silktouch
     * @param drops             the list of possible {@link LootDrop}s this has
     */
    void register(@NotNull ItemStack block, @NotNull ItemStack deepSlateBlock, DistributionBase distribution, Restriction restriction, boolean silktouch, LootDrop... drops);
    void register(@NotNull ItemStack block, DistributionBase distribution, Restriction restriction, boolean silktouch, LootDrop... drops);
    void register(@NotNull ItemStack block, @NotNull ItemStack deepSlateBlock, DistributionBase distribution, Restriction restriction, LootDrop... drops);
    void register(@NotNull ItemStack block, DistributionBase distribution, Restriction restriction, LootDrop... drops);
    void register(@NotNull ItemStack block, @NotNull ItemStack deepSlateBlock, DistributionBase distribution, boolean silktouch, LootDrop... drops);
    void register(@NotNull ItemStack block, DistributionBase distribution, boolean silktouch, LootDrop... drops);
    void register(@NotNull ItemStack block, @NotNull ItemStack deepSlateBlock, DistributionBase distribution, LootDrop... drops);
    void register(@NotNull ItemStack block, DistributionBase distribution, LootDrop... drops);

    /**
     * Registers a distribution with additional graph tooltip lines, such as a sampling method.
     * @param block the main block
     * @param deepSlateBlock the alternate block, or an empty stack
     * @param distribution the per-level distribution
     * @param restriction the dimension and biome restrictions
     * @param silktouch whether silk touch is required
     * @param graphTooltip the additional graph tooltip lines
     * @param drops the possible drops
     */
    default void registerWithGraphTooltip(@NotNull ItemStack block, @NotNull ItemStack deepSlateBlock, DistributionBase distribution, Restriction restriction, boolean silktouch, List<Component> graphTooltip, LootDrop... drops) {
        register(block, deepSlateBlock, distribution, restriction, silktouch, drops);
    }

    /**
     * Register extra drops to existing blocks
     *
     * @param block the {@link net.minecraft.world.level.block.Block} as an {@link ItemStack}
     * @param drops the list of possible {@link LootDrop}s that should be added
     */
    void registerDrops(@NotNull ItemStack block, LootDrop... drops);
}
