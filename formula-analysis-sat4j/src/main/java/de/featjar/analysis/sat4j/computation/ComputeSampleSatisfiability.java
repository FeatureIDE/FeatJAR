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

import de.featjar.analysis.sat4j.solver.SAT4JAssignment;
import de.featjar.analysis.sat4j.solver.SAT4JSolutionSolver;
import de.featjar.analysis.sat4j.solver.SAT4JSolver;
import de.featjar.base.computation.Computations;
import de.featjar.base.computation.Dependency;
import de.featjar.base.computation.IComputation;
import de.featjar.base.computation.Progress;
import de.featjar.base.data.Result;
import de.featjar.base.tree.DataTree;
import de.featjar.base.tree.IDataTree;
import de.featjar.formula.assignment.BooleanAssignment;
import de.featjar.formula.assignment.BooleanAssignmentList;
import de.featjar.formula.assignment.BooleanSolution;
import de.featjar.formula.computation.ABooleanAssignmentListComputation;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ComputeSampleSatisfiability extends ABooleanAssignmentListComputation<DataTree<?>> {

    public static enum Satisfiability {
        Satisfied,
        Contradictory,
        Satisfiable,
        Timeout
    }

    public static final Dependency<BooleanAssignmentList> BOOLEAN_CLAUSE_LIST =
            Dependency.newDependency(BooleanAssignmentList.class);
    public static final Dependency<BooleanAssignment> ASSUMED_ASSIGNMENT =
            Dependency.newDependency(BooleanAssignment.class);
    public static final Dependency<BooleanAssignmentList> ASSUMED_CLAUSE_LIST =
            Dependency.newDependency(BooleanAssignmentList.class);
    public static final Dependency<Duration> SAT_TIMEOUT = Dependency.newDependency(Duration.class);

    public ComputeSampleSatisfiability(IComputation<BooleanAssignmentList> booleanAssignmentList) {
        super(
                booleanAssignmentList,
                Computations.of(new BooleanAssignmentList(null, 0)),
                Computations.of(new BooleanAssignment()),
                Computations.of(new BooleanAssignmentList(null, 0)),
                Computations.of(Duration.ZERO));
    }

    @Override
    public final Result<DataTree<?>> compute(List<Object> dependencyList, Progress progress) {
        BooleanAssignmentList partialSample = BOOLEAN_ASSIGNMENT_LIST.get(dependencyList);

        BooleanAssignmentList clauseList = BOOLEAN_CLAUSE_LIST.get(dependencyList);
        BooleanAssignment assumedAssignment = ASSUMED_ASSIGNMENT.get(dependencyList);
        BooleanAssignmentList assumedClauseList = ASSUMED_CLAUSE_LIST.get(dependencyList);
        Duration timeout = SAT_TIMEOUT.get(dependencyList);

        if (!Objects.equals(clauseList.getVariableMap(), partialSample.getVariableMap())) {
            clauseList = clauseList.clone().remap(partialSample.getVariableMap());
            assumedAssignment =
                    assumedAssignment.clone().remap(clauseList.getVariableMap(), partialSample.getVariableMap());
            assumedClauseList = assumedClauseList.clone().remap(partialSample.getVariableMap());
        }

        SAT4JSolutionSolver solver = new SAT4JSolutionSolver(clauseList);
        SAT4JSolver.initializeSolver(solver, clauseList, assumedAssignment, assumedClauseList, timeout);

        progress.setTotalSteps(partialSample.size());

        final List<IDataTree<Satisfiability>> values = new ArrayList<>();
        int index = 0;
        for (BooleanAssignment configuration : partialSample) {
            index++;
            int[] literals = configuration.get();
            SAT4JAssignment assignment = solver.getAssignment();
            final int orgAssignmentSize = assignment.size();
            for (int i = 0; i < literals.length; i++) {
                int l = literals[i];
                if (l != 0) {
                    assignment.add(l);
                }
            }
            try {
                Result<BooleanSolution> hasSolution = solver.findSolution();
                if (hasSolution.isPresent()) {
                    values.add(DataTree.ofValue(
                            String.valueOf(index),
                            configuration.contains(0) ? Satisfiability.Satisfiable : Satisfiability.Satisfied));
                } else {
                    values.add(DataTree.ofValue(
                            String.valueOf(index),
                            hasSolution.hasProblems() ? Satisfiability.Timeout : Satisfiability.Contradictory));
                }
            } finally {
                assignment.clear(orgAssignmentSize);
            }
            progress.incrementCurrentStep();
        }
        return Result.of(DataTree.ofValue("satisfiability", summary(values), values));
    }

    private String summary(List<IDataTree<Satisfiability>> values) {
        int satisfied = 0, satisfiable = 0, contradictory = 0, timeout = 0;
        for (IDataTree<Satisfiability> node : values) {
            switch (node.getValue().get()) {
                case Satisfied -> satisfied++;
                case Satisfiable -> satisfiable++;
                case Contradictory -> contradictory++;
                case Timeout -> timeout++;
            }
        }
        return String.format(
                "Satisfied: %d, Satisfiable: %d, Contradictory: %d, Timeout: %d",
                satisfied, satisfiable, contradictory, timeout);
    }
}
