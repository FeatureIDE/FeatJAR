/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-uvl.
 *
 * uvl is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * uvl is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with uvl. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-uvl> for further information.
 */
package de.featjar.feature.model.io.uvl;

import de.featjar.base.data.Name;
import de.featjar.base.io.format.IFormat;
import de.featjar.base.io.input.AInputMapper;
import de.vill.main.UVLModelFactory;
import de.vill.model.FeatureModel;

/**
 * Abstract format for UVL files.
 *
 * @author Sebastian Krieter
 * @author Andreas Gerasimow
 */
public abstract class AUVLFormat<T> implements IFormat<T> {

    @Override
    public String getFileExtension() {
        return "uvl";
    }

    @Override
    public String getName() {
        return "UVL";
    }

    protected static FeatureModel parseUVLModel(AInputMapper inputMapper) {
        return new UVLModelFactory().parse(inputMapper.get().text());
    }

    public static String sanitizeAttributeName(Name attributeName) {
        String name = attributeName.getName();
        String nameSpace = attributeName.getNamespace();
        if (name.indexOf('.') >= 0) {
            throw new IllegalArgumentException("Invalid character '.' in attribute name");
        }
        return (nameSpace == null || nameSpace.equals(Name.DEFAULT_NAMESPACE)
                        ? ""
                        : nameSpace.replaceAll("_+", "_$0").replace(".", "_") + "_")
                + name.replaceAll("_+", "_$0");
    }

    public static Name desanitizeAttributeName(String sanitizedName) {
        String fullQualifiedName = sanitizedName.replaceAll("(?<!_)_(?!_)", ".").replaceAll("_(_+)", "$1");
        int nameSpaceSeparatorIndex = fullQualifiedName.lastIndexOf('.');
        return (nameSpaceSeparatorIndex < 0)
                ? new Name(Name.DEFAULT_NAMESPACE, fullQualifiedName)
                : new Name(
                        sanitizedName.substring(0, nameSpaceSeparatorIndex),
                        sanitizedName.substring(nameSpaceSeparatorIndex + 1));
    }
}
