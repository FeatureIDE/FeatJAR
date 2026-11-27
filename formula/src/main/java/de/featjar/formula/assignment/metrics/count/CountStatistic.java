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
package de.featjar.formula.assignment.metrics.count;

import de.featjar.base.tree.DoubleDataTree;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class CountStatistic {
    protected static final double INVALID = -1;

    public final double min, max, mean, median, variance, standardDeviation;

    public CountStatistic(List<DoubleDataTree> values) {
        min = getMin(values);
        max = getMax(values);
        mean = getMean(values);
        median = getMedian(values);
        variance = getVariance(values);
        standardDeviation = getStandardDeviation(values);
    }

    @Override
    public String toString() {
        return String.format(
                "DistanceStatistic [min=%.2f, max=%.2f, mean=%.2f, median=%.2f, variance=%.2f, standardDeviation=%.2f]",
                min, max, mean, median, variance, standardDeviation);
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
}
