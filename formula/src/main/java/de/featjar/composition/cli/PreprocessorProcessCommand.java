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
package de.featjar.composition.cli;

import de.featjar.base.cli.Option;
import de.featjar.base.cli.OptionParser;
import de.featjar.base.cli.Options;
import de.featjar.base.io.IO;
import de.featjar.composition.PreprocessorStream;
import de.featjar.formula.assignment.Assignment;
import de.featjar.formula.io.textual.CPPAssignmentFormat;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Command for using the FeatJAR {@link PreprocessorStream preprocessor} on a
 * given file.
 *
 * @author Sebastian Krieter
 * @author Mohammed Al-Saih
 * @author Mirza Adnan Baig
 * @author Malek Lahyami
 * @author Ines Zenkri
 */
public class PreprocessorProcessCommand extends APreprocessorSubCommand {

    public static final Option<Path> CONFIGURATION_OPTION =
            Options.newOption("configuration", Options.ExistingPathParser).setDescription("Path to configuration file");

    @Override
    protected int runPreprocessor(OptionParser optionParser, PreprocessorStream preprocessor) {
        Assignment parsedAssignment = IO.load(
                        optionParser.getResult(CONFIGURATION_OPTION).orElseThrow(), new CPPAssignmentFormat())
                .orElseThrow();
        return writeStream(
                optionParser,
                preprocessor
                        .process(
                                parsedAssignment,
                                optionParser.getResult(MISSING_VARIABLES_OPTION).orElseThrow())
                        .mapToString());
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Process an annotated file");
    }

    @Override
    public String getSubName() {
        return "process";
    }
}
