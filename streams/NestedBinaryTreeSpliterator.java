package info.kgeorgiy.ja.Seleznev.streams;

import info.kgeorgiy.java.advanced.streams.Trees;

import java.util.Deque;
import java.util.List;
import java.util.Spliterator;

public class NestedBinaryTreeSpliterator<T> extends NestedTreeSpliterator<T, Trees.Binary<List<T>>> {
    NestedBinaryTreeSpliterator(Trees.Binary<List<T>> tree) {
        super(tree);
    }

    NestedBinaryTreeSpliterator(Deque<Trees.Binary<List<T>>> deque_) {
        super(deque_);
    }

    @Override
    protected boolean isLeafe(Trees.Binary<List<T>> element) {
        return element instanceof Trees.Leaf<List<T>>;
    }

    @Override
    protected void tryAdvanceAction() {
        Trees.Binary.Branch<List<T>> node = (Trees.Binary.Branch<List<T>>) deque.pop();
        deque.addFirst(node.right());
        deque.addFirst(node.left());
    }

    @Override
    protected Spliterator<T> newSpliterator(Deque<Trees.Binary<List<T>>> deque_) {
        return new NestedBinaryTreeSpliterator<T>(deque_);
    }
}
