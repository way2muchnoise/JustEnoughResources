package jeresources.api.distributions;

public abstract class DistributionBase {
    private final float[] distribution;
    private final int minY;
    protected int bestHeight;

    public DistributionBase(float[] distribution) {
        this(DistributionHelpers.MIN_Y, distribution);
    }

    /**
     * @param minY         the world Y coordinate of the first element
     * @param distribution the per-block chance at each successive Y coordinate
     */
    public DistributionBase(int minY, float[] distribution) {
        this.minY = minY;
        this.distribution = distribution;
    }

    public int getMinY() {
        return minY;
    }

    public float[] getDistribution() {
        return distribution;
    }

    public int getBestHeight() {
        return bestHeight;
    }
}
