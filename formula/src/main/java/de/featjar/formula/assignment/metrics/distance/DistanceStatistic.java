/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-formula.
 *
 * formula is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * formula is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with formula. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-formula> for further information.
 */
package de.featjar.formula.assignment.metrics.distance;

import de.featjar.base.tree.DoubleDataTree;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class DistanceStatistic {
    protected static final double INVALID = -1;

    public final double min, max, mean, median, variance, standardDeviation, leastMean, mostMean, meanMin, meanMax;

    public DistanceStatistic(List<DoubleDataTree> values) {
        min = getMin(values);
        max = getMax(values);
        mean = getMean(values);
        median = getMedian(values);
        variance = getVariance(values);
        standardDeviation = getStandardDeviation(values);
        leastMean = getLeastMean(values);
        mostMean = getMostMean(values);
        meanMin = getMeanMin(values);
        meanMax = getMeanMax(values);
    }

    @Override
    public String toString() {
        return String.format(
                "DistanceStatistic [min=%.2f, max=%.2f, mean=%.2f, median=%.2f, variance=%.2f, standardDeviation=%.2f, leastMean=%.2f, mostMean=%.2f, meanMin=%.2f, meanMax=%.2f]",
                min, max, mean, median, variance, standardDeviation, leastMean, mostMean, meanMin, meanMax);
    }

    protected double getMin(List<DoubleDataTree> values) {
        if (values.isEmpty()) {
            return INVALID;
        } else {
            double min = Double.MAX_VALUE;
            for (final DoubleDataTree dataTree : values) {
                double value = dataTree.getAsPrimitive();
                if (min > value) {
                    min = value;
                }
            }
            return min;
        }
    }

    protected double getMax(List<DoubleDataTree> values) {
        if (values.isEmpty()) {
            return INVALID;
        } else {
            double max = 0;
            for (final DoubleDataTree dataTree : values) {
                double value = dataTree.getAsPrimitive();
                if (max < value) {
                    max = value;
                }
            }
            return max;
        }
    }

    protected double getMean(List<DoubleDataTree> values) {
        if (values.isEmpty()) {
            return INVALID;
        } else {
            double sum = 0;
            for (final DoubleDataTree dataTree : values) {
                double value = dataTree.getAsPrimitive();
                sum += value;
            }
            return sum / values.size();
        }
    }

    protected double getMedian(List<DoubleDataTree> values) {
        if (values.isEmpty()) {
            return INVALID;
        } else {
            ArrayList<DoubleDataTree> sortedListed = new ArrayList<>(values);
            Collections.sort(sortedListed, Comparator.comparing(DoubleDataTree::getAsPrimitive));

            final int middle = sortedListed.size() / 2;
            return ((sortedListed.size() % 2) != 0) //
                    ? sortedListed.get(middle).getAsPrimitive() //
                    : (sortedListed.get(middle - 1).getAsPrimitive()
                                    + sortedListed.get(middle).getAsPrimitive())
                            / 2.0;
        }
    }

    protected double getVariance(List<DoubleDataTree> values) {
        if (values.isEmpty()) {
            return INVALID;
        } else {
            final double mean = getMean(values);
            double variance = 0;
            for (final DoubleDataTree dataTree : values) {
                double value = dataTree.getAsPrimitive();
                final double diff = value - mean;
                variance += diff * diff;
            }
            variance /= values.size();
            return variance;
        }
    }

    protected double getStandardDeviation(List<DoubleDataTree> values) {
        if (values.isEmpty()) {
            return INVALID;
        } else {
            return Math.sqrt(getVariance(values));
        }
    }

    private double getLeastMean(List<DoubleDataTree> values) {
        if (values.isEmpty()) {
            return INVALID;
        } else {
            final int size = (((int) Math.sqrt((values.size() << 3) + 1)) >> 1) + 1;

            double sum = 0;
            for (int i = 0; i < size; i++) {
                double minDistance = Double.MAX_VALUE;
                for (int j = 0; j < size; j++) {
                    if (i != j) {
                        final double d = getDistance(values, size, i, j);
                        if (minDistance > d) {
                            minDistance = d;
                        }
                    }
                }
                sum += minDistance;
            }
            return sum / size;
        }
    }

    private double getMostMean(List<DoubleDataTree> values) {
        if (values.isEmpty()) {
            return INVALID;
        } else {
            final int size = (((int) Math.sqrt((values.size() << 3) + 1)) >> 1) + 1;

            double sum = 0;
            for (int i = 0; i < size; i++) {
                double maxDistance = 0;
                for (int j = 0; j < size; j++) {
                    if (i != j) {
                        final double d = getDistance(values, size, i, j);
                        if (maxDistance < d) {
                            maxDistance = d;
                        }
                    }
                }
                sum += maxDistance;
            }
            return sum / size;
        }
    }

    private double getMeanMin(List<DoubleDataTree> values) {
        if (values.isEmpty()) {
            return INVALID;
        } else {
            final int size = (((int) Math.sqrt((values.size() << 3) + 1)) >> 1) + 1;
            double minLocalMean = Double.MAX_VALUE;
            for (int i = 0; i < size; i++) {
                double localMean = 0;
                for (int j = 0; j < size; j++) {
                    if (i != j) {
                        localMean += getDistance(values, size, i, j);
                    }
                }
                localMean /= size;
                if (localMean < minLocalMean) {
                    minLocalMean = localMean;
                }
            }
            return minLocalMean;
        }
    }

    private double getMeanMax(List<DoubleDataTree> values) {
        if (values.isEmpty()) {
            return INVALID;
        } else {
            final int size = (((int) Math.sqrt((values.size() << 3) + 1)) >> 1) + 1;
            double maxLocalMean = 0;
            for (int i = 0; i < size; i++) {
                double localMean = 0;
                for (int j = 0; j < size; j++) {
                    if (i != j) {
                        localMean += getDistance(values, size, i, j);
                    }
                }
                localMean /= size;
                if (localMean > maxLocalMean) {
                    maxLocalMean = localMean;
                }
            }
            return maxLocalMean;
        }
    }

    private double getDistance(final List<DoubleDataTree> values, final int size, int i, int j) {
        return values.get(
                        i < j
                                ? (values.size() + j) - ((((size - i) * (size - i - 1)) >> 1) + i + 1)
                                : (values.size() + i) - ((((size - j) * (size - j - 1)) >> 1) + j + 1))
                .getAsPrimitive();
    }
}
