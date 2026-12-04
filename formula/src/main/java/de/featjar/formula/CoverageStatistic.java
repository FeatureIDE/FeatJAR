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

import de.featjar.base.data.Attributes;
import de.featjar.base.tree.DataTree;
import de.featjar.base.tree.IDataTree;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Objects;

/**
 * Holds statistics regarding coverage of a configuration sample.
 *
 * @author Sebastian Krieter
 */
public class CoverageStatistic extends DataTree<String> {

    public static final String INVALID = "invalid";
    public static final String COVERD = "coverd";
    public static final String UNCOVERD = "uncoverd";
    public static final String IGNORED = "ignored";

    private static String createSummary(long covered, long uncovered, long invalid, long ignored) {
        DecimalFormat df = new DecimalFormat("#.###");
        df.setRoundingMode(RoundingMode.DOWN);
        df.setMinimumFractionDigits(3);
        return String.format(
                "%s (%d / %d)",
                df.format((covered + uncovered != 0) ? (double) covered / (covered + uncovered) : 1.0),
                covered,
                covered + uncovered);
    }

    public CoverageStatistic(String name, long covered, long uncovered, long invalid, long ignored) {
        super(
                Attributes.get(NAMESPACE, Objects.requireNonNull(name), String.class),
                createSummary(covered, uncovered, invalid, ignored),
                List.of(
                        DataTree.ofValue(COVERD, covered),
                        DataTree.ofValue(UNCOVERD, uncovered),
                        DataTree.ofValue(INVALID, invalid),
                        DataTree.ofValue(IGNORED, ignored)));
    }

    public long total() {
        return invalid() + covered() + uncovered() + ignored();
    }

    public long valid() {
        return covered() + uncovered();
    }

    public long invalid() {
        return getChild(INVALID)
                .mapOptional(IDataTree::getValue)
                .map(v -> (long) v)
                .orElse(0L);
    }

    public long covered() {
        return getChild(COVERD)
                .mapOptional(IDataTree::getValue)
                .map(v -> (long) v)
                .orElse(0L);
    }

    public long uncovered() {
        return getChild(UNCOVERD)
                .mapOptional(IDataTree::getValue)
                .map(v -> (long) v)
                .orElse(0L);
    }

    public long ignored() {
        return getChild(IGNORED)
                .mapOptional(IDataTree::getValue)
                .map(v -> (long) v)
                .orElse(0L);
    }

    public double coverage() {
        return (covered() + uncovered() != 0) ? (double) covered() / (covered() + uncovered()) : 1.0;
    }
}
