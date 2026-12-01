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
import de.featjar.base.data.Result;
import de.featjar.base.tree.structure.ITree;
import java.util.Optional;

/**
 * A tree of nodes with a given name and some data.
 *
 * @param <T> type of value this node holds
 * @author Sebastian Krieter
 */
public interface IDataTree<T> extends ITree<IDataTree<?>> {

    public static final String NAMESPACE = IDataTree.class.getSimpleName();

    Attribute<T> getAttribute();

    Optional<T> getValue();

    /**
     * {@return the child of this node with the specified attribute name, if any}
     *
     * @param name the simple name of the attribute
     */
    default Result<? extends IDataTree<?>> getChild(String name) {
        return Result.empty();
    }

    @Override
    default String print() {
        Object value = getValue().orElse(null);
        return getAttribute().getSimpleName() + (value == null ? "" : ": " + String.valueOf(value));
    }
}
