package info.kgeorgiy.ja.Seleznev.streams;

import info.kgeorgiy.java.advanced.streams.Trees;

import java.util.Deque;
import java.util.Spliterator;

public class BinaryTreeSpliterator<T> extends TreeSpliterator<T, Trees.Binary<T>> {
    BinaryTreeSpliterator (Trees.Binary<T> tree) {
        super(tree);
    }

    BinaryTreeSpliterator (Deque<Trees.Binary<T>> deque_) {
        super(deque_);
    }

    @Override
    protected boolean isLeafe(Trees.Binary<T> element) {
        return element instanceof Trees.Leaf<T>;
    }

    @Override
    protected void tryAdvanceAction() {
        Trees.Binary.Branch<T> node = (Trees.Binary.Branch<T>) deque.pop();
        deque.addFirst(node.right());
        deque.addFirst(node.left());
    }

    @Override
    protected Spliterator<T> newSpliterator(Deque<Trees.Binary<T>> deque_) {
        return new BinaryTreeSpliterator<T>(deque_);
    }
}
