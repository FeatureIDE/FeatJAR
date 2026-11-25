/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-base.
 *
 * base is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * base is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with base. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-base> for further information.
 */
package de.featjar.base.io;

import de.featjar.base.FeatJAR;
import de.featjar.base.io.format.AFormats;
import de.featjar.base.tree.DataTree;

/**
 * Extension point for {@link AFormats formats} for {@link DataTree}.
 *
 * @author Sebastian Krieter
 */
public final class DataTreeFormats extends AFormats<DataTree<?>> {

    public static DataTreeFormats getInstance() {
        return FeatJAR.extensionPoint(DataTreeFormats.class);
    }

    @SuppressWarnings("unchecked")
    @Override
    public Class<DataTree<?>> getType() {
        return (Class<DataTree<?>>) (Class<?>) DataTree.class;
    }
}
