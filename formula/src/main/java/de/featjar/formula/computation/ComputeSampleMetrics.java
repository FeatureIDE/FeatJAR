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
package de.featjar.formula.computation;

import de.featjar.base.computation.Computations;
import de.featjar.base.computation.Dependency;
import de.featjar.base.computation.IComputation;
import de.featjar.base.computation.Progress;
import de.featjar.base.data.Result;
import de.featjar.base.data.Void;
import de.featjar.base.tree.DataTree;
import de.featjar.base.tree.DoubleDataTree;
import de.featjar.formula.SampleStatistics;
import de.featjar.formula.assignment.BooleanAssignmentList;
import de.featjar.formula.assignment.metrics.IDoubleElementFunction;
import de.featjar.formula.assignment.metrics.ISingleElementFunction;
import de.featjar.formula.assignment.metrics.count.CountStatistic;
import de.featjar.formula.assignment.metrics.count.NegativeCount;
import de.featjar.formula.assignment.metrics.count.PositiveCount;
import de.featjar.formula.assignment.metrics.distance.CosineNegativeDistance;
import de.featjar.formula.assignment.metrics.distance.CosineZeroDistance;
import de.featjar.formula.assignment.metrics.distance.DistanceStatistic;
import de.featjar.formula.assignment.metrics.distance.EuclideanDistance;
import de.featjar.formula.assignment.metrics.distance.HammingDistance;
import de.featjar.formula.assignment.metrics.distance.JaccardDeselectedDistance;
import de.featjar.formula.assignment.metrics.distance.OverlapDeselectedDistance;
import de.featjar.formula.assignment.metrics.distance.OverlapSelectedDistance;
import de.featjar.formula.assignment.metrics.distance.SorensenDiceDeselectedDistance;
import de.featjar.formula.assignment.metrics.distance.SorensenDiceSelectedDistance;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ComputeSampleMetrics extends ABooleanAssignmentListComputation<SampleStatistics> {

    public static final Dependency<Boolean> COMPUTE_DISTANCE = Dependency.newDependency(Boolean.class);

    public static final Dependency<Boolean> COMPUTE_COUNT = Dependency.newDependency(Boolean.class);

    public ComputeSampleMetrics(IComputation<BooleanAssignmentList> booleanAssignmentList) {
        super(booleanAssignmentList, Computations.of(Boolean.TRUE), Computations.of(Boolean.TRUE));
    }

    @Override
    public Result<SampleStatistics> compute(List<Object> dependencyList, Progress progress) {
        BooleanAssignmentList sample = BOOLEAN_ASSIGNMENT_LIST.get(dependencyList);

        final SampleStatistics stats = new SampleStatistics(3);

        stats.addStatistic(DataTree.ofValue("size", sample.size()));

        if (COMPUTE_COUNT.get(dependencyList)) {
            stats.addStatistic(getSingleElementStats(sample, Arrays.asList(new NegativeCount(), new PositiveCount())));
        }

        if (COMPUTE_DISTANCE.get(dependencyList)) {
            stats.addStatistic(getDoubleElementStats(
                    sample,
                    Arrays.asList(
                            new CosineNegativeDistance(),
                            new CosineZeroDistance(),
                            new EuclideanDistance(),
                            new HammingDistance(),
                            new JaccardDeselectedDistance(),
                            new OverlapDeselectedDistance(),
                            new OverlapSelectedDistance(),
                            new SorensenDiceDeselectedDistance(),
                            new SorensenDiceSelectedDistance())));
        }

        return Result.of(stats);
    }

    public DataTree<Void> getSingleElementStats(BooleanAssignmentList sample, List<ISingleElementFunction> functions) {
        final List<DataTree<?>> stats = new ArrayList<>(functions.size());
        for (ISingleElementFunction function : functions) {
            stats.add(computeValues(sample, function));
        }
        return DataTree.of("counts", stats);
    }

    public DataTree<Void> getDoubleElementStats(BooleanAssignmentList sample, List<IDoubleElementFunction> functions) {
        final List<DataTree<?>> stats = new ArrayList<>(functions.size());
        for (IDoubleElementFunction function : functions) {
            stats.add(computeValues(sample, function));
        }
        return DataTree.of("distance", stats);
    }

    protected DataTree<CountStatistic> computeValues(BooleanAssignmentList sample, ISingleElementFunction function) {
        final int size = sample.size();
        final List<DoubleDataTree> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            values.add(new DoubleDataTree(function.compute(sample.get(i).get())));
        }
        return DataTree.ofValue(function.getName(), new CountStatistic(values), values);
    }

    protected DataTree<DistanceStatistic> computeValues(BooleanAssignmentList sample, IDoubleElementFunction function) {
        final int size = sample.size();
        final List<DoubleDataTree> values = new ArrayList<>((size * (size - 1)) >> 1);
        for (int i = 0; i < (size - 1); i++) {
            final int[] literals1 = sample.get(i).get();
            for (int j = i + 1; j < size; j++) {
                values.add(new DoubleDataTree(
                        function.compute(literals1, sample.get(j).get())));
            }
        }
        return DataTree.ofValue(function.getName(), new DistanceStatistic(values), values);
    }
}
