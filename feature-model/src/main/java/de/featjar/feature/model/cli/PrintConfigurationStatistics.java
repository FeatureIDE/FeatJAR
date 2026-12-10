/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-feature-model.
 *
 * feature-model is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * feature-model is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with feature-model. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-feature-model> for further information.
 */
package de.featjar.feature.model.cli;

import de.featjar.analysis.sat4j.computation.ComputeSampleSatisfiability;
import de.featjar.base.cli.ACommand;
import de.featjar.base.cli.Option;
import de.featjar.base.cli.OptionParser;
import de.featjar.base.cli.Options;
import de.featjar.base.computation.Computations;
import de.featjar.base.computation.ComputeConstant;
import de.featjar.base.data.Result;
import de.featjar.base.io.DataTreeFormats;
import de.featjar.base.io.IO;
import de.featjar.base.io.format.IFormat;
import de.featjar.base.io.format.IFormatSupplier;
import de.featjar.base.io.text.DataTreeTextFormat;
import de.featjar.base.tree.DataTree;
import de.featjar.feature.configuration.computation.ComputeNumberOfSelectionsPerConfiguration;
import de.featjar.feature.configuration.computation.ComputeNumberOfSelectionsPerFeature;
import de.featjar.feature.configuration.computation.ComputeNumberOfVariables;
import de.featjar.feature.model.io.FeatureModelFormats;
import de.featjar.feature.model.transformer.ComputeFormula;
import de.featjar.formula.assignment.BooleanAssignmentGroups;
import de.featjar.formula.assignment.BooleanAssignmentList;
import de.featjar.formula.assignment.conversion.ComputeBooleanClauseList;
import de.featjar.formula.computation.ComputeAssignmentsCounts;
import de.featjar.formula.computation.ComputeAssignmentsDistances;
import de.featjar.formula.computation.ComputeAssignmentsSize;
import de.featjar.formula.computation.ComputeCNFFormula;
import de.featjar.formula.computation.ComputeNNFFormula;
import de.featjar.formula.io.BooleanAssignmentGroupsFormats;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Prints statistics about given configuration(s)
 *
 * @author Mohammad Khair Almekkawi
 * @author Florian Beese
 * @author Sebastian Krieter
 */
public class PrintConfigurationStatistics extends ACommand {

    public static final Option<IFormatSupplier<BooleanAssignmentGroups>> INPUT_FORMAT =
            Options.newInputFormatOption(BooleanAssignmentGroupsFormats.class);

    public static final Option<IFormat<DataTree<?>>> OUTPUT_FORMAT =
            Options.newOutputFormatOption(DataTreeFormats.class, new DataTreeTextFormat().getName());

    public static final Option<Path> FM_OPTION = Options.newOption("fm", Options.ExistingPathParser)
            .setDescription("Path to feature model. Shows satisfiability of configurations.");

    public static final Option<Boolean> DISTANCE_OPTION =
            Options.newFlag("distance").setDescription("Calculate distances between configurations.");

    public static final Option<Boolean> SELECTIONS_OPTION =
            Options.newFlag("selections").setDescription("Calculate selections in configurations.");

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Prints statistics about a given set of configurations.");
    }

    @Override
    public Optional<String> getShortName() {
        return Optional.of("print-config-stats");
    }

    @Override
    public int run(OptionParser optionParser) {
        return writeResult(
                optionParser,
                readFromInput(optionParser, optionParser.get(INPUT_FORMAT))
                        .mapResult(g -> collectStats(optionParser, g)),
                optionParser.get(OUTPUT_FORMAT));
    }

    private Result<DataTree<?>> collectStats(OptionParser optionParser, BooleanAssignmentGroups configurations) {
        try {
            DataTree<?> data = DataTree.of("assignments_statistic");
            ComputeConstant<BooleanAssignmentList> configs = Computations.of(configurations.getMergedGroups());
            data.addChild(configs.map(ComputeAssignmentsSize::new).compute());
            data.addChild(configs.map(ComputeNumberOfVariables::new).compute());
            if (optionParser.get(SELECTIONS_OPTION)) {
                data.addChild(configs.map(ComputeAssignmentsCounts::new).compute());
                data.addChild(configs.map(ComputeNumberOfSelectionsPerConfiguration::new)
                        .compute());
                data.addChild(
                        configs.map(ComputeNumberOfSelectionsPerFeature::new).compute());
            }
            if (optionParser.get(DISTANCE_OPTION)) {
                data.addChild(configs.map(ComputeAssignmentsDistances::new).compute());
            }
            if (optionParser.has(FM_OPTION)) {
                data.addChild(configs.map(ComputeSampleSatisfiability::new)
                        .setDependencyComputation(
                                ComputeSampleSatisfiability.BOOLEAN_CLAUSE_LIST,
                                IO.load(optionParser.get(FM_OPTION), FeatureModelFormats.getInstance())
                                        .toComputation()
                                        .map(ComputeFormula::new)
                                        .map(ComputeNNFFormula::new)
                                        .map(ComputeCNFFormula::new)
                                        .map(ComputeBooleanClauseList::new))
                        .compute());
            }
            return Result.of(data);
        } catch (Exception e) {
            return Result.empty(e);
        }
    }
}
