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
import de.featjar.base.data.Void;
import de.featjar.base.tree.structure.ATree;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BinaryOperator;
import java.util.function.Supplier;

/**
 * Implementation of {@link IDataTree} storing an arbitrary object as data.
 *
 * @param <T> type of value this node holds
 * @author Mohammad Khair Almekkawi
 * @author Florian Beese
 */
public class DataTree<T> extends ATree<IDataTree<?>> implements IDataTree<T> {

    public static final String NAMESPACE = DataTree.class.getSimpleName();

    public static DataTree<Void> of(String name) {
        return new DataTree<>(Attributes.get(NAMESPACE, Objects.requireNonNull(name), Void.class), (Void) null);
    }

    public static DataTree<Void> of(String name, List<? extends IDataTree<?>> children) {
        return new DataTree<>(
                Attributes.get(NAMESPACE, Objects.requireNonNull(name), Void.class), (Void) null, children);
    }

    public static <R> DataTree<R> ofValue(String name, R value) {
        return ofValue(name, value, List.of());
    }

    @SuppressWarnings("unchecked")
    public static <R> DataTree<R> ofValue(String name, R value, List<? extends IDataTree<?>> children) {
        return new DataTree<>(
                Attributes.get(NAMESPACE, Objects.requireNonNull(name), (Class<R>) value.getClass()), value, children);
    }

    @SuppressWarnings("unchecked")
    public static <R> DataTree<R> ofAggregator(
            String name, R defaultValue, BinaryOperator<R> aggregator, List<? extends IDataTree<R>> children) {
        return new DataTree<>(
                Attributes.get(NAMESPACE, Objects.requireNonNull(name), (Class<R>) defaultValue.getClass()),
                aggregator,
                () -> defaultValue,
                children);
    }

    public static <R> DataTree<R> ofAggregator(
            String name,
            Class<R> type,
            BinaryOperator<R> aggregator,
            Supplier<R> defaultValue,
            List<? extends IDataTree<R>> children) {
        return new DataTree<>(
                Attributes.get(NAMESPACE, Objects.requireNonNull(name), type), aggregator, defaultValue, children);
    }

    public static <R> DataTree<R> ofMap(String name, Class<R> type, Map<String, R> dataMap) {
        return ofMap(name, type, dataMap, null, () -> null);
    }

    public static <R> DataTree<R> ofMap(
            String name,
            Class<R> type,
            Map<String, R> dataMap,
            BinaryOperator<R> aggregator,
            Supplier<R> defaultValue) {
        Attribute<R> attribute = Attributes.get(NAMESPACE, Objects.requireNonNull(name), type);
        List<DataTree<R>> children = new ArrayList<>(dataMap.size());
        for (Entry<String, R> dataEntry : dataMap.entrySet()) {
            children.add(new DataTree<>(Attributes.get(NAMESPACE, dataEntry.getKey(), type), dataEntry.getValue()));
        }
        Collections.sort(children, Comparator.comparing(DataTree::getAttribute));
        return new DataTree<>(attribute, aggregator, defaultValue, children);
    }

    private static <R> R aggregate(
            BinaryOperator<R> aggregator, Supplier<R> defaultValue, List<? extends IDataTree<R>> children) {
        Iterator<? extends IDataTree<R>> iterator = children.iterator();
        if (aggregator != null) {
            R aggregatedValue = null;
            while (iterator.hasNext()) {
                Optional<R> value = iterator.next().getValue();
                if (aggregatedValue == null) {
                    aggregatedValue = value.orElse(null);
                } else if (value.isPresent()) {
                    aggregatedValue = aggregator.apply(aggregatedValue, value.get());
                }
            }
            if (aggregatedValue != null) {
                return aggregatedValue;
            }
        }
        return defaultValue.get();
    }

    private final Attribute<T> attribute;
    private final T value;

    public DataTree(Attribute<T> attribute) {
        this.attribute = Objects.requireNonNull(attribute);
        this.value = null;
    }

    public DataTree(Attribute<T> attribute, int numberOfChildren) {
        super(numberOfChildren);
        this.attribute = Objects.requireNonNull(attribute);
        this.value = null;
    }

    public DataTree(Attribute<T> attribute, T value) {
        this.attribute = Objects.requireNonNull(attribute);
        this.value = value;
    }

    public DataTree(Attribute<T> attribute, T value, int numberOfChildren) {
        super(numberOfChildren);
        this.attribute = Objects.requireNonNull(attribute);
        this.value = value;
    }

    public DataTree(Attribute<T> attribute, IDataTree<?>... children) {
        this(attribute, null, Arrays.asList(children));
    }

    public DataTree(Attribute<T> attribute, List<? extends IDataTree<?>> children) {
        this(attribute, null, children);
    }

    public DataTree(Attribute<T> attribute, T value, IDataTree<?>... children) {
        this(attribute, value, Arrays.asList(children));
    }

    public DataTree(Attribute<T> attribute, T value, List<? extends IDataTree<?>> children) {
        super(children.size());
        this.attribute = Objects.requireNonNull(attribute);
        this.value = value;
        setChildren(children);
    }

    public DataTree(
            Attribute<T> attribute,
            BinaryOperator<T> aggregator,
            Supplier<T> defaultValue,
            List<? extends IDataTree<T>> children) {
        super(children.size());
        this.attribute = Objects.requireNonNull(attribute);
        this.value = aggregate(aggregator, defaultValue, children);
        setChildren(children);
    }

    protected DataTree(DataTree<T> analysisTree) {
        this.attribute = analysisTree.attribute;
        this.value = analysisTree.value;
    }

    @Override
    public Attribute<T> getAttribute() {
        return attribute;
    }

    @Override
    public Optional<T> getValue() {
        return Optional.ofNullable(value);
    }

    @Override
    public Result<IDataTree<?>> getChild(String name) {
        for (IDataTree<?> child : getChildren()) {
            if (Objects.equals(name, child.getAttribute().getSimpleName())) {
                return Result.of(child);
            }
        }
        return Result.empty();
    }

    @Override
    public DataTree<T> cloneNode() {
        return new DataTree<>(this);
    }

    @Override
    public boolean equalsNode(IDataTree<?> other) {
        return (other instanceof DataTree<?> otherDataTree)
                && Objects.equals(attribute, otherDataTree.attribute)
                && Objects.deepEquals(value, otherDataTree.value);
    }

    @Override
    public int hashCodeNode() {
        return Objects.hash(attribute, ValueUtils.hashValue(value));
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(attribute.getNamespace());
        sb.append('.');
        sb.append(attribute.getSimpleName());
        if (value != null) {
            sb.append(" = ");
            sb.append(ValueUtils.toStringValue(value));
            sb.append(" (");
            sb.append(attribute.getClassType());
            sb.append(')');
        }
        return sb.toString();
    }
}
