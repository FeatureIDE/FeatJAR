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
package de.featjar.base.tree.visitor;

import de.featjar.base.tree.structure.ITree;
import java.util.ArrayList;
import java.util.List;

/**
 * Prints a tree as a string.
 * Uses unicode box characters to visualize tree edges.
 * Implemented as a preorder traversal.
 *
 * @author Sebastian Krieter
 */
public class PrettyTreePrinter extends SimpleTreePrinter {

    private final ArrayList<Integer> nodeCount = new ArrayList<>();

    @Override
    public void reset() {
        nodeCount.clear();
        super.reset();
    }

    @Override
    public TraversalAction lastVisit(List<ITree<?>> path) {
        nodeCount.removeLast();
        if (!nodeCount.isEmpty()) {
            nodeCount.add(nodeCount.removeLast() + 1);
        }
        return super.lastVisit(path);
    }

    @Override
    public TraversalAction firstVisit(List<ITree<?>> path) {
        nodeCount.add(1);
        return super.firstVisit(path);
    }

    @Override
    protected String printIndentation(List<ITree<?>> path) {
        StringBuilder indentation = new StringBuilder();
        for (int i = 0; i < path.size() - 1; i++) {
            indentation.append(isLastChild(path, i) ? new char[] {' '} : Character.toChars(0x2502));
            indentation.append(' ');
        }
        indentation.append(isLastChild(path, path.size() - 1) ? Character.toChars(0x2514) : Character.toChars(0x251c));
        indentation.append(Character.toChars(0x2500));

        return indentation.toString();
    }

    private boolean isLastChild(List<ITree<?>> path, int i) {
        return i == 0 || path.get(i - 1).getChildrenCount() == nodeCount.get(i - 1);
    }
}
