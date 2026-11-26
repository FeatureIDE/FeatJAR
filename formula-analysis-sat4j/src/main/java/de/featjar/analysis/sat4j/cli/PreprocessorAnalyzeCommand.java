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
package de.featjar.analysis.sat4j.cli;

import de.featjar.analysis.sat4j.PreprocessorAnalyzer;
import de.featjar.base.cli.Option;
import de.featjar.base.cli.OptionParser;
import de.featjar.base.cli.Options;
import de.featjar.base.data.Problem;
import de.featjar.base.io.IO;
import de.featjar.composition.PreprocessorStream;
import de.featjar.composition.PreprocessorStream.Line;
import de.featjar.composition.cli.APreprocessorSubCommand;
import de.featjar.formula.assignment.Assignment;
import de.featjar.formula.io.FormulaFormats;
import de.featjar.formula.structure.IFormula;
import de.featjar.formula.structure.predicate.True;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Sub-command for the {@link PreprocessorAnalyzer}.
 *
 * @author Sebastian Krieter
 * @author Mohammed Al-Saih
 * @author Mirza Adnan Baig
 * @author Malek Lahyami
 * @author Ines Zenkri
 */
public class PreprocessorAnalyzeCommand extends APreprocessorSubCommand {

    public static final Option<Path> CONFIGURATION_OPTION =
            Options.newOption("configuration", Options.ExistingPathParser).setDescription("Path to configuration file");

    @Override
    public int runPreprocessor(OptionParser optionParser, PreprocessorStream preprocessor) {
        IFormula featureModel = optionParser
                .getResult(FEATURE_MODEL_OPTION)
                .mapResult(path -> IO.load(path, FormulaFormats.getInstance()))
                .orElse(True.INSTANCE);

        PreprocessorAnalyzer analyzer = new PreprocessorAnalyzer();
        Stream<Line> lineStream = preprocessor;
        lineStream = analyzer.detectCoreCode(lineStream, featureModel, new Assignment());
        lineStream = analyzer.detectDeadCode(lineStream, featureModel, new Assignment());
        lineStream = analyzer.detectSuperfluous(lineStream, featureModel, new Assignment());

        return writeStream(optionParser, lineStream.flatMap(Line::getProblems).map(Problem::toString));
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Finds dead code, superfluous annotations, and line inclusions using SAT4J");
    }

    @Override
    public String getSubName() {
        return "analyze";
    }
}
