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

import de.featjar.base.computation.IComputation;
import de.featjar.base.computation.Progress;
import de.featjar.base.data.Result;
import de.featjar.base.tree.DataTree;
import de.featjar.base.tree.DoubleDataTree;
import de.featjar.formula.assignment.BooleanAssignmentList;
import de.featjar.formula.assignment.metrics.IDoubleElementFunction;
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
import java.util.List;

public class ComputeAssignmentsDistances extends ABooleanAssignmentListComputation<DataTree<?>> {

    public ComputeAssignmentsDistances(IComputation<BooleanAssignmentList> booleanAssignmentList) {
        super(booleanAssignmentList);
    }

    @Override
    public Result<DataTree<?>> compute(List<Object> dependencyList, Progress progress) {
        return Result.of(DataTree.of(
                "distance",
                List.of(
                                new CosineNegativeDistance(),
                                new CosineZeroDistance(),
                                new EuclideanDistance(),
                                new HammingDistance(),
                                new JaccardDeselectedDistance(),
                                new OverlapDeselectedDistance(),
                                new OverlapSelectedDistance(),
                                new SorensenDiceDeselectedDistance(),
                                new SorensenDiceSelectedDistance())
                        .stream()
                        .map(f -> computeDistance(BOOLEAN_ASSIGNMENT_LIST.get(dependencyList), f))
                        .toList()));
    }

    protected DataTree<DistanceStatistic> computeDistance(
            BooleanAssignmentList sample, IDoubleElementFunction function) {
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
