package info.kgeorgiy.ja.Seleznev.streams;

import info.kgeorgiy.java.advanced.streams.Trees;

import java.util.Deque;
import java.util.List;
import java.util.Spliterator;

public class NestedSizedBinaryTreeSpliterator<T> extends NestedTreeSpliterator<T, Trees.SizedBinary<List<T>>> {
    private int size;

    private int sizeCalc(Trees.SizedBinary<List<T>> v){
        if (isLeafe(v)){
            return ((Trees.Leaf<List<T>>)v).value().size();
        }

        Trees.SizedBinary.Branch<List<T>> branch=((Trees.SizedBinary.Branch<List<T>>) v);
        return sizeCalc(branch.left()) + sizeCalc(branch.right());
    }

    NestedSizedBinaryTreeSpliterator(Trees.SizedBinary<List<T>> tree) {
        super(tree);
        size= sizeCalc(tree);
    }

    NestedSizedBinaryTreeSpliterator(Deque<Trees.SizedBinary<List<T>>> deque_) {
        super(deque_);
        size = deque_.stream().mapToInt(this::sizeCalc).sum();
    }

    @Override
    protected boolean isLeafe(Trees.SizedBinary<List<T>> element) {
        return element instanceof Trees.Leaf<List<T>>;
    }

    @Override
    protected void updateSize() {
        size--;
    }

    @Override
    public void tryAdvanceAction() {
        Trees.SizedBinary.Branch<List<T>> node = (Trees.SizedBinary.Branch<List<T>>) deque.pop();
        deque.addFirst(node.right());
        deque.addFirst(node.left());
    }

    @Override
    protected Spliterator<T> newSpliterator(Deque<Trees.SizedBinary<List<T>>> deque_) {
        return new NestedSizedBinaryTreeSpliterator<>(deque_);
    }

    @Override
    public long estimateSize() {
        return size;
    }

    @Override
    public int characteristics() {
        return Spliterator.ORDERED | Spliterator.SIZED | Spliterator.SUBSIZED;
    }
}