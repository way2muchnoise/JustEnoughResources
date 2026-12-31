package jeresources.api.distributions;

import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

public class DistributionHelpers {
    public static final int MIN_Y = -64;
    public static final int MAX_Y = 319;
    public static final int WORLD_HEIGHT = MAX_Y - MIN_Y + 1;
    private static final int CHUNK_AREA = 16 * 16;
    public static final float PI = 3.14159265359F;

    /**
     * @param midY      the top, middle of the triangle
     * @param range     length of the sides
     * @param maxChance chance at the top
     * @return an array covering Y=-64 through 319 in triangular distribution
     */
    public static float[] getTriangularDistribution(int midY, int range, float maxChance) {
        return getTriangularDistribution(midY - range, range, range, maxChance);
    }

    public static float[] getTriangularDistribution(int minY, int rand1, int rand2, float maxChance) {
        float[] triangle = new float[rand1 + rand2 + 1];
        float modChance = maxChance / Math.min(rand1, rand2);
        for (int i = 0; i < rand1; i++)
            for (int j = 0; j < rand2; j++)
                triangle[i + j] += modChance;
        float[] result = new float[WORLD_HEIGHT];
        for (int i = 0; i < triangle.length; i++) {
            int mapToPos = i + minY - MIN_Y;
            if (mapToPos < 0) continue;
            if (mapToPos >= result.length) break;
            result[mapToPos] = triangle[i];
        }
        return result;
    }

    /**
     * @param minY   first occurrence
     * @param maxY   last occurrence
     * @param chance the chance
     * @return an array covering Y=-64 through 319 in square distribution
     */
    public static float[] getSquareDistribution(int minY, int maxY, float chance) {
        float[] result = new float[WORLD_HEIGHT];
        for (int i = Math.max(minY, MIN_Y) - MIN_Y; i <= Math.min(maxY, MAX_Y) - MIN_Y; i++)
            result[i] = chance;
        return result;
    }

    /**
     * @param min0   start of the ramp
     * @param minY   end of the ramp up
     * @param maxY   start of the ramp down
     * @param max0   end of ramp down
     * @param chance the chance at the top
     * @return an array covering Y=-64 through 319 in square distribution
     */
    public static float[] getRoundedSquareDistribution(int min0, int minY, int maxY, int max0, float chance) {
        float[] result = new float[WORLD_HEIGHT];
        // The plateau includes both endpoints; the ramps only cover levels outside it.
        for (int y = Math.max(min0, MIN_Y); y < Math.min(minY, MAX_Y + 1); y++)
            result[y - MIN_Y] = chance * (y - min0) / (minY - min0);
        addDistribution(result, getSquareDistribution(minY, maxY, chance));
        for (int y = Math.max(maxY + 1, MIN_Y); y <= Math.min(max0, MAX_Y); y++)
            result[y - MIN_Y] = chance * (max0 - y) / (max0 - maxY);
        return result;
    }

    public static float[] getUnderwaterDistribution(float chance) {
        float[] result = getTriangularDistribution(47, 8, chance / 7);
        addDistribution(result, getRampDistribution(57, 62, chance), 57 - MIN_Y);
        result[62 - MIN_Y] = chance;
        addDistribution(result, getTriangularDistribution(55, 4, chance / 3));
        return result;
    }

    /**
     * @param minY      first occurrence
     * @param maxY      last occurrence
     * @param minChance change at the bottom of the ramp
     * @param maxChance chance at the top of the ramp
     * @return an array of floats with length |maxY - minY| in ramp distribution
     */
    public static float[] getRampDistribution(int minY, int maxY, float minChance, float maxChance) {
        if (minY == maxY) return new float[0];
        if (minY > maxY) return reverse(getRampDistribution(maxY, minY, minChance, maxChance));

        int range = maxY - minY;
        float chanceDiff = maxChance - minChance;
        float[] result = new float[range + 1];
        for (int i = 0; i < range; i++) {
            result[i] = minChance + (chanceDiff * (float) i) / range;
        }
        return result;
    }

    public static float[] getRampDistribution(int minY, int maxY, float maxChance) {
        return getRampDistribution(minY, maxY, 0, maxChance);
    }

    public static float[] getOverworldSurfaceDistribution(int oreDiameter) {
        float[] result = new float[WORLD_HEIGHT];
        float[] triangularDist = getOverworldSurface();
        float chance = (float) oreDiameter / WORLD_HEIGHT;
        for (int i = 0; i < result.length - oreDiameter; i++) {
            if (i == triangularDist.length) break;
            if (triangularDist[i] == 0) continue;
            for (int j = 0; j < oreDiameter; j++)
                result[i + j] += triangularDist[i] * chance;
        }
        return result;
    }

    public static float[] getOverworldSurface() {
        return getTriangularDistribution(69, 5, 1F / 11F);
    }

    /**
     * @param base base distribution
     * @param add  the to add distribution
     * @return the sum of both distributions
     */
    public static float[] addDistribution(float[] base, float[] add) {
        return addDistribution(base, add, 0);
    }

