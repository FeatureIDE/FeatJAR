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

import de.featjar.base.FeatJAR;
import de.featjar.base.cli.ACommand;
import de.featjar.base.cli.ISubCommand;
import de.featjar.base.cli.Option;
import de.featjar.base.cli.OptionParser;
import de.featjar.base.cli.Options;
import de.featjar.base.data.Result;
import de.featjar.composition.PreprocessorStream;
import de.featjar.composition.Style;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Base class for preprocessor sub commands.
 *
 * @author Sebastian Krieter
 * @author Mohammed Al-Saih
 * @author Mirza Adnan Baig
 * @author Malek Lahyami
 * @author Ines Zenkri
 */
public abstract class APreprocessorSubCommand extends ACommand implements ISubCommand {

    public static enum AnnotationStyle {
        CPP(Style.CPP),
        ANTENNA(Style.ANTENNA),
        MUNGE(Style.MUNGE);

        private final Style style;

        private AnnotationStyle(Style style) {
            this.style = style;
        }

        public Style getStyle() {
            return style;
        }
    }

    public static final Option<AnnotationStyle> STYLE_OPTION = Options.newEnumOption(
                    "annotation-style", AnnotationStyle.class)
            .setDefaultArgument(AnnotationStyle.CPP.name())
            .setDescription("The syntax of the annotations");

    public static final Option<String> PREFIX_OPTION = Options.newOption("annotation-prefix", Options.StringParser)
            .setDescription("The prefix that precedes each annotation (overrides the prefix of the annotation style)");

    public static final Option<Path> FEATURE_MODEL_OPTION =
            Options.newOption("feature-model", Options.ExistingPathParser).setDescription("Path to feature model file");

    public static final Option<PreprocessorStream.UndeterminedMode> MISSING_VARIABLES_OPTION = Options.newEnumOption(
                    "undetermined", PreprocessorStream.UndeterminedMode.class)
            .setDefaultArgument(PreprocessorStream.UndeterminedMode.WARNING.name())
            .setDescription("How to deal with undetermined variables");

    @Override
    public int run(OptionParser optionParser) {
        Path in = optionParser.getResult(INPUT_OPTION).orElseThrow();
        Style style = optionParser.getResult(STYLE_OPTION).orElseThrow().getStyle();
        Result<String> annotationPrefix = optionParser.getResult(PREFIX_OPTION);
        if (annotationPrefix.isPresent()) {
            style = style.withPrefix(annotationPrefix.get());
        }

        try (PreprocessorStream preprocessor = PreprocessorStream.create(in, style)) {
            return runPreprocessor(optionParser, preprocessor);
        } catch (IOException e) {
            FeatJAR.log().error(e);
            return FeatJAR.ERROR_COMPUTING_RESULT;
        }
    }

    protected abstract int runPreprocessor(OptionParser optionParser, PreprocessorStream preprocessor);

    @Override
    public String getParentCommandName() {
        return PreprocessorCommand.class.getCanonicalName();
    }
}
