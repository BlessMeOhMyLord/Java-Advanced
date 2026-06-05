package info.kgeorgiy.ja.Seleznev.streams;

import info.kgeorgiy.java.advanced.streams.HardStreams;
import info.kgeorgiy.java.advanced.streams.Trees;

import java.util.*;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Gatherer;

public class Streams implements HardStreams {
    @Override
    public <T> Spliterator<T> nestedBinaryTreeSpliterator(Trees.Binary<List<T>> tree) {
        return new NestedBinaryTreeSpliterator<>(tree);
    }

    @Override
    public <T> Spliterator<T> nestedSizedBinaryTreeSpliterator(Trees.SizedBinary<List<T>> tree) {
        return new NestedSizedBinaryTreeSpliterator<>(tree);
    }

    @Override
    public <T> Spliterator<T> nestedNaryTreeSpliterator(Trees.Nary<List<T>> tree) {
        return new NestedNaryTreeSpliterator<>(tree);
    }

    @Override
    public <T> Collector<T, ?, List<T>> head(int k) {
        class State{
            final List<T> elements = new ArrayList<>();}
        return Collector.of(
                State::new,
                (state, element) -> {
                    if (state.elements.size() < k) {
                        state.elements.add(element);
                    }
                },
                (left, right) -> {
                    for (int i = 0; i < k - left.elements.size() && i < right.elements.size(); i++) {
                        left.elements.add(right.elements.get(i));
                    }
                    return left;
                },
                state -> state.elements
        );
    }

    @Override
    public <T> Collector<T, ?, List<T>> tail(int k) {
        class State{
            final List<T> elements = new ArrayList<>();}
        return Collector.of(
                State::new,
                (state, element) -> {
                    state.elements.add(element);
                    if (state.elements.size() > k) {
                        state.elements.removeFirst();
                    }
                },
                (left, right) -> {
                    left.elements.addAll(right.elements);
                    while(left.elements.size() > k && !left.elements.isEmpty()) {
                        left.elements.removeFirst();
                    }
                    return left;
                },
                state -> state.elements
        );
    }

    @Override
    public <T> Collector<T, ?, Optional<T>> kth(int k) {

        class State{int i; T val; }
        return Collector.of(
                State::new,
                (state, element) -> {

                    if (state.i <= k) {
                        state.i++;
                        state.val = element;
                    }
                },
                (left, right) -> {
                    if (left.i + right.i <= k) {
                        left.i += right.i;
                        left.val =right.val;
                    }
                    return left;
                },
                state -> state.i == k+1 && state.val != null? Optional.of(state.val) : Optional.empty()
        );
    }

    @Override
    public Gatherer<CharSequence, ?, CharSequence> stringSuffixes() {
        return Gatherer.of(
                Gatherer.Integrator.ofGreedy((_, element, downstream) -> {
                    for (int i = element.length(); i >= 1; i--) {
                        downstream.push(element.subSequence(i-1, element.length()));
                    }
                    return true;
                })
        );
    }

    @Override
    public <T> Gatherer<T, ?, T> ithOfN(int i, int n) {
        class State{int i;}
        return Gatherer.ofSequential(
                State::new,
                Gatherer.Integrator.ofGreedy((state, element, downstream) ->{
                    if (state.i == i) {
                        downstream.push(element);
                    }
                    state.i++;
                    if (state.i == n) {
                        state.i = 0;
                    }
                    return true;
                })
        );
    }

    @Override
    public <T, K> Gatherer<T, ?, T> distinctPrefixBy(Function<? super T, K> keyF) {
        class State{final HashSet<K> set = new HashSet<>(); };
        return Gatherer.ofSequential(
                State::new,
                Gatherer.Integrator.of((state, element, downstream) -> {
                    if (!state.set.add(keyF.apply(element))) {
                        return false;
                    }
                    downstream.push(element);
                    return true;
                })
        );
    }

