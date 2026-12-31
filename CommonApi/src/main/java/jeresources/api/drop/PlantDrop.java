package jeresources.api.drop;

import jeresources.api.conditionals.Conditional;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class PlantDrop {
    private ItemStack drop;
    private int itemWeight;
    private int minDrop, maxDrop;
    private float chance;
    private DropKind dropKind;
    private List<Conditional> conditions = List.of();

    public enum DropKind {
        chance, weight, minMax, rangeChance
    }

    /**
     * DON'T USE!
     * This constructor is meant for registering grass
     * Which get auto collected by NER
     *
     * @param drop       the The drop an {@link ItemStack}
     * @param itemWeight The Weight of the drop
     */
    public PlantDrop(ItemStack drop, int itemWeight) {
        this.drop = drop;
        this.itemWeight = itemWeight;
        this.dropKind = DropKind.weight;
    }

    /**
     * Use this for registering seeds that have a chance less than one to drop
     *
     * @param drop   The drop an {@link ItemStack}
     * @param chance the chance as float
     */
    public PlantDrop(ItemStack drop, float chance) {
        this.drop = drop;
        this.chance = chance;
        this.dropKind = DropKind.chance;
    }

    /**
     * Use this for registering seeds that have a chance of dropping more than one time
     *
     * @param drop    The drop an {@link ItemStack}
     * @param minDrop minimum of seeds dropped
     * @param maxDrop maximum of seeds dropped
     */
    public PlantDrop(ItemStack drop, int minDrop, int maxDrop) {
        this.drop = drop;
        this.minDrop = minDrop;
        this.maxDrop = maxDrop;
        this.dropKind = DropKind.minMax;
    }

    /**
     * Registers an independent harvest entry with both an amount and a probability.
     * Multiple entries can describe a guaranteed drop and additional bonus drops of the same item.
     * @param drop the exact item including its components
     * @param minDrop the minimum amount when this entry succeeds
     * @param maxDrop the maximum amount when this entry succeeds
     * @param chance the probability of this entry from 0 to 1
     * @param conditions conditions affecting this entry, such as Fortune
     */
    public PlantDrop(ItemStack drop, int minDrop, int maxDrop, float chance, Conditional... conditions) {
        if (minDrop < 0 || maxDrop < minDrop || !Float.isFinite(chance) || chance < 0 || chance > 1)
            throw new IllegalArgumentException("Invalid plant drop range or chance");
        this.drop = drop.copy();
        this.minDrop = minDrop;
        this.maxDrop = maxDrop;
        this.chance = chance;
        this.conditions = List.of(conditions);
        this.dropKind = DropKind.rangeChance;
    }

    /**
     * @return the conditions associated with this harvest entry
     */
    public List<Conditional> getConditions() {
        return conditions;
    }

    public ItemStack getDrop() {
        return drop;
    }

    public int getWeight() {
        return itemWeight;
    }

    public int getMinDrop() {
        return minDrop;
    }

    public int getMaxDrop() {
        return maxDrop;
    }

    public float getChance() {
        return chance;
    }

    public DropKind getDropKind() {
        return dropKind;
    }
}
