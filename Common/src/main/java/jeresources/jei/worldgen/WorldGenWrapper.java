package jeresources.jei.worldgen;

import jeresources.entry.WorldGenEntry;
import jeresources.util.Font;
import jeresources.util.RenderHelper;
import jeresources.util.TranslationHelper;
import mezz.jei.api.recipe.category.extensions.IRecipeCategoryExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedList;
import java.util.List;

public class WorldGenWrapper implements IRecipeCategoryExtension<WorldGenEntry> {
    protected static final int X_OFFSET = 49 - 20;
    protected static final int Y_OFFSET = 52;
    protected static final int X_AXIS_SIZE = 100 + 20 + 8;
    protected static final int Y_AXIS_SIZE = 40;
    protected static final String ORE_SLOT_NAME = "oreSlot";

    @Override
    public void drawInfo(WorldGenEntry recipe, int recipeWidth, int recipeHeight, @NotNull GuiGraphics guiGraphics, double mouseX, double mouseY) {
        float[] array = recipe.getChances();
        double max = 0;
        for (double d : array)
            if (d > max) max = d;
        double xPrev = X_OFFSET;
        double yPrev = Y_OFFSET;
        double space = (double) X_AXIS_SIZE / Math.max(1, array.length - 1);
        for (int i = 0; i < array.length; i++) {
            double value = array[i];
            double y = max == 0 ? Y_OFFSET : Y_OFFSET - ((value / max) * Y_AXIS_SIZE);
            if (i > 0) // Only draw a line after the first element (cannot draw line with only one point)
            {
                double x = xPrev + space;
                RenderHelper.drawLine(guiGraphics, (int)xPrev, (int)yPrev, (int)x, (int)y, recipe.getColour());
                xPrev = x;
            }
            yPrev = y;
        }

        final int xPercents = X_OFFSET - 2;
        final int yPercents = Y_OFFSET - 4;

        final String minPercent = "0%";
        final int minPercentWidth = Font.small.getStringWidth(minPercent);
        Font.small.print(guiGraphics, minPercent, xPercents - minPercentWidth, yPercents);
        final String maxPercent = formatPercent(max * 100);
        final int maxPercentWidth = Font.small.getStringWidth(maxPercent);
        Font.small.print(guiGraphics, maxPercent, xPercents - maxPercentWidth, yPercents - Y_AXIS_SIZE);

        final int yLabels = Y_OFFSET + 2;
        final int xLabels = X_OFFSET;

        final int minLabel = recipe.getMinY();
        final int minLabelWidth = Font.small.getStringWidth(String.valueOf(minLabel));
        final int minLabelOffset = xLabels - (minLabelWidth / 2);
        Font.small.print(guiGraphics, minLabel, minLabelOffset, yLabels);

        final int maxLabel = recipe.getMaxY();
        final int maxLabelWidth = Font.small.getStringWidth(String.valueOf(maxLabel));
        final int maxLabelOffset = xLabels + X_AXIS_SIZE - (maxLabelWidth / 2);
        Font.small.print(guiGraphics, maxLabel, maxLabelOffset, yLabels);

        final int midLabel = (maxLabel + minLabel) / 2;
        final int midLabelWidth = Font.small.getStringWidth(String.valueOf(midLabel));
        final int midLabelOffset = xLabels + (X_AXIS_SIZE / 2) - (midLabelWidth / 2);
        Font.small.print(guiGraphics, midLabel, midLabelOffset, yLabels);

        Font.small.print(guiGraphics, TranslationHelper.translateAndFormat("jer.worldgen.drops"), WorldGenCategory.X_DROP_ITEM, WorldGenCategory.Y_DROP_ITEM - 8);

        String dimension = TranslationHelper.tryDimensionTranslate(recipe.getDimension());
        int x = (recipeWidth - Font.normal.getStringWidth(dimension)) / 2;
        Font.normal.print(guiGraphics, dimension, x, 0);
    }

    @Override
    public List<Component> getTooltipStrings(WorldGenEntry recipe, double mouseX, double mouseY) {
        List<Component> tooltip = new LinkedList<>();
        if (onGraph(mouseX, mouseY))
            tooltip = getLineTooltip(recipe ,mouseX, tooltip);
        return tooltip;
    }

    private List<Component> getLineTooltip(WorldGenEntry recipe, double mouseX, List<Component> tooltip) {
        final double exactMouseX = getExactMouseX(mouseX);
        final float[] chances = recipe.getChances();
        final double fraction = (exactMouseX - X_OFFSET) / X_AXIS_SIZE;
        final int index = Math.max(0, Math.min(chances.length - 1,
                (int) Math.round(fraction * (chances.length - 1))));
        final int yValue = index + recipe.getMinY();
        if (index >= 0 && index < chances.length) {
            float chance = chances[index] * 100;
            String percent = " (" + formatPercent(chance) + ")";
            tooltip.add(Component.literal("Y: " + yValue + percent));
        }

        return tooltip;
    }

    private static String formatPercent(double percent) {
        return percent > 0 && percent < 0.01
                ? "<" + String.format("%.2f%%", 0.01)
                : String.format("%.2f%%", percent);
    }

    private static double getExactMouseX(final double mouseX) {
        Minecraft mc = Minecraft.getInstance();
        final int scaledWidth = mc.getWindow().getGuiScaledWidth();
        final double mouseXExact = mc.mouseHandler.xpos() * scaledWidth / (double) mc.getWindow().getWidth();
        final double mouseXFraction = mouseXExact - Math.floor(mouseXExact);
        return mouseX + mouseXFraction;
    }

    private boolean onGraph(double mouseX, double mouseY) {
        return mouseX >= X_OFFSET - 1
            && mouseX <= X_OFFSET + X_AXIS_SIZE
            && mouseY >= Y_OFFSET - Y_AXIS_SIZE - 1
            && mouseY < Y_OFFSET;
    }

}
