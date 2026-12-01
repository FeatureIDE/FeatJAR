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
package de.featjar.formula;

import de.featjar.base.data.Attribute;
import de.featjar.base.data.Attributes;
import de.featjar.base.data.Void;
import de.featjar.base.tree.DataTree;
import de.featjar.base.tree.IDataTree;

/**
 * Holds statistics regarding coverage of a configuration sample.
 *
 * @author Sebastian Krieter
 */
public class CoverageStatistics extends DataTree<Void> {

    public static final Attribute<Void> COVERAGE_ATTRIBUTE = Attributes.get(NAMESPACE, "coverage", Void.class);

    public CoverageStatistics() {
        super(COVERAGE_ATTRIBUTE);
    }

    public CoverageStatistics(int size) {
        super(COVERAGE_ATTRIBUTE, size);
    }

    public void addStatistic(IDataTree<?> data) {
        addChild(data);
    }
}
