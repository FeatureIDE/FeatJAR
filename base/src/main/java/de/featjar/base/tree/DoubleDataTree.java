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
package de.featjar.base.tree;

import de.featjar.base.data.Attribute;
import de.featjar.base.data.Attributes;
import de.featjar.base.data.Result;
import de.featjar.base.data.ValueUtils;
import de.featjar.base.tree.structure.ALeafNode;
import java.util.Objects;
import java.util.Optional;

/**
 * An {@link IDataTree} storing a primitive double value.
 *
 * @author Sebastian Krieter
 */
public class DoubleDataTree extends ALeafNode<IDataTree<?>> implements IDataTree<Double> {

    private final double value;

    public DoubleDataTree(double value) {
        this.value = value;
    }

    public Attribute<Double> getAttribute() {
        return Attributes.get(NAMESPACE, "data_point", Double.class);
    }

    public Optional<Double> getValue() {
        return Optional.ofNullable(value);
    }

    public double getAsPrimitive() {
        return value;
    }

    public Result<DoubleDataTree> getChild(String name) {
        return Result.empty();
    }

    @Override
    public DoubleDataTree cloneNode() {
        return new DoubleDataTree(value);
    }

    @Override
    public boolean equalsNode(IDataTree<?> other) {
        return this == other;
    }

    @Override
    public int hashCodeNode() {
        return Objects.hash(getAttribute(), ValueUtils.hashValue(value));
    }

    @Override
    public String toString() {
        return ValueUtils.toStringValue(value);
    }
}
