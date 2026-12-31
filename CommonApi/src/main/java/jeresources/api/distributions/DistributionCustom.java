package jeresources.api.distributions;

public class DistributionCustom extends DistributionBase {

    public DistributionCustom(float[] distribution) {
        this(DistributionHelpers.MIN_Y, distribution);
    }

    /**
     * Creates a distribution for a custom dimension with an explicit minimum Y.
     *
     * @param minY         the world Y coordinate of the first element
     * @param distribution the per-block chance at each successive Y coordinate
     */
    public DistributionCustom(int minY, float[] distribution) {
        super(minY, distribution);
        this.bestHeight = minY + DistributionHelpers.calculateMeanLevel(distribution, distribution.length / 2);
    }

    public DistributionCustom(float[] distribution, int bestHeight) {
        super(distribution);
        this.bestHeight = bestHeight;
    }

}
