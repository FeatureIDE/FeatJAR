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

import de.featjar.base.data.Attribute;
import de.featjar.base.data.Name;
import de.featjar.base.io.format.IFormat;
import de.featjar.base.io.input.AInputMapper;
import de.featjar.feature.model.FeatureModelAttributes;
import de.vill.main.UVLModelFactory;
import de.vill.model.FeatureModel;
import java.util.Objects;
import java.util.Optional;

/**
 * Abstract format for UVL files.
 *
 * @author Sebastian Krieter
 * @author Andreas Gerasimow
 */
public abstract class AUVLFormat<T> implements IFormat<T> {

    private static final String ABSTRACT = "abstract";
    private static final String HIDDEN = "hidden";
    private static final String AUXILIARY_ROOT = "auxiliary";

    public static Optional<String> getCommonUVLAttributeName(Name attributeName) {
        if (Objects.equals(attributeName, FeatureModelAttributes.ABSTRACT.getName())) {
            return Optional.of(ABSTRACT);
        }
        if (Objects.equals(attributeName, FeatureModelAttributes.HIDDEN.getName())) {
            return Optional.of(HIDDEN);
        }
        if (Objects.equals(attributeName, FeatureModelAttributes.AUXILIARY_ROOT.getName())) {
            return Optional.of(AUXILIARY_ROOT);
        }
        return Optional.empty();
    }

    public static Optional<Attribute<?>> detectCommonUVLAttribute(String attributeName) {
        if (Objects.equals(attributeName, ABSTRACT)) {
            return Optional.of(FeatureModelAttributes.ABSTRACT);
        }
        if (Objects.equals(attributeName, HIDDEN)) {
            return Optional.of(FeatureModelAttributes.HIDDEN);
        }
        if (Objects.equals(attributeName, AUXILIARY_ROOT)) {
            return Optional.of(FeatureModelAttributes.AUXILIARY_ROOT);
        }
        return Optional.empty();
    }

    public static String sanitizeAttributeName(Name attributeName) {
        String name = attributeName.getName();
        String nameSpace = attributeName.getNamespace();

        if (name.indexOf('.') >= 0) {
            throw new IllegalArgumentException("Invalid character '.' in attribute name");
        }

        return ((nameSpace == null || nameSpace.equals(FeatureModelAttributes.ATTRIBUTE_NAMESPACE))
                        ? ""
                        : nameSpace.replaceAll("_+", "_$0").replace(".", "_") + "_")
                + name.replaceAll("_+", "_$0");
    }

    public static Name desanitizeAttributeName(String sanitizedName) {
        String fullQualifiedName = sanitizedName.replaceAll("(?<!_)_(?!_)", ".").replaceAll("_(_+)", "$1");
        int nameSpaceSeparatorIndex = fullQualifiedName.lastIndexOf('.');
        if (nameSpaceSeparatorIndex >= 0) {
            return new Name(
                    sanitizedName.substring(0, nameSpaceSeparatorIndex),
                    sanitizedName.substring(nameSpaceSeparatorIndex + 1));
        }

        return (nameSpaceSeparatorIndex < 0)
                ? new Name(FeatureModelAttributes.ATTRIBUTE_NAMESPACE, fullQualifiedName)
                : new Name(
                        sanitizedName.substring(0, nameSpaceSeparatorIndex),
                        sanitizedName.substring(nameSpaceSeparatorIndex + 1));
    }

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
}
