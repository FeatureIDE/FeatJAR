/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-graph.
 *
 * graph is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * graph is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with graph. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR> for further information.
 */
package de.featjar.graph;

import de.featjar.formula.VariableMap;
import de.featjar.formula.index.DependenceGraph;
import de.featjar.formula.index.IDependenceGraph;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.Spliterator;
import org.jgrapht.Graph;
import org.jgrapht.alg.clique.DegeneracyBronKerboschCliqueFinder;
import org.jgrapht.alg.scoring.BetweennessCentrality;
import org.jgrapht.alg.scoring.EdgeBetweennessCentrality;
import org.jgrapht.graph.builder.GraphTypeBuilder;

public class DependenceGraphAnalyzer {

    private final Graph<Integer, Object> jgraph;
    private final VariableMap variableMap;

    public DependenceGraphAnalyzer(IDependenceGraph dependenceGraph) {
        this.variableMap = dependenceGraph.getVariableMap();
        this.jgraph = GraphTypeBuilder.undirected()
                .vertexClass(Integer.class)
                .edgeClass(Object.class)
                .allowingMultipleEdges(false)
                .allowingSelfLoops(false)
                .weighted(false)
                .buildGraph();

        int numberOfVariables = dependenceGraph.numberOfVariables();
        for (int i = 1; i <= numberOfVariables; i++) {
            jgraph.addVertex(-i);
            jgraph.addVertex(i);
        }
        for (int i = 1; i <= numberOfVariables; i++) {
            for (int j = i + 1; j <= numberOfVariables; j++) {
                addEdge(dependenceGraph, i, j);
                addEdge(dependenceGraph, -i, j);
                addEdge(dependenceGraph, i, -j);
                addEdge(dependenceGraph, -i, -j);
            }
        }
        for (int i = 1; i <= numberOfVariables; i++) {
            jgraph.removeEdge(i, i);
            jgraph.removeEdge(-i, -i);
        }
    }

    private void addEdge(IDependenceGraph dependenceGraph, int i, int j) {
        if (dependenceGraph.isDependent(i, j)) {
            jgraph.addEdge(i, j);
        }
    }

    protected Spliterator<Set<Integer>> cliques() {
        return new DegeneracyBronKerboschCliqueFinder<>(jgraph).spliterator();
    }

    protected Iterator<Set<Integer>> maxCliques() {
        return new DegeneracyBronKerboschCliqueFinder<>(jgraph).maximumIterator();
    }

    public static record ScoredEdge(int source, int target, double score) {}

    protected List<ScoredEdge> edgeCentralityScores() {
        Map<Object, Double> scores = new EdgeBetweennessCentrality<>(jgraph).getScores();

        List<ScoredEdge> edgeList = new ArrayList<>(scores.size());
        for (Entry<Object, Double> edgeEntry : scores.entrySet()) {
            Object edgeObject = edgeEntry.getKey();
            edgeList.add(new ScoredEdge(
                    jgraph.getEdgeSource(edgeObject), jgraph.getEdgeTarget(edgeObject), edgeEntry.getValue()));
        }
        Collections.sort(edgeList, Comparator.comparing(ScoredEdge::score).reversed());
        return edgeList;
    }

    public static record ScoredVertex(int literal, double score) {}

    protected List<ScoredVertex> vertexCentralityScores() {
        Map<Integer, Double> scores = new BetweennessCentrality<>(jgraph).getScores();

        List<ScoredVertex> vertexList = new ArrayList<>(scores.size());
        for (Entry<Integer, Double> edgeEntry : scores.entrySet()) {
            vertexList.add(new ScoredVertex(edgeEntry.getKey(), edgeEntry.getValue()));
        }
        Collections.sort(vertexList, Comparator.comparing(ScoredVertex::score).reversed());
        return vertexList;
    }

    public IDependenceGraph getDependencGraph() {
        DependenceGraph dependenceGraph = new DependenceGraph(variableMap);

        int numberOfVariables = dependenceGraph.numberOfVariables();
        for (int i = 1; i <= numberOfVariables; i++) {
            for (int j = i + 1; j <= numberOfVariables; j++) {
                addEdge(dependenceGraph, i, j);
                addEdge(dependenceGraph, -i, j);
                addEdge(dependenceGraph, i, -j);
                addEdge(dependenceGraph, -i, -j);
            }
        }

        return dependenceGraph;
    }

    private void addEdge(DependenceGraph dependenceGraph, int i, int j) {
        if (jgraph.containsEdge(i, j)) {
            dependenceGraph.add(i, j);
        }
    }
}
