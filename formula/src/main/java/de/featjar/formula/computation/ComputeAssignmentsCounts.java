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
import de.featjar.formula.assignment.metrics.ISingleElementFunction;
import de.featjar.formula.assignment.metrics.count.CountStatistic;
import de.featjar.formula.assignment.metrics.count.NegativeCount;
import de.featjar.formula.assignment.metrics.count.PositiveCount;
import java.util.ArrayList;
import java.util.List;

public class ComputeAssignmentsCounts extends ABooleanAssignmentListComputation<DataTree<?>> {

    public ComputeAssignmentsCounts(IComputation<BooleanAssignmentList> booleanAssignmentList) {
        super(booleanAssignmentList);
    }

    @Override
    public Result<DataTree<?>> compute(List<Object> dependencyList, Progress progress) {
        return Result.of(DataTree.of(
                "counts",
                List.of(new NegativeCount(), new PositiveCount()).stream()
                        .map(f -> computeCount(BOOLEAN_ASSIGNMENT_LIST.get(dependencyList), f))
                        .toList()));
    }

    protected DataTree<CountStatistic> computeCount(BooleanAssignmentList sample, ISingleElementFunction function) {
        final int size = sample.size();
        final List<DoubleDataTree> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            values.add(new DoubleDataTree(function.compute(sample.get(i).get())));
        }
        return DataTree.ofValue(function.getName(), new CountStatistic(values), values);
    }
}
