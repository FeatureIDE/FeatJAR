/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-formula-analysis-sat4j.
 *
 * formula-analysis-sat4j is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * formula-analysis-sat4j is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with formula-analysis-sat4j. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-formula-analysis-sat4j> for further information.
 */
package de.featjar.analysis.sat4j.computation;

import de.featjar.analysis.sat4j.solver.ModalImplicationGraph;
import de.featjar.base.computation.AComputation;
import de.featjar.base.computation.Dependency;
import de.featjar.base.computation.IComputation;
import de.featjar.base.computation.Progress;
import de.featjar.base.data.Result;
import de.featjar.formula.index.DependenceGraph;
import java.util.Arrays;
import java.util.List;

/**
 * Creates a new {@link DependenceGraph} and removes all invalid edges inferred from a MIGs strong edges.
 *
 * @author Sebastian Krieter
 */
public class ComputeDependencyGraphFromMIG extends AComputation<DependenceGraph> {

    public static final Dependency<ModalImplicationGraph> MIG = Dependency.newDependency(ModalImplicationGraph.class);

    public ComputeDependencyGraphFromMIG(IComputation<ModalImplicationGraph> mig) {
        super(mig);
    }

    protected ComputeDependencyGraphFromMIG(ComputeDependencyGraphFromMIG other) {
        super(other);
    }

    @Override
    public Result<DependenceGraph> compute(List<Object> dependencyList, Progress progress) {
        ModalImplicationGraph mig = MIG.get(dependencyList);
        progress.setTotalSteps(1);

        DependenceGraph dependenceGraph = new DependenceGraph(mig.getVariableMap());
        int numberOfVariables = dependenceGraph.numberOfVariables();
        int[] core = mig.getCore();
        for (int coreLiteral : core) {
            dependenceGraph.remove(coreLiteral, coreLiteral);
            dependenceGraph.remove(-coreLiteral, -coreLiteral);
        }
        for (int i = 1; i <= numberOfVariables; i++) {
            int var1 = i;
            if (Arrays.stream(core).map(Math::abs).anyMatch(c -> c == var1)) {
                continue;
            }
            for (int j = i + 1; j <= numberOfVariables; j++) {
                int var2 = i;
                if (Arrays.stream(core).map(Math::abs).anyMatch(c -> c == var2)) {
                    continue;
                }
                dependenceGraph.add(i, j);
                dependenceGraph.add(-i, j);
                dependenceGraph.add(i, -j);
                dependenceGraph.add(-i, -j);
            }
        }
        int[][] strongEdges = mig.getStrongEdges();
        for (int var = 1; var <= numberOfVariables; var++) {
            removeInvalidEdges(dependenceGraph, strongEdges, var);
            removeInvalidEdges(dependenceGraph, strongEdges, -var);
        }
        progress.finish();

        return Result.of(dependenceGraph);
    }

    private void removeInvalidEdges(DependenceGraph dependenceGraph, int[][] strongEdges, int literal1) {
        for (int literal2 : strongEdges[ModalImplicationGraph.getVertexIndex(literal1)]) {
            dependenceGraph.remove(literal1, -literal2);
        }
    }
}
