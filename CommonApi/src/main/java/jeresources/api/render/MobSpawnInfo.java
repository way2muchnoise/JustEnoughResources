package jeresources.api.render;

import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Objects;

/**
 * Describes a custom source of mob spawning.
 * @param summary the line shown on the mob recipe
 * @param details additional tooltip lines
 */
public record MobSpawnInfo(Component summary, List<Component> details) {
    public MobSpawnInfo {
        summary = Objects.requireNonNull(summary).copy();
        details = details.stream().<Component>map(Component::copy).toList();
    }
}
