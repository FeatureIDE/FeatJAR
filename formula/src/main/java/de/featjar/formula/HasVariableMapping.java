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

public interface HasVariableMapping {

    /**
     * Changes the {@link VariableMap variable map} of this object and adapts its internal mapping.<br/>
     * This may or may not return a copy of this object. Check individual implementation.<br/><br/>
     *
     * A call of this method is equivalent to a call of {@link #remap(VariableMap, boolean)}.
     *
     * @param newVariables the new variable map
     * @return the adapted object
     */
    default HasVariableMapping remap(VariableMap newVariables) {
        return remap(newVariables, false);
    }

    /**
     * Changes the {@link VariableMap variable map} of this object and adapts its internal mapping.<br/>
     * This may or may not return a copy of this object. Check individual implementation.
     *
     * @param newVariables the new variable map
     * @param integrateOldVariables whether variable names from the old variable map are added to the new variable map, if missing
     * @return the new list
     */
    HasVariableMapping remap(VariableMap newVariables, boolean integrateOldVariables);
}