    public static DistributionBase addDistribution(DistributionBase base, DistributionBase add) {
        int minY = Math.min(base.getMinY(), add.getMinY());
        int maxY = Math.max(base.getMinY() + base.getDistribution().length,
                add.getMinY() + add.getDistribution().length);
        float[] result = new float[maxY - minY];
        addDistribution(result, base.getDistribution(), base.getMinY() - minY);
        addDistribution(result, add.getDistribution(), add.getMinY() - minY);
        return new DistributionCustom(minY, result);
    }

    /**
     * @param base   base distribution
     * @param add    the to add distribution
     * @param offset the first element from the base array to start adding to
     * @return the sum of both distributions
     */
    public static float[] addDistribution(float[] base, float[] add, int offset) {
        for (int i = Math.max(0, offset); i < Math.min(base.length, add.length + offset); i++)
            base[i] += add[i - offset];
        return base;
    }

    /**
     * @param array the float array to reverse
     * @return a reversed version of the given array
     */
    public static float[] reverse(float[] array) {
        float[] result = new float[array.length];
        for (int i = 0; i < array.length; i++) {
            result[array.length - 1 - i] = array[i];
        }
        return result;
    }

    @Deprecated
    public static int calculateMeanLevel(float[] distribution, int mid, int oldMid, float difference) {
        return calculateMeanLevel(distribution, mid);
    }

    /**
     * @param distribution the target array
     * @param mid          the "best guess" of the midpoint
     * @return the mid level of the distribution
     */
    public static int calculateMeanLevel(float[] distribution, int mid) {
        float adjacent = 0;
        float maxAdjacent = 0;
        int consecutive = 0;
        mid = 0;
        for (int i = 0; i < 4 && i < distribution.length; i++) adjacent += distribution[i];
        for (int i = 0; i < distribution.length - 4; i++) {
            adjacent -= distribution[i] - distribution[i + 4];
            if (adjacent > maxAdjacent) {
                mid = i + 2;
                maxAdjacent = adjacent + 0.00001f;
                consecutive = 0;
            } else if (adjacent > maxAdjacent - 0.00002f) {
                consecutive++;
            } else {
                mid += consecutive / 2;
                consecutive = 0;
            }
        }
        return mid;
    }

    /**
     * @param array the to divide array
     * @param num   the denominator
     * @return the divided array
     */
    public static float[] divideArray(float[] array, float num) {
        float[] result = new float[array.length];
        for (int i = 0; i < array.length; i++)
            result[i] = array[i] / num;
        return result;
    }

    /**
     * @param array the to multiply array
     * @param num   the multiplier
     * @return the divided array
     */
    public static float[] multiplyArray(float[] array, float num) {
        float[] result = new float[array.length];
        for (int i = 0; i < array.length; i++)
            result[i] = array[i] * num;
        return result;
    }

    public static float[] maxJoinArray(float[] array1, float[] array2) {
        float[] result = new float[array1.length];
        if (array1.length != array2.length) return result;
        for (int i = 0; i < array1.length; i++)
            result[i] = Math.max(array1[i], array2[i]);
        return result;
    }

    public static float sum(float[] distribution) {
        float result = 0;
        for (float val : distribution)
            result += val;
        return result;
    }

    /**
     * @param veinCount the amount of veins per chunk
     * @param veinSize  the amount of blocks per vein
     * @param minY      the lowest Y value for a vein
     * @param maxY      the highest Y value for a vein
     * @return the chance that a block appears within the specified Y boundaries
     */
    public static float calculateChance(int veinCount, int veinSize, int minY, int maxY) {
        return ((float) veinCount * veinSize) / ((maxY - minY + 1) * CHUNK_AREA);
    }

    public static float[] getDistributionFromPoints(OrePoint... points) {
        return getDistributionFromPoints(WORLD_HEIGHT, points);
    }

    /**
     * @param height the number of levels in the distribution
     * @param points the sampled chances, indexed relative to the minimum Y
     * @return the distribution with linearly interpolated chances between points
     */
    public static float[] getDistributionFromPoints(int height, OrePoint... points) {
        float[] result = new float[height];
        Set<OrePoint> sorted = new TreeSet<>();
        Collections.addAll(sorted, points);
        OrePoint previous = new OrePoint(0, 0);
        for (OrePoint point : sorted) {
            if (point.level < 0 || point.level >= height) continue;
            int range = point.level - previous.level;
            for (int i = 0; i < range; i++)
                result[previous.level + i] = previous.chance + (point.chance - previous.chance) * i / range;
            result[point.level] = point.chance;
            previous = point;
        }
        return result;
    }

    public static class OrePoint implements Comparable<OrePoint> {
        private final int level;
        private final float chance;

        public OrePoint(int level, float chance) {
            this.level = level;
            this.chance = chance;
        }

        @Override
        public int compareTo(OrePoint o) {
            return this.level - o.level;
        }
    }
}
