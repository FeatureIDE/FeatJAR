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
import de.featjar.composition.PreprocessorStream;
import java.util.Optional;

/**
 * Command for using the FeatJAR {@link PreprocessorStream preprocessor} on a given file.
 *
 * @author Sebastian Krieter
 * @author Mohammed Al-Saih
 * @author Mirza Adnan Baig
 * @author Malek Lahyami
 * @author Ines Zenkri
 */
public class PreprocessorRenameCommand extends APreprocessorSubCommand {

    public static final Option<String> OLD_FEATURE_NAME_OPTION = Options.newOption(
                    "old-feature-name", Options.StringParser)
            .setDescription("Current feature name to rename in annotations");

    public static final Option<String> NEW_FEATURE_NAME_OPTION = Options.newOption(
                    "new-feature-name", Options.StringParser)
            .setDescription("New feature name to use in annotations");

    @Override
    protected int runPreprocessor(OptionParser optionParser, PreprocessorStream preprocessor) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Renames a variable in an annotated file");
    }

    @Override
    public String getSubName() {
        return "rename";
    }
}
