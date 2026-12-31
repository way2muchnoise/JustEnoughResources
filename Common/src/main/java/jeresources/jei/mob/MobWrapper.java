package jeresources.jei.mob;

import jeresources.api.drop.LootDrop;
import jeresources.api.render.IMobPreviewHook;
import jeresources.api.render.MobSpawnInfo;
import jeresources.compatibility.api.MobRegistryImpl;
import jeresources.config.Settings;
import jeresources.entry.MobEntry;
import jeresources.util.EntityPreviewRendering;
import jeresources.util.Font;
import jeresources.util.TranslationHelper;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.IRecipeCategoryExtension;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MobWrapper implements IRecipeCategoryExtension<MobEntry> {
    private static final int TEXT_WIDTH = 160;

    @Override
    public void drawInfo(MobEntry recipe, int recipeWidth, int recipeHeight, @NotNull GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        drawInfo(recipe, List.of(), guiGraphics, mouseX, mouseY);
    }

    public void drawInfo(MobEntry recipe, IRecipeSlotsView slots, int recipeWidth, int recipeHeight, @NotNull GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        List<IMobPreviewHook.DisplayedDrop> displayedDrops = new ArrayList<>();
        List<LootDrop> drops = recipe.getDrops();
        for (int index = 0; index < drops.size(); index++) {
            int slot = index;
            slots.findSlotByName(Integer.toString(index)).flatMap(view -> view.getDisplayedItemStack())
                    .ifPresent(stack -> displayedDrops.add(new IMobPreviewHook.DisplayedDrop(slot, drops.get(slot), stack)));
        }
        drawInfo(recipe, displayedDrops, guiGraphics, mouseX, mouseY);
    }

    private void drawInfo(MobEntry recipe, List<IMobPreviewHook.DisplayedDrop> displayedDrops, GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        LivingEntity entity = recipe.getEntity();
        if (entity != null) {
            IMobPreviewHook.Context context = new IMobPreviewHook.Context(guiGraphics, entity, displayedDrops, mouseX, mouseY);
            MobRegistryImpl.renderPreview(context, () -> EntityPreviewRendering.render(guiGraphics, entity, mouseX, mouseY));
        }
    }

    @Override
    public void createRecipeExtras(MobEntry recipe, IRecipeExtrasBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
        List<Component> lines = getLines(recipe);
        for (int i = 0; i < lines.size(); i++)
            builder.addText(FormattedText.of(fit(lines.get(i).getString())), TEXT_WIDTH, 10).setPosition(7, 2 + i * 10);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, MobEntry recipe, double mouseX, double mouseY) {
        tooltip.addAll(getInfoTooltip(recipe, mouseX, mouseY));
    }

    private List<Component> getLines(MobEntry recipe) {
        LivingEntity entity = recipe.getEntity();
        String mobName = recipe.getMobName();
        if (Settings.showDevData && entity != null) {
            String entityString = entity.getStringUUID();
            if (entityString != null) mobName += " (" + entityString + ")";
        }

        Optional<MobSpawnInfo> custom = MobRegistryImpl.getSpawnInfo(entity);
        Component spawn;
        if (custom.isPresent()) {
            spawn = custom.get().summary();
        } else if (recipe.hasMultipleBiomes()) {
            spawn = Component.translatable("jer.mob.biome");
        } else {
            spawn = Component.literal(recipe.getTranslatedBiomes().findFirst()
                    .map(firstBiome -> TranslationHelper.translateAndFormat("jer.mob.spawn") + " " + firstBiome)
                    .orElse(""));
        }

        return List.of(Component.literal(mobName), spawn, Component.literal(recipe.getLightLevel().toString()),
                Component.translatable("jer.mob.exp").append(": " + recipe.getExp()));
    }

    private List<Component> getInfoTooltip(MobEntry recipe, double mouseX, double mouseY) {
        if (mouseX < 7 || mouseX >= 7 + TEXT_WIDTH || mouseY < 2 || mouseY >= 42)
            return List.of();

        int lineIndex = (int) ((mouseY - 2) / 10);
        Component line = getLines(recipe).get(lineIndex);
        List<Component> tooltip = new ArrayList<>();
        if (lineIndex == 1) {
            Optional<MobSpawnInfo> custom = MobRegistryImpl.getSpawnInfo(recipe.getEntity());
            if (custom.isPresent()) {
                tooltip.add(custom.get().summary());
                tooltip.addAll(custom.get().details());
            }
            if (recipe.hasMultipleBiomes())
                recipe.getTranslatedBiomes().map(Component::literal).forEach(tooltip::add);
        }
        if (tooltip.isEmpty() && Font.normal.getStringWidth(line.getString()) > TEXT_WIDTH)
            tooltip.add(line);

        return tooltip;
    }

    private static String fit(String text) {
        if (Font.normal.getStringWidth(text) <= TEXT_WIDTH) return text;
        String suffix = "...";
        return Font.getMCFont().plainSubstrByWidth(text, TEXT_WIDTH - Font.normal.getStringWidth(suffix)) + suffix;
    }
}
