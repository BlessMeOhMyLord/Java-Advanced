package info.kgeorgiy.ja.Seleznev.streams;

import info.kgeorgiy.java.advanced.streams.Trees;

import java.util.Deque;
import java.util.Spliterator;

public class SizedBinaryTreeSpliterator<T> extends TreeSpliterator<T, Trees.SizedBinary<T>> {
    private int size;
    SizedBinaryTreeSpliterator (Trees.SizedBinary<T> tree) {
        super(tree);
        size = tree.size();
    }

    SizedBinaryTreeSpliterator (Deque<Trees.SizedBinary<T>> deque_) {
        super(deque_);
    }

    @Override
    protected boolean isLeafe(Trees.SizedBinary<T> element) {
        return element instanceof Trees.Leaf<T>;
    }

    @Override
    protected void updateSize() {
        size--;
    }

    @Override
    protected Spliterator<T> newSpliterator(Deque<Trees.SizedBinary<T>> deque_) {
        return new SizedBinaryTreeSpliterator<T>(deque_);
    }

    @Override
    public void tryAdvanceAction() {
        Trees.SizedBinary.Branch<T> node = (Trees.SizedBinary.Branch<T>) deque.pop();
        deque.addFirst(node.right());
        deque.addFirst(node.left());
    }

    @Override
    public long getExactSizeIfKnown() {
        return size;
    }
}
