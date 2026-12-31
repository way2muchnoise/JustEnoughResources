package jeresources.api.distributions;

public class DistributionSquare extends DistributionBase {
    /**
     * Creates pure square distribution
     *
     * @param minY   first occurrence
     * @param maxY   last occurrence
     * @param chance chance for the distribution
     */
    public DistributionSquare(int minY, int maxY, float chance) {
        super(DistributionHelpers.getSquareDistribution(minY, maxY, chance));
        this.bestHeight = (minY + maxY) / 2;
    }

    /**
     * Creates rounded square distribution
     *
     * @param min0   start of the ramp
     * @param minY   end of the ramp up
     * @param maxY   start of the ramp down
     * @param max0   end of ramp down
     * @param chance the chance at the top
     */
    public DistributionSquare(int min0, int minY, int maxY, int max0, float chance) {
        this(DistributionHelpers.getRoundedSquareDistribution(min0, minY, maxY, max0, chance), (minY + maxY) / 2);
    }

    private DistributionSquare(float[] distribution, int midpoint) {
        super(distribution);
        this.bestHeight = DistributionHelpers.MIN_Y + DistributionHelpers.calculateMeanLevel(distribution, midpoint);
    }

    /**
     * Creates rounded square distribution
     *
     * @param veinCount the amount of veins per chunk
     * @param veinSize  the amount of blocks per vein
     * @param minY      the lowest Y value for a vein
     * @param maxY      the highest Y value for a vein
     */
    public DistributionSquare(int veinCount, int veinSize, int minY, int maxY) {
        this(minY - veinSize / 2, minY, maxY, maxY + veinSize / 2, DistributionHelpers.calculateChance(veinCount, veinSize, minY, maxY));
    }
}
