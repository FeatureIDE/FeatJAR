/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-formula-analysis-javasmt.
 *
 * formula-analysis-javasmt is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * formula-analysis-javasmt is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with formula-analysis-javasmt. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-formula-analysis-javasmt> for further information.
 */
package de.featjar.analysis.javasmt.cli;

import de.featjar.analysis.AAnalysisCommand;
import de.featjar.base.cli.Option;
import de.featjar.base.cli.OptionParser;
import de.featjar.base.cli.Options;
import de.featjar.base.computation.Computations;
import de.featjar.base.computation.IComputation;
import de.featjar.formula.computation.ComputeCNFFormula;
import de.featjar.formula.computation.ComputeNNFFormula;
import de.featjar.formula.io.FormulaFormats;
import de.featjar.formula.structure.IFormula;
import org.sosy_lab.java_smt.SolverContextFactory.Solvers;

public abstract class AJavasmtAnalysisCommand<T> extends AAnalysisCommand<T> {

    /**
     * Option for setting the seed for the pseudo random generator.
     */
    public static final Option<Long> RANDOM_SEED_OPTION = Options.newOption("seed", Options.LongParser) //
            .setDescription("Seed for the pseudo random generator") //
            .setDefaultArgument("1");

    /**
     * Option for setting the internal SMT solver for javasmt.
     */
    public static final Option<Solvers> SMT_SOLVER_OPTION = Options.newEnumOption("smt-solver", Solvers.class) //
            .setDescription("Internal SMT sovler") //
            .setDefaultArgument("Z3");

    protected IFormula inputFormula;

    @Override
    protected IComputation<T> newComputation(OptionParser optionParser) {
        inputFormula = readFromInput(optionParser, FormulaFormats.getInstance()).orElseThrow();
        return newAnalysis(
                optionParser,
                Computations.of(inputFormula).map(ComputeNNFFormula::new).map(ComputeCNFFormula::new));
    }

    protected abstract IComputation<T> newAnalysis(OptionParser optionParser, IComputation<? extends IFormula> formula);
}
