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
package de.featjar.formula.cli;

import de.featjar.base.cli.ACommand;
import de.featjar.base.cli.Option;
import de.featjar.base.cli.OptionParser;
import de.featjar.base.cli.Options;
import de.featjar.base.data.Result;
import de.featjar.base.io.DataTreeFormats;
import de.featjar.base.io.format.IFormat;
import de.featjar.base.io.format.IFormatSupplier;
import de.featjar.base.io.text.DataTreeTextFormat;
import de.featjar.base.tree.DataTree;
import de.featjar.formula.assignment.BooleanAssignmentGroups;
import de.featjar.formula.computation.ComputeSampleMetrics;
import de.featjar.formula.io.BooleanAssignmentGroupsFormats;
import java.util.Optional;

/**
 *
 * @author Sebastian Krieter
 */
public class PrintSampleStatisticsCommand extends ACommand {

    public static final Option<IFormatSupplier<BooleanAssignmentGroups>> INPUT_FORMAT =
            Options.newInputFormatOption(BooleanAssignmentGroupsFormats.class);

    public static final Option<IFormat<DataTree<?>>> OUTPUT_FORMAT =
            Options.newOutputFormatOption(DataTreeFormats.class, new DataTreeTextFormat().getName());

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Prints statistics about a given list of assignments (e.g. sample).");
    }

    @Override
    public Optional<String> getShortName() {
        return Optional.of("print-sample-statistics");
    }

    @Override
    public int run(OptionParser optionParser) {
        Result<BooleanAssignmentGroups> input = readFromInput(optionParser, optionParser.get(INPUT_FORMAT));
        Result<DataTree<?>> result = input.map(BooleanAssignmentGroups::getMergedGroups)
                .toComputation()
                .map(ComputeSampleMetrics::new)
                .computeResult()
                .map(s -> s);
        return writeResult(optionParser, result, optionParser.get(OUTPUT_FORMAT));
    }
}