    @Override
    public <T> Spliterator<T> binaryTreeSpliterator(Trees.Binary<T> tree) {
        return new BinaryTreeSpliterator<>(tree);
    }

    @Override
    public <T> Spliterator<T> sizedBinaryTreeSpliterator(Trees.SizedBinary<T> tree) {
        return new SizedBinaryTreeSpliterator<>(tree);
    }

    @Override
    public <T> Spliterator<T> naryTreeSpliterator(Trees.Nary<T> tree) {
        return new NaryTreeSpliterator<>(tree);
    }

    @Override
    public <T> Collector<T, ?, Optional<T>> first() {
        class State{T val; boolean filled;}
        return Collector.of(
                State::new,
                (state, element) -> {
                    if (!state.filled) {
                        state.filled = true;
                        state.val = element;
                    }
                },
                (left, right) -> left.filled ? left : right,
                state -> state.filled ? Optional.of(state.val) : Optional.empty()
        );
    }

    @Override
    public <T> Collector<T, ?, Optional<T>> last() {
        class State{T val; boolean filled;}
        return Collector.of(
                State::new,
                (state, element) -> {
                    state.filled = true;
                    state.val = element;
                },
                (left, right) -> right.filled ? right : left,
                state -> state.filled ? Optional.of(state.val) : Optional.empty()
        );
    }

    @Override
    public <T> Collector<T, ?, Optional<T>> middle() {
        class State{List <T> elements = new ArrayList<>(); }
        return Collector.of(
                State::new,
                (state, element) -> {
                    state.elements.add(element);
                },
                (left, right) -> {
                    left.elements.addAll(right.elements);
                    return left;
                },
                state -> state.elements.isEmpty() ? Optional.empty() :
                        Optional.ofNullable(state.elements.get(state.elements.size() / 2))
        );
    }

    private Collector<CharSequence, ?, String> commonByFunction(BiFunction<String, String, String> common) {
        class State{String string;}
        return Collector.of(
                State::new,
                (state, element) -> {
                    String s = element.toString();
                    state.string = state.string == null ? s : common.apply(state.string, s);
                },
                (left, right) -> {
                    if (left.string == null) {
                        return right;
                    } if (right.string == null) {
                        return left;
                    }
                    left.string = common.apply(left.string, right.string);
                    return left;
                },
                state -> state.string == null ? "" : state.string
        );
    }

    private static String commonPrefix(String str1, String str2) {
        int i1 = 0, i2 = 0;

        while (i1 < str1.length() && i2 < str2.length() && str1.charAt(i1) == str2.charAt(i2)) {
            i1++;
            i2++;
        }
        return str1.substring(0, i1);
    }

    @Override
    public Collector<CharSequence, ?, String> commonPrefix() {
        return commonByFunction(Streams::commonPrefix);
    }

    private static String commonSuffix(String str1, String str2) {
        int i1 = str1.length() - 1, i2 = str2.length() - 1;

        while (i1 >= 0 && i2 >= 0 && str1.charAt(i1) == str2.charAt(i2)) {
            i1--;
            i2--;
        }
        return str1.substring(i1 + 1);
    }

    @Override
    public Collector<CharSequence, ?, String> commonSuffix() {
        return commonByFunction(Streams::commonSuffix);
    }

    @Override
    public Gatherer<CharSequence, ?, CharSequence> stringPrefixes() {
        return Gatherer.of(
                Gatherer.Integrator.ofGreedy((_, element, downstream) -> {
                    for (int i = 1; i <= element.length(); i++) {
                        downstream.push(element.subSequence(0, i));
                    }
                    return true;
                })
        );
    }

    @Override
    public <T> Gatherer<T, ?, T> nth(int n) {
        return ithOfN(n - 1, n);
    }

    @Override
    public <T> Gatherer<T, ?, T> distinctPrefix() {
        return distinctPrefixBy(Function.identity());
    }
}
