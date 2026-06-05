package info.kgeorgiy.ja.Seleznev.streams;

import info.kgeorgiy.java.advanced.streams.Trees;

import java.util.Deque;
import java.util.Spliterator;

public class NaryTreeSpliterator<T> extends TreeSpliterator<T, Trees.Nary<T>> {
    NaryTreeSpliterator(Trees.Nary<T> tree) {
        super(tree);
    }

    NaryTreeSpliterator(Deque<Trees.Nary<T>> deque_) {
        super(deque_);
    }

    @Override
    public void tryAdvanceAction() {
        Trees.Nary.Node<T> node = (Trees.Nary.Node<T>) deque.pop();
        for (int i = node.children().size() - 1; i >= 0; i--) {
            deque.push(node.children().get(i));
        }
    }

    @Override
    protected boolean isLeafe(Trees.Nary<T> element) {
        return element instanceof Trees.Leaf<T>;
    }

    @Override
    protected Spliterator<T> newSpliterator(Deque <Trees.Nary<T>> deque_) {
        return new NaryTreeSpliterator<T>(deque_);
    }
}
