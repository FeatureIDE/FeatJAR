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
import de.featjar.base.cli.IMultiCommand;
import de.featjar.base.extension.AExtensionPoint;
import de.featjar.composition.PreprocessorStream;
import java.util.Optional;

/**
 * Parent command for using the {@link PreprocessorStream preprocessor} on a given file.
 *
 * @author Sebastian Krieter
 * @author Mohammed Al-Saih
 * @author Mirza Adnan Baig
 * @author Malek Lahyami
 * @author Ines Zenkri
 */
public class PreprocessorCommand extends AExtensionPoint<APreprocessorSubCommand>
        implements IMultiCommand<APreprocessorSubCommand> {

    public static PreprocessorCommand getInstance() {
        return FeatJAR.extensionPoint(PreprocessorCommand.class);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Operates on files with preprocessor annotations");
    }

    @Override
    public Optional<String> getShortName() {
        return Optional.of("preprocessor");
    }
}
