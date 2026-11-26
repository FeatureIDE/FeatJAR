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
package de.featjar.formula.structure.predicate;

public class ExpressionKindNotSupportedException extends RuntimeException {
    private static final long serialVersionUID = 2492855002779117922L;

    public ExpressionKindNotSupportedException() {}

    public ExpressionKindNotSupportedException(ExpressionKind actual, ExpressionKind expected) {
        super("expression kind <" + actual.getName() + "> not supported, expected <" + expected.getName() + ">");
    }
}
