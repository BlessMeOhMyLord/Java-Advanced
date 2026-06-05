package info.kgeorgiy.ja.Seleznev.streams;

import info.kgeorgiy.java.advanced.streams.Trees;

import java.util.Deque;
import java.util.List;
import java.util.Spliterator;

public class NestedNaryTreeSpliterator<T> extends NestedTreeSpliterator<T, Trees.Nary<List<T>>> {
    NestedNaryTreeSpliterator(Trees.Nary<List<T>> tree) {
        super(tree);
    }

    NestedNaryTreeSpliterator(Deque<Trees.Nary<List<T>>> deque_) {
        super(deque_);
    }

    @Override
    protected boolean isLeafe(Trees.Nary<List<T>> element) {
        return element instanceof Trees.Leaf<List<T>>;
    }

    @Override
    protected void tryAdvanceAction() {
        Trees.Nary.Node<List<T>> node = (Trees.Nary.Node<List<T>>) deque.pop();
        for (int i = node.children().size() - 1; i >= 0; i--) {
            deque.push(node.children().get(i));
        }
    }

    @Override
    protected Spliterator<T> newSpliterator(Deque<Trees.Nary<List<T>>> deque_) {
        return new NestedNaryTreeSpliterator<T>(deque_);
    }
}
