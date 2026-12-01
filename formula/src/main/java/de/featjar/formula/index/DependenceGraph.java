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
package de.featjar.formula.index;

import de.featjar.formula.VariableMap;
import java.util.BitSet;

/**
 * 2-D BitVector implementation of {@link IDependenceGraph}.
 *
 * @author Sebastian Krieter
 */
public class DependenceGraph implements IDependenceGraph {

    private BitSet[] bitSetReference;
    private VariableMap variableMap;
    private int numberOfVariables;

    public DependenceGraph(final VariableMap variableMap) {
        this.variableMap = variableMap;
        numberOfVariables = variableMap.size();
        bitSetReference = new BitSet[2 * numberOfVariables + 1];

        for (int j = 0; j < bitSetReference.length; j++) {
            bitSetReference[j] = new BitSet(2 * numberOfVariables + 1);
            bitSetReference[j].set(j);
        }
        bitSetReference[numberOfVariables].clear(numberOfVariables);
    }

    private DependenceGraph(BitSet[] bitSetReference, VariableMap variableMap, int numberOfVariables) {
        this.bitSetReference = bitSetReference;
        this.variableMap = variableMap;
        this.numberOfVariables = numberOfVariables;
    }

    public void add(int literal1, int literal2) {
        int x = numberOfVariables + literal1;
        int y = numberOfVariables + literal2;
        bitSetReference[x].set(y);
        bitSetReference[y].set(x);
    }

    public boolean get(int literal1, int literal2) {
        int x = numberOfVariables + literal1;
        int y = numberOfVariables + literal2;
        return bitSetReference[x].get(y);
    }

    public void set(int literal1, int literal2, boolean value) {
        int x = numberOfVariables + literal1;
        int y = numberOfVariables + literal2;
        bitSetReference[x].set(y, value);
    }

    public void remove(int literal1, int literal2) {
        int x = numberOfVariables + literal1;
        int y = numberOfVariables + literal2;
        bitSetReference[x].clear(y);
        bitSetReference[y].clear(x);
    }

    @Override
    public VariableMap getVariableMap() {
        return variableMap;
    }

    @Override
    public int numberOfLiterals() {
        return 2 * numberOfVariables;
    }

    @Override
    public int numberOfVariables() {
        return numberOfVariables;
    }

    public int numberOfEdges() {
        int count = 0;
        for (int i = 0; i < bitSetReference.length; i++) {
            count += bitSetReference[i].cardinality();
        }
        for (int i = 0; i < bitSetReference.length; i++) {
            count += bitSetReference[i].get(i) ? 1 : 0;
        }
        return count / 2;
    }

    @Override
    public boolean isDependent(int literal1, int literal2) {
        return get(literal1, literal2);
    }

    @Override
    public boolean isClique(int... literals) {
        BitSet reference = new BitSet(2 * numberOfVariables + 1);
        for (int k = 0; k < literals.length; k++) {
            reference.set(numberOfVariables + literals[k]);
        }
        BitSet and = (BitSet) bitSetReference[numberOfVariables + literals[0]].clone();
        for (int k = 1; k < literals.length; k++) {
            and.and(bitSetReference[numberOfVariables + literals[k]]);
        }
        and.and(reference);
        and.xor(reference);
        return and.isEmpty();
    }

    @Override
    public DependenceGraph remap(VariableMap newVariables) {
        return remap(newVariables, false);
    }

    @Override
    public DependenceGraph remap(VariableMap newVariableMap, boolean integrateOldVariables) {
        int newNumberOfVariables = variableMap.size();
        BitSet[] newBitSetReference = new BitSet[2 * newNumberOfVariables + 1];
        for (int j = 0; j < bitSetReference.length; j++) {
            newBitSetReference[j] = new BitSet(2 * numberOfVariables + 1);
        }

        DependenceGraph dependenceGraph = new DependenceGraph(newBitSetReference, newVariableMap, newNumberOfVariables);
        for (int var1 = 1; var1 <= numberOfVariables; var1++) {
            int remappedVar1 = variableMap.remap(var1, newVariableMap, integrateOldVariables);
            for (int var2 = 1; var2 <= numberOfVariables; var2++) {
                int remappedVar2 = variableMap.remap(var2, newVariableMap, integrateOldVariables);

                dependenceGraph.set(remappedVar1, remappedVar2, get(var1, var2));
                dependenceGraph.set(-remappedVar1, remappedVar2, get(-var1, var2));
                dependenceGraph.set(remappedVar1, -remappedVar2, get(var1, -var2));
                dependenceGraph.set(-remappedVar1, -remappedVar2, get(-var1, -var2));
            }
        }
        return dependenceGraph;
    }
}
